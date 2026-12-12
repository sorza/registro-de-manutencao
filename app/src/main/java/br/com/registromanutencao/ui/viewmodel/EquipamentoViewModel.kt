package br.com.registromanutencao.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.registromanutencao.data.local.DatabaseProvider
import br.com.registromanutencao.data.local.entity.EquipamentoEntity
import br.com.registromanutencao.data.repository.EquipamentoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import br.com.registromanutencao.data.sync.SyncScheduler

class EquipamentoViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database =
        DatabaseProvider.getDatabase(application)

    private val repository =
        EquipamentoRepository(database.equipamentoDao())

    val equipamentos: StateFlow<List<EquipamentoEntity>> =
        repository.equipamentos.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun observarQuantidadeManutencoes(equipamentoId: Long): Flow<Int> =
        repository.observarQuantidadeManutencoes(equipamentoId)

    fun cadastrarEquipamento(
        nome: String,
        patrimonio: String,
        localizacao: String,
        observacoes: String = "",
        onSucesso: () -> Unit,
        onErro: (String) -> Unit
    ) {
        viewModelScope.launch {
            repository.inserirEquipamento(
                nome = nome,
                patrimonio = patrimonio,
                localizacao = localizacao,
                observacoes = observacoes
            )
            // O cadastro já está salvo no Room.
            onSucesso()

            // Agenda a sincronização sem bloquear o cadastro.
            agendarSincronizacao()
        }
    }

    fun atualizarEquipamento(
        id: Long,
        nome: String,
        patrimonio: String,
        localizacao: String,
        observacoes: String,
        onSucesso: () -> Unit,
        onErro: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.atualizarEquipamento(
                    id = id,
                    nome = nome,
                    patrimonio = patrimonio,
                    localizacao = localizacao,
                    observacoes = observacoes
                )
                onSucesso()
                agendarSincronizacao()
            } catch (e: Exception) {
                onErro(e.message ?: "Não foi possível atualizar o equipamento.")
            }
        }
    }

    fun excluirEquipamento(
        id: Long,
        onSucesso: () -> Unit,
        onErro: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.excluirEquipamento(id)
                onSucesso()
                agendarSincronizacao()
            } catch (e: Exception) {
                onErro(e.message ?: "Não foi possível excluir o equipamento.")
            }
        }
    }

    private fun agendarSincronizacao() {
        try {
            SyncScheduler.agendar(getApplication())
        } catch (e: Exception) {
            android.util.Log.e("SYNC", "Não foi possível agendar a sincronização.", e)
        }
    }
}
