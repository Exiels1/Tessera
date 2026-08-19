package com.exiels.tessera.ui.theme

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color

enum class TesseraThemeMode {
    OBSIDIAN_ROSE, EMERALD_ECLIPSE
}

data class TesseraColors(
    val Background: Color,
    val Surface: Color,
    val SurfaceAlt: Color,
    val Primary: Color,
    val PrimaryContainer: Color,
    val PrimaryFixedDim: Color,
    val OnPrimary: Color,
    val Secondary: Color,
    val SecondaryContainer: Color,
    val TextPrimary: Color,
    val TextSecondary: Color,
    val Accent: Color,
    val AccentStrong: Color,
    val Divider: Color,
    val Outline: Color,
    val OutlineVariant: Color,
    val Error: Color,
    val OnError: Color
)

val LocalTesseraColors = staticCompositionLocalOf<TesseraColors> {
    error("No TesseraColors provided")
}

@Composable
fun TesseraThemeProvider(
    themeMode: TesseraThemeMode = TesseraThemeMode.EMERALD_ECLIPSE,
    content: @Composable () -> Unit
) {
    val colors = when (themeMode) {
        TesseraThemeMode.OBSIDIAN_ROSE -> TesseraColors(
            Background = ObsidianRose.Background,
            Surface = ObsidianRose.Surface,
            SurfaceAlt = ObsidianRose.SurfaceAlt,
            Primary = ObsidianRose.Primary,
            PrimaryContainer = ObsidianRose.PrimaryContainer,
            PrimaryFixedDim = ObsidianRose.PrimaryFixedDim,
            OnPrimary = ObsidianRose.OnPrimary,
            Secondary = ObsidianRose.Secondary,
            SecondaryContainer = ObsidianRose.SecondaryContainer,
            TextPrimary = ObsidianRose.TextPrimary,
            TextSecondary = ObsidianRose.TextSecondary,
            Accent = ObsidianRose.Accent,
            AccentStrong = ObsidianRose.AccentStrong,
            Divider = TesseraBaseColors.Divider,
            Outline = TesseraBaseColors.Outline,
            OutlineVariant = TesseraBaseColors.OutlineVariant,
            Error = TesseraBaseColors.Error,
            OnError = TesseraBaseColors.OnError
        )
        TesseraThemeMode.EMERALD_ECLIPSE -> TesseraColors(
            Background = EmeraldEclipse.Background,
            Surface = EmeraldEclipse.Surface,
            SurfaceAlt = EmeraldEclipse.SurfaceAlt,
            Primary = EmeraldEclipse.Primary,
            PrimaryContainer = EmeraldEclipse.PrimaryContainer,
            PrimaryFixedDim = EmeraldEclipse.PrimaryFixedDim,
            OnPrimary = EmeraldEclipse.OnPrimary,
            Secondary = EmeraldEclipse.Secondary,
            SecondaryContainer = EmeraldEclipse.SecondaryContainer,
            TextPrimary = EmeraldEclipse.TextPrimary,
            TextSecondary = EmeraldEclipse.TextSecondary,
            Accent = EmeraldEclipse.Accent,
            AccentStrong = EmeraldEclipse.AccentStrong,
            Divider = TesseraBaseColors.Divider,
            Outline = TesseraBaseColors.Outline,
            OutlineVariant = TesseraBaseColors.OutlineVariant,
            Error = TesseraBaseColors.Error,
            OnError = TesseraBaseColors.OnError
        )
    }

    CompositionLocalProvider(LocalTesseraColors provides colors) {
        content()
    }
}
