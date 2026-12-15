package br.com.registromanutencao.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.registromanutencao.data.local.DatabaseProvider
import br.com.registromanutencao.data.repository.EquipamentoRepository
import br.com.registromanutencao.data.repository.ManutencaoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import br.com.registromanutencao.domain.Prioridade
import br.com.registromanutencao.domain.Manutencao
import br.com.registromanutencao.domain.StatusManutencao
import br.com.registromanutencao.data.sync.SyncScheduler
import br.com.registromanutencao.notification.ManutencaoNotificationManager


class ListaManutencaoViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database = DatabaseProvider.getDatabase(application)
    private val manutencaoRepository =
        ManutencaoRepository(database.manutencaoDao())
    private val equipamentoRepository =
        EquipamentoRepository(database.equipamentoDao())

    val manutencoes: StateFlow<List<Manutencao>> =
        combine(
            manutencaoRepository.manutencoes,
            equipamentoRepository.equipamentos
        ) { manutencoes, equipamentos ->
            val equipamentosPorId = equipamentos.associateBy { it.id }

            manutencoes.mapNotNull { manutencao ->
                val equipamento = equipamentosPorId[manutencao.equipamentoId]
                    ?: return@mapNotNull null

                Manutencao(
                    id = manutencao.id,
                    equipamento = equipamento.nome,
                    defeito = manutencao.defeito,
                    prioridade = Prioridade.valueOf(manutencao.prioridade),
                    status = StatusManutencao.valueOf(manutencao.status),
                    fotoUri = manutencao.fotoUri
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun cadastrarManutencao(
        equipamentoId: Long,
        defeito: String,
        prioridade: Prioridade,
        status: StatusManutencao,
        fotoUri: String?,
        onSucesso: () -> Unit,
        onErro: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                // Salva a manutenção uma única vez no Room.
                val manutencaoId =
                    manutencaoRepository.cadastrarManutencao(
                        equipamentoId = equipamentoId,
                        defeito = defeito,
                        prioridade = prioridade,
                        status = status,
                        fotoUri = fotoUri
                    )

                // Cadastro local confirmado.
                onSucesso()

                // Agenda a sincronização automática.
                try {
                    SyncScheduler.agendar(getApplication())
                } catch (e: Exception) {
                    android.util.Log.e(
                        "SYNC",
                        "Não foi possível agendar a sincronização.",
                        e
                    )
                }

                // Notifica somente novos cadastros críticos.
                if (prioridade == Prioridade.CRITICA) {

                    val equipamento =
                        database.equipamentoDao()
                            .buscarPorId(equipamentoId)

                    if (equipamento != null) {
                        try {
                            ManutencaoNotificationManager
                                .notificarManutencaoCritica(
                                    context = getApplication(),
                                    manutencaoId = manutencaoId,
                                    equipamento = equipamento.nome,
                                    defeito = defeito
                                )
                        } catch (e: Exception) {
                            android.util.Log.e(
                                "NOTIFICACAO",
                                "Falha ao apresentar notificação.",
                                e
                            )
                        }
                    }
                }

            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e

            } catch (e: Exception) {
                onErro(
                    e.message
                        ?: "Não foi possível cadastrar a manutenção."
                )
            }
        }
    }

    fun atualizarManutencao(
        id: Long,
        status: StatusManutencao,
        fotoUri: String?,
        onSucesso: () -> Unit,
        onErro: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val atualizada = manutencaoRepository.atualizarEdicao(
                    id = id,
                    novoStatus = status,
                    novaFotoUri = fotoUri
                )
                if (atualizada) {
                    onSucesso()
                    try {
                        SyncScheduler.agendar(getApplication())
                    } catch (e: Exception) {
                        android.util.Log.e(
                            "SYNC",
                            "Não foi possível agendar a sincronização após editar.",
                            e
                        )
                    }
                } else {
                    onErro("Não foi possível encontrar a manutenção para atualizar.")
                }
            } catch (e: Exception) {
                onErro(e.message ?: "Não foi possível atualizar a manutenção.")
            }
        }
    }

    fun excluirManutencao(
        id: Long,
        onSucesso: () -> Unit,
        onErro: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val excluida = manutencaoRepository.excluirManutencao(id)
                if (excluida) {
                    onSucesso()
                    try {
                        SyncScheduler.agendar(getApplication())
                    } catch (e: Exception) {
                        android.util.Log.e(
                            "SYNC",
                            "Não foi possível agendar a sincronização após excluir.",
                            e
                        )
                    }
                } else {
                    onErro("Não foi possível encontrar a manutenção para excluir.")
                }
            } catch (e: Exception) {
                onErro(e.message ?: "Não foi possível excluir a manutenção.")
            }
        }
    }
}