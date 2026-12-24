package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class IfrExtendedColors(
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val onDangerContainer: Color,
    val diagramCanvas: Color,
    val diagramGrid: Color,
    val diagramText: Color,
    val diagramMuted: Color,
    val isDark: Boolean,
)

private val NightExtendedColors = IfrExtendedColors(
    success = IfrEmerald,
    successContainer = IfrEmeraldContainer,
    onSuccessContainer = IfrOnEmeraldContainer,
    warning = CautionAmber,
    warningContainer = CautionAmberContainer,
    onWarningContainer = CautionOnAmberContainer,
    danger = GlideslopeCoral,
    dangerContainer = GlideslopeCoralContainer,
    onDangerContainer = GlideslopeOnCoralContainer,
    diagramCanvas = Color(0xFF0C1524),
    diagramGrid = Color(0xFF1F324E),
    diagramText = Color(0xFFEAF1FB),
    diagramMuted = Color(0xFF839AB9),
    isDark = true,
)

private val DayExtendedColors = IfrExtendedColors(
    success = DayEmerald,
    successContainer = DayEmeraldContainer,
    onSuccessContainer = DayOnEmeraldContainer,
    warning = DayAmber,
    warningContainer = DayAmberContainer,
    onWarningContainer = DayOnAmberContainer,
    danger = DayCoral,
    dangerContainer = DayCoralContainer,
    onDangerContainer = DayOnCoralContainer,
    diagramCanvas = Color(0xFF0D1829),
    diagramGrid = Color(0xFF243B5C),
    diagramText = Color(0xFFF1F5F9),
    diagramMuted = Color(0xFF94A3B8),
    isDark = false,
)

val LocalIfrColors = staticCompositionLocalOf { NightExtendedColors }

private val NightColorScheme = darkColorScheme(
    primary = PfdCyan,
    onPrimary = PureNavy,
    primaryContainer = PfdCyanContainer,
    onPrimaryContainer = PfdOnCyanContainer,
    secondary = ApproachIndigo,
    onSecondary = PureNavy,
    secondaryContainer = ApproachIndigoContainer,
    onSecondaryContainer = ApproachOnIndigoContainer,
    tertiary = IfrEmerald,
    onTertiary = PureNavy,
    tertiaryContainer = IfrEmeraldContainer,
    onTertiaryContainer = IfrOnEmeraldContainer,
    error = GlideslopeCoral,
    onError = PureNavy,
    errorContainer = GlideslopeCoralContainer,
    onErrorContainer = GlideslopeOnCoralContainer,
    background = NightBackground,
    onBackground = NightOnBackground,
    surface = NightSurface,
    onSurface = NightOnSurface,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightOnSurfaceVariant,
    surfaceContainerLow = NightSurfaceContainerLow,
    surfaceContainer = NightSurfaceContainer,
    surfaceContainerHigh = NightSurfaceContainerHigh,
    surfaceContainerHighest = NightSurfaceContainerHighest,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
)

private val DayColorScheme = lightColorScheme(
    primary = DayPrimary,
    onPrimary = PureWhite,
    primaryContainer = DayPrimaryContainer,
    onPrimaryContainer = DayOnPrimaryContainer,
    secondary = DaySecondary,
    onSecondary = PureWhite,
    secondaryContainer = DaySecondaryContainer,
    onSecondaryContainer = DayOnSecondaryContainer,
    tertiary = DayEmerald,
    onTertiary = PureWhite,
    tertiaryContainer = DayEmeraldContainer,
    onTertiaryContainer = DayOnEmeraldContainer,
    error = DayCoral,
    onError = PureWhite,
    errorContainer = DayCoralContainer,
    onErrorContainer = DayOnCoralContainer,
    background = DayBackground,
    onBackground = DayOnBackground,
    surface = DaySurface,
    onSurface = DayOnSurface,
    surfaceVariant = DaySurfaceVariant,
    onSurfaceVariant = DayOnSurfaceVariant,
    surfaceContainerLow = DaySurfaceContainerLow,
    surfaceContainer = DaySurfaceContainer,
    surfaceContainerHigh = DaySurfaceContainerHigh,
    surfaceContainerHighest = DaySurfaceContainerHighest,
    outline = DayOutline,
    outlineVariant = DayOutlineVariant,
)

val IfrShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    DARK("Cockpit"),
    LIGHT("Daylight"),
}

@Composable
fun IfrDeckTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val colorScheme = if (darkTheme) NightColorScheme else DayColorScheme
    val extendedColors = if (darkTheme) NightExtendedColors else DayExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalIfrColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = IfrTypography,
            shapes = IfrShapes,
            content = content,
        )
    }
}

object IfrTheme {
    val colors: IfrExtendedColors
        @Composable
        get() = LocalIfrColors.current
}
