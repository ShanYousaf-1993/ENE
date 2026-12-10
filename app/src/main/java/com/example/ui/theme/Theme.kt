package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class EneColors(
    val isDark: Boolean,
    val bg: Color,
    val bgDeep: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceVariant: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val amber: Color,
    val amberBright: Color,
    val amberSoft: Color,
    val amberContainer: Color,
    val onAmber: Color,
    val emerald: Color,
    val emeraldContainer: Color,
    val coral: Color,
    val coralContainer: Color,
    val coralText: Color,
    val sky: Color,
    val skyContainer: Color
)

private val DarkEneColors = EneColors(
    isDark = true,
    bg = DarkSlateBg,
    bgDeep = DarkSlateDeep,
    surface = DarkSurface,
    surfaceElevated = DarkSurfaceElevated,
    surfaceVariant = DarkSurfaceVariant,
    border = DarkBorder,
    textPrimary = TextPrimary,
    textSecondary = TextSecondary,
    textMuted = TextMuted,
    amber = BrandAmber,
    amberBright = BrandAmberBright,
    amberSoft = BrandAmberSoft,
    amberContainer = BrandAmberContainer,
    onAmber = Color(0xFF1F1202),
    emerald = EmeraldSale,
    emeraldContainer = EmeraldSaleContainer,
    coral = CoralExpense,
    coralContainer = CoralExpenseContainer,
    coralText = CoralErrorTextDark,
    sky = SkyDigital,
    skyContainer = SkyDigitalContainer
)

private val LightEneColors = EneColors(
    isDark = false,
    bg = LightCreamBg,
    bgDeep = LightCreamDeep,
    surface = LightSurface,
    surfaceElevated = LightSurfaceElevated,
    surfaceVariant = LightSurfaceVariant,
    border = LightBorder,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textMuted = LightTextMuted,
    amber = BrandAmber,
    amberBright = LightAmberBright,
    amberSoft = LightAmberSoft,
    amberContainer = LightAmberContainer,
    onAmber = Color(0xFF1F1202),
    emerald = LightEmerald,
    emeraldContainer = LightEmeraldContainer,
    coral = LightCoral,
    coralContainer = LightCoralContainer,
    coralText = LightCoralErrorText,
    sky = LightSky,
    skyContainer = LightSkyContainer
)

val LocalEneColors = staticCompositionLocalOf { DarkEneColors }

object EneTheme {
    val colors: EneColors
        @Composable
        @ReadOnlyComposable
        get() = LocalEneColors.current
}

private val EatAndEarnDarkColorScheme = darkColorScheme(
    primary = BrandAmber,
    onPrimary = Color(0xFF1F1202),
    primaryContainer = BrandAmberContainer,
    onPrimaryContainer = BrandAmberSoft,
    secondary = EmeraldSale,
    onSecondary = Color(0xFF032117),
    secondaryContainer = EmeraldSaleContainer,
    onSecondaryContainer = Color(0xFF6EE7B7),
    tertiary = SkyDigital,
    onTertiary = Color(0xFF062030),
    tertiaryContainer = SkyDigitalContainer,
    onTertiaryContainer = Color(0xFFBAE6FD),
    error = CoralExpense,
    onError = Color(0xFFFFFFFF),
    errorContainer = CoralExpenseContainer,
    onErrorContainer = CoralErrorTextDark,
    background = DarkSlateBg,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = DarkSlateDeep,
    surfaceContainerLow = DarkSlateBg,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceElevated,
    surfaceContainerHighest = DarkSurfaceVariant,
    outline = DarkBorder,
    outlineVariant = Color(0xFF253047)
)

private val EatAndEarnLightColorScheme = lightColorScheme(
    primary = BrandAmber,
    onPrimary = Color(0xFF1F1202),
    primaryContainer = LightAmberContainer,
    onPrimaryContainer = LightAmberBright,
    secondary = LightEmerald,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = LightEmeraldContainer,
    onSecondaryContainer = LightEmerald,
    tertiary = LightSky,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = LightSkyContainer,
    onTertiaryContainer = LightSky,
    error = LightCoral,
    onError = Color(0xFFFFFFFF),
    errorContainer = LightCoralContainer,
    onErrorContainer = LightCoralErrorText,
    background = LightCreamBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceElevated,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightCreamBg,
    surfaceContainer = LightCreamDeep,
    surfaceContainerHigh = LightSurfaceElevated,
    surfaceContainerHighest = LightSurfaceVariant,
    outline = LightBorder,
    outlineVariant = Color(0xFFEDE2D3)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EatAndEarnTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val eneColors = if (darkTheme) DarkEneColors else LightEneColors
    val colorScheme = if (darkTheme) EatAndEarnDarkColorScheme else EatAndEarnLightColorScheme

    CompositionLocalProvider(LocalEneColors provides eneColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
