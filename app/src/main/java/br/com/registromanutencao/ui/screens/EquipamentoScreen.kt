package br.com.registromanutencao.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.registromanutencao.data.local.entity.EquipamentoEntity

@Composable
fun EquipamentoScreen(
    equipamentoId: Long?,
    equipamento: EquipamentoEntity?,
    quantidadeManutencoes: Int,
    onSalvar: (
        id: Long?,
        nome: String,
        patrimonio: String,
        localizacao: String,
        observacoes: String,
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

    var nome by rememberSaveable(equipamento?.id) {
        mutableStateOf(equipamento?.nome.orEmpty())
    }
    var patrimonio by rememberSaveable(equipamento?.id) {
        mutableStateOf(equipamento?.patrimonio.orEmpty())
    }
    var localizacao by rememberSaveable(equipamento?.id) {
        mutableStateOf(equipamento?.localizacao.orEmpty())
    }
    var observacoes by rememberSaveable(equipamento?.id) {
        mutableStateOf(equipamento?.observacoes.orEmpty())
    }

    var salvando by rememberSaveable { mutableStateOf(false) }
    var mensagemErro by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmarExclusao by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        if (equipamentoId != null && equipamento == null) {
            Text("Equipamento não encontrado.")
            return@Column
        }

        Text(
            text = if (equipamento == null) "Novo Equipamento" else "Editar Equipamento",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = nome,
            onValueChange = {
                nome = it
                mensagemErro = null
            },
            label = { Text("Nome do equipamento") },
            singleLine = true,
            isError = nome.isBlank() && mensagemErro != null,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = patrimonio,
            onValueChange = { patrimonio = it },
            label = { Text("Patrimônio (opcional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = localizacao,
            onValueChange = { localizacao = it },
            label = { Text("Localização (opcional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = observacoes,
            onValueChange = { observacoes = it },
            label = { Text("Observações (opcional)") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        if (mensagemErro != null) {
            Text(
                text = mensagemErro.orEmpty(),
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = {
                salvando = true
                mensagemErro = null

                onSalvar(
                    equipamento?.id,
                    nome,
                    patrimonio,
                    localizacao,
                    observacoes,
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
            enabled = nome.isNotBlank() && !salvando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (salvando) "Salvando..."
                else if (equipamento == null) "Cadastrar equipamento"
                else "Salvar alterações"
            )
        }

        if (equipamento != null) {
            if (quantidadeManutencoes > 0) {
                Text(
                    text = "Este equipamento está vinculado a $quantidadeManutencoes manutenção(ões) e não pode ser excluído.",
                    color = MaterialTheme.colorScheme.error
                )
            }
            OutlinedButton(
                onClick = { confirmarExclusao = true },
                enabled = !salvando && quantidadeManutencoes == 0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Excluir equipamento")
            }
        }

        if (confirmarExclusao && equipamento != null) {
            AlertDialog(
                onDismissRequest = { confirmarExclusao = false },
                title = { Text("Excluir equipamento?") },
                text = { Text("Esta ação não pode ser desfeita.") },
                confirmButton = {
                    Button(
                        onClick = {
                            confirmarExclusao = false
                            salvando = true
                            mensagemErro = null
                            onExcluir(
                                equipamento.id,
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