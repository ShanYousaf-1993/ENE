package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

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
    onErrorContainer = Color(0xFFFCA5A5),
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

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EatAndEarnTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EatAndEarnDarkColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
