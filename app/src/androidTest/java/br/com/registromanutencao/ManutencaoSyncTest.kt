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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.io.IOException
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Response
import okhttp3.ResponseBody.Companion.toResponseBody

@RunWith(AndroidJUnit4::class)
class ManutencaoSyncTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val banco = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    private val equipamentoDao = banco.equipamentoDao()
    private val manutencaoDao = banco.manutencaoDao()
    private val api = ApiFake()
    private val sync = SyncManager(equipamentoDao, manutencaoDao, api)
    private val equipamentoRepository = EquipamentoRepository(equipamentoDao)
    private val manutencaoRepository = ManutencaoRepository(manutencaoDao)

    @After
    fun fecharBanco() = banco.close()

    @Test
    fun edicaoUsaPutComIdRemotoEConfirmaNovosDados() = runBlocking {
        equipamentoRepository.inserirEquipamento("Compressor", "", "")
        val equipamento = equipamentoDao.listarTodos().first().single()
        sync.sincronizarTudo()

        val manutencaoId = manutencaoRepository.cadastrarManutencao(
            equipamentoId = equipamento.id,
            defeito = "Vazamento",
            prioridade = Prioridade.ALTA,
            status = StatusManutencao.ABERTA
        )
        sync.sincronizarTudo()

        assertEquals("SINCRONIZADO", manutencaoDao.buscarPorId(manutencaoId)!!.syncStatus)

        manutencaoRepository.atualizarEdicao(
            id = manutencaoId,
            novoStatus = StatusManutencao.CONCLUIDA,
            novaFotoUri = null
        )
        assertEquals("PENDENTE", manutencaoDao.buscarPorId(manutencaoId)!!.syncStatus)

        val resultado = sync.sincronizarTudo()

        assertEquals(1, api.manutencoesCriadas.size)
        assertEquals(1, api.manutencoesAtualizadas.size)
        assertEquals(
            manutencaoDao.buscarPorId(manutencaoId)!!.remoteId,
            api.manutencoesAtualizadas.last().first
        )
        assertEquals(
            StatusManutencao.CONCLUIDA.name,
            api.manutencoesAtualizadas.last().second.status
        )
        assertEquals(
            manutencaoDao.buscarPorId(manutencaoId)!!.remoteId to Prioridade.ALTA.name,
            api.prioridadesAtualizadas.single()
        )
        assertEquals("SINCRONIZADO", manutencaoDao.buscarPorId(manutencaoId)!!.syncStatus)
        assertEquals(0, resultado.manutencoes.pendentes)
    }

    @Test
    fun exclusaoUsaIdRemotoMantemPendenteAteRespostaDeSucesso() = runBlocking {
        equipamentoRepository.inserirEquipamento("Compressor", "", "")
        val equipamento = equipamentoDao.listarTodos().first().single()
        sync.sincronizarTudo()
        val manutencaoId = manutencaoRepository.cadastrarManutencao(
            equipamentoId = equipamento.id,
            defeito = "Vazamento",
            prioridade = Prioridade.ALTA,
            status = StatusManutencao.ABERTA
        )
        sync.sincronizarTudo()
        val manutencao = manutencaoDao.buscarPorId(manutencaoId)!!
        val remoteId = manutencao.remoteId!!

        assertTrue(manutencaoRepository.excluirManutencao(manutencaoId))
        api.codigoExclusaoManutencao = 500
        val falha = sync.sincronizarTudo()
        assertTrue(falha.precisaTentarNovamente)
        assertEquals("EXCLUSAO_PENDENTE", manutencaoDao.buscarPorId(manutencaoId)!!.syncStatus)

        api.codigoExclusaoManutencao = 204
        sync.sincronizarTudo()

        assertEquals(listOf(remoteId, remoteId), api.manutencoesExcluidas)
        assertNull(manutencaoDao.buscarPorId(manutencaoId))
    }

    @Test
    fun exclusaoPendenteSincronizaQuandoApiVolta() = runBlocking {
        equipamentoRepository.inserirEquipamento("Compressor", "", "")
        val equipamento = equipamentoDao.listarTodos().first().single()
        sync.sincronizarTudo()
        val manutencaoId = manutencaoRepository.cadastrarManutencao(
            equipamentoId = equipamento.id,
            defeito = "Vazamento",
            prioridade = Prioridade.ALTA,
            status = StatusManutencao.ABERTA
        )
        sync.sincronizarTudo()
        val remoteId = manutencaoDao.buscarPorId(manutencaoId)!!.remoteId!!
        manutencaoRepository.excluirManutencao(manutencaoId)

        api.falharConexaoExclusao = true
        val falha = sync.sincronizarExclusoesPendentes()

        assertTrue(falha.falhaTemporaria)
        assertEquals(
            "EXCLUSAO_PENDENTE",
            manutencaoDao.buscarPorId(manutencaoId)!!.syncStatus
        )

        api.falharConexaoExclusao = false
        val recuperada = sync.sincronizarExclusoesPendentes()

        assertEquals(1, recuperada.sincronizados)
        assertEquals(0, recuperada.pendentes)
        assertEquals(listOf(remoteId, remoteId), api.manutencoesExcluidas)
        assertNull(manutencaoDao.buscarPorId(manutencaoId))
    }

    private class ApiFake : RegistroManutencaoApi {
        val manutencoesCriadas = mutableListOf<ManutencaoSyncDto>()
        val manutencoesAtualizadas = mutableListOf<Pair<Long, ManutencaoEdicaoDto>>()
        val prioridadesAtualizadas = mutableListOf<Pair<Long, String>>()
        val manutencoesExcluidas = mutableListOf<Long>()
        var codigoExclusaoManutencao = 204
        var falharConexaoExclusao = false

        override suspend fun listarEquipamentos(): Response<List<EquipamentoRespostaDto>> =
            Response.success(emptyList())

        override suspend fun criarEquipamento(
            equipamento: EquipamentoSyncDto
        ): Response<EquipamentoRespostaDto> = Response.success(
            EquipamentoRespostaDto(
                id = 1,
                nome = equipamento.nome,
                patrimonio = equipamento.patrimonio,
                localizacao = equipamento.localizacao,
                observacoes = equipamento.observacoes
            )
        )

        override suspend fun atualizarEquipamento(
            id: Long,
            equipamento: EquipamentoSyncDto
        ): Response<EquipamentoRespostaDto> =
            Response.success(
                EquipamentoRespostaDto(
                    id, equipamento.nome, equipamento.patrimonio,
                    equipamento.localizacao, equipamento.observacoes
                )
            )

        override suspend fun excluirEquipamento(id: Long): Response<Unit> =
            Response.success<Unit>(204, null)

        override suspend fun criarManutencao(
            manutencao: ManutencaoSyncDto
        ): Response<ManutencaoRespostaDto> {
            manutencoesCriadas.add(manutencao)
            return Response.success(respostaManutencao(7, manutencao.equipamentoId, manutencao))
        }

        override suspend fun atualizarManutencao(
            id: Long,
            manutencao: ManutencaoEdicaoDto
        ): Response<ManutencaoRespostaDto> {
            manutencoesAtualizadas.add(id to manutencao)
            val original = manutencoesCriadas.single()
            return Response.success(
                respostaManutencao(
                    id, original.equipamentoId,
                    original.copy(status = manutencao.status, fotoUri = manutencao.fotoUri)
                )
            )
        }

        override suspend fun atualizarPrioridadeManutencao(
            id: Long,
            prioridade: PrioridadeDto
        ): Response<ManutencaoRespostaDto> {
            prioridadesAtualizadas.add(id to prioridade.prioridade)
            val original = manutencoesCriadas.single()
            return Response.success(
                respostaManutencao(
                    id, original.equipamentoId,
                    original.copy(prioridade = prioridade.prioridade)
                )
            )
        }

        override suspend fun excluirManutencao(id: Long): Response<Unit> {
            manutencoesExcluidas.add(id)
            if (falharConexaoExclusao) {
                throw IOException("API indisponível")
            }
            return if (codigoExclusaoManutencao == 204) {
                Response.success<Unit>(204, null)
            } else {
                Response.error(codigoExclusaoManutencao, "".toResponseBody())
            }
        }

        private fun respostaManutencao(
            id: Long,
            equipamentoId: Long,
            manutencao: ManutencaoSyncDto
        ) = ManutencaoRespostaDto(
            id = id,
            equipamentoId = equipamentoId,
            equipamento = "Compressor",
            defeito = manutencao.defeito,
            prioridade = manutencao.prioridade,
            status = manutencao.status,
            fotoUri = manutencao.fotoUri,
            criadoEm = 1,
            atualizadoEm = 2
        )
    }
}
