package com.museo.museos.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.museo.museos.data.model.Notificacion
import com.museo.museos.data.model.Rol
import com.museo.museos.ui.navigation.Screen
import com.museo.museos.ui.theme.MuseoAzulOscuro
import com.museo.museos.ui.theme.MuseoDorado
import com.museo.museos.viewmodel.MuseoViewModel

@Composable
fun Screen14Notificaciones(viewModel: MuseoViewModel) {
    val context = LocalContext.current
    val notificaciones by viewModel.notificaciones.collectAsState()
    val filtro by viewModel.filtroNotificaciones.collectAsState()
    val usuario by viewModel.usuarioActivo.collectAsState()

    val categorias = listOf("Todas", "Cursos", "Museos", "Pedidos")
    var mostrarDialogoCrear by remember { mutableStateOf(false) }

    val listaFiltrada = if (filtro == "Todas") {
        notificaciones
    } else {
        notificaciones.filter { it.categoria.equals(filtro, ignoreCase = true) }
    }

    Scaffold(
        floatingActionButton = {
            if (usuario?.rol == Rol.ADMINISTRADOR) {
                FloatingActionButton(
                    onClick = { mostrarDialogoCrear = true },
                    containerColor = MuseoDorado,
                    contentColor = MuseoAzulOscuro
                ) {
                    Icon(Icons.Filled.AddAlert, contentDescription = "Nueva notificación")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            // Chips de Filtro
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categorias) { cat ->
                    val seleccionado = filtro == cat
                    FilterChip(
                        selected = seleccionado,
                        onClick = { viewModel.setFiltroNotificaciones(cat) },
                        label = { Text(cat, fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MuseoAzulOscuro,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            if (listaFiltrada.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No tienes notificaciones en la categoría '$filtro'.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(listaFiltrada) { notif ->
                        TarjetaNotificacion(notificacion = notif) {
                            when (notif.pantallaDestino) {
                                "MAPA" -> viewModel.navegarA(Screen.MAPA)
                                "CATALOGO" -> viewModel.navegarA(Screen.CATALOGO)
                                "HISTORIAL" -> viewModel.navegarA(Screen.HISTORIAL_SOLICITUDES)
                                else -> viewModel.navegarA(Screen.DASHBOARD)
                            }
                        }
                    }
                }
            }
        }
    }

    // Diálogo para que el Administrador envíe notificaciones de prueba
    if (mostrarDialogoCrear) {
        var titulo by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf("Cursos") }

        AlertDialog(
            onDismissRequest = { mostrarDialogoCrear = false },
            title = { Text("Emitir Notificación de Prueba") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = titulo,
                        onValueChange = { titulo = it },
                        label = { Text("Título del aviso") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Mensaje") }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Cursos", "Museos", "General").forEach { c ->
                            FilterChip(
                                selected = cat == c,
                                onClick = { cat = c },
                                label = { Text(c) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (titulo.isNotBlank()) {
                            viewModel.agregarNotificacionPrueba(titulo, desc, cat)
                            mostrarDialogoCrear = false
                            Toast.makeText(context, "Notificación emitida con éxito", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Emitir")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoCrear = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun TarjetaNotificacion(notificacion: Notificacion, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        when (notificacion.categoria) {
                            "Cursos" -> Color(0xFFE0E7FF)
                            "Museos" -> Color(0xFFFEF3C7)
                            "Pedidos" -> Color(0xFFD1FAE5)
                            else -> Color(0xFFF3F4F6)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (notificacion.categoria) {
                        "Cursos" -> Icons.Filled.School
                        "Museos" -> Icons.Filled.AccountBalance
                        "Pedidos" -> Icons.Filled.LocalShipping
                        else -> Icons.Filled.Notifications
                    },
                    contentDescription = null,
                    tint = MuseoAzulOscuro,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = notificacion.titulo,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = notificacion.tiempoRelativo,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = notificacion.descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
