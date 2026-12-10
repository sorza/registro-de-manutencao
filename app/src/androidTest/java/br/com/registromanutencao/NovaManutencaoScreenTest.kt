package br.com.registromanutencao

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.core.app.ApplicationProvider
import androidx.core.app.ActivityOptionsCompat
import br.com.registromanutencao.data.local.entity.EquipamentoEntity
import br.com.registromanutencao.domain.Prioridade
import br.com.registromanutencao.domain.StatusManutencao
import br.com.registromanutencao.ui.screens.NovaManutencaoScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NovaManutencaoScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun selecionaEquipamentoCadastradoESalvaSeuId() {
        var equipamentoSalvo: Long? = null
        var prioridadeSalva: Prioridade? = null
        var statusSalvo: StatusManutencao? = null
        var fotoSalva: String? = "não informado"
        val equipamentos = listOf(
            EquipamentoEntity(id = 1, nome = "Compressor", patrimonio = "", localizacao = ""),
            EquipamentoEntity(id = 2, nome = "Torno", patrimonio = "", localizacao = "")
        )

        composeRule.setContent {
            NovaManutencaoScreen(
                equipamentos = equipamentos,
                onSalvar = { id, _, prioridade, status, foto, _, _ ->
                    equipamentoSalvo = id
                    prioridadeSalva = prioridade
                    statusSalvo = status
                    fotoSalva = foto
                },
                onVoltar = {}
            )
        }

        composeRule.onNodeWithText("Equipamento").performClick()
        composeRule.onNodeWithText("Compressor").assertExists()
        composeRule.onNodeWithText("Torno").performClick()
        composeRule.onNodeWithText("Descrição do defeito").performTextInput("Motor não inicia")
        composeRule.onNodeWithText("Selecionar foto").performScrollTo().assertExists()
        composeRule.onNodeWithText("Alta").performScrollTo().performClick()
        composeRule.onNodeWithText("Em andamento").performScrollTo().performClick()
        composeRule.onNodeWithText("Salvar Manutenção").performScrollTo().performClick()

        composeRule.runOnIdle {
            assertEquals(2L, equipamentoSalvo)
            assertEquals(Prioridade.ALTA, prioridadeSalva)
            assertEquals(StatusManutencao.EM_ANDAMENTO, statusSalvo)
            assertNull(fotoSalva)
        }
    }

    @Test
    fun semEquipamentosOrientaCadastroEDesabilitaSelecao() {
        composeRule.setContent {
            NovaManutencaoScreen(
                equipamentos = emptyList(),
                onSalvar = { _, _, _, _, _, _, _ -> },
                onVoltar = {}
            )
        }

        composeRule.onNodeWithText("Equipamento").assertIsNotEnabled()
        composeRule.onNodeWithText(
            "Cadastre um equipamento na aba Equipamentos antes de registrar uma manutenção."
        ).assertExists()
        composeRule.onNodeWithText("Salvar Manutenção").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun selecionaRemoveFotoEInformaFalhaDePermissao() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        var tiposSelecionados: List<String>? = null
        var salvou = false
        val registry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(
                requestCode: Int,
                contract: ActivityResultContract<I, O>,
                input: I,
                options: ActivityOptionsCompat?
            ) {
                tiposSelecionados = contract.createIntent(context, input)
                    .getStringArrayExtra(Intent.EXTRA_MIME_TYPES)?.toList()
                dispatchResult(
                    requestCode,
                    Activity.RESULT_OK,
                    Intent().setData(Uri.parse("content://example.document/foto"))
                )
            }
        }
        val owner = object : ActivityResultRegistryOwner {
            override val activityResultRegistry = registry
        }
        composeRule.setContent {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides owner) {
                NovaManutencaoScreen(
                    equipamentos = listOf(
                        EquipamentoEntity(id = 1, nome = "Compressor", patrimonio = "", localizacao = "")
                    ),
                    onSalvar = { _, _, _, _, _, _, _ -> salvou = true },
                    onVoltar = {}
                )
            }
        }

        composeRule.onNodeWithText("Equipamento").performClick()
        composeRule.onNodeWithText("Compressor").performClick()
        composeRule.onNodeWithText("Descrição do defeito").performTextInput("Vazamento")
        composeRule.onNodeWithText("Selecionar foto").performScrollTo().performClick()
        composeRule.onNodeWithText("Foto selecionada").assertExists()
        composeRule.onNodeWithText("Remover foto").performScrollTo().performClick()
        composeRule.onNodeWithText("Foto selecionada").assertDoesNotExist()
        composeRule.onNodeWithText("Selecionar foto").performScrollTo().performClick()
        composeRule.onNodeWithText("Salvar Manutenção").performScrollTo().performClick()
        composeRule.onNodeWithText(
            "Não foi possível manter o acesso à foto selecionada. Selecione outra foto."
        ).performScrollTo().assertExists()
        composeRule.runOnIdle {
            assertEquals(listOf("image/*"), tiposSelecionados)
            assertEquals(false, salvou)
        }
    }
}
