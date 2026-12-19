package com.felix.bestfelix.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = GreenText,
    onPrimary = Color.White,
    primaryContainer = GreenContainer,
    onPrimaryContainer = GreenText,
    inversePrimary = GreenDark,
    secondary = GreenText,
    onSecondary = Color.White,
    secondaryContainer = GreenContainer,
    onSecondaryContainer = GreenText,
    tertiary = GoldText,
    onTertiary = Color.White,
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = GoldText,
    error = RedButton,
    onError = Color.White,
    errorContainer = RedContainer,
    onErrorContainer = RedText,
    background = LavenderBackground,
    onBackground = LavenderOnSurface,
    surface = LavenderSurface,
    onSurface = LavenderOnSurface,
    surfaceVariant = LavenderMid,
    onSurfaceVariant = LavenderOnSurfaceVariant,
    surfaceContainerLowest = LavenderSurface,
    surfaceContainerLow = LavenderSurfaceLow,
    surfaceContainer = LavenderSurfaceContainer,
    surfaceContainerHigh = LavenderMid,
    surfaceContainerHighest = LavenderHighest,
    outline = LavenderOutline,
    outlineVariant = LavenderOutlineVariant,
)

private val DarkColors = darkColorScheme(
    primary = GreenDark,
    onPrimary = GreenOnDark,
    primaryContainer = GreenContainerDark,
    onPrimaryContainer = GreenDark,
    inversePrimary = GreenText,
    secondary = GreenDark,
    onSecondary = GreenOnDark,
    secondaryContainer = GreenContainerDark,
    onSecondaryContainer = GreenDark,
    tertiary = GoldFill,
    onTertiary = GoldContainerDark,
    tertiaryContainer = GoldContainerDark,
    onTertiaryContainer = GoldFill,
    error = RedDark,
    onError = RedContainerDark,
    errorContainer = RedContainerDark,
    onErrorContainer = RedDark,
    background = NightBackground,
    onBackground = NightOnSurface,
    surface = NightSurface,
    onSurface = NightOnSurface,
    surfaceVariant = NightMid,
    onSurfaceVariant = NightOnSurfaceVariant,
    surfaceContainerLowest = NightSurfaceLowest,
    surfaceContainerLow = NightSurfaceLow,
    surfaceContainer = NightSurfaceContainer,
    surfaceContainerHigh = NightMid,
    surfaceContainerHighest = NightHighest,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
)

/** Dynamic color volontairement désactivé : l'identité vert/lavande reste la même sur tout téléphone. */
@Composable
fun BestFelixTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    val accents = if (darkTheme) DarkAccents else LightAccents

    CompositionLocalProvider(LocalAccents provides accents) {
        MaterialTheme(
            colorScheme = colors,
            typography = BestFelixTypography,
            content = content,
        )
    }
}

object BestFelixTheme {
    val accents: Accents
        @Composable @ReadOnlyComposable
        get() = LocalAccents.current
}
