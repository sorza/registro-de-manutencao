package br.com.registromanutencao.data.repository

import br.com.registromanutencao.data.local.dao.ManutencaoDao
import br.com.registromanutencao.data.local.entity.ManutencaoEntity
import br.com.registromanutencao.domain.Prioridade
import br.com.registromanutencao.domain.StatusManutencao
import kotlinx.coroutines.flow.Flow

class ManutencaoRepository(
    private val manutencaoDao: ManutencaoDao
) {

    val manutencoes: Flow<List<ManutencaoEntity>> =
        manutencaoDao.listarTodas()

    fun listarPorEquipamento(
        equipamentoId: Long
    ): Flow<List<ManutencaoEntity>> {

        return manutencaoDao.listarPorEquipamento(
            equipamentoId
        )
    }

    suspend fun cadastrarManutencao(
        equipamentoId: Long,
        defeito: String,
        prioridade: Prioridade,
        status: StatusManutencao,
        fotoUri: String? = null
    ): Long {

        require(equipamentoId > 0) {
            "Selecione um equipamento válido."
        }

        require(defeito.isNotBlank()) {
            "A descrição do defeito é obrigatória."
        }

        val manutencao = ManutencaoEntity(
            equipamentoId = equipamentoId,
            defeito = defeito.trim(),
            prioridade = prioridade.name,
            status = status.name,
            fotoUri = fotoUri
        )

        return manutencaoDao.inserir(manutencao)
    }

    suspend fun buscarPorId(
        id: Long
    ): ManutencaoEntity? {

        return manutencaoDao.buscarPorId(id)
    }

    suspend fun atualizarStatus(
        id: Long,
        novoStatus: StatusManutencao
    ): Boolean {

        val manutencao = manutencaoDao.buscarPorId(id)
            ?: return false

        val manutencaoAtualizada = manutencao.copy(
            status = novoStatus.name,
            atualizadoEm = System.currentTimeMillis(),
            syncStatus = "PENDENTE",
            ultimaSincronizacao = null
        )

        return manutencaoDao.atualizar(
            manutencaoAtualizada
        ) > 0
    }

    suspend fun atualizarEdicao(
        id: Long,
        novoStatus: StatusManutencao,
        novaFotoUri: String?
    ): Boolean {
        val manutencao = manutencaoDao.buscarPorId(id)
            ?: return false

        return manutencaoDao.atualizar(
            manutencao.copy(
                status = novoStatus.name,
                fotoUri = novaFotoUri,
                atualizadoEm = System.currentTimeMillis(),
                syncStatus = "PENDENTE",
                ultimaSincronizacao = null
            )
        ) > 0
    }

    suspend fun excluirManutencao(id: Long): Boolean {
        val manutencao = manutencaoDao.buscarPorId(id)
            ?: return false

        if (manutencao.syncStatus == "EXCLUSAO_PENDENTE") {
            return true
        }

        return manutencaoDao.marcarExclusaoPendente(
            id = id,
            atualizadoEm = System.currentTimeMillis()
        ) > 0
    }

    suspend fun atualizarPrioridade(
        id: Long,
        novaPrioridade: Prioridade
    ): Boolean {

        val manutencao = manutencaoDao.buscarPorId(id)
            ?: return false

        val manutencaoAtualizada = manutencao.copy(
            prioridade = novaPrioridade.name,
            atualizadoEm = System.currentTimeMillis(),
            syncStatus = "PENDENTE",
            ultimaSincronizacao = null
        )

        return manutencaoDao.atualizar(
            manutencaoAtualizada
        ) > 0
    }
}