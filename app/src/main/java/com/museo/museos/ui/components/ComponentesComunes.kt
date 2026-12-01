package com.museo.museos.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.museo.museos.ui.theme.*
import java.util.Locale

@Composable
fun BadgeEstado(estado: String) {
    val (fondo, textoColor) = when (estado) {
        "Entregado", "Pago Aprobado" -> Pair(EstadoVerdeFondo, EstadoVerde)
        "Enviado", "Confirmado" -> Pair(EstadoAzulFondo, EstadoAzul)
        else -> Pair(EstadoAmarilloFondo, EstadoAmarillo)
    }

    Surface(
        color = fondo,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Text(
            text = estado,
            color = textoColor,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun RatingEstrellas(rating: Double, resenasCount: Int = 0) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = "Rating",
            tint = Color(0xFFF59E0B),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = String.format(Locale.US, "%.1f", rating),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold
        )
        if (resenasCount > 0) {
            Text(
                text = " ($resenasCount)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AvatarUsuario(nombre: String, uriString: String = "", size: Int = 48) {
    val context = LocalContext.current
    val bitmap = remember(uriString) {
        if (uriString.startsWith("content://") || uriString.startsWith("file://")) {
            try {
                context.contentResolver.openInputStream(Uri.parse(uriString))?.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
    }

    val emojiAvatar = when (uriString) {
        "avatar1" -> "👩‍💼"
        "avatar2" -> "👨‍🎓"
        "avatar3" -> "👩‍🎨"
        "avatar4" -> "🏛️"
        else -> null
    }

    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        when {
            bitmap != null -> {
                Image(
                    bitmap = bitmap,
                    contentDescription = "Foto de perfil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            emojiAvatar != null -> {
                Text(
                    text = emojiAvatar,
                    fontSize = (size * 0.48f).sp
                )
            }
            else -> {
                val iniciales = nombre.split(" ")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .map { it.first().uppercase() }
                    .joinToString("")
                Text(
                    text = if (iniciales.isNotBlank()) iniciales else "M",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}
