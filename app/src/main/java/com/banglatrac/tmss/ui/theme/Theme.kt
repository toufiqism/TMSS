package com.banglatrac.tmss.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// primaryContainer/secondaryContainer matter here because Material3 components that don't take
// an explicit color (FAB, SegmentedButton, InputChip, NavigationDrawerItem selected state) default
// to these roles. Leaving them unset falls back to M3's stock baseline purple, not the brand green.
private val LightColorScheme = lightColorScheme(
    primary = TmsGreen,
    onPrimary = TmsSurfaceWhite,
    primaryContainer = TmsGreenLight,
    onPrimaryContainer = TmsTextDark,
    secondary = TmsGreenDark,
    onSecondary = TmsSurfaceWhite,
    secondaryContainer = TmsGreenLight,
    onSecondaryContainer = TmsGreen,
    error = TmsStatusRejectedRed,
    onError = TmsSurfaceWhite,
    background = TmsPageBackground,
    onBackground = TmsTextDark,
    surface = TmsSurfaceWhite,
    onSurface = TmsTextDark,
    surfaceVariant = TmsInputBackground,
    onSurfaceVariant = TmsTextSubtle,
    outline = TmsBorder,
    outlineVariant = TmsDivider
)

private val DarkColorScheme = darkColorScheme(
    primary = TmsGreen,
    onPrimary = TmsSurfaceWhite,
    primaryContainer = TmsGreenDark,
    onPrimaryContainer = TmsSurfaceWhite,
    secondary = TmsGreenDark,
    onSecondary = TmsSurfaceWhite,
    secondaryContainer = TmsGreenDark,
    onSecondaryContainer = TmsSurfaceWhite,
    error = TmsStatusRejectedRed,
    onError = TmsSurfaceWhite,
    background = TmsLauncherNavy,
    onBackground = TmsSurfaceWhite,
    surface = TmsLauncherNavy,
    onSurface = TmsSurfaceWhite
)

/**
 * dynamicColor defaults to false: this app has an explicit brand palette from the TMS redesign,
 * and Material You dynamic color would override it with wallpaper-derived colors on Android 12+.
 */
@Composable
fun TMSSTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
