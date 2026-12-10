package br.com.registromanutencao.ui.components

import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import br.com.registromanutencao.ui.navigation.Screen
import br.com.registromanutencao.ui.theme.CpsRedDark

@Composable
fun AppBottomBar(
    selectedRoute: String,
    onNavigate: (String) -> Unit
) {

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = Color.White
    ) {

        NavigationBarItem(
            selected = selectedRoute == Screen.ListaManutencoes.route,
            onClick = {
                onNavigate(Screen.ListaManutencoes.route)
            },
            label = {
                Text("Manutenções")
            },
            icon = {},
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                selectedTextColor = Color.White,
                indicatorColor = CpsRedDark,
                unselectedIconColor = Color.White,
                unselectedTextColor = Color.White
            )
        )

        NavigationBarItem(
            selected = selectedRoute == Screen.Equipamentos.route,
            onClick = {
                onNavigate(Screen.Equipamentos.route)
            },
            label = {
                Text("Equipamentos")
            },
            icon = {},
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                selectedTextColor = Color.White,
                indicatorColor = CpsRedDark,
                unselectedIconColor = Color.White,
                unselectedTextColor = Color.White
            )
        )
    }
}