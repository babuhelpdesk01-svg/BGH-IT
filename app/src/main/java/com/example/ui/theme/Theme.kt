package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = ClinicalTeal,
    onPrimary = Color.White,
    primaryContainer = ClinicalTealLight,
    onPrimaryContainer = OnClinicalTealLight,
    secondary = HealthEmerald,
    onSecondary = Color.White,
    secondaryContainer = HealthEmeraldContainer,
    onSecondaryContainer = OnHealthEmeraldContainer,
    tertiary = UrgentCrimson,
    onTertiary = Color.White,
    tertiaryContainer = UrgentCrimsonContainer,
    onTertiaryContainer = OnUrgentCrimsonContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF9FCFD),
    surfaceContainer = Color(0xFFEFF6F7),
    surfaceContainerHigh = Color(0xFFE6F0F2),
    surfaceContainerHighest = Color(0xFFDBE8EB),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = UrgentCrimson,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkTealPrimary,
    onPrimary = DarkOnTealPrimary,
    primaryContainer = DarkTealContainer,
    onPrimaryContainer = DarkOnTealContainer,
    secondary = DarkEmeraldSecondary,
    onSecondary = DarkOnEmeraldSecondary,
    secondaryContainer = DarkEmeraldContainer,
    onSecondaryContainer = DarkOnEmeraldContainer,
    tertiary = DarkUrgentTertiary,
    onTertiary = DarkOnUrgentTertiary,
    tertiaryContainer = DarkUrgentContainer,
    onTertiaryContainer = DarkOnUrgentContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF071013),
    surfaceContainerLow = Color(0xFF0E1B20),
    surfaceContainer = Color(0xFF13242B),
    surfaceContainerHigh = Color(0xFF192E36),
    surfaceContainerHighest = Color(0xFF213942),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkUrgentTertiary,
    onError = DarkOnUrgentTertiary
)

data class CareDeskExtras(
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val urgent: Color,
    val urgentContainer: Color,
    val onUrgentContainer: Color
)

val LocalCareDeskExtras = staticCompositionLocalOf {
    CareDeskExtras(
        warning = AmberAccent,
        warningContainer = AmberContainer,
        onWarningContainer = OnAmberContainer,
        success = HealthEmerald,
        successContainer = HealthEmeraldContainer,
        onSuccessContainer = OnHealthEmeraldContainer,
        urgent = UrgentCrimson,
        urgentContainer = UrgentCrimsonContainer,
        onUrgentContainer = OnUrgentCrimsonContainer
    )
}

private val CareDeskShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CareDeskTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extras = if (darkTheme) {
        CareDeskExtras(
            warning = DarkAmberAccent,
            warningContainer = DarkAmberContainer,
            onWarningContainer = DarkOnAmberContainer,
            success = DarkEmeraldSecondary,
            successContainer = DarkEmeraldContainer,
            onSuccessContainer = DarkOnEmeraldContainer,
            urgent = DarkUrgentTertiary,
            urgentContainer = DarkUrgentContainer,
            onUrgentContainer = DarkOnUrgentContainer
        )
    } else {
        CareDeskExtras(
            warning = AmberAccent,
            warningContainer = AmberContainer,
            onWarningContainer = OnAmberContainer,
            success = HealthEmerald,
            successContainer = HealthEmeraldContainer,
            onSuccessContainer = OnHealthEmeraldContainer,
            urgent = UrgentCrimson,
            urgentContainer = UrgentCrimsonContainer,
            onUrgentContainer = OnUrgentCrimsonContainer
        )
    }

    CompositionLocalProvider(LocalCareDeskExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CareDeskTypography,
            shapes = CareDeskShapes,
            content = content
        )
    }
}
