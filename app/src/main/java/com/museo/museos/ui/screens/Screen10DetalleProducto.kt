package com.museo.museos.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.School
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
import com.museo.museos.ui.components.RatingEstrellas
import com.museo.museos.ui.navigation.Screen
import com.museo.museos.ui.theme.EstadoVerde
import com.museo.museos.ui.theme.MuseoAzulOscuro
import com.museo.museos.ui.theme.MuseoDorado
import com.museo.museos.viewmodel.MuseoViewModel

@Composable
fun Screen10DetalleProducto(viewModel: MuseoViewModel) {
    val context = LocalContext.current
    val producto by viewModel.productoSeleccionado.collectAsState()
    val scrollState = rememberScrollState()
    var cantidad by remember { mutableStateOf(1) }

    if (producto == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No se ha seleccionado ningún producto.")
        }
        return
    }

    val p = producto!!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(bottom = 24.dp)
    ) {
        // Banner de Imagen
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(MuseoAzulOscuro),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (p.esCurso) Icons.Filled.School else Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = null,
                tint = MuseoDorado,
                modifier = Modifier.size(72.dp)
            )

            Surface(
                color = Color.Black.copy(alpha = 0.5f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Text(
                    text = p.categoria,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = p.titulo,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "US$ ${p.precioUsd.toInt()}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(EstadoVerde)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (p.stock > 0) "En stock (${p.stock} disp.)" else "Agotado",
                        color = EstadoVerde,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            RatingEstrellas(rating = p.rating, resenasCount = 19)

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Descripción",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = p.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Selector de Cantidad
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cantidad",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    IconButton(
                        onClick = { if (cantidad > 1) cantidad-- },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = "Menos")
                    }

                    Text(
                        text = "$cantidad",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    IconButton(
                        onClick = { if (cantidad < p.stock) cantidad++ },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Más")
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Botón Agregar al carrito
            Button(
                onClick = {
                    viewModel.agregarAlCarrito(p, cantidad)
                    Toast.makeText(context, "¡$cantidad x ${p.titulo} agregado al carrito!", Toast.LENGTH_SHORT).show()
                    viewModel.navegarA(Screen.CARRITO_ENVIO)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MuseoDorado),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.Filled.AddShoppingCart, contentDescription = null, tint = MuseoAzulOscuro)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Agregar al carrito",
                    color = MuseoAzulOscuro,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}
