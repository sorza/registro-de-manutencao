package br.com.registromanutencao

import android.content.Context
import android.content.ContentValues
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import br.com.registromanutencao.domain.Manutencao
import br.com.registromanutencao.domain.Prioridade
import br.com.registromanutencao.domain.StatusManutencao
import br.com.registromanutencao.ui.screens.ListaManutencaoScreen
import java.util.UUID
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ManutencaoCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val arquivos = mutableListOf<Uri>()

    @After
    fun limparArquivos() {
        arquivos.forEach { context.contentResolver.delete(it, null, null) }
    }

    private fun criarFoto(cor: Int): String {
        val valores = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "manutencao-${UUID.randomUUID()}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        }
        val arquivo = requireNotNull(
            context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, valores)
        )
        arquivos.add(arquivo)
        val bitmap = Bitmap.createBitmap(20, 20, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(cor)
        requireNotNull(context.contentResolver.openOutputStream(arquivo)).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        bitmap.recycle()
        return arquivo.toString()
    }

    private fun manutencao(
        id: Long,
        nome: String,
        foto: String?,
        status: StatusManutencao = StatusManutencao.ABERTA
    ) = Manutencao(
        id = id,
        equipamento = nome,
        defeito = "Defeito $nome",
        prioridade = Prioridade.ALTA,
        status = status,
        fotoUri = foto
    )

    @Test
    fun filtraManutencoesPorEstadoEPermiteVoltarParaTodas() {
        composeRule.setContent {
            ListaManutencaoScreen(
                manutencoes = listOf(
                    manutencao(1, "Compressor", null, StatusManutencao.ABERTA),
                    manutencao(2, "Torno", null, StatusManutencao.CONCLUIDA)
                ),
                onNovaManutencao = {},
                onEditarManutencao = {}
            )
        }

        composeRule.onNodeWithText("Torno").fetchSemanticsNode()
        composeRule.onNodeWithContentDescription("Filtrar por estado: Aberta").performClick()
        composeRule.onNodeWithText("Compressor").fetchSemanticsNode()
        assertTrue(composeRule.onAllNodesWithText("Torno").fetchSemanticsNodes().isEmpty())

        composeRule.onNodeWithContentDescription("Mostrar todos os estados").performClick()
        composeRule.onNodeWithText("Torno").fetchSemanticsNode()
    }

    @Test
    @SdkSuppress(minSdkVersion = 29)
    fun exibeFotoDeCadaManutencaoAEsquerdaDosDados() {
        val fotoVermelha = criarFoto(android.graphics.Color.RED)
        val fotoVerde = criarFoto(android.graphics.Color.GREEN)
        composeRule.setContent {
            ListaManutencaoScreen(
                manutencoes = listOf(
                    manutencao(1, "Compressor", fotoVermelha),
                    manutencao(2, "Torno", fotoVerde),
                    manutencao(3, "Bomba", null),
                    manutencao(4, "Motor", "content://inexistente/foto")
                ),
                onNovaManutencao = {},
                onEditarManutencao = {}
            )
        }

        fun corCentral(descricao: String): Color {
            val imagem = composeRule.onNodeWithContentDescription(descricao).captureToImage()
            return imagem.toPixelMap()[imagem.width / 2, imagem.height / 2]
        }

        composeRule.waitUntil(timeoutMillis = 10_000) {
            corCentral("Foto de Compressor") == Color.Red &&
                corCentral("Foto de Torno") == Color.Green
        }
        val foto = composeRule.onNodeWithContentDescription("Foto de Compressor")
            .fetchSemanticsNode().boundsInRoot
        val texto = composeRule.onNodeWithText("Compressor").fetchSemanticsNode().boundsInRoot
        assertTrue(foto.right <= texto.left)
        composeRule.onNodeWithContentDescription("Sem foto: Bomba").assertExists()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithContentDescription("Foto indisponível: Motor")
                .fetchSemanticsNodes().isNotEmpty()
        }
    }
}
