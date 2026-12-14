package com.example.cholo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val CholoLightColorScheme = lightColorScheme(
    primary = CholoPrimary,
    onPrimary = CholoOnPrimary,
    primaryContainer = CholoPrimaryContainer,
    onPrimaryContainer = CholoOnPrimaryContainer,
    secondary = CholoSecondary,
    onSecondary = CholoOnSecondary,
    secondaryContainer = CholoSecondaryContainer,
    onSecondaryContainer = CholoOnSecondaryContainer,
    tertiary = CholoTertiary,
    onTertiary = CholoOnTertiary,
    tertiaryContainer = CholoTertiaryContainer,
    onTertiaryContainer = CholoOnTertiaryContainer,
    background = CholoBackground,
    onBackground = CholoOnBackground,
    surface = CholoSurface,
    onSurface = CholoOnSurface,
    surfaceVariant = CholoSurfaceVariant,
    onSurfaceVariant = CholoOnSurfaceVariant,
    outline = CholoOutline,
    error = CholoError,
    onError = CholoOnError,
)

@Composable
fun CholoTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CholoLightColorScheme,
        typography = Typography,
        shapes = CholoShapes,
        content = content,
    )
}
