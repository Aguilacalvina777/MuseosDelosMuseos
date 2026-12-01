package com.museo.museos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.museo.museos.ui.components.BarraNavegacion
import com.museo.museos.ui.components.MuseoTopBar
import com.museo.museos.ui.navigation.Screen
import com.museo.museos.ui.screens.*
import com.museo.museos.ui.theme.MuseoTheme
import com.museo.museos.viewmodel.MuseoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MuseoTheme {
                val context = LocalContext.current
                val viewModel: MuseoViewModel = viewModel(factory = MuseoViewModel.factory(context))
                MuseoApp(viewModel)
            }
        }
    }
}

@Composable
fun MuseoApp(viewModel: MuseoViewModel) {
    val pantallaActual by viewModel.currentScreen.collectAsState()
    val usuario by viewModel.usuarioActivo.collectAsState()
    val carrito by viewModel.carrito.collectAsState()
    val notificaciones by viewModel.notificaciones.collectAsState()

    val totalItemsCarrito = carrito.sumOf { it.cantidad }
    val notificacionesNoLeidas = notificaciones.count { !it.leida }

    // Manejo nativo del botón atrás de Android
    BackHandler(enabled = pantallaActual != Screen.BIENVENIDA) {
        viewModel.navegarAtras()
    }

    val mostrarTopBar = when (pantallaActual) {
        Screen.BIENVENIDA, Screen.DASHBOARD -> false
        else -> true
    }

    Scaffold(
        topBar = {
            if (mostrarTopBar) {
                MuseoTopBar(
                    pantallaActual = pantallaActual,
                    rolUsuario = usuario?.rol,
                    itemsEnCarrito = totalItemsCarrito,
                    onVolver = { viewModel.navegarAtras() },
                    onIrAlCarrito = { viewModel.navegarA(Screen.CARRITO_ENVIO) }
                )
            }
        },
        bottomBar = {
            if (pantallaActual.mostrarBottomBar && usuario != null) {
                BarraNavegacion(
                    pantallaActual = pantallaActual,
                    onSeleccionarPantalla = { viewModel.navegarA(it) },
                    notificacionesNoLeidas = notificacionesNoLeidas
                )
            }
        }
    ) { paddingValores ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValores)
        ) {
            Crossfade(targetState = pantallaActual, label = "ScreenTransition") { pantalla ->
                when (pantalla) {
                    Screen.BIENVENIDA -> Screen1Bienvenida(viewModel)
                    Screen.REGISTRO -> Screen2Registro(viewModel)
                    Screen.LOGIN -> Screen3Login(viewModel)
                    Screen.DASHBOARD -> Screen4Dashboard(viewModel)
                    Screen.MAPA -> Screen5Mapa(viewModel)
                    Screen.DETALLE_MUSEO -> Screen6DetalleMuseo(viewModel)
                    Screen.ESCANER_QR -> Screen7EscanerQr(viewModel)
                    Screen.RESULTADO_QR -> Screen8ResultadoQr(viewModel)
                    Screen.CATALOGO -> Screen9Catalogo(viewModel)
                    Screen.DETALLE_PRODUCTO -> Screen10DetalleProducto(viewModel)
                    Screen.FAVORITOS -> Screen11Favoritos(viewModel)
                    Screen.CARRITO_ENVIO -> Screen12CarritoEnvio(viewModel)
                    Screen.HISTORIAL_SOLICITUDES -> Screen13HistorialSolicitudes(viewModel)
                    Screen.NOTIFICACIONES -> Screen14Notificaciones(viewModel)
                    Screen.PERFIL -> Screen15Perfil(viewModel)
                }
            }
        }
    }
}
