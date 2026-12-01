package com.museo.museos.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.museo.museos.data.model.Boleta
import com.museo.museos.data.model.Rol
import com.museo.museos.data.model.Solicitud
import com.museo.museos.ui.components.BadgeEstado
import com.museo.museos.ui.theme.EstadoVerde
import com.museo.museos.ui.theme.MuseoAzulOscuro
import com.museo.museos.viewmodel.MuseoViewModel
import java.util.Locale

@Composable
fun Screen13HistorialSolicitudes(viewModel: MuseoViewModel) {
    val context = LocalContext.current
    val solicitudes by viewModel.solicitudes.collectAsState()
    val boletas by viewModel.boletas.collectAsState()
    val filtroEstado by viewModel.filtroEstadoSolicitud.collectAsState()
    val filtroUsuarioBoletaId by viewModel.filtroUsuarioBoletaId.collectAsState()
    val tabSeleccionada by viewModel.tabHistorialSeleccionada.collectAsState()
    val usuario by viewModel.usuarioActivo.collectAsState()

    val esAdmin = usuario?.rol == Rol.ADMINISTRADOR
    val estados = listOf("Todas", "Pendiente", "Confirmado", "Enviado", "Entregado")
    var solicitudAEditar by remember { mutableStateOf<Solicitud?>(null) }
    var boletaSeleccionada by remember { mutableStateOf<Boleta?>(null) }

    // Lista de usuarios presentes en boletas (para el filtro de administrador)
    val usuariosConBoletas = remember(boletas) {
        boletas.distinctBy { it.userId }.map { it.userId to it.userName }
    }

    val listaSolicitudesFiltradas = remember(solicitudes, filtroEstado, filtroUsuarioBoletaId, esAdmin) {
        solicitudes.filter { sol ->
            val okEstado = filtroEstado == "Todas" || sol.estado.equals(filtroEstado, ignoreCase = true)
            val okUser = !esAdmin || filtroUsuarioBoletaId == null || sol.userId == filtroUsuarioBoletaId
            okEstado && okUser
        }
    }

    val listaBoletasFiltradas = remember(boletas, filtroUsuarioBoletaId, esAdmin) {
        if (!esAdmin || filtroUsuarioBoletaId == null) boletas
        else boletas.filter { it.userId == filtroUsuarioBoletaId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Selector principal: Pedidos vs Boletas
        PrimaryTabRow(
            selectedTabIndex = tabSeleccionada,
            containerColor = MuseoAzulOscuro,
            contentColor = Color.White
        ) {
            Tab(
                selected = tabSeleccionada == 0,
                onClick = { viewModel.setTabHistorial(0) },
                text = {
                    Text(
                        text = if (esAdmin) "Pedidos (${listaSolicitudesFiltradas.size})" else "Mis Pedidos (${listaSolicitudesFiltradas.size})",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
            Tab(
                selected = tabSeleccionada == 1,
                onClick = { viewModel.setTabHistorial(1) },
                text = {
                    Text(
                        text = if (esAdmin) "Boletas (${listaBoletasFiltradas.size})" else "Mis Boletas (${listaBoletasFiltradas.size})",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        }

        // Filtro por Usuario exclusivo para el Administrador (aplica a Pedidos y Boletas)
        if (esAdmin && usuariosConBoletas.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PersonSearch, contentDescription = null, tint = MuseoAzulOscuro, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Filtrar por usuario (Admin):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = filtroUsuarioBoletaId == null,
                            onClick = { viewModel.setFiltroUsuarioBoleta(null) },
                            label = { Text("Todos los usuarios") }
                        )
                    }
                    items(usuariosConBoletas) { (uId, uName) ->
                        FilterChip(
                            selected = filtroUsuarioBoletaId == uId,
                            onClick = { viewModel.setFiltroUsuarioBoleta(uId) },
                            label = { Text(uName.split(" ").take(2).joinToString(" ")) }
                        )
                    }
                }
            }
            HorizontalDivider()
        }

        if (tabSeleccionada == 0) {
            // Pestañas de Filtro de Estado de Pedidos
            PrimaryScrollableTabRow(
                selectedTabIndex = estados.indexOf(filtroEstado).coerceAtLeast(0),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                edgePadding = 12.dp
            ) {
                estados.forEach { estado ->
                    Tab(
                        selected = filtroEstado == estado,
                        onClick = { viewModel.setFiltroEstadoSolicitud(estado) },
                        text = { Text(estado, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                    )
                }
            }

            if (listaSolicitudesFiltradas.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay solicitudes con el filtro seleccionado.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(listaSolicitudesFiltradas) { sol ->
                        TarjetaSolicitud(
                            solicitud = sol,
                            esAdmin = esAdmin,
                            onEditarEstado = {
                                if (esAdmin) solicitudAEditar = sol
                            },
                            onVerBoleta = {
                                val bol = boletas.firstOrNull { it.codigoOrden == sol.codigoOrden || it.folio == sol.boletaFolio }
                                if (bol != null) {
                                    boletaSeleccionada = bol
                                } else {
                                    Toast.makeText(context, "Boleta asociada: ${sol.boletaFolio}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    }
                }
            }
        } else {
            // Historial de Boletas
            if (listaBoletasFiltradas.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay boletas registradas para el filtro actual.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (esAdmin) {
                        item {
                            val totalMonto = listaBoletasFiltradas.sumOf { it.total }
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${listaBoletasFiltradas.size} boleta(s) mostradas",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "Total: US$ ${String.format(Locale.US, "%.2f", totalMonto)}",
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MuseoAzulOscuro
                                    )
                                }
                            }
                        }
                    }

                    items(listaBoletasFiltradas) { boleta ->
                        TarjetaResumenBoleta(boleta = boleta, esAdmin = esAdmin) {
                            boletaSeleccionada = boleta
                        }
                    }
                }
            }
        }
    }

    // Diálogo para que el Administrador cambie el estado del pedido
    solicitudAEditar?.let { sol ->
        val opcionesEstado = listOf("Pendiente", "Confirmado", "Enviado", "Entregado")
        AlertDialog(
            onDismissRequest = { solicitudAEditar = null },
            title = { Text("Actualizar Estado de Solicitud") },
            text = {
                Column {
                    Text("Orden: ${sol.codigoOrden}", fontWeight = FontWeight.Bold)
                    Text("Cliente: ${sol.userName}")
                    Text("Total: US$ ${sol.total.toInt()}")
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Selecciona el nuevo estado:", fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    opcionesEstado.forEach { nuevoEst ->
                        TextButton(
                            onClick = {
                                viewModel.actualizarEstadoSolicitud(sol.id, nuevoEst)
                                solicitudAEditar = null
                                Toast.makeText(context, "Estado actualizado a $nuevoEst", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(nuevoEst, fontWeight = if (sol.estado == nuevoEst) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { solicitudAEditar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo de Detalle completo de la Boleta Electrónica
    boletaSeleccionada?.let { bol ->
        AlertDialog(
            onDismissRequest = { boletaSeleccionada = null },
            title = { Text("Detalle de Boleta ${bol.folio}") },
            text = {
                TarjetaBoletaDetallada(boleta = bol)
            },
            confirmButton = {
                Button(onClick = { boletaSeleccionada = null }) {
                    Text("Cerrar")
                }
            }
        )
    }
}

@Composable
fun TarjetaResumenBoleta(boleta: Boleta, esAdmin: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = MuseoAzulOscuro, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = boleta.folio, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                }
                BadgeEstado(estado = boleta.estadoPago)
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (esAdmin) {
                Text(
                    text = "Usuario: ${boleta.userName} (${boleta.userEmail})",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "${boleta.fechaHora} • ${boleta.metodoPago} • Orden ${boleta.codigoOrden}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = boleta.itemsResumen,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total pagado: US$ ${String.format(Locale.US, "%.2f", boleta.total)}",
                    fontWeight = FontWeight.ExtraBold,
                    color = EstadoVerde
                )
                Text(
                    text = "Ver boleta →",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun TarjetaSolicitud(
    solicitud: Solicitud,
    esAdmin: Boolean,
    onEditarEstado: () -> Unit,
    onVerBoleta: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { if (esAdmin) onEditarEstado() else onVerBoleta() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = solicitud.codigoOrden,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                BadgeEstado(estado = solicitud.estado)
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (esAdmin) {
                Text(
                    text = "Cliente: ${solicitud.userName}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "${solicitud.fecha} • ${solicitud.paisDestino} • ${solicitud.metodoPago}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = solicitud.itemsResumen,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Monto: US$ ${solicitud.total.toInt()}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (solicitud.boletaFolio.isNotBlank()) {
                        AssistChip(
                            onClick = onVerBoleta,
                            label = { Text("Boleta", fontSize = 11.sp) },
                            leadingIcon = { Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(14.dp)) }
                        )
                    }
                    if (esAdmin) {
                        AssistChip(
                            onClick = onEditarEstado,
                            label = { Text("Estado", fontSize = 11.sp) },
                            leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(14.dp)) }
                        )
                    }
                }
            }
        }
    }
}
