package br.com.registromanutencao.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import br.com.registromanutencao.domain.Manutencao
import br.com.registromanutencao.ui.theme.cor
import br.com.registromanutencao.ui.theme.corDoConteudo
import coil.compose.SubcomposeAsyncImage

@Composable
fun ManutencaoCard(
    manutencao: Manutencao,
    onClick: () -> Unit
) {
    val cardContentColor = MaterialTheme.colorScheme.onSurface

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(contentColor = cardContentColor)
    ) {

        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (manutencao.fotoUri != null) {
                SubcomposeAsyncImage(
                    model = Uri.parse(manutencao.fotoUri),
                    contentDescription = "Foto de ${manutencao.equipamento}",
                    modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop,
                    loading = {
                        CircularProgressIndicator(
                            modifier = Modifier.size(32.dp),
                            color = cardContentColor
                        )
                    },
                    error = {
                        Icon(
                            imageVector = Icons.Default.BrokenImage,
                            contentDescription = "Foto indisponível: ${manutencao.equipamento}",
                            tint = cardContentColor
                        )
                    }
                )
            } else {
                Icon(
                    imageVector = Icons.Default.ImageNotSupported,
                    contentDescription = "Sem foto: ${manutencao.equipamento}",
                    modifier = Modifier.size(80.dp),
                    tint = cardContentColor
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = manutencao.equipamento,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = manutencao.defeito
                )

                Text(
                    text = "Prioridade: ${manutencao.prioridade.descricao}"
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Status:")
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = manutencao.status.cor()
                    ) {
                        Text(
                            text = manutencao.status.descricao,
                            color = manutencao.status.corDoConteudo(),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}