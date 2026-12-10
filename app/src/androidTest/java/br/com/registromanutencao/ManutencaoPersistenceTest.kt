package br.com.registromanutencao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.com.registromanutencao.data.local.AppDatabase
import br.com.registromanutencao.data.repository.EquipamentoRepository
import br.com.registromanutencao.data.repository.ManutencaoRepository
import br.com.registromanutencao.domain.Prioridade
import br.com.registromanutencao.domain.StatusManutencao
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ManutencaoPersistenceTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val databaseName = "manutencoes-test-${UUID.randomUUID()}.db"
    private var database: AppDatabase? = null

    private fun abrirBanco(): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, databaseName)
            .build()
            .also { database = it }

    @After
    fun limparBanco() {
        database?.close()
        context.deleteDatabase(databaseName)
    }

    @Test
    fun salvaFotoOpcionalAoReabrirBanco() = runBlocking {
        val banco = abrirBanco()
        EquipamentoRepository(banco.equipamentoDao())
            .inserirEquipamento("Compressor", "", "", "")
        val equipamentoId = banco.equipamentoDao().listarTodos().first().single().id
        val repository = ManutencaoRepository(banco.manutencaoDao())
        val foto = "content://example.document/foto"
        repository.cadastrarManutencao(
            equipamentoId, "Vazamento", Prioridade.ALTA, StatusManutencao.ABERTA, foto
        )
        repository.cadastrarManutencao(
            equipamentoId, "Ruído", Prioridade.MEDIA, StatusManutencao.ABERTA
        )

        banco.close()
        val manutencoes = abrirBanco().manutencaoDao().listarTodas().first()
        assertEquals(foto, manutencoes.single { it.defeito == "Vazamento" }.fotoUri)
        assertNull(manutencoes.single { it.defeito == "Ruído" }.fotoUri)
    }
}
