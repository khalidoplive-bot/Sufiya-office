package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SufiyaDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = DeepObsidian,
    primaryContainer = IndigoSurface,
    onPrimaryContainer = NeonCyan,
    secondary = CyberMagenta,
    onSecondary = Color.White,
    secondaryContainer = ElevatedSurface,
    onSecondaryContainer = CyberMagenta,
    tertiary = AmberSpark,
    onTertiary = DeepObsidian,
    background = DeepObsidian,
    onBackground = TextPrimary,
    surface = DarkCarbon,
    onSurface = TextPrimary,
    surfaceVariant = IndigoSurface,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun SufiyaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SufiyaDarkColorScheme,
        typography = Typography,
        content = content
    )
}

// Backward compatibility alias
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    SufiyaTheme(content = content)
}
