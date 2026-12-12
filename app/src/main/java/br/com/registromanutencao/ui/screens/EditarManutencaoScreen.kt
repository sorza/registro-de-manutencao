package br.com.registromanutencao.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import br.com.registromanutencao.domain.Manutencao
import br.com.registromanutencao.domain.StatusManutencao
import br.com.registromanutencao.ui.theme.cor
import br.com.registromanutencao.ui.theme.corDoConteudo
import coil.compose.SubcomposeAsyncImage

@Composable
fun EditarManutencaoScreen(
    manutencao: Manutencao?,
    onSalvar: (
        status: StatusManutencao,
        fotoUri: String?,
        onSucesso: () -> Unit,
        onErro: (String) -> Unit
    ) -> Unit,
    onExcluir: (
        id: Long,
        onSucesso: () -> Unit,
        onErro: (String) -> Unit
    ) -> Unit,
    onVoltar: () -> Unit
) {
    var status by rememberSaveable(manutencao?.id) {
        mutableStateOf(manutencao?.status ?: StatusManutencao.ABERTA)
    }
    var fotoUri by rememberSaveable(manutencao?.id) {
        mutableStateOf(manutencao?.fotoUri)
    }
    var salvando by rememberSaveable(manutencao?.id) { mutableStateOf(false) }
    var mensagemErro by rememberSaveable(manutencao?.id) { mutableStateOf<String?>(null) }
    var confirmarExclusao by rememberSaveable(manutencao?.id) { mutableStateOf(false) }
    val context = LocalContext.current
    val selecionarFoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            fotoUri = uri.toString()
            mensagemErro = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onVoltar) {
            Text("Voltar")
        }

        if (manutencao == null) {
            Text("Manutenção não encontrada.")
            return@Column
        }

        Text(
            text = "Editar manutenção",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = manutencao.equipamento,
            style = MaterialTheme.typography.titleMedium
        )
        Text("Defeito: ${manutencao.defeito}")
        Text("Prioridade: ${manutencao.prioridade.descricao}")

        if (fotoUri != null) {
            SubcomposeAsyncImage(
                model = Uri.parse(fotoUri),
                contentDescription = "Foto de ${manutencao.equipamento}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop,
                loading = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Carregando imagem...")
                    }
                },
                error = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ImageNotSupported,
                            contentDescription = "Imagem indisponível",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ImageNotSupported,
                    contentDescription = "Manutenção sem imagem",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text("Imagem", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { selecionarFoto.launch(arrayOf("image/*")) },
                enabled = !salvando
            ) {
                Text(if (fotoUri == null) "Selecionar imagem" else "Trocar imagem")
            }
            if (fotoUri != null) {
                TextButton(
                    onClick = {
                        fotoUri = null
                        mensagemErro = null
                    },
                    enabled = !salvando
                ) {
                    Text("Remover")
                }
            }
        }

        Text("Estado", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusManutencao.entries.forEach { item ->
                FilterChip(
                    selected = status == item,
                    onClick = {
                        status = item
                        mensagemErro = null
                    },
                    label = { Text(item.descricao) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = item.cor(),
                        selectedLabelColor = item.corDoConteudo(),
                        selectedLeadingIconColor = item.corDoConteudo(),
                        selectedTrailingIconColor = item.corDoConteudo()
                    ),
                    enabled = !salvando
                )
            }
        }

        if (mensagemErro != null) {
            Text(
                text = mensagemErro.orEmpty(),
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = {
                if (fotoUri != null && fotoUri != manutencao.fotoUri) {
                    try {
                        context.contentResolver.takePersistableUriPermission(
                            Uri.parse(fotoUri),
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    } catch (e: SecurityException) {
                        mensagemErro =
                            "Não foi possível manter o acesso à imagem selecionada. Selecione outra imagem."
                        return@Button
                    }
                }
                salvando = true
                mensagemErro = null
                onSalvar(
                    status,
                    fotoUri,
                    { salvando = false; onVoltar() },
                    { erro ->
                        salvando = false
                        mensagemErro = erro
                    }
                )
            },
            enabled = !salvando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (salvando) "Salvando..." else "Salvar alterações")
        }

        OutlinedButton(
            onClick = { confirmarExclusao = true },
            enabled = !salvando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Excluir manutenção")
        }

        if (confirmarExclusao) {
            AlertDialog(
                onDismissRequest = { confirmarExclusao = false },
                title = { Text("Excluir manutenção?") },
                text = { Text("Esta ação não pode ser desfeita.") },
                confirmButton = {
                    Button(
                        onClick = {
                            confirmarExclusao = false
                            salvando = true
                            mensagemErro = null
                            onExcluir(
                                manutencao.id,
                                {
                                    salvando = false
                                    onVoltar()
                                },
                                { erro ->
                                    salvando = false
                                    mensagemErro = erro
                                }
                            )
                        },
                        enabled = !salvando
                    ) {
                        Text("Excluir")
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { confirmarExclusao = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}
