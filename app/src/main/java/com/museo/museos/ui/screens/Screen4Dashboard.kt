package com.museo.museos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.museo.museos.data.model.Museo
import com.museo.museos.data.model.ObraExterna
import com.museo.museos.data.model.Rol
import com.museo.museos.ui.components.AvatarUsuario
import com.museo.museos.ui.components.RatingEstrellas
import com.museo.museos.ui.navigation.Screen
import com.museo.museos.ui.theme.MuseoAzulOscuro
import com.museo.museos.ui.theme.MuseoDorado
import com.museo.museos.viewmodel.MuseoViewModel

@Composable
fun Screen4Dashboard(viewModel: MuseoViewModel) {
    val usuario by viewModel.usuarioActivo.collectAsState()
    val museos by viewModel.museos.collectAsState()
    val notificaciones by viewModel.notificaciones.collectAsState()
    val solicitudes by viewModel.solicitudes.collectAsState()
    val obrasExternas by viewModel.obrasExternas.collectAsState()
    val cargandoObras by viewModel.cargandoObrasExternas.collectAsState()
    val errorObras by viewModel.errorObrasExternas.collectAsState()
    val backendConectado by viewModel.backendConectado.collectAsState()
    val scrollState = rememberScrollState()

    val noLeidas = notificaciones.count { !it.leida }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(bottom = 24.dp)
    ) {
        // Encabezado con Saludo, Estado Spring Boot y Perfil
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MuseoAzulOscuro)
                .padding(horizontal = 20.dp, vertical = 22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "¡Hola, ${usuario?.nombre?.split(" ")?.firstOrNull() ?: "Visitante"}!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Sigamos explorando el conocimiento del mundo",
                        fontSize = 13.sp,
                        color = Color(0xFFCBD5E1)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = if (backendConectado) Color(0xFF10B981).copy(alpha = 0.25f) else Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.clickable { viewModel.sincronizarConBackend() }
                    ) {
                        Text(
                            text = if (backendConectado) "● Spring Boot :8080 conectado" else "○ Modo Offline (SQLite)",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.navegarA(Screen.NOTIFICACIONES) }) {
                        if (noLeidas > 0) {
                            BadgedBox(badge = { Badge { Text("$noLeidas") } }) {
                                Icon(Icons.Filled.Notifications, contentDescription = "Notificaciones", tint = Color.White)
                            }
                        } else {
                            Icon(Icons.Filled.Notifications, contentDescription = "Notificaciones", tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(modifier = Modifier.clickable { viewModel.navegarA(Screen.PERFIL) }) {
                        AvatarUsuario(
                            nombre = usuario?.nombre ?: "Usuario",
                            uriString = usuario?.avatarUri ?: "",
                            size = 42
                        )
                    }
                }
            }
        }

        // Fila de accesos rápidos circulares
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            BotonCircularAcceso(icono = Icons.Filled.Map, etiqueta = "Mapa") {
                viewModel.navegarA(Screen.MAPA)
            }
            BotonCircularAcceso(icono = Icons.AutoMirrored.Filled.MenuBook, etiqueta = "Catálogo") {
                viewModel.navegarA(Screen.CATALOGO)
            }
            BotonCircularAcceso(icono = Icons.Filled.QrCodeScanner, etiqueta = "QR") {
                viewModel.navegarA(Screen.ESCANER_QR)
            }
            BotonCircularAcceso(icono = Icons.Filled.Favorite, etiqueta = "Favoritos") {
                viewModel.navegarA(Screen.FAVORITOS)
            }
            BotonCircularAcceso(icono = Icons.Filled.ReceiptLong, etiqueta = "Boletas") {
                viewModel.setTabHistorial(1)
                viewModel.navegarA(Screen.HISTORIAL_SOLICITUDES)
            }
        }

        // Tarjeta Administrador
        if (usuario?.rol == Rol.ADMINISTRADOR) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Panel Administrativo: Pedidos y Boletas",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        val pendientes = solicitudes.count { it.estado == "Pendiente" }
                        Text(
                            text = "$pendientes pendientes • Filtra boletas por usuario.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Button(
                        onClick = {
                            viewModel.setTabHistorial(1)
                            viewModel.navegarA(Screen.HISTORIAL_SOLICITUDES)
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Boletas", fontSize = 12.sp)
                    }
                }
            }
        }

        // Tarjeta Investigador
        if (usuario?.rol == Rol.INVESTIGADOR) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Biotech, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Investigación Museológica",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Explora el mapa y actualiza fichas con códigos QR.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Button(
                        onClick = { viewModel.navegarA(Screen.MAPA) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Explorar", fontSize = 12.sp)
                    }
                }
            }
        }

        // Sección "Explora"
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = "Explora",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TarjetaExplora(
                    icono = Icons.Filled.School,
                    titulo = "Cursos",
                    subtitulo = "Aprende con expertos",
                    modifier = Modifier.weight(1f)
                ) {
                    viewModel.setFiltroCategoriaCatalogo("Cursos")
                    viewModel.navegarA(Screen.CATALOGO)
                }
                TarjetaExplora(
                    icono = Icons.Filled.ShoppingBag,
                    titulo = "Productos",
                    subtitulo = "Libros y más",
                    modifier = Modifier.weight(1f)
                ) {
                    viewModel.setFiltroCategoriaCatalogo("Todos")
                    viewModel.navegarA(Screen.CATALOGO)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TarjetaExplora(
                    icono = Icons.Filled.AccountBalance,
                    titulo = "Museos virtuales",
                    subtitulo = "Recorre Iberoamérica",
                    modifier = Modifier.weight(1f)
                ) {
                    viewModel.navegarA(Screen.MAPA)
                }
                TarjetaExplora(
                    icono = Icons.Filled.Event,
                    titulo = "Novedades",
                    subtitulo = "Exposiciones y eventos",
                    modifier = Modifier.weight(1f)
                ) {
                    viewModel.navegarA(Screen.NOTIFICACIONES)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Destacados locales
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Destacados",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Patrimonio que nos une",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TextButton(onClick = { viewModel.navegarA(Screen.MAPA) }) {
                Text("Ver todos", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(museos) { museo ->
                TarjetaMuseoDestacado(museo = museo) {
                    viewModel.seleccionarMuseo(museo)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Sección EV3: Consumo de API Externa (Art Institute of Chicago)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Colección Internacional (API)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Art Institute of Chicago • Retrofit REST",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { viewModel.cargarObrasExternas() }) {
                Icon(Icons.Filled.Refresh, contentDescription = "Recargar API externa")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when {
            cargandoObras -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            errorObras != null -> {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Sin conexión a la API externa",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { viewModel.cargarObrasExternas() }) {
                            Text("Reintentar", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            else -> {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(obrasExternas) { obra ->
                        TarjetaObraExterna(obra = obra)
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaObraExterna(obra: ObraExterna) {
    Card(
        modifier = Modifier.width(210.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(
                color = MuseoDorado.copy(alpha = 0.2f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = obra.artworkType ?: "Obra",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MuseoAzulOscuro,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = obra.title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = obra.artistDisplay ?: "Autor desconocido",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${obra.placeOfOrigin ?: "Global"} • ${obra.dateDisplay ?: "S/F"}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun BotonCircularAcceso(icono: ImageVector, etiqueta: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icono,
                contentDescription = etiqueta,
                tint = MuseoAzulOscuro,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = etiqueta,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun TarjetaExplora(
    icono: ImageVector,
    titulo: String,
    subtitulo: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(96.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = MuseoAzulOscuro,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = titulo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = subtitulo,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun TarjetaMuseoDestacado(museo: Museo, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(220.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(MuseoAzulOscuro),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AccountBalance,
                    contentDescription = null,
                    tint = MuseoDorado,
                    modifier = Modifier.size(48.dp)
                )
                Surface(
                    color = Color.Black.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = museo.pais,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = museo.nombre,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${museo.ciudad}, ${museo.pais}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(6.dp))
                RatingEstrellas(rating = museo.rating, resenasCount = museo.resenasCount)
            }
        }
    }
}
