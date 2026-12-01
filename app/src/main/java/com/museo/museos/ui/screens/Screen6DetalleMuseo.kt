package com.museo.museos.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.OpenInNew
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
import com.museo.museos.data.model.Rol
import com.museo.museos.ui.components.RatingEstrellas
import com.museo.museos.ui.theme.MuseoAzulOscuro
import com.museo.museos.ui.theme.MuseoDorado
import com.museo.museos.viewmodel.MuseoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Screen6DetalleMuseo(viewModel: MuseoViewModel) {
    val context = LocalContext.current
    val museo by viewModel.museoSeleccionado.collectAsState()
    val usuario by viewModel.usuarioActivo.collectAsState()
    val scrollState = rememberScrollState()

    var mostrarDialogoEdicion by remember { mutableStateOf(false) }

    if (museo == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No se ha seleccionado ningún museo.")
        }
        return
    }

    val m = museo!!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
    ) {
        // Banner principal del Museo
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(MuseoAzulOscuro)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AccountBalance,
                    contentDescription = null,
                    tint = MuseoDorado,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = m.pais,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            // Botón flotante de favoritos en la esquina superior derecha
            IconButton(
                onClick = {
                    viewModel.toggleFavorito(m)
                    val texto = if (m.esFavorito) "Removido de favoritos" else "Guardado en tus favoritos"
                    Toast.makeText(context, texto, Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.9f))
            ) {
                Icon(
                    imageVector = if (m.esFavorito) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favorito",
                    tint = if (m.esFavorito) Color.Red else Color.Gray
                )
            }
        }

        // Información detallada
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = m.nombre,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${m.ciudad}, ${m.pais}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Etiquetas y Rating
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = {},
                        label = { Text(m.categoria) }
                    )
                    AssistChip(
                        onClick = {},
                        label = { Text("Virtual") },
                        colors = AssistChipDefaults.assistChipColors(containerColor = MuseoDorado.copy(alpha = 0.15f))
                    )
                }

                RatingEstrellas(rating = m.rating, resenasCount = m.resenasCount)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Descripción",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = m.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Botón: Ver proyecto virtual (Abre enlace externo)
            Button(
                onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(m.recorridoVirtualUrl))
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "No fue posible abrir el navegador.", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MuseoDorado),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Outlined.OpenInNew, contentDescription = null, tint = MuseoAzulOscuro)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Ver proyecto virtual",
                    color = MuseoAzulOscuro,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Botón: Guardar en favoritos
            OutlinedButton(
                onClick = {
                    viewModel.toggleFavorito(m)
                    val texto = if (m.esFavorito) "Removido de favoritos" else "Guardado en tus favoritos"
                    Toast.makeText(context, texto, Toast.LENGTH_SHORT).show()
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(
                    imageVector = if (m.esFavorito) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = null,
                    tint = if (m.esFavorito) Color.Red else MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (m.esFavorito) "Quitar de favoritos" else "Guardar en favoritos",
                    fontWeight = FontWeight.Bold
                )
            }

            // Opciones especiales para Investigador o Administrador
            if (usuario?.rol == Rol.INVESTIGADOR || usuario?.rol == Rol.ADMINISTRADOR) {
                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Gestión Museológica (${usuario?.rol?.titulo})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { mostrarDialogoEdicion = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Editar ficha museológica")
                }
            }
        }
    }

    // Diálogo para editar ficha museológica (para Investigador/Admin)
    if (mostrarDialogoEdicion) {
        var editNombre by remember { mutableStateOf(m.nombre) }
        var editDescripcion by remember { mutableStateOf(m.descripcion) }
        var editUrl by remember { mutableStateOf(m.recorridoVirtualUrl) }

        AlertDialog(
            onDismissRequest = { mostrarDialogoEdicion = false },
            title = { Text("Editar Ficha Museológica") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editNombre,
                        onValueChange = { editNombre = it },
                        label = { Text("Nombre del museo") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editUrl,
                        onValueChange = { editUrl = it },
                        label = { Text("URL Recorrido Virtual") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editDescripcion,
                        onValueChange = { editDescripcion = it },
                        label = { Text("Descripción") },
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val modificado = m.copy(
                        nombre = editNombre,
                        descripcion = editDescripcion,
                        recorridoVirtualUrl = editUrl
                    )
                    viewModel.guardarEdicionMuseo(modificado)
                    mostrarDialogoEdicion = false
                    Toast.makeText(context, "Ficha actualizada con éxito", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoEdicion = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
