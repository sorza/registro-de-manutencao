package br.com.registromanutencao

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.com.registromanutencao.data.local.AppDatabase
import br.com.registromanutencao.data.repository.EquipamentoRepository
import br.com.registromanutencao.ui.screens.EquipamentosScreen
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EquipamentoPersistenceTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val databaseName = "equipamentos-test-${UUID.randomUUID()}.db"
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
    fun cadastroAtualizaListaEPersisteAoReabrirBanco() {
        val banco = abrirBanco()
        val repository = EquipamentoRepository(banco.equipamentoDao())
        val exibirLista = mutableStateOf(true)

        composeRule.setContent {
            if (exibirLista.value) {
                val equipamentos by repository.equipamentos.collectAsState(initial = emptyList())
                EquipamentosScreen(
                    equipamentos = equipamentos,
                    onNovoEquipamento = {},
                    onEditarEquipamento = {}
                )
            }
        }

        composeRule.onNodeWithText("Cadastrar equipamento").assertExists()
        composeRule.onNodeWithText("Testar conexão com API").assertDoesNotExist()
        composeRule.onNodeWithText("Sincronizar agora").assertDoesNotExist()

        runBlocking {
            repository.inserirEquipamento(" Compressor ", " 123 ", " Oficina ", " Revisado ")
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Compressor").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Patrimônio: 123").assertExists()
        composeRule.onNodeWithText("Localização: Oficina").assertExists()

        composeRule.runOnIdle { exibirLista.value = false }
        composeRule.waitForIdle()
        banco.close()
        val equipamentos = runBlocking {
            abrirBanco().equipamentoDao().listarTodos().first()
        }
        assertEquals(1, equipamentos.size)
        assertEquals("Compressor", equipamentos.single().nome)
        assertEquals("123", equipamentos.single().patrimonio)
        assertEquals("Oficina", equipamentos.single().localizacao)
        assertEquals("Revisado", equipamentos.single().observacoes)
    }
}
