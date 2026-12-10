package br.com.registromanutencao.ui.navigation

sealed class Screen( val route: String) {
    object ListaManutencoes : Screen("lista_manutencoes")
    object NovaManutencao : Screen("nova_manutencao")
    object EditarManutencao : Screen("editar_manutencao/{manutencaoId}") {
        fun criarRota(manutencaoId: Long) = "editar_manutencao/$manutencaoId"
    }
    object Equipamentos : Screen("equipamentos")
    object NovoEquipamento : Screen("novo_equipamento")
    object EditarEquipamento : Screen("editar_equipamento/{equipamentoId}") {
        fun criarRota(equipamentoId: Long) = "editar_equipamento/$equipamentoId"
    }
}