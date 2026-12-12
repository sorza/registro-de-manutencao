package br.com.registromanutencao.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import br.com.registromanutencao.data.local.entity.EquipamentoEntity

@Composable
fun EquipamentosScreen(
    equipamentos: List<EquipamentoEntity>,
    onNovoEquipamento: () -> Unit,
    onEditarEquipamento: (Long) -> Unit,
    mensagemApi: String,
    testandoApi: Boolean,
    onTestarApi: () -> Unit,
    sincronizando: Boolean,
    mensagemSync: String,
    onSincronizar: () -> Unit
) {

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        Button(
            onClick = onNovoEquipamento,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Cadastrar equipamento")
        }

        Button(
            onClick = onTestarApi,
            enabled = !testandoApi,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                if (testandoApi)
                    "Testando conexão..."
                else
                    "Testar conexão com API"
            )
        }

        Text(
            text = mensagemApi,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),
            style = MaterialTheme.typography.bodyMedium
        )

        Button(
            onClick = onSincronizar,
            enabled = !sincronizando,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                if (sincronizando)
                    "Sincronizando..."
                else
                    "Sincronizar agora"
            )
        }

        Text(
            text = mensagemSync,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),
            style = MaterialTheme.typography.bodyMedium
        )

        if (equipamentos.isEmpty()) {

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),

                verticalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "Nenhum equipamento cadastrado",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Cadastre um equipamento para começar."
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f),

                contentPadding = PaddingValues(16.dp),

                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = equipamentos,
                    key = { it.id }
                ) { equipamento ->

                    Card(
                        onClick = { onEditarEquipamento(equipamento.id) },
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {

                            Text(
                                text = equipamento.nome,
                                style = MaterialTheme.typography.titleMedium
                            )

                            if (equipamento.patrimonio.isNotBlank()) {
                                Text(
                                    text = "Patrimônio: ${equipamento.patrimonio}"
                                )
                            }

                            if (equipamento.localizacao.isNotBlank()) {
                                Text(
                                    text = "Localização: ${equipamento.localizacao}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}