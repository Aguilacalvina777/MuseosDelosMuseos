package com.museo.museos.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.museo.museos.ui.navigation.Screen

data class ItemBarra(
    val pantalla: Screen,
    val etiqueta: String,
    val iconoSeleccionado: ImageVector,
    val iconoDeseleccionado: ImageVector,
    val badgeCount: Int = 0
)

@Composable
fun BarraNavegacion(
    pantallaActual: Screen,
    onSeleccionarPantalla: (Screen) -> Unit,
    notificacionesNoLeidas: Int = 0
) {
    val items = listOf(
        ItemBarra(Screen.DASHBOARD, "Inicio", Icons.Filled.Home, Icons.Outlined.Home),
        ItemBarra(Screen.MAPA, "Mapa", Icons.Filled.Map, Icons.Outlined.Map),
        ItemBarra(Screen.CATALOGO, "Catálogo", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
        ItemBarra(Screen.NOTIFICACIONES, "Notificaciones", Icons.Filled.Notifications, Icons.Outlined.Notifications, badgeCount = notificacionesNoLeidas),
        ItemBarra(Screen.PERFIL, "Perfil", Icons.Filled.Person, Icons.Outlined.Person)
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = NavigationBarDefaults.Elevation
    ) {
        items.forEach { item ->
            val seleccionado = pantallaActual == item.pantalla ||
                    (item.pantalla == Screen.DASHBOARD && pantallaActual == Screen.FAVORITOS)

            NavigationBarItem(
                selected = seleccionado,
                onClick = { onSeleccionarPantalla(item.pantalla) },
                icon = {
                    if (item.badgeCount > 0) {
                        BadgedBox(badge = { Badge { Text("${item.badgeCount}") } }) {
                            Icon(
                                imageVector = if (seleccionado) item.iconoSeleccionado else item.iconoDeseleccionado,
                                contentDescription = item.etiqueta
                            )
                        }
                    } else {
                        Icon(
                            imageVector = if (seleccionado) item.iconoSeleccionado else item.iconoDeseleccionado,
                            contentDescription = item.etiqueta
                        )
                    }
                },
                label = { Text(item.etiqueta) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}
