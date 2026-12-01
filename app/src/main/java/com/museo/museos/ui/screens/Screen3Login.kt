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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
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
import com.museo.museos.data.model.Rol
import com.museo.museos.ui.navigation.Screen
import com.museo.museos.ui.theme.MuseoAzulOscuro
import com.museo.museos.ui.theme.MuseoDorado
import com.museo.museos.viewmodel.MuseoViewModel

@Composable
fun Screen3Login(viewModel: MuseoViewModel) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var rolSeleccionado by remember { mutableStateOf(Rol.CLIENTE) }
    var email by remember { mutableStateOf("maria@email.com") }
    var password by remember { mutableStateOf("cliente123") }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    // Sincronizar credenciales de prueba al cambiar de rol en las tarjetas
    fun seleccionarRol(rol: Rol) {
        rolSeleccionado = rol
        when (rol) {
            Rol.ADMINISTRADOR -> {
                email = "admin@museo.org"
                password = "admin123"
            }
            Rol.INVESTIGADOR -> {
                email = "investigador@museo.org"
                password = "inves123"
            }
            Rol.CLIENTE -> {
                email = "maria@email.com"
                password = "cliente123"
            }
        }
        mensajeError = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(MuseoDorado.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.AccountBalance,
                contentDescription = null,
                tint = MuseoAzulOscuro,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Iniciar sesión",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "Selecciona tu tipo de cuenta",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 3 Tarjetas de selección de rol (según diseño PDF página 2)
        TarjetaRol(
            rol = Rol.ADMINISTRADOR,
            icono = Icons.Filled.Shield,
            seleccionado = rolSeleccionado == Rol.ADMINISTRADOR,
            onClick = { seleccionarRol(Rol.ADMINISTRADOR) }
        )

        Spacer(modifier = Modifier.height(10.dp))

        TarjetaRol(
            rol = Rol.INVESTIGADOR,
            icono = Icons.Filled.Biotech,
            seleccionado = rolSeleccionado == Rol.INVESTIGADOR,
            onClick = { seleccionarRol(Rol.INVESTIGADOR) }
        )

        Spacer(modifier = Modifier.height(10.dp))

        TarjetaRol(
            rol = Rol.CLIENTE,
            icono = Icons.Filled.Person,
            seleccionado = rolSeleccionado == Rol.CLIENTE,
            onClick = { seleccionarRol(Rol.CLIENTE) }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Formulario de credenciales
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                mensajeError = null
            },
            label = { Text("Correo electrónico") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                mensajeError = null
            },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        if (mensajeError != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = mensajeError!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = {
                Toast.makeText(context, "Para pruebas académicas use: admin123, inves123 o cliente123", Toast.LENGTH_LONG).show()
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("¿Olvidaste tu contraseña?", style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Botón Iniciar sesión
        Button(
            onClick = {
                viewModel.login(email, password) { exito, mensaje ->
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
                text = "Iniciar sesión",
                color = MuseoAzulOscuro,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = { viewModel.navegarA(Screen.REGISTRO) }) {
            Text(
                text = "¿No tienes cuenta? Regístrate aquí",
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun TarjetaRol(
    rol: Rol,
    icono: ImageVector,
    seleccionado: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                width = if (seleccionado) 2.dp else 1.dp,
                color = if (seleccionado) MuseoDorado else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (seleccionado) MuseoDorado.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (seleccionado) MuseoDorado else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = if (seleccionado) MuseoAzulOscuro else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = rol.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = rol.descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = if (seleccionado) MuseoDorado else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
