package com.museo.museos.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.museo.museos.data.model.Boleta
import com.museo.museos.data.model.ItemCarrito
import com.museo.museos.ui.navigation.Screen
import com.museo.museos.ui.theme.EstadoVerde
import com.museo.museos.ui.theme.MuseoAzulOscuro
import com.museo.museos.ui.theme.MuseoDorado
import com.museo.museos.viewmodel.MuseoViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Screen12CarritoEnvio(viewModel: MuseoViewModel) {
    val context = LocalContext.current
    val carrito by viewModel.carrito.collectAsState()
    val paisEnvio by viewModel.paisEnvio.collectAsState()
    val tipoEnvio by viewModel.tipoEnvio.collectAsState()
    val usuario by viewModel.usuarioActivo.collectAsState()
    val ultimaBoleta by viewModel.ultimaBoletaGenerada.collectAsState()

    val paises = listOf("Chile", "Colombia", "México", "España", "Perú", "Argentina")
    val tipos = listOf("Estándar (7-14 días)", "Express (3-5 días)")
    val metodosPago = listOf("Tarjeta de Crédito", "WebPay / Débito", "Transferencia Bancaria")

    var menuPaisExpandido by remember { mutableStateOf(false) }
    var menuTipoExpandido by remember { mutableStateOf(false) }
    var metodoPagoSeleccionado by remember { mutableStateOf(metodosPago.first()) }
    var direccionEnvio by remember(usuario) {
        mutableStateOf(
            usuario?.direccion?.takeIf { it.isNotBlank() }
                ?: "${usuario?.ciudad ?: "Santiago"}, $paisEnvio"
        )
    }

    val subtotal = carrito.sumOf { it.producto.precioUsd * it.cantidad }
    val costoEnvio = viewModel.calcularCostoEnvio()
    val total = subtotal + costoEnvio

    // Si acaba de aprobarse un pago, mostrar pantalla de Pago Aprobado + Boleta Electrónica
    ultimaBoleta?.let { boleta ->
        VistaPagoAprobadoBoleta(
            boleta = boleta,
            onVerHistorialBoletas = {
                viewModel.limpiarUltimaBoleta()
                viewModel.setTabHistorial(1)
                viewModel.navegarA(Screen.HISTORIAL_SOLICITUDES)
            },
            onSeguirExplorando = {
                viewModel.limpiarUltimaBoleta()
                viewModel.navegarA(Screen.DASHBOARD)
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (carrito.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🛒", fontSize = 54.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Tu carrito está vacío",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Explora el catálogo de cursos y publicaciones para agregar artículos.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { viewModel.navegarA(Screen.CATALOGO) },
                            colors = ButtonDefaults.buttonColors(containerColor = MuseoDorado)
                        ) {
                            Text("Ir al Catálogo", color = MuseoAzulOscuro, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.setTabHistorial(1)
                                viewModel.navegarA(Screen.HISTORIAL_SOLICITUDES)
                            }
                        ) {
                            Text("Mis Boletas")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(carrito) { item ->
                    TarjetaItemCarrito(
                        item = item,
                        onModificar = { delta -> viewModel.modificarCantidadCarrito(item.producto.id, delta) },
                        onEliminar = { viewModel.eliminarDelCarrito(item.producto.id) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    // Envío y Dirección
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Envío y dirección de entrega",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = direccionEnvio,
                                onValueChange = { direccionEnvio = it },
                                label = { Text("Dirección de entrega") },
                                leadingIcon = { Icon(Icons.Filled.Home, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            ExposedDropdownMenuBox(
                                expanded = menuPaisExpandido,
                                onExpandedChange = { menuPaisExpandido = !menuPaisExpandido }
                            ) {
                                OutlinedTextField(
                                    value = paisEnvio,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("País de destino") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuPaisExpandido) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                ExposedDropdownMenu(
                                    expanded = menuPaisExpandido,
                                    onDismissRequest = { menuPaisExpandido = false }
                                ) {
                                    paises.forEach { p ->
                                        DropdownMenuItem(
                                            text = { Text(p) },
                                            onClick = {
                                                viewModel.setPaisEnvio(p)
                                                menuPaisExpandido = false
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            ExposedDropdownMenuBox(
                                expanded = menuTipoExpandido,
                                onExpandedChange = { menuTipoExpandido = !menuTipoExpandido }
                            ) {
                                OutlinedTextField(
                                    value = tipoEnvio,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Tipo de envío") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuTipoExpandido) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                ExposedDropdownMenu(
                                    expanded = menuTipoExpandido,
                                    onDismissRequest = { menuTipoExpandido = false }
                                ) {
                                    tipos.forEach { t ->
                                        DropdownMenuItem(
                                            text = { Text(t) },
                                            onClick = {
                                                viewModel.setTipoEnvio(t)
                                                menuTipoExpandido = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    // Método de Pago
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Método de pago",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            metodosPago.forEach { metodo ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = metodoPagoSeleccionado == metodo,
                                        onClick = { metodoPagoSeleccionado = metodo }
                                    )
                                    Text(text = metodo, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }

            // Resumen y Botón de Pago
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subtotal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(viewModel.formatearPrecio(subtotal), fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Envío estimado", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = if (costoEnvio == 0.0) "GRATIS" else viewModel.formatearPrecio(costoEnvio),
                            fontWeight = FontWeight.Bold,
                            color = if (costoEnvio == 0.0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = viewModel.formatearPrecio(total),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            viewModel.confirmarPagoYGenerarBoleta(
                                metodoPago = metodoPagoSeleccionado,
                                direccionEnvio = direccionEnvio
                            ) { exito, mensaje, _ ->
                                Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MuseoDorado),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Icon(Icons.Filled.Payment, contentDescription = null, tint = MuseoAzulOscuro)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pagar y emitir boleta",
                            color = MuseoAzulOscuro,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VistaPagoAprobadoBoleta(
    boleta: Boleta,
    onVerHistorialBoletas: () -> Unit,
    onSeguirExplorando: () -> Unit
) {
    var animado by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animado = true }
    val escala by animateFloatAsState(
        targetValue = if (animado) 1f else 0.4f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "PagoAprobadoScale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .size(88.dp)
                .scale(escala)
                .clip(CircleShape)
                .background(EstadoVerde.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(EstadoVerde),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Check, contentDescription = "Pago Aprobado", tint = Color.White, modifier = Modifier.size(40.dp))
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        AnimatedVisibility(visible = animado, enter = fadeIn() + scaleIn()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "¡Pago Aprobado!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = EstadoVerde
                )
                Text(
                    text = "Boleta electrónica generada exitosamente",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        TarjetaBoletaDetallada(boleta = boleta)

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onVerHistorialBoletas,
            colors = ButtonDefaults.buttonColors(containerColor = MuseoDorado),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = MuseoAzulOscuro)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Ver mi historial de boletas", color = MuseoAzulOscuro, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onSeguirExplorando,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Volver al inicio", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun TarjetaBoletaDetallada(boleta: Boleta) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("BOLETA ELECTRÓNICA", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = MuseoAzulOscuro)
                    Text(boleta.folio, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                }
                Surface(color = EstadoVerde.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = boleta.estadoPago,
                        color = EstadoVerde,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            FilaDatoBoleta("Orden asociada", boleta.codigoOrden)
            FilaDatoBoleta("Fecha y hora", boleta.fechaHora)
            FilaDatoBoleta("Cliente", boleta.userName)
            FilaDatoBoleta("Correo", boleta.userEmail)
            FilaDatoBoleta("Dirección", boleta.direccionEnvio)
            FilaDatoBoleta("Método de pago", boleta.metodoPago)

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            Text("Detalle de compra", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(boleta.itemsResumen, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            FilaDatoBoleta("Subtotal", "US$ ${String.format(Locale.US, "%.2f", boleta.subtotal)}")
            FilaDatoBoleta("Costo de envío", if (boleta.costoEnvio == 0.0) "GRATIS" else "US$ ${String.format(Locale.US, "%.2f", boleta.costoEnvio)}")
            FilaDatoBoleta("IVA incluido (19% ref.)", "US$ ${String.format(Locale.US, "%.2f", boleta.impuestoIva)}")

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("TOTAL PAGADO", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                Text(
                    "US$ ${String.format(Locale.US, "%.2f", boleta.total)}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun FilaDatoBoleta(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(etiqueta, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(8.dp))
        Text(valor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun TarjetaItemCarrito(
    item: ItemCarrito,
    onModificar: (Int) -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MuseoAzulOscuro),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (item.producto.esCurso) Icons.Filled.School else Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = MuseoDorado,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.producto.titulo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "US$ ${item.producto.precioUsd.toInt()} c/u",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    IconButton(onClick = { onModificar(-1) }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Filled.Remove, contentDescription = "Menos", modifier = Modifier.size(16.dp))
                    }
                    Text(
                        text = "${item.cantidad}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    IconButton(onClick = { onModificar(1) }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Filled.Add, contentDescription = "Más", modifier = Modifier.size(16.dp))
                    }
                }
            }

            IconButton(onClick = onEliminar) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
