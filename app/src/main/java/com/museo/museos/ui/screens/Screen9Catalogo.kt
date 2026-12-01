package com.museo.museos.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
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
import com.museo.museos.data.model.Producto
import com.museo.museos.ui.components.RatingEstrellas
import com.museo.museos.ui.theme.MuseoAzulOscuro
import com.museo.museos.ui.theme.MuseoDorado
import com.museo.museos.viewmodel.MuseoViewModel

@Composable
fun Screen9Catalogo(viewModel: MuseoViewModel) {
    val context = LocalContext.current
    val productos by viewModel.productos.collectAsState()
    val filtroCategoria by viewModel.filtroCategoriaCatalogo.collectAsState()
    val busqueda by viewModel.busquedaCatalogo.collectAsState()
    val monedaSeleccionada by viewModel.monedaSeleccionada.collectAsState()

    val categorias = listOf("Todos", "Cursos", "Libros", "Materiales")
    val monedas = listOf("USD", "CLP", "COP", "MXN", "EUR", "PEN", "ARS")

    val productosFiltrados = productos.filter { prod ->
        val coincideCat = if (filtroCategoria == "Todos") true else prod.categoria.equals(filtroCategoria, ignoreCase = true)
        val coincideTexto = prod.titulo.contains(busqueda, ignoreCase = true) || prod.descripcion.contains(busqueda, ignoreCase = true)
        coincideCat && coincideTexto
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Barra de búsqueda
            OutlinedTextField(
                value = busqueda,
                onValueChange = { viewModel.setBusquedaCatalogo(it) },
                placeholder = { Text("Buscar productos, cursos...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Buscar") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Selector de Divisa (API externa ExchangeRate)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    Icon(
                        imageVector = Icons.Filled.CurrencyExchange,
                        contentDescription = "Divisa",
                        tint = MuseoAzulOscuro,
                        modifier = Modifier.size(18.dp)
                    )
                }
                items(monedas) { mon ->
                    val sel = monedaSeleccionada == mon
                    FilterChip(
                        selected = sel,
                        onClick = { viewModel.setMonedaSeleccionada(mon) },
                        label = { Text(mon, fontSize = 11.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Chips de Categorías
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categorias) { cat ->
                    val seleccionado = filtroCategoria == cat
                    FilterChip(
                        selected = seleccionado,
                        onClick = { viewModel.setFiltroCategoriaCatalogo(cat) },
                        label = { Text(cat, fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MuseoAzulOscuro,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 80.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(productosFiltrados) { producto ->
                    TarjetaProductoGrid(
                        producto = producto,
                        precioFormateado = viewModel.formatearPrecio(producto.precioUsd),
                        onAbrir = { viewModel.seleccionarProducto(producto) },
                        onAgregarCarrito = {
                            viewModel.agregarAlCarrito(producto)
                            Toast.makeText(context, "${producto.titulo} agregado al carrito", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TarjetaProductoGrid(
    producto: Producto,
    precioFormateado: String,
    onAbrir: () -> Unit,
    onAgregarCarrito: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAbrir() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(MuseoAzulOscuro),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (producto.esCurso) Icons.Filled.School else Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = MuseoDorado,
                    modifier = Modifier.size(44.dp)
                )

                Surface(
                    color = Color.Black.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = producto.categoria,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = producto.titulo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                RatingEstrellas(rating = producto.rating)

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = precioFormateado,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    IconButton(
                        onClick = onAgregarCarrito,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MuseoDorado.copy(alpha = 0.2f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddShoppingCart,
                            contentDescription = "Agregar",
                            tint = MuseoAzulOscuro,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
