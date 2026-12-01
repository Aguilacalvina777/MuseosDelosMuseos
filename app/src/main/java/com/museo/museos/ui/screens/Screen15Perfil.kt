package com.museo.museos.ui.screens

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.museo.museos.ui.components.AvatarUsuario
import com.museo.museos.ui.navigation.Screen
import com.museo.museos.ui.theme.EstadoVerde
import com.museo.museos.ui.theme.EstadoVerdeFondo
import com.museo.museos.ui.theme.MuseoAzulOscuro
import com.museo.museos.ui.theme.MuseoDorado
import com.museo.museos.viewmodel.MuseoViewModel
import java.io.File
import java.io.FileOutputStream

@Composable
fun Screen15Perfil(viewModel: MuseoViewModel) {
    val context = LocalContext.current
    val usuario by viewModel.usuarioActivo.collectAsState()
    val backendConectado by viewModel.backendConectado.collectAsState()
    val estadoBackend by viewModel.estadoBackend.collectAsState()
    val boletas by viewModel.boletas.collectAsState()
    val scrollState = rememberScrollState()

    var mostrarDialogoPermisos by remember { mutableStateOf(false) }
    var mostrarDialogoEditarDatos by remember { mutableStateOf(false) }
    var mostrarDialogoCambiarClave by remember { mutableStateOf(false) }
    var mostrarSelectorFoto by remember { mutableStateOf(false) }

    // Galería (103 Fuente Ejemplo)
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.actualizarAvatarUsuario(uri.toString())
            Toast.makeText(context, "Foto de perfil actualizada desde galería", Toast.LENGTH_SHORT).show()
        }
    }

    // Cámara nativa (103 Fuente Ejemplo Cámara)
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            try {
                val dir = File(context.cacheDir, "avatars").apply { mkdirs() }
                val file = File(dir, "avatar_${System.currentTimeMillis()}.png")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
                }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                viewModel.actualizarAvatarUsuario(uri.toString())
                Toast.makeText(context, "Foto capturada desde cámara", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "No se pudo guardar la foto", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val user = usuario ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Avatar interactivo con selector Cámara / Galería
        Box(contentAlignment = Alignment.BottomEnd) {
            AvatarUsuario(nombre = user.nombre, uriString = user.avatarUri, size = 86)

            IconButton(
                onClick = { mostrarSelectorFoto = true },
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MuseoDorado)
            ) {
                Icon(
                    imageVector = Icons.Filled.CameraAlt,
                    contentDescription = "Cambiar avatar",
                    tint = MuseoAzulOscuro,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = user.nombre,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = MuseoDorado.copy(alpha = 0.2f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = user.rol.titulo,
                    color = MuseoAzulOscuro,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Surface(
                color = if (backendConectado) EstadoVerdeFondo else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.clickable { viewModel.sincronizarConBackend() }
            ) {
                Text(
                    text = if (backendConectado) "Spring Boot Online" else "SQLite Local",
                    color = if (backendConectado) EstadoVerde else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = user.email,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (user.direccion.isNotBlank()) {
            Text(
                text = "${user.direccion}, ${user.ciudad}, ${user.pais}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Opciones de Perfil (con edición real de datos y clave + historial de boletas)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                OpcionPerfil(
                    icono = Icons.Filled.Edit,
                    titulo = "Editar mis datos personales",
                    valorDerecha = "Nombre, correo, dirección",
                    onClick = { mostrarDialogoEditarDatos = true }
                )
                HorizontalDivider()
                OpcionPerfil(
                    icono = Icons.Filled.Lock,
                    titulo = "Cambiar contraseña",
                    valorDerecha = "Seguridad",
                    onClick = { mostrarDialogoCambiarClave = true }
                )
                HorizontalDivider()
                OpcionPerfil(
                    icono = Icons.Filled.LocalShipping,
                    titulo = "Dirección de envío",
                    valorDerecha = user.ciudad.ifBlank { "Configurar" },
                    onClick = { mostrarDialogoEditarDatos = true }
                )
                HorizontalDivider()
                OpcionPerfil(
                    icono = Icons.Filled.ReceiptLong,
                    titulo = "Historial de boletas y pagos",
                    valorDerecha = "${boletas.size} boleta(s)",
                    onClick = {
                        viewModel.setTabHistorial(1)
                        viewModel.navegarA(Screen.HISTORIAL_SOLICITUDES)
                    }
                )
                HorizontalDivider()
                OpcionPerfil(
                    icono = Icons.Filled.CloudSync,
                    titulo = "Estado microservicios Spring Boot",
                    valorDerecha = if (backendConectado) "Activo" else "Reintentar",
                    onClick = {
                        viewModel.sincronizarConBackend()
                        Toast.makeText(context, estadoBackend, Toast.LENGTH_SHORT).show()
                    }
                )
                HorizontalDivider()
                OpcionPerfil(
                    icono = Icons.Filled.Security,
                    titulo = "Permisos de cámara y ubicación",
                    onClick = { mostrarDialogoPermisos = true }
                )
                HorizontalDivider()
                OpcionPerfil(
                    icono = Icons.Filled.Help,
                    titulo = "Ayuda y soporte",
                    onClick = { Toast.makeText(context, "Soporte: contacto@museodelosmuseos.org", Toast.LENGTH_LONG).show() }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = {
                viewModel.cerrarSesion()
                Toast.makeText(context, "Sesión finalizada", Toast.LENGTH_SHORT).show()
            },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(Icons.Filled.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Cerrar sesión o cambiar de usuario",
                fontWeight = FontWeight.Bold
            )
        }
    }

    // Selector Foto Cámara / Galería
    if (mostrarSelectorFoto) {
        AlertDialog(
            onDismissRequest = { mostrarSelectorFoto = false },
            title = { Text("Actualizar foto de perfil") },
            text = { Text("Elige cómo deseas actualizar tu fotografía:") },
            confirmButton = {
                Button(onClick = {
                    mostrarSelectorFoto = false
                    cameraLauncher.launch(null)
                }) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cámara")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                    mostrarSelectorFoto = false
                    galleryLauncher.launch("image/*")
                }) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Galería")
                }
            }
        )
    }

    // Diálogo para editar Nombre, Correo, Teléfono, País, Ciudad y Dirección
    if (mostrarDialogoEditarDatos) {
        var editNombre by remember { mutableStateOf(user.nombre) }
        var editEmail by remember { mutableStateOf(user.email) }
        var editTelefono by remember { mutableStateOf(user.telefono) }
        var editPais by remember { mutableStateOf(user.pais.ifBlank { "Chile" }) }
        var editCiudad by remember { mutableStateOf(user.ciudad) }
        var editDireccion by remember { mutableStateOf(user.direccion) }
        var errorEdicion by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { mostrarDialogoEditarDatos = false },
            title = { Text("Editar Datos Personales") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = editNombre,
                        onValueChange = { editNombre = it; errorEdicion = null },
                        label = { Text("Nombre completo") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editEmail,
                        onValueChange = { editEmail = it; errorEdicion = null },
                        label = { Text("Correo electrónico") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editTelefono,
                        onValueChange = { editTelefono = it; errorEdicion = null },
                        label = { Text("Teléfono") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editPais,
                        onValueChange = { editPais = it; errorEdicion = null },
                        label = { Text("País") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editCiudad,
                        onValueChange = { editCiudad = it; errorEdicion = null },
                        label = { Text("Ciudad") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editDireccion,
                        onValueChange = { editDireccion = it; errorEdicion = null },
                        label = { Text("Dirección de envío") },
                        singleLine = true
                    )
                    if (errorEdicion != null) {
                        Text(errorEdicion!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.actualizarDatosPerfil(
                        nombre = editNombre,
                        email = editEmail,
                        telefono = editTelefono,
                        pais = editPais,
                        ciudad = editCiudad,
                        direccion = editDireccion
                    ) { exito, msg ->
                        if (exito) {
                            mostrarDialogoEditarDatos = false
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        } else {
                            errorEdicion = msg
                        }
                    }
                }) {
                    Text("Guardar cambios")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoEditarDatos = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo para cambiar contraseña
    if (mostrarDialogoCambiarClave) {
        var claveActual by remember { mutableStateOf("") }
        var nuevaClave by remember { mutableStateOf("") }
        var confirmarClave by remember { mutableStateOf("") }
        var errorClave by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { mostrarDialogoCambiarClave = false },
            title = { Text("Cambiar Contraseña") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = claveActual,
                        onValueChange = { claveActual = it; errorClave = null },
                        label = { Text("Contraseña actual") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = nuevaClave,
                        onValueChange = { nuevaClave = it; errorClave = null },
                        label = { Text("Nueva contraseña (mín. 6)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = confirmarClave,
                        onValueChange = { confirmarClave = it; errorClave = null },
                        label = { Text("Confirmar nueva contraseña") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                    if (errorClave != null) {
                        Text(errorClave!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.cambiarContrasena(claveActual, nuevaClave, confirmarClave) { exito, msg ->
                        if (exito) {
                            mostrarDialogoCambiarClave = false
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        } else {
                            errorClave = msg
                        }
                    }
                }) {
                    Text("Actualizar clave")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoCambiarClave = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (mostrarDialogoPermisos) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoPermisos = false },
            title = { Text("Estado de Permisos de la App") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Ubicación GPS: Habilitado para mapas OpenStreetMap.")
                    Text("• Cámara y Galería: Habilitado para lector QR y fotos de avatar.")
                    Text("• Almacenamiento y Red: Caché SQLite + Microservicios Spring Boot.")
                }
            },
            confirmButton = {
                Button(onClick = { mostrarDialogoPermisos = false }) {
                    Text("Aceptar")
                }
            }
        )
    }
}

@Composable
fun OpcionPerfil(
    icono: ImageVector,
    titulo: String,
    valorDerecha: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = MuseoAzulOscuro,
            modifier = Modifier.size(22.dp)
        )

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = titulo,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )

        if (valorDerecha != null) {
            Text(
                text = valorDerecha,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(6.dp))
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(18.dp)
        )
    }
}
