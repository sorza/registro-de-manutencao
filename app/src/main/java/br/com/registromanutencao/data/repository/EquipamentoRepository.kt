package br.com.registromanutencao.data.repository

import br.com.registromanutencao.data.local.dao.EquipamentoDao
import br.com.registromanutencao.data.local.entity.EquipamentoEntity
import kotlinx.coroutines.flow.Flow

class EquipamentoRepository( private val equipamentoDao: EquipamentoDao) {

    val equipamentos: Flow<List<EquipamentoEntity>> =
        equipamentoDao.listarTodos()

    suspend fun inserirEquipamento(
        nome: String,
        patrimonio: String,
        localizacao: String,
        observacoes: String = ""
    ) {

        require(nome.isNotBlank()) {
            "O nome do equipamento é obrigatório."
        }

        val equipamento = EquipamentoEntity(
            nome = nome.trim(),
            patrimonio = patrimonio.trim(),
            localizacao = localizacao.trim(),
            observacoes = observacoes.trim()
        )

        equipamentoDao.inserir(equipamento)
    }

    fun observarQuantidadeManutencoes(equipamentoId: Long): Flow<Int> =
        equipamentoDao.observarQuantidadeManutencoes(equipamentoId)

    suspend fun atualizarEquipamento(
        id: Long,
        nome: String,
        patrimonio: String,
        localizacao: String,
        observacoes: String = ""
    ) {
        require(nome.isNotBlank()) {
            "O nome do equipamento é obrigatório."
        }

        val atualizado = equipamentoDao.atualizar(
            EquipamentoEntity(
                id = id,
                nome = nome.trim(),
                patrimonio = patrimonio.trim(),
                localizacao = localizacao.trim(),
                observacoes = observacoes.trim()
            )
        )
        check(atualizado > 0) {
            "O equipamento não foi encontrado."
        }
    }

    suspend fun excluirEquipamento(id: Long) {
        check(equipamentoDao.excluirSeNaoVinculado(id)) {
            "Não é possível excluir um equipamento vinculado a uma manutenção."
        }
    }
}