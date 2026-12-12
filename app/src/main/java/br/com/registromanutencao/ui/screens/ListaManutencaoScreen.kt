package br.com.registromanutencao.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import br.com.registromanutencao.domain.Manutencao
import br.com.registromanutencao.domain.StatusManutencao
import br.com.registromanutencao.ui.components.EstadoVazio
import br.com.registromanutencao.ui.components.ManutencaoCard
import br.com.registromanutencao.ui.theme.CpsRed
import br.com.registromanutencao.ui.theme.cor
import br.com.registromanutencao.ui.theme.corDoConteudo

@Composable
fun ListaManutencaoScreen(
    manutencoes: List<Manutencao>,
    onNovaManutencao: () -> Unit,
    onEditarManutencao: (Long) -> Unit
) {
    var statusSelecionado by rememberSaveable {
        mutableStateOf<StatusManutencao?>(null)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Registro de Manutenção")
                }
            )
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = onNovaManutencao,
                modifier = Modifier.semantics {
                    contentDescription = "Nova manutenção"
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
            }
        }

    ) { padding ->

        if (manutencoes.isEmpty()) {

            EstadoVazio(
                modifier = Modifier.padding(padding)
            )

        } else {
            val manutencoesFiltradas = statusSelecionado?.let { status ->
                manutencoes.filter { it.status == status }
            } ?: manutencoes

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Text(
                    text = "Estado",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(start = 16.dp, top = 12.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = statusSelecionado == null,
                        onClick = { statusSelecionado = null },
                        label = { Text("Todos") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CpsRed,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White,
                            selectedTrailingIconColor = Color.White
                        ),
                        modifier = Modifier.semantics {
                            contentDescription = "Mostrar todos os estados"
                        }
                    )
                    StatusManutencao.entries.forEach { status ->
                        FilterChip(
                            selected = statusSelecionado == status,
                            onClick = { statusSelecionado = status },
                            label = { Text(status.descricao) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = status.cor(),
                                selectedLabelColor = status.corDoConteudo(),
                                selectedLeadingIconColor = status.corDoConteudo(),
                                selectedTrailingIconColor = status.corDoConteudo()
                            ),
                            modifier = Modifier.semantics {
                                contentDescription = "Filtrar por estado: ${status.descricao}"
                            }
                        )
                    }
                }

                if (manutencoesFiltradas.isEmpty()) {
                    Text(
                        text = "Nenhuma manutenção com este estado.",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(manutencoesFiltradas, key = { it.id }) { manutencao ->
                            ManutencaoCard(manutencao) {
                                onEditarManutencao(manutencao.id)
                            }
                        }
                    }
                }
            }
        }
    }
}