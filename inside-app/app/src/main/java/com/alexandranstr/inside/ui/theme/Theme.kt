package com.alexandranstr.inside.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = MochaGreen,
    onPrimary = SoftSand,
    secondary = WatermelonPink,
    onSecondary = MochaGreenDark,
    secondaryContainer = WatermelonPinkContainer,
    onSecondaryContainer = MochaGreen,
    background = SoftSand,
    onBackground = MochaGreen,
    surface = SoftSand,
    onSurface = MochaGreen,
    surfaceVariant = SandVariant,
    onSurfaceVariant = MochaMuted,
    surfaceContainerLowest = SandField,
    outline = MochaMuted,
    outlineVariant = SandVariant,
    error = VerdictAvoid,
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = SoftSand,
    onPrimary = MochaGreenDark,
    secondary = WatermelonPink,
    onSecondary = MochaGreenDark,
    secondaryContainer = MochaGreen,
    onSecondaryContainer = SoftSand,
    background = MochaGreenDark,
    onBackground = SoftSand,
    surface = MochaGreenDark,
    onSurface = SoftSand,
    surfaceVariant = MochaGreenSurfaceDark,
    onSurfaceVariant = SandVariant,
    surfaceContainerLowest = MochaGreenSurfaceDark,
    outline = SandVariant,
    outlineVariant = MochaMuted,
    error = VerdictAvoid,
    onError = Color.White,
)

@Immutable
data class VerdictColors(
    val good: Color = VerdictGood,
    val caution: Color = VerdictCaution,
    val avoid: Color = VerdictAvoid,
    val unknown: Color = VerdictUnknown,
)

private val LocalVerdictColors = staticCompositionLocalOf { VerdictColors() }

val MaterialTheme.verdictColors: VerdictColors
    @Composable
    @ReadOnlyComposable
    get() = LocalVerdictColors.current

@Composable
fun InsideTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalVerdictColors provides VerdictColors()) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = Typography,
            content = content,
        )
    }
}
