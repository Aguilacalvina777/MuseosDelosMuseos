package com.museo.museos.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.museo.museos.data.model.Museo
import com.museo.museos.ui.components.RatingEstrellas
import com.museo.museos.ui.theme.MuseoAzulOscuro
import com.museo.museos.ui.theme.MuseoDorado
import com.museo.museos.viewmodel.MuseoViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@Composable
fun Screen5Mapa(viewModel: MuseoViewModel) {
    val context = LocalContext.current
    val museos by viewModel.museos.collectAsState()
    val filtroPais by viewModel.filtroPaisMapa.collectAsState()
    var museoSeleccionadoEnMapa by remember { mutableStateOf<Museo?>(null) }
    var mapViewInstance by remember { mutableStateOf<MapView?>(null) }

    val paises = listOf("Todos", "Colombia", "México", "España", "Perú", "Chile", "Argentina")
    val museosFiltrados = if (filtroPais == "Todos") museos else museos.filter { it.pais.equals(filtroPais, ignoreCase = true) }

    // Seleccionar el primero por defecto para la tarjeta flotante
    LaunchedEffect(museosFiltrados) {
        if (museoSeleccionadoEnMapa == null || !museosFiltrados.contains(museoSeleccionadoEnMapa)) {
            museoSeleccionadoEnMapa = museosFiltrados.firstOrNull()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Mapa interactivo de OpenStreetMap
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                Configuration.getInstance().load(
                    ctx,
                    ctx.getSharedPreferences("${ctx.packageName}_preferences", Context.MODE_PRIVATE)
                )
                Configuration.getInstance().userAgentValue = ctx.packageName

                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(4.2)
                    // Centro en Iberoamérica (Bogotá / Centroamérica / Caribe)
                    controller.setCenter(GeoPoint(4.5955, -74.0754))
                    mapViewInstance = this
                }
            },
            update = { mapView ->
                mapView.overlays.clear()
                museosFiltrados.forEach { museo ->
                    val marker = Marker(mapView).apply {
                        position = GeoPoint(museo.latitud, museo.longitud)
                        title = museo.nombre
                        snippet = "${museo.ciudad}, ${museo.pais}"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        setOnMarkerClickListener { _, _ ->
                            museoSeleccionadoEnMapa = museo
                            mapView.controller.animateTo(GeoPoint(museo.latitud, museo.longitud))
                            true
                        }
                    }
                    mapView.overlays.add(marker)
                }
                mapView.invalidate()
            }
        )

        // Barra superior de Filtros de País
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, start = 12.dp, end = 12.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(paises) { pais ->
                val seleccionado = filtroPais == pais
                FilterChip(
                    selected = seleccionado,
                    onClick = {
                        viewModel.setFiltroPaisMapa(pais)
                        val primero = if (pais == "Todos") museos.firstOrNull() else museos.firstOrNull { it.pais.equals(pais, ignoreCase = true) }
                        if (primero != null) {
                            museoSeleccionadoEnMapa = primero
                            mapViewInstance?.controller?.animateTo(GeoPoint(primero.latitud, primero.longitud))
                        }
                    },
                    label = { Text(pais, fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MuseoAzulOscuro,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        // Botones de Zoom y Ubicación en el lateral derecho
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FloatingActionButton(
                onClick = { mapViewInstance?.controller?.zoomIn() },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MuseoAzulOscuro,
                modifier = Modifier.size(46.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Acercar")
            }

            FloatingActionButton(
                onClick = { mapViewInstance?.controller?.zoomOut() },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MuseoAzulOscuro,
                modifier = Modifier.size(46.dp)
            ) {
                Icon(Icons.Filled.Remove, contentDescription = "Alejar")
            }

            FloatingActionButton(
                onClick = {
                    // Centrar en ubicación por defecto (Santiago / Bogotá)
                    mapViewInstance?.controller?.animateTo(GeoPoint(4.5955, -74.0754))
                },
                containerColor = MuseoDorado,
                contentColor = MuseoAzulOscuro,
                modifier = Modifier.size(46.dp)
            ) {
                Icon(Icons.Filled.MyLocation, contentDescription = "Mi ubicación")
            }
        }

        // Tarjeta flotante inferior del Museo seleccionado (según diseño PDF página 3)
        museoSeleccionadoEnMapa?.let { museo ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
                    .align(Alignment.BottomCenter)
                    .clickable { viewModel.seleccionarMuseo(museo) },
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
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
                            .size(68.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MuseoAzulOscuro),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🏛️", fontSize = 32.sp)
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = museo.nombre,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${museo.ciudad}, ${museo.pais}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = museo.categoria,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Surface(
                                color = MuseoDorado.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "Virtual",
                                    fontSize = 11.sp,
                                    color = MuseoAzulOscuro,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        RatingEstrellas(rating = museo.rating, resenasCount = museo.resenasCount)
                    }

                    IconButton(
                        onClick = { viewModel.seleccionarMuseo(museo) },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Ver detalle",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
