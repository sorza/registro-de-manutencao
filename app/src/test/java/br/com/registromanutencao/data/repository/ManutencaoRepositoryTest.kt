package br.com.registromanutencao.data.repository

import br.com.registromanutencao.data.local.dao.ManutencaoDao
import br.com.registromanutencao.data.local.entity.ManutencaoEntity
import br.com.registromanutencao.domain.Prioridade
import br.com.registromanutencao.domain.StatusManutencao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ManutencaoRepositoryTest {

    @Test
    fun cadastrarManutencao_deveSalvarDefeitoNormalizado() = runBlocking {
        val dao = ManutencaoDaoFake()
        val repository = ManutencaoRepository(dao)

        val id = repository.cadastrarManutencao(
            equipamentoId = 5,
            defeito = "  Motor nao liga ",
            prioridade = Prioridade.ALTA,
            status = StatusManutencao.ABERTA
        )

        assertEquals(42L, id)
        assertEquals("Motor nao liga", dao.inserida?.defeito)
        assertEquals("ALTA", dao.inserida?.prioridade)
        assertEquals("ABERTA", dao.inserida?.status)
    }

    @Test
    fun cadastrarManutencao_equipamentoInvalido_deveRejeitar() {
        val repository = ManutencaoRepository(ManutencaoDaoFake())

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                repository.cadastrarManutencao(
                    equipamentoId = 0,
                    defeito = "Falha",
                    prioridade = Prioridade.MEDIA,
                    status = StatusManutencao.ABERTA
                )
            }
        }
    }

    @Test
    fun cadastrarManutencao_defeitoVazio_deveRejeitar() {
        val repository = ManutencaoRepository(ManutencaoDaoFake())

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                repository.cadastrarManutencao(
                    equipamentoId = 5,
                    defeito = " ",
                    prioridade = Prioridade.MEDIA,
                    status = StatusManutencao.ABERTA
                )
            }
        }
    }

    @Test
    fun atualizarStatus_deveMarcarComoPendente() = runBlocking {
        val manutencao = manutencaoParaTeste()
        val dao = ManutencaoDaoFake(manutencao)
        val repository = ManutencaoRepository(dao)

        val atualizada = repository.atualizarStatus(
            manutencao.id,
            StatusManutencao.CONCLUIDA
        )

        assertTrue(atualizada)
        assertEquals("CONCLUIDA", dao.atualizada?.status)
        assertEquals("PENDENTE", dao.atualizada?.syncStatus)
        assertEquals(null, dao.atualizada?.ultimaSincronizacao)
    }

    @Test
    fun atualizarPrioridade_manutençãoInexistente_deveRetornarFalse() = runBlocking {
        val repository = ManutencaoRepository(ManutencaoDaoFake())

        val atualizada = repository.atualizarPrioridade(
            id = 99,
            novaPrioridade = Prioridade.CRITICA
        )

        assertFalse(atualizada)
    }

    @Test
    fun excluirManutencao_jaPendente_deveRetornarTrue() = runBlocking {
        val manutencao = manutencaoParaTeste().copy(syncStatus = "EXCLUSAO_PENDENTE")
        val repository = ManutencaoRepository(ManutencaoDaoFake(manutencao))

        assertTrue(repository.excluirManutencao(manutencao.id))
    }

    private fun manutencaoParaTeste() = ManutencaoEntity(
        id = 10,
        equipamentoId = 5,
        defeito = "Falha",
        prioridade = "MEDIA",
        status = "ABERTA"
    )

    private class ManutencaoDaoFake(
        private val manutencaoExistente: ManutencaoEntity? = null
    ) : ManutencaoDao {
        var inserida: ManutencaoEntity? = null
        var atualizada: ManutencaoEntity? = null
        private val manutencoes = MutableStateFlow<List<ManutencaoEntity>>(emptyList())

        override suspend fun inserir(manutencao: ManutencaoEntity): Long {
            inserida = manutencao
            return 42
        }

        override fun listarTodas(): Flow<List<ManutencaoEntity>> = manutencoes

        override fun listarPorEquipamento(equipamentoId: Long): Flow<List<ManutencaoEntity>> =
            manutencoes

        override suspend fun buscarPorId(id: Long): ManutencaoEntity? =
            manutencaoExistente?.takeIf { it.id == id }

        override suspend fun atualizar(manutencao: ManutencaoEntity): Int {
            atualizada = manutencao
            return 1
        }

        override suspend fun listarPendentes(): List<ManutencaoEntity> = emptyList()

        override suspend fun marcarExclusaoPendente(id: Long, atualizadoEm: Long): Int = 1

        override suspend fun confirmarExclusao(id: Long, syncId: String): Int = 0

        override suspend fun marcarSincronizado(
            id: Long,
            syncId: String,
            remoteId: Long,
            equipamentoId: Long,
            defeito: String,
            prioridade: String,
            status: String,
            fotoUri: String?,
            atualizadoEm: Long,
            dataSincronizacao: Long
        ): Int = 0

        override suspend fun contarManutencoesAtivas(equipamentoId: Long): Int = 0
    }
}
