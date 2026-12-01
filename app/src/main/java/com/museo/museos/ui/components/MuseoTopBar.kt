package com.museo.museos.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import com.museo.museos.data.model.Rol
import com.museo.museos.ui.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuseoTopBar(
    pantallaActual: Screen,
    rolUsuario: Rol?,
    itemsEnCarrito: Int,
    onVolver: () -> Unit,
    onIrAlCarrito: () -> Unit
) {
    val mostrarRetroceso = when (pantallaActual) {
        Screen.BIENVENIDA, Screen.DASHBOARD -> false
        else -> true
    }

    CenterAlignedTopAppBar(
        title = {
            Text(
                text = pantallaActual.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        navigationIcon = {
            if (mostrarRetroceso) {
                IconButton(onClick = onVolver) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver"
                    )
                }
            }
        },
        actions = {
            // Si es cliente o admin y no estamos ya en el carrito, mostrar botón de carrito
            if (pantallaActual != Screen.CARRITO_ENVIO && pantallaActual != Screen.BIENVENIDA && pantallaActual != Screen.LOGIN && pantallaActual != Screen.REGISTRO) {
                IconButton(onClick = onIrAlCarrito) {
                    if (itemsEnCarrito > 0) {
                        BadgedBox(badge = { Badge { Text("$itemsEnCarrito") } }) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = "Carrito de compras")
                        }
                    } else {
                        Icon(Icons.Filled.ShoppingCart, contentDescription = "Carrito de compras")
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}
