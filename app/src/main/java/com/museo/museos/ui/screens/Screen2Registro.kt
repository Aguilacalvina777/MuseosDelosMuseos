package com.museo.museos.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.museo.museos.data.model.Rol
import com.museo.museos.ui.navigation.Screen
import com.museo.museos.ui.theme.MuseoAzulOscuro
import com.museo.museos.ui.theme.MuseoDorado
import com.museo.museos.viewmodel.MuseoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Screen2Registro(viewModel: MuseoViewModel) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var pais by remember { mutableStateOf("Chile") }
    var ciudad by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }
    var mostrarPassword by remember { mutableStateOf(false) }
    var rolSeleccionado by remember { mutableStateOf(Rol.CLIENTE) }
    var avatarSeleccionado by remember { mutableStateOf("avatar1") }
    var aceptaTerminos by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf<String?>(null) }
    var menuPaisExpandido by remember { mutableStateOf(false) }

    val paises = listOf("Chile", "Colombia", "México", "España", "Perú", "Argentina")
    val avatares = listOf("avatar1" to "👩‍💼", "avatar2" to "👨‍🎓", "avatar3" to "👩‍🎨", "avatar4" to "🏛️")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MuseoDorado.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.AccountBalance,
                contentDescription = null,
                tint = MuseoAzulOscuro,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Crear tu cuenta",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "Completa tus datos para explorar, comprar y recibir boletas",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Nombre completo
        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it; mensajeError = null },
            label = { Text("Nombre completo *") },
            placeholder = { Text("Ej. María Fernanda López") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
            isError = nombre.isNotEmpty() && nombre.trim().length < 3,
            supportingText = if (nombre.isNotEmpty() && nombre.trim().length < 3) {
                { Text("Mínimo 3 caracteres") }
            } else null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Correo electrónico
        OutlinedTextField(
            value = email,
            onValueChange = { email = it; mensajeError = null },
            label = { Text("Correo electrónico *") },
            placeholder = { Text("usuario@email.com") },
            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = email.isNotEmpty() && (!email.contains("@") || !email.contains(".")),
            supportingText = if (email.isNotEmpty() && (!email.contains("@") || !email.contains("."))) {
                { Text("Ingresa un correo electrónico válido") }
            } else null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Teléfono
        OutlinedTextField(
            value = telefono,
            onValueChange = { telefono = it; mensajeError = null },
            label = { Text("Teléfono de contacto *") },
            placeholder = { Text("+56 9 1234 5678") },
            leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // País y Ciudad en fila
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExposedDropdownMenuBox(
                expanded = menuPaisExpandido,
                onExpandedChange = { menuPaisExpandido = !menuPaisExpandido },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = pais,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("País *") },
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
                                pais = p
                                menuPaisExpandido = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = ciudad,
                onValueChange = { ciudad = it; mensajeError = null },
                label = { Text("Ciudad *") },
                placeholder = { Text("Santiago") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Dirección de envío / domicilio
        OutlinedTextField(
            value = direccion,
            onValueChange = { direccion = it; mensajeError = null },
            label = { Text("Dirección de domicilio / envío *") },
            placeholder = { Text("Av. Providencia 1234, Depto 502") },
            leadingIcon = { Icon(Icons.Filled.Home, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Contraseña
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; mensajeError = null },
            label = { Text("Contraseña (mín. 6 caracteres) *") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { mostrarPassword = !mostrarPassword }) {
                    Icon(
                        imageVector = if (mostrarPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = "Mostrar contraseña"
                    )
                }
            },
            visualTransformation = if (mostrarPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = password.isNotEmpty() && password.length < 6,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Confirmar contraseña
        OutlinedTextField(
            value = confirmarPassword,
            onValueChange = { confirmarPassword = it; mensajeError = null },
            label = { Text("Confirmar contraseña *") },
            leadingIcon = { Icon(Icons.Filled.LockReset, contentDescription = null) },
            visualTransformation = if (mostrarPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = confirmarPassword.isNotEmpty() && confirmarPassword != password,
            supportingText = if (confirmarPassword.isNotEmpty() && confirmarPassword != password) {
                { Text("Las contraseñas no coinciden") }
            } else null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Tipo de perfil a registrar
        Text(
            text = "Tipo de perfil",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf(Rol.CLIENTE, Rol.INVESTIGADOR).forEach { rol ->
                val sel = rolSeleccionado == rol
                FilterChip(
                    selected = sel,
                    onClick = { rolSeleccionado = rol },
                    label = { Text(rol.titulo, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal) },
                    leadingIcon = {
                        Icon(
                            imageVector = if (rol == Rol.CLIENTE) Icons.Filled.Person else Icons.Filled.Biotech,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Selector de avatar
        Text(
            text = "Selecciona un avatar o ícono",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            avatares.forEach { (clave, emoji) ->
                val seleccionado = avatarSeleccionado == clave
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(if (seleccionado) MuseoDorado.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surfaceVariant)
                        .border(
                            width = if (seleccionado) 2.dp else 1.dp,
                            color = if (seleccionado) MuseoDorado else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable { avatarSeleccionado = clave },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 24.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Términos y condiciones
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { aceptaTerminos = !aceptaTerminos },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = aceptaTerminos,
                onCheckedChange = { aceptaTerminos = it; mensajeError = null }
            )
            Text(
                text = "Acepto los términos de uso y política de privacidad de Museo de los Museos.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (mensajeError != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = mensajeError!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Botón Registrarme
        Button(
            onClick = {
                viewModel.registrarCompleto(
                    nombre = nombre,
                    email = email,
                    telefono = telefono,
                    pais = pais,
                    ciudad = ciudad,
                    direccion = direccion,
                    pass = password,
                    confirmPass = confirmarPassword,
                    rol = rolSeleccionado,
                    avatarUri = avatarSeleccionado,
                    aceptaTerminos = aceptaTerminos
                ) { exito, mensaje ->
                    if (exito) {
                        Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                    } else {
                        mensajeError = mensaje
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = MuseoDorado),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = "Crear cuenta",
                color = MuseoAzulOscuro,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = { viewModel.navegarA(Screen.LOGIN) }) {
            Text(
                text = "¿Ya tienes cuenta? Inicia sesión",
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Accesos rápidos académicos
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Perfiles de prueba académica:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = { viewModel.loginRapido(Rol.ADMINISTRADOR) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Admin", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { viewModel.loginRapido(Rol.INVESTIGADOR) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Investigador", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { viewModel.loginRapido(Rol.CLIENTE) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Cliente", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
