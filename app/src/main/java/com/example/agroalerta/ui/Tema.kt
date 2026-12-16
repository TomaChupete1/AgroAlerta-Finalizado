package com.example.agroalerta.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.agroalerta.data.Estados

private val EsquemaAgro = lightColorScheme(
    primary = Color(0xFF2E7D32),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF1B3D1D),
    secondary = Color(0xFF558B2F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCEDC8),
    onSecondaryContainer = Color(0xFF1B3D1D),
    tertiary = Color(0xFFEF6C00),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE9C7),
    onTertiaryContainer = Color(0xFF4A2800),
    error = Color(0xFFC62828),
    onError = Color.White,
    errorContainer = Color(0xFFFDE0DE),
    onErrorContainer = Color(0xFF5B0E0E),
    background = Color(0xFFF3F8F0),
    onBackground = Color(0xFF1B241B),
    surface = Color.White,
    onSurface = Color(0xFF1B241B),
    surfaceVariant = Color(0xFFE2EDDF),
    onSurfaceVariant = Color(0xFF3B4A3A),
    outline = Color(0xFF7C9A7E),
    outlineVariant = Color(0xFFC5D6C4),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF3F8F0),
    surfaceContainer = Color(0xFFE9F2E6),
    surfaceContainerHigh = Color(0xFFE2EDDF),
    surfaceContainerHighest = Color(0xFFDCE8D9)
)

@Composable
fun TemaAgro(contenido: @Composable () -> Unit) {
    MaterialTheme(colorScheme = EsquemaAgro) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            content = contenido
        )
    }
}

fun colorSeveridad(severidad: String): Color = when (severidad) {
    "CRÍTICA" -> Color(0xFFC62828)
    "ALTA" -> Color(0xFFEF6C00)
    else -> Color(0xFF8D6E00)
}

fun colorEstado(estado: String): Color = when (estado) {
    Estados.OK -> Color(0xFF2E7D32)
    Estados.MANTENCION -> Color(0xFFEF6C00)
    else -> Color(0xFFC62828)
}