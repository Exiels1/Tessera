package com.exiels.tessera.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun TesseraTheme(
    themeMode: TesseraThemeMode = TesseraThemeMode.EMERALD_ECLIPSE,
    content: @Composable () -> Unit
) {
    TesseraThemeProvider(themeMode = themeMode) {
        val colors = LocalTesseraColors.current
        
        val colorScheme = darkColorScheme(
            primary = colors.Primary,
            onPrimary = colors.OnPrimary,
            primaryContainer = colors.PrimaryContainer,
            onPrimaryContainer = colors.TextPrimary,
            secondary = colors.Secondary,
            onSecondary = colors.Background,
            background = colors.Background,
            surface = colors.Surface,
            onBackground = colors.TextPrimary,
            onSurface = colors.TextPrimary,
            surfaceVariant = colors.SurfaceAlt,
            onSurfaceVariant = colors.TextSecondary,
            outline = colors.Outline
        )

        MaterialTheme(
            colorScheme = colorScheme,
            typography = TesseraTypography,
            content = content
        )
    }
}
