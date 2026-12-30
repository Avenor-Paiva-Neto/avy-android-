package io.avy.core.common.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// Esquema escuro: o padrão do app Avy
private val AvyDarkColorScheme = darkColorScheme(
    primary = AvyPrimary,
    onPrimary = AvyBackground,  // Texto escuro sobre o verde, para dar leitura

    secondary = AvySecondary,
    onSecondary = AvyText,

    background = AvyBackground,
    onBackground = AvyText,

    surface = AvySurface,
    onSurface = AvyText,

    surfaceVariant = AvySurfaceHigh,

    outline = AvyBorder
)

@Composable
fun AvyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AvyDarkColorScheme,
        typography = AvyTypography,
        content = content
    )
}