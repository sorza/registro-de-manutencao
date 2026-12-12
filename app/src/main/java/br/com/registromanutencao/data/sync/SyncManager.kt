package br.com.registromanutencao.data.sync

import br.com.registromanutencao.data.local.dao.EquipamentoDao
import br.com.registromanutencao.data.remote.RegistroManutencaoApi
import br.com.registromanutencao.data.remote.dto.EquipamentoSyncDto

import kotlinx.coroutines.CancellationException
import java.io.IOException
import br.com.registromanutencao.data.local.dao.ManutencaoDao
import br.com.registromanutencao.data.remote.dto.ManutencaoSyncDto
import br.com.registromanutencao.data.remote.dto.ManutencaoEdicaoDto
import br.com.registromanutencao.data.remote.dto.PrioridadeDto
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import br.com.registromanutencao.data.remote.dto.EquipamentoCriacaoSyncDto
import br.com.registromanutencao.data.remote.dto.ManutencaoCriacaoSyncDto

data class SyncResult(
    val sincronizados: Int,
    val pendentes: Int,
    val mensagem: String,
    val falhaTemporaria: Boolean = false
)

class SyncManager(
    private val equipamentoDao: EquipamentoDao,
    private val manutencaoDao: ManutencaoDao,
    private val api: RegistroManutencaoApi
) {

    companion object {
        private val sincronizacaoMutex = Mutex()
    }

    suspend fun sincronizarEquipamentos(): SyncResult {
        var falhaTemporaria = false
        val equipamentos = equipamentoDao.listarPendentes()

        if (equipamentos.isEmpty()) {
            return SyncResult(
                sincronizados = 0,
                pendentes = 0,
                mensagem = "Nenhum equipamento pendente."
            )
        }

        var sincronizados = 0

        for (equipamento in equipamentos) {

            try {
                if (equipamento.syncStatus == "EXCLUSAO_PENDENTE") {
                    val remoteId = equipamento.remoteId
                    if (remoteId == null) {
                        sincronizados += equipamentoDao.confirmarExclusao(
                            equipamento.id, equipamento.syncId
                        )
                        continue
                    }

                    val resposta = api.excluirEquipamento(remoteId)
                    if (resposta.isSuccessful || resposta.code() == 404) {
                        sincronizados += equipamentoDao.confirmarExclusao(
                            equipamento.id, equipamento.syncId
                        )
                        continue
                    }

                    falhaTemporaria =
                        resposta.code() == 408 ||
                                resposta.code() == 429 ||
                                resposta.code() in 500..599
                    android.util.Log.e(
                        "SYNC",
                        "Falha ao excluir equipamento no servidor: HTTP ${resposta.code()}."
                    )
                    break
                }

                val dto = EquipamentoSyncDto(
                    nome = equipamento.nome,
                    patrimonio = equipamento.patrimonio,
                    localizacao = equipamento.localizacao,
                    observacoes = equipamento.observacoes
                )

                val resposta = if (equipamento.remoteId != null) {

                    // Equipamento existente: atualizar.
                    api.atualizarEquipamento(
                        equipamento.remoteId,
                        dto
                    )

                } else {

                    // Equipamento novo: criar usando UUID.
                    api.criarEquipamentoSincronizado(
                        EquipamentoCriacaoSyncDto(
                            syncId = equipamento.syncId,
                            nome = equipamento.nome,
                            patrimonio = equipamento.patrimonio,
                            localizacao = equipamento.localizacao,
                            observacoes = equipamento.observacoes
                        )
                    )
                }

                if (!resposta.isSuccessful) {

                    falhaTemporaria =
                        resposta.code() == 429 ||
                                resposta.code() in 500..599

                    android.util.Log.e(
                        "SYNC",
                        "Falha ao sincronizar equipamento: HTTP ${resposta.code()}."
                    )
                    break
                }

                val confirmado = resposta.body()
                if (confirmado == null) {
                    android.util.Log.e("SYNC", "Resposta vazia ao sincronizar equipamento.")
                    falhaTemporaria = true
                    break
                }

                if (confirmado.nome != equipamento.nome ||
                    confirmado.patrimonio != equipamento.patrimonio ||
                    confirmado.localizacao != equipamento.localizacao ||
                    confirmado.observacoes != equipamento.observacoes
                ) {
                    android.util.Log.e("SYNC", "O servidor não confirmou os dados do equipamento.")
                    falhaTemporaria = true
                    break
                }

                val atualizados =
                    equipamentoDao.marcarSincronizado(
                        id = equipamento.id,
                        syncId = equipamento.syncId,
                        remoteId = confirmado.id,
                        nome = equipamento.nome,
                        patrimonio = equipamento.patrimonio,
                        localizacao = equipamento.localizacao,
                        observacoes = equipamento.observacoes,
                        dataSincronizacao =
                            System.currentTimeMillis()
                    )

                sincronizados += atualizados

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                falhaTemporaria = true

                android.util.Log.w(
                    "SYNC",
                    "Falha temporária ao sincronizar equipamentos.",
                    e
                )

                break
            }

        }

        val pendentes =
            equipamentoDao.listarPendentes().size

        val mensagem = when {

            pendentes == 0 ->
                "Todos os equipamentos foram sincronizados."

            sincronizados > 0 ->
                "Sincronização parcial. Existem registros pendentes."

            else ->
                "Não foi possível sincronizar. Os dados continuam salvos."
        }

        return SyncResult(
            sincronizados = sincronizados,
            pendentes = pendentes,
            mensagem = mensagem,
            falhaTemporaria = falhaTemporaria
        )
    }
    suspend fun sincronizarManutencoes(): SyncResult =
        sincronizarManutencoes(apenasExclusoesPendentes = false)

    suspend fun sincronizarExclusoesPendentes(): SyncResult =
        sincronizacaoMutex.withLock {
            sincronizarManutencoes(apenasExclusoesPendentes = true)
        }

    private suspend fun sincronizarManutencoes(
        apenasExclusoesPendentes: Boolean
    ): SyncResult {

        val pendencias = manutencaoDao.listarPendentes()
        val manutencoes = if (apenasExclusoesPendentes) {
            pendencias.filter { it.syncStatus == "EXCLUSAO_PENDENTE" }
        } else {
            pendencias
        }

        if (manutencoes.isEmpty()) {
            return SyncResult(
                sincronizados = 0,
                pendentes = 0,
                mensagem = "Nenhuma manutenção pendente."
            )
        }

        var sincronizados = 0
        var falhaTemporaria = false

        for (manutencao in manutencoes) {

            if (manutencao.syncStatus == "EXCLUSAO_PENDENTE") {
                try {
                    val remoteId = manutencao.remoteId
                    if (remoteId == null) {
                        val removidos =
                            manutencaoDao.confirmarExclusao(
                                id = manutencao.id,
                                syncId = manutencao.syncId
                            )
                        sincronizados += removidos
                        continue
                    }

                    val resposta = api.excluirManutencao(remoteId)
                    if (resposta.isSuccessful || resposta.code() == 404) {
                        val removidos =
                            manutencaoDao.confirmarExclusao(
                                id = manutencao.id,
                                syncId = manutencao.syncId
                            )
                        sincronizados += removidos
                        continue
                    }

                    falhaTemporaria =
                        resposta.code() == 408 ||
                                resposta.code() == 429 ||
                                resposta.code() in 500..599
                    android.util.Log.e(
                        "SYNC",
                        "Falha ao excluir manutenção ${manutencao.id} no servidor: " +
                                "HTTP ${resposta.code()}."
                    )
                    break
                } catch (e: CancellationException) {
                    throw e
                } catch (e: IOException) {
                    falhaTemporaria = true
                    android.util.Log.w(
                        "SYNC",
                        "Falha temporária ao excluir manutenção.",
                        e
                    )
                    break
                }
            }

            val equipamento = equipamentoDao.buscarPorId(
                manutencao.equipamentoId
            )

            if (equipamento == null ||
                equipamento.syncStatus != "SINCRONIZADO" ||
                equipamento.remoteId == null
            ) {
                // O equipamento precisa ser sincronizado primeiro.
                continue
            }

            try {

                val dto = ManutencaoSyncDto(
                    equipamentoId = equipamento.remoteId,
                    defeito = manutencao.defeito,
                    prioridade = manutencao.prioridade,
                    status = manutencao.status,
                    fotoUri = manutencao.fotoUri
                )

                val resposta = if (manutencao.remoteId != null) {

                    // Manutenção existente: atualizar.
                    val remoteId = manutencao.remoteId

                    val edicao = api.atualizarManutencao(
                        id = remoteId,
                        manutencao = ManutencaoEdicaoDto(
                            status = manutencao.status,
                            fotoUri = manutencao.fotoUri
                        )
                    )

                    if (edicao.isSuccessful) {

                        api.atualizarPrioridadeManutencao(
                            id = remoteId,
                            prioridade = PrioridadeDto(
                                manutencao.prioridade
                            )
                        )

                    } else {
                        edicao
                    }

                } else {

                    // Manutenção nova: criar usando UUID.
                    api.criarManutencaoSincronizada(
                        ManutencaoCriacaoSyncDto(
                            syncId = manutencao.syncId,
                            equipamentoSyncId = equipamento.syncId,
                            defeito = manutencao.defeito,
                            prioridade = manutencao.prioridade,
                            status = manutencao.status,
                            fotoUri = manutencao.fotoUri
                        )
                    )
                }

                if (!resposta.isSuccessful) {

                    falhaTemporaria =
                        resposta.code() == 408 ||
                                resposta.code() == 429 ||
                                resposta.code() in 500..599

                    android.util.Log.e(
                        "SYNC",
                        "Falha ao sincronizar manutenção ${manutencao.id}: " +
                                "HTTP ${resposta.code()}."
                    )
                    break
                }

                val confirmado = resposta.body()
                if (confirmado == null) {
                    android.util.Log.e(
                        "SYNC",
                        "Resposta vazia ao sincronizar manutenção ${manutencao.id}."
                    )
                    falhaTemporaria = true
                    break
                }

                val atualizados =
                    manutencaoDao.marcarSincronizado(
                        id = manutencao.id,
                        syncId = manutencao.syncId,
                        remoteId = confirmado.id,
                        equipamentoId = manutencao.equipamentoId,
                        defeito = manutencao.defeito,
                        prioridade = manutencao.prioridade,
                        status = manutencao.status,
                        fotoUri = manutencao.fotoUri,
                        atualizadoEm = manutencao.atualizadoEm,
                        dataSincronizacao =
                            System.currentTimeMillis()
                    )

                sincronizados += atualizados

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                falhaTemporaria = true

                android.util.Log.w(
                    "SYNC",
                    "Falha temporária ao sincronizar manutenções.",
                    e
                )

                break
            }
        }

        val pendentes = if (apenasExclusoesPendentes) {
            manutencaoDao.listarPendentes()
                .count { it.syncStatus == "EXCLUSAO_PENDENTE" }
        } else {
            manutencaoDao.listarPendentes().size
        }

        val mensagem = when {

            pendentes == 0 ->
                "Todas as manutenções foram sincronizadas."

            sincronizados > 0 ->
                "Sincronização parcial de manutenções."

            else ->
                "Existem manutenções pendentes."
        }

        return SyncResult(
            sincronizados = sincronizados,
            pendentes = pendentes,
            mensagem = mensagem,
            falhaTemporaria = falhaTemporaria
        )
    }
    suspend fun sincronizarTudo(): SyncCompletoResult =
        sincronizacaoMutex.withLock {

            // 1. Exclui primeiro as manutenções pendentes.
            val exclusoesManutencoes =
                sincronizarManutencoes(
                    apenasExclusoesPendentes = true
                )

            // 2. Sincroniza os equipamentos.
            val resultadoEquipamentos =
                sincronizarEquipamentos()

            // 3. Sincroniza as manutenções restantes.
            val resultadoManutencoes =
                sincronizarManutencoes(
                    apenasExclusoesPendentes = false
                )

            SyncCompletoResult(
                equipamentos = resultadoEquipamentos,
                manutencoes = resultadoManutencoes.copy(
                    sincronizados =
                        exclusoesManutencoes.sincronizados +
                                resultadoManutencoes.sincronizados,

                    falhaTemporaria =
                        exclusoesManutencoes.falhaTemporaria ||
                                resultadoManutencoes.falhaTemporaria
                )
            )
        }
}

data class SyncCompletoResult(
    val equipamentos: SyncResult,
    val manutencoes: SyncResult
) {
    val totalSincronizados: Int
        get() = equipamentos.sincronizados +
                manutencoes.sincronizados

    val totalPendentes: Int
        get() = equipamentos.pendentes +
                manutencoes.pendentes

    val precisaTentarNovamente: Boolean
        get() =
            equipamentos.falhaTemporaria ||
                    manutencoes.falhaTemporaria
}