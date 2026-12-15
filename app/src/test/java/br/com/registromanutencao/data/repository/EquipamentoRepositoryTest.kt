package br.com.registromanutencao.data.repository

import br.com.registromanutencao.data.local.dao.EquipamentoDao
import br.com.registromanutencao.data.local.entity.EquipamentoEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class EquipamentoRepositoryTest {

    @Test
    fun inserirEquipamento_deveSalvarCamposNormalizados() = runBlocking {
        val dao = EquipamentoDaoFake()
        val repository = EquipamentoRepository(dao)

        repository.inserirEquipamento(
            nome = "  Compressor  ",
            patrimonio = "  PAT-10 ",
            localizacao = " Oficina A ",
            observacoes = " Revisao anual "
        )

        assertEquals("Compressor", dao.inserido?.nome)
        assertEquals("PAT-10", dao.inserido?.patrimonio)
        assertEquals("Oficina A", dao.inserido?.localizacao)
        assertEquals("Revisao anual", dao.inserido?.observacoes)
    }

    @Test
    fun inserirEquipamento_semNome_deveRejeitar() {
        val repository = EquipamentoRepository(EquipamentoDaoFake())

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                repository.inserirEquipamento(
                    nome = "   ",
                    patrimonio = "PAT-10",
                    localizacao = "Oficina"
                )
            }
        }
    }

    @Test
    fun atualizarEquipamento_inexistente_deveFalhar() {
        val repository = EquipamentoRepository(EquipamentoDaoFake())

        assertThrows(IllegalStateException::class.java) {
            runBlocking {
                repository.atualizarEquipamento(
                    id = 99,
                    nome = "Gerador",
                    patrimonio = "PAT-99",
                    localizacao = "Galpao"
                )
            }
        }
    }

    @Test
    fun excluirEquipamento_vinculado_deveSerBloqueado() = runBlocking {
        val dao = EquipamentoDaoFake(contagemManutencoes = 1)
        val repository = EquipamentoRepository(dao)

        val erro = assertThrows(IllegalStateException::class.java) {
            runBlocking {
                repository.excluirEquipamento(7)
            }
        }

        assertTrue(
            erro.message?.contains("vinculado") == true
        )
    }

    private class EquipamentoDaoFake(
        private val contagemManutencoes: Int = 0
    ) : EquipamentoDao {
        var inserido: EquipamentoEntity? = null
        var atualizacoes = 0
        var marcacoesExclusao = 0
        private val equipamentos = MutableStateFlow<List<EquipamentoEntity>>(emptyList())
        private val quantidade = MutableStateFlow(0)

        override suspend fun inserir(equipamento: EquipamentoEntity) {
            inserido = equipamento
        }

        override suspend fun atualizar(
            id: Long,
            nome: String,
            patrimonio: String,
            localizacao: String,
            observacoes: String
        ): Int {
            atualizacoes++
            return if (id == 99L) 0 else 1
        }

        override suspend fun marcarExclusaoPendente(id: Long): Int {
            marcacoesExclusao++
            return 1
        }

        override suspend fun confirmarExclusao(id: Long, syncId: String): Int = 0

        override fun observarQuantidadeManutencoes(equipamentoId: Long): Flow<Int> = quantidade

        override suspend fun contarManutencoes(equipamentoId: Long): Int =
            contagemManutencoes

        override fun listarTodos(): Flow<List<EquipamentoEntity>> = equipamentos

        override suspend fun listarPendentes(): List<EquipamentoEntity> = emptyList()

        override suspend fun marcarSincronizado(
            id: Long,
            syncId: String,
            remoteId: Long,
            nome: String,
            patrimonio: String,
            localizacao: String,
            observacoes: String,
            dataSincronizacao: Long
        ): Int = 0

        override suspend fun buscarPorId(id: Long): EquipamentoEntity? = null
    }
}
