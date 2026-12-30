package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalLedgerPalette = staticCompositionLocalOf { LightLedgerPalette }

private val LightColorScheme = lightColorScheme(
    primary = InkLight,
    onPrimary = PaperLight,
    primaryContainer = Paper3Light,
    onPrimaryContainer = InkLight,
    secondary = AccentLight,
    onSecondary = PaperLight,
    secondaryContainer = AccentSoftLight,
    onSecondaryContainer = AccentLight,
    tertiary = SageLight,
    onTertiary = PaperLight,
    tertiaryContainer = SageSoftLight,
    onTertiaryContainer = SageLight,
    background = PaperLight,
    onBackground = InkLight,
    surface = PaperLight,
    onSurface = InkLight,
    surfaceVariant = Paper2Light,
    onSurfaceVariant = Ink3Light,
    surfaceContainerLowest = PaperLight,
    surfaceContainerLow = Paper2Light,
    surfaceContainer = Paper2Light,
    surfaceContainerHigh = Paper3Light,
    surfaceContainerHighest = Paper4Light,
    outline = Line2Light,
    outlineVariant = LineLight,
    error = AccentLight,
    onError = PaperLight,
    errorContainer = AccentSoftLight,
    onErrorContainer = AccentLight
)

private val DarkColorScheme = darkColorScheme(
    primary = InkDark,
    onPrimary = PaperDark,
    primaryContainer = Paper3Dark,
    onPrimaryContainer = InkDark,
    secondary = AccentDark,
    onSecondary = PaperDark,
    secondaryContainer = AccentSoftDark,
    onSecondaryContainer = AccentDark,
    tertiary = SageDark,
    onTertiary = PaperDark,
    tertiaryContainer = SageSoftDark,
    onTertiaryContainer = SageDark,
    background = PaperDark,
    onBackground = InkDark,
    surface = PaperDark,
    onSurface = InkDark,
    surfaceVariant = Paper2Dark,
    onSurfaceVariant = Ink3Dark,
    surfaceContainerLowest = PaperDark,
    surfaceContainerLow = Paper2Dark,
    surfaceContainer = Paper2Dark,
    surfaceContainerHigh = Paper3Dark,
    surfaceContainerHighest = Paper4Dark,
    outline = Line2Dark,
    outlineVariant = LineDark,
    error = AccentDark,
    onError = PaperDark,
    errorContainer = AccentSoftDark,
    onErrorContainer = AccentDark
)

val LedgerShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

object LedgerTheme {
    val palette: LedgerPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalLedgerPalette.current
}

@Composable
fun LedgerAppTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkLedgerPalette else LightLedgerPalette
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalLedgerPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LedgerTypography,
            shapes = LedgerShapes,
            content = content
        )
    }
}
