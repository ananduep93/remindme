package com.aquamate.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AquaLightColorScheme = lightColorScheme(
    primary = AquaPrimary,
    onPrimary = Color.White,
    primaryContainer = AquaSoft,
    onPrimaryContainer = AquaDeep,
    secondary = AquaCyan,
    onSecondary = Color.White,
    secondaryContainer = AquaSurfaceTint,
    onSecondaryContainer = AquaDeep,
    tertiary = AquaSky,
    onTertiary = Color.White,
    background = BackgroundWhite,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = DividerBorder,
    outlineVariant = AquaSoft,
    error = DangerRed,
    onError = Color.White
)

@Composable
fun AquaMateTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AquaLightColorScheme,
        typography = Typography,
        content = content
    )
}
