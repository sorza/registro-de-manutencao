package br.com.registromanutencao.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import br.com.registromanutencao.data.local.entity.EquipamentoEntity
import br.com.registromanutencao.domain.Prioridade
import br.com.registromanutencao.domain.StatusManutencao
import br.com.registromanutencao.ui.theme.CpsRed
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NovaManutencaoScreen(
    equipamentos: List<EquipamentoEntity>,
    onSalvar: (
        equipamentoId: Long,
        defeito: String,
        prioridade: Prioridade,
        status: StatusManutencao,
        fotoUri: String?,
        onSucesso: () -> Unit,
        onErro: (String) -> Unit
    ) -> Unit,
    onVoltar: () -> Unit
) {
    var equipamentoId by rememberSaveable { mutableStateOf<Long?>(null) }
    var defeito by rememberSaveable { mutableStateOf("") }
    var prioridade by rememberSaveable { mutableStateOf(Prioridade.MEDIA) }
    var status by rememberSaveable { mutableStateOf(StatusManutencao.ABERTA) }
    var fotoUri by rememberSaveable { mutableStateOf<String?>(null) }
    var equipamentoMenuAberto by remember { mutableStateOf(false) }
    var salvando by rememberSaveable { mutableStateOf(false) }
    var mensagemErro by rememberSaveable { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    // URI preparada para receber a fotografia.
    var fotoPendenteUri by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    // Caminho do arquivo ainda não confirmado.
    var arquivoPendente by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val tirarFoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { sucesso ->

        if (sucesso && fotoPendenteUri != null)
        {

            fotoUri = fotoPendenteUri
            mensagemErro = null

        } else
        {

            // Remove o arquivo incompleto ou cancelado.
            arquivoPendente?.let { caminho ->
                File(caminho).delete()
            }

            if (!sucesso) {
                mensagemErro = "A captura da fotografia foi cancelada."
            }
        }

        fotoPendenteUri = null
        arquivoPendente = null
    }

    fun iniciarCaptura() {

        try {

            val pasta = File(
                context.filesDir,
                "fotos_manutencao"
            )

            if (!pasta.exists() && !pasta.mkdirs()) {
                throw IllegalStateException(
                    "Não foi possível criar a pasta de fotografias."
                )
            }

            val arquivo = File(
                pasta,
                "foto_${UUID.randomUUID()}.jpg"
            )

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                arquivo
            )

            fotoPendenteUri = uri.toString()
            arquivoPendente = arquivo.absolutePath

            tirarFoto.launch(uri)

        } catch (e: Exception) {

            arquivoPendente?.let { caminho ->
                File(caminho).delete()
            }

            fotoPendenteUri = null
            arquivoPendente = null

            mensagemErro =
                "Não foi possível abrir a câmera: " +
                        (e.message ?: "Erro desconhecido.")
        }
    }


    val solicitarNotificacao = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedida ->

        android.util.Log.d(
            "NOTIFICACAO",
            "Permissão concedida: $concedida"
        )
    }
    val selecionarFoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            fotoUri = uri.toString()
            mensagemErro = null
        }
    }

    val equipamentoSelecionado =
        equipamentos.firstOrNull { it.id == equipamentoId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Nova Manutenção",
            style = MaterialTheme.typography.headlineSmall
        )

        ExposedDropdownMenuBox(
            expanded = equipamentoMenuAberto,
            onExpandedChange = { equipamentoMenuAberto = it && equipamentos.isNotEmpty() },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = equipamentoSelecionado?.nome.orEmpty(),
                onValueChange = {},
                readOnly = true,
                enabled = equipamentos.isNotEmpty(),
                label = { Text("Equipamento") },
                placeholder = { Text("Selecione um equipamento") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = equipamentoMenuAberto)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
            )

            DropdownMenu(
                expanded = equipamentoMenuAberto && equipamentos.isNotEmpty(),
                onDismissRequest = { equipamentoMenuAberto = false }
            ) {
                equipamentos.forEach { equipamento ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(equipamento.nome)
                                if (equipamento.patrimonio.isNotBlank()) {
                                    Text("Patrimônio: ${equipamento.patrimonio}")
                                }
                                if (equipamento.localizacao.isNotBlank()) {
                                    Text("Localização: ${equipamento.localizacao}")
                                }
                            }
                        },
                        onClick = {
                            equipamentoId = equipamento.id
                            equipamentoMenuAberto = false
                        }
                    )
                }
            }
        }
        if (equipamentos.isEmpty()) {
            Text("Cadastre um equipamento na aba Equipamentos antes de registrar uma manutenção.")
        }

        OutlinedTextField(
            value = defeito,
            onValueChange = {
                defeito = it
                mensagemErro = null
            },
            label = { Text("Descrição do defeito") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Foto do equipamento (opcional)", style = MaterialTheme.typography.titleMedium)
        Button(
            onClick = {
                iniciarCaptura()
            },
            enabled = !salvando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Tirar foto")
        }
        Button(
            onClick = { selecionarFoto.launch(arrayOf("image/*")) },
            enabled = !salvando
        ) {
            Text(if (fotoUri == null) "Selecionar foto" else "Trocar foto")
        }
        if (fotoUri != null) {
            Text("Foto selecionada")
            TextButton(
                onClick = { fotoUri = null },
                enabled = !salvando
            ) {
                Text("Remover foto")
            }
        }

        Text("Prioridade", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Prioridade.entries.forEach { item ->
                FilterChip(
                    selected = prioridade == item,
                    onClick = {

                        prioridade = item

                        if (
                            item == Prioridade.CRITICA &&
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                        ) {

                            val permissaoConcedida =
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED

                            if (!permissaoConcedida) {
                                solicitarNotificacao.launch(
                                    Manifest.permission.POST_NOTIFICATIONS
                                )
                            }
                        }
                    },
                    label = { Text(item.descricao) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CpsRed,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White,
                        selectedTrailingIconColor = Color.White
                    )
                )
            }
        }

        Text("Status", style = MaterialTheme.typography.titleMedium)
        Column (
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            StatusManutencao.entries.forEach { item ->
                FilterChip(
                    selected = status == item,
                    onClick = { status = item },
                    label = { Text(item.descricao) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CpsRed,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White,
                        selectedTrailingIconColor = Color.White
                    )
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
                val equipamentoSelecionadoId = equipamentoSelecionado?.id
                if (equipamentoSelecionadoId != null) {
                    if (
                        fotoUri != null &&
                        Uri.parse(fotoUri).authority !=
                        "${context.packageName}.fileprovider"
                    ) {
                        try {
                            context.contentResolver.takePersistableUriPermission(
                                android.net.Uri.parse(fotoUri),
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        } catch (e: SecurityException) {
                            mensagemErro = "Não foi possível manter o acesso à foto selecionada. Selecione outra foto."
                            return@Button
                        }
                    }
                    salvando = true
                    mensagemErro = null
                    onSalvar(
                        equipamentoSelecionadoId,
                        defeito,
                        prioridade,
                        status,
                        fotoUri,
                        {
                            salvando = false
                            onVoltar()
                        },
                        { erro ->
                            salvando = false
                            mensagemErro = erro
                        }
                    )
                }
            },
            enabled = equipamentoSelecionado != null && defeito.isNotBlank() && !salvando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (salvando) "Salvando..." else "Salvar Manutenção")
        }
    }
}
