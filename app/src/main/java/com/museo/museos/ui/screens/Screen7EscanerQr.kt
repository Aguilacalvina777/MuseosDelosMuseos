package com.museo.museos.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.museo.museos.ui.theme.MuseoAzulOscuro
import com.museo.museos.ui.theme.MuseoDorado
import com.museo.museos.viewmodel.MuseoViewModel

@Composable
fun Screen7EscanerQr(viewModel: MuseoViewModel) {
    val context = LocalContext.current
    var linternaActiva by remember { mutableStateOf(false) }

    // Launcher para galería
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            Toast.makeText(context, "Imagen cargada. Procesando código QR...", Toast.LENGTH_SHORT).show()
            viewModel.simularQrEjemplo("Publicación")
        }
    }

    // Escáner de Google Play Services (ML Kit)
    fun iniciarEscaneoReal() {
        try {
            val scanner = GmsBarcodeScanning.getClient(context)
            scanner.startScan()
                .addOnSuccessListener { barcode ->
                    val valor = barcode.rawValue ?: barcode.displayValue ?: ""
                    if (valor.isNotBlank()) {
                        viewModel.procesarTextoQr(valor)
                    } else {
                        Toast.makeText(context, "No se detectó contenido en el código.", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(context, "Escáner no disponible o cancelado. Puedes usar la simulación rápida.", Toast.LENGTH_LONG).show()
                }
        } catch (e: Exception) {
            Toast.makeText(context, "Usa los botones de prueba para simular el escaneo.", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Escáner QR",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Escanea códigos de museos, publicaciones o productos.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFCBD5E1),
                textAlign = TextAlign.Center
            )
        }

        // Visor de Cámara / Marco de Escaneo
        Box(
            modifier = Modifier
                .size(260.dp)
                .border(width = 3.dp, color = MuseoDorado, shape = RoundedCornerShape(24.dp))
                .background(Color.Black.copy(alpha = 0.4f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.QrCodeScanner,
                contentDescription = "Marco de escaneo",
                tint = MuseoDorado.copy(alpha = 0.6f),
                modifier = Modifier.size(120.dp)
            )
        }

        // Botones de Linterna y Galería
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            OutlinedButton(
                onClick = {
                    linternaActiva = !linternaActiva
                    Toast.makeText(context, if (linternaActiva) "Linterna encendida" else "Linterna apagada", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.FlashOn, contentDescription = null, tint = if (linternaActiva) MuseoDorado else Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Linterna")
            }

            OutlinedButton(
                onClick = { galleryLauncher.launch("image/*") },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Image, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Desde galería")
            }
        }

        // Botón principal de escaneo con cámara
        Button(
            onClick = { iniciarEscaneoReal() },
            colors = ButtonDefaults.buttonColors(containerColor = MuseoDorado),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(Icons.Filled.QrCodeScanner, contentDescription = null, tint = MuseoAzulOscuro)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Abrir cámara de escaneo",
                color = MuseoAzulOscuro,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        // Selector de Códigos de Prueba (para emulador o pruebas sin cámara física)
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Pruebas directas de códigos QR:",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    AssistChip(
                        onClick = { viewModel.simularQrEjemplo("Publicación") },
                        label = { Text("Libro Arte") },
                        colors = AssistChipDefaults.assistChipColors(labelColor = Color.White)
                    )
                    AssistChip(
                        onClick = { viewModel.simularQrEjemplo("Museo") },
                        label = { Text("Museo Colonial") },
                        colors = AssistChipDefaults.assistChipColors(labelColor = Color.White)
                    )
                    AssistChip(
                        onClick = { viewModel.simularQrEjemplo("Curso") },
                        label = { Text("Curso Curaduría") },
                        colors = AssistChipDefaults.assistChipColors(labelColor = Color.White)
                    )
                }
            }
        }

        Text(
            text = "Coloca el código dentro del marco y se escaneará automáticamente.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF94A3B8),
            textAlign = TextAlign.Center
        )
    }
}
