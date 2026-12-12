package br.com.registromanutencao.ui.theme

import androidx.compose.ui.graphics.Color
import br.com.registromanutencao.domain.StatusManutencao

val CpsRed = Color(0xFFA22721)
val CpsRedDark = Color(0xFF7C1D19)
val CpsRedLight = Color(0xFFF6DFDD)
val CpsStatusOpen = Color(0xFF9E9E9E)
val CpsStatusInProgress = Color(0xFFF9A825)
val CpsStatusWaitingParts = Color(0xFFB94A00)
val CpsStatusCompleted = Color(0xFF2E7D32)
val CpsStatusOnYellow = Color(0xFF241900)
val CpsCharcoal = Color(0xFF454148)
val CpsBackground = Color(0xFFFAF8F8)
val CpsSurfaceVariant = Color(0xFFF0EAEC)

val CpsRedOnDark = Color(0xFFFFB4A9)
val CpsRedContainerDark = Color(0xFF7C1D19)
val CpsBackgroundDark = Color(0xFF191719)
val CpsSurfaceDark = Color(0xFF211E21)
val CpsSurfaceVariantDark = Color(0xFF393338)

fun StatusManutencao.cor(): Color = when (this) {
    StatusManutencao.ABERTA -> CpsStatusOpen
    StatusManutencao.EM_ANDAMENTO -> CpsStatusInProgress
    StatusManutencao.AGUARDANDO_PECA -> CpsStatusWaitingParts
    StatusManutencao.CONCLUIDA -> CpsStatusCompleted
}

fun StatusManutencao.corDoConteudo(): Color = when (this) {
    StatusManutencao.ABERTA, StatusManutencao.EM_ANDAMENTO -> CpsStatusOnYellow
    StatusManutencao.AGUARDANDO_PECA, StatusManutencao.CONCLUIDA -> Color.White
}