package br.com.registromanutencao.ui.navigation

sealed class BottomDestination(
    val route: String,
    val label: String
) {

    object Manutencoes : BottomDestination(
        route = "manutencoes",
        label = "Manutenções"
    )

    object Equipamentos : BottomDestination(
        route = "equipamentos",
        label = "Equipamentos"
    )
}