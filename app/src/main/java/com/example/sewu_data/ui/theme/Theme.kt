
package com.example.sewu_data.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SewuColorScheme = lightColorScheme(
    primary = Terracotta,
    onPrimary = White,
    primaryContainer = ColorContainer,
    onPrimaryContainer = Espresso,

    secondary = BambooGreen,
    onSecondary = White,

    tertiary = Gold,
    onTertiary = Espresso,

    background = Parchment,
    onBackground = TextPrimary,

    surface = White,
    onSurface = TextPrimary,
    surfaceTint = Terracotta,

    surfaceVariant = ColorContainer,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = White,
    surfaceContainerLow = Parchment,
    surfaceContainer = Parchment,
    surfaceContainerHigh = ColorContainer,
    surfaceContainerHighest = ColorContainer,

    error = ErrorRed,
    onError = White
)

@Composable
fun SEWU_DATATheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SewuColorScheme,
        typography = Typography,
        content = content
    )
}
