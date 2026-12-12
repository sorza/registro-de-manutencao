package br.com.registromanutencao.data.sync

import br.com.registromanutencao.data.local.dao.EquipamentoDao
import br.com.registromanutencao.data.remote.RegistroManutencaoApi
import br.com.registromanutencao.data.remote.dto.EquipamentoSyncDto

import kotlinx.coroutines.CancellationException
import java.io.IOException
import br.com.registromanutencao.data.local.dao.ManutencaoDao
import br.com.registromanutencao.data.remote.dto.ManutencaoSyncDto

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

                val dto = EquipamentoSyncDto(
                    syncId = equipamento.syncId,
                    nome = equipamento.nome,
                    patrimonio = equipamento.patrimonio,
                    localizacao = equipamento.localizacao,
                    observacoes = equipamento.observacoes
                )

                val resposta =
                    api.sincronizarEquipamento(dto)

                if (!resposta.isSuccessful) {

                    falhaTemporaria =
                        resposta.code() == 429 ||
                                resposta.code() in 500..599

                    break
                }

                if (resposta.body() == null) {
                    break
                }

                val atualizados =
                    equipamentoDao.marcarSincronizado(
                        id = equipamento.id,
                        syncId = equipamento.syncId,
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
    suspend fun sincronizarManutencoes(): SyncResult {

        val manutencoes = manutencaoDao.listarPendentes()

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

            if (manutencao.fotoUri != null) {

                android.util.Log.i(
                    "SYNC",
                    "Manutenção ${manutencao.id} aguardando " +
                            "implementação do envio de fotografia."
                )

                continue
            }

            val equipamento = equipamentoDao.buscarPorId(
                manutencao.equipamentoId
            )

            if (equipamento == null ||
                equipamento.syncStatus != "SINCRONIZADO"
            ) {
                // O equipamento precisa ser sincronizado primeiro.
                continue
            }

            try {

                val dto = ManutencaoSyncDto(
                    syncId = manutencao.syncId,
                    equipamentoSyncId = equipamento.syncId,
                    defeito = manutencao.defeito,
                    prioridade = manutencao.prioridade,
                    status = manutencao.status,
                    fotoUri = null
                )

                val resposta =
                    api.sincronizarManutencao(dto)

                if (!resposta.isSuccessful) {

                    falhaTemporaria =
                        resposta.code() == 429 ||
                                resposta.code() in 500..599

                    break
                }

                if (resposta.body() == null) {
                    break
                }

                val atualizados =
                    manutencaoDao.marcarSincronizado(
                        id = manutencao.id,
                        syncId = manutencao.syncId,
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

        val pendentes =
            manutencaoDao.listarPendentes().size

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
    suspend fun sincronizarTudo(): SyncCompletoResult {

        // Primeiro sincroniza os equipamentos.
        val resultadoEquipamentos =
            sincronizarEquipamentos()

        // Depois sincroniza as manutenções.
        val resultadoManutencoes =
            sincronizarManutencoes()

        return SyncCompletoResult(
            equipamentos = resultadoEquipamentos,
            manutencoes = resultadoManutencoes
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