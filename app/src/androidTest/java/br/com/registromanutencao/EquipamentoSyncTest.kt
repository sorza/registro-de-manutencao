package br.com.registromanutencao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.com.registromanutencao.data.local.AppDatabase
import br.com.registromanutencao.data.remote.EquipamentoRespostaDto
import br.com.registromanutencao.data.remote.ManutencaoRespostaDto
import br.com.registromanutencao.data.remote.RegistroManutencaoApi
import br.com.registromanutencao.data.remote.dto.EquipamentoSyncDto
import br.com.registromanutencao.data.remote.dto.ManutencaoEdicaoDto
import br.com.registromanutencao.data.remote.dto.ManutencaoSyncDto
import br.com.registromanutencao.data.remote.dto.PrioridadeDto
import br.com.registromanutencao.data.repository.EquipamentoRepository
import br.com.registromanutencao.data.repository.ManutencaoRepository
import br.com.registromanutencao.data.sync.SyncManager
import br.com.registromanutencao.domain.Prioridade
import br.com.registromanutencao.domain.StatusManutencao
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Response

@RunWith(AndroidJUnit4::class)
class EquipamentoSyncTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val banco = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    private val dao = banco.equipamentoDao()
    private val repository = EquipamentoRepository(dao)
    private val api = ApiFake()
    private val sync = SyncManager(dao, banco.manutencaoDao(), api)

    @After
    fun fecharBanco() = banco.close()

    @Test
    fun editarPreservaIdentidadeEEnviaOsNovosDados() = runBlocking {
        repository.inserirEquipamento("Original", "", "", "")
        val original = dao.listarTodos().first().single()
        sync.sincronizarTudo()

        repository.atualizarEquipamento(original.id, "Alterado", "12", "Oficina", "Nota")
        val alterado = dao.buscarPorId(original.id)!!
        assertEquals(original.syncId, alterado.syncId)
        assertEquals("PENDENTE", alterado.syncStatus)

        sync.sincronizarTudo()
        assertEquals("Alterado", api.enviados.last().nome)
        assertTrue(api.idsAtualizados.isNotEmpty())
        assertEquals("SINCRONIZADO", dao.buscarPorId(original.id)!!.syncStatus)
    }

    @Test
    fun exclusaoSoRemoveRegistroAposConfirmacaoDoServidor() = runBlocking {
        repository.inserirEquipamento("Compressor", "", "", "")
        val equipamento = dao.listarTodos().first().single()
        sync.sincronizarTudo()
        val remoteId = dao.buscarPorId(equipamento.id)!!.remoteId
        repository.excluirEquipamento(equipamento.id)
        assertTrue(dao.listarTodos().first().isEmpty())

        api.codigoExclusao = 500
        assertTrue(sync.sincronizarTudo().precisaTentarNovamente)
        assertEquals("EXCLUSAO_PENDENTE", dao.buscarPorId(equipamento.id)!!.syncStatus)

        api.codigoExclusao = 404
        sync.sincronizarTudo()
        assertEquals(remoteId, api.excluidos.last())
        assertNull(dao.buscarPorId(equipamento.id))
    }

    @Test
    fun falhaDeRedeMantemExclusaoPendente() = runBlocking {
        repository.inserirEquipamento("Compressor", "", "", "")
        val equipamento = dao.listarTodos().first().single()
        sync.sincronizarTudo()
        repository.excluirEquipamento(equipamento.id)
        api.falharExclusao = true

        assertTrue(sync.sincronizarTudo().precisaTentarNovamente)
        assertEquals("EXCLUSAO_PENDENTE", dao.buscarPorId(equipamento.id)!!.syncStatus)
    }

    @Test
    fun edicaoDuranteEnvioContinuaPendenteAteProximaSincronizacao() = runBlocking {
        repository.inserirEquipamento("Original", "", "", "")
        val equipamento = dao.listarTodos().first().single()
        api.aoEnviar = {
            repository.atualizarEquipamento(equipamento.id, "Novo", "", "", "")
            api.aoEnviar = null
        }

        sync.sincronizarTudo()
        assertEquals("PENDENTE", dao.buscarPorId(equipamento.id)!!.syncStatus)
        sync.sincronizarTudo()
        assertEquals("Novo", api.enviados.last().nome)
        assertEquals("SINCRONIZADO", dao.buscarPorId(equipamento.id)!!.syncStatus)
    }

    @Test
    fun respostaComDadosDesatualizadosNaoConfirmaSincronizacao() = runBlocking {
        repository.inserirEquipamento("Alterado", "", "", "")
        val equipamento = dao.listarTodos().first().single()
        api.nomeResposta = "Antigo"

        assertTrue(sync.sincronizarTudo().precisaTentarNovamente)
        assertEquals("PENDENTE", dao.buscarPorId(equipamento.id)!!.syncStatus)

        api.nomeResposta = null
        sync.sincronizarTudo()
        assertEquals("SINCRONIZADO", dao.buscarPorId(equipamento.id)!!.syncStatus)
    }

    @Test
    fun exclusaoDuranteEnvioNaoPerdeAOperacaoPendente() = runBlocking {
        repository.inserirEquipamento("Original", "", "", "")
        val equipamento = dao.listarTodos().first().single()
        api.aoEnviar = {
            repository.excluirEquipamento(equipamento.id)
            api.aoEnviar = null
        }

        sync.sincronizarTudo()
        assertEquals("EXCLUSAO_PENDENTE", dao.buscarPorId(equipamento.id)!!.syncStatus)
        val remoteId = dao.buscarPorId(equipamento.id)!!.remoteId
        sync.sincronizarTudo()
        assertEquals(remoteId, api.excluidos.single())
        assertNull(dao.buscarPorId(equipamento.id))
    }

    @Test
    fun equipamentoComManutencaoNaoPodeSerExcluido() = runBlocking {
        repository.inserirEquipamento("Compressor", "", "", "")
        val equipamento = dao.listarTodos().first().single()
        ManutencaoRepository(banco.manutencaoDao()).cadastrarManutencao(
            equipamento.id, "Defeito", Prioridade.ALTA, StatusManutencao.ABERTA
        )

        try {
            repository.excluirEquipamento(equipamento.id)
            throw AssertionError("A exclusão deveria ter sido recusada")
        } catch (esperado: IllegalStateException) {
            assertTrue(esperado.message!!.contains("vinculado"))
        }
        assertEquals("PENDENTE", dao.buscarPorId(equipamento.id)!!.syncStatus)
    }

    private class ApiFake : RegistroManutencaoApi {
        val enviados = mutableListOf<EquipamentoSyncDto>()
        val idsAtualizados = mutableListOf<Long>()
        val excluidos = mutableListOf<Long>()
        var codigoExclusao = 204
        var falharExclusao = false
        var nomeResposta: String? = null
        var aoEnviar: (suspend () -> Unit)? = null
        private var proximoId = 1L

        override suspend fun listarEquipamentos(): Response<List<EquipamentoRespostaDto>> =
            Response.success(emptyList())

        override suspend fun criarEquipamento(
            equipamento: EquipamentoSyncDto
        ): Response<EquipamentoRespostaDto> {
            enviados.add(equipamento)
            aoEnviar?.invoke()
            return Response.success(
                EquipamentoRespostaDto(
                    proximoId++, nomeResposta ?: equipamento.nome, equipamento.patrimonio,
                    equipamento.localizacao, equipamento.observacoes
                )
            )
        }

        override suspend fun atualizarEquipamento(
            id: Long,
            equipamento: EquipamentoSyncDto
        ): Response<EquipamentoRespostaDto> {
            idsAtualizados.add(id)
            enviados.add(equipamento)
            aoEnviar?.invoke()
            return Response.success(
                EquipamentoRespostaDto(
                    id, nomeResposta ?: equipamento.nome, equipamento.patrimonio,
                    equipamento.localizacao, equipamento.observacoes
                )
            )
        }

        override suspend fun excluirEquipamento(id: Long): Response<Unit> {
            excluidos.add(id)
            if (falharExclusao) throw IOException("Sem conexão")
            return if (codigoExclusao == 204) {
                Response.success<Unit>(204, null)
            } else {
                Response.error(codigoExclusao, "".toResponseBody())
            }
        }

        override suspend fun criarManutencao(
            manutencao: ManutencaoSyncDto
        ): Response<ManutencaoRespostaDto> = error("Não esperado")

        override suspend fun atualizarManutencao(
            id: Long,
            manutencao: ManutencaoEdicaoDto
        ): Response<ManutencaoRespostaDto> = error("Não esperado")

        override suspend fun atualizarPrioridadeManutencao(
            id: Long,
            prioridade: PrioridadeDto
        ): Response<ManutencaoRespostaDto> = error("Não esperado")

        override suspend fun excluirManutencao(id: Long): Response<Unit> =
            error("Não esperado")
    }
}
