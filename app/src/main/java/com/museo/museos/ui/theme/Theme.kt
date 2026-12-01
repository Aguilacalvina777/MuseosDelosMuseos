package com.museo.museos.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = MuseoAzulOscuro,
    onPrimary = Color.White,
    primaryContainer = MuseoDoradoClaro,
    onPrimaryContainer = MuseoAzulOscuro,
    secondary = MuseoDorado,
    onSecondary = Color.White,
    secondaryContainer = MuseoDoradoClaro,
    onSecondaryContainer = MuseoAzulOscuro,
    tertiary = MuseoAzulMedio,
    background = MuseoFondoClaro,
    onBackground = MuseoTextoPrincipal,
    surface = MuseoSuperficie,
    onSurface = MuseoTextoPrincipal,
    surfaceVariant = MuseoSuperficieVariante,
    onSurfaceVariant = MuseoTextoSecundario,
    outline = MuseoBorde
)

private val DarkColorScheme = darkColorScheme(
    primary = MuseoDorado,
    onPrimary = MuseoAzulOscuro,
    primaryContainer = MuseoAzulMedio,
    onPrimaryContainer = Color.White,
    secondary = MuseoDoradoClaro,
    onSecondary = MuseoAzulOscuro,
    background = Color(0xFF0F172A),
    onBackground = Color.White,
    surface = Color(0xFF1E293B),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF475569)
)

@Composable
fun MuseoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
