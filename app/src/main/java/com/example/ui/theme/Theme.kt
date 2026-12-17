package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = BloomPrimaryLight,
    onPrimary = BloomOnPrimaryLight,
    primaryContainer = BloomPrimaryContainerLight,
    onPrimaryContainer = BloomOnPrimaryContainerLight,
    secondary = BloomSecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = BloomSecondaryContainerLight,
    onSecondaryContainer = BloomOnSecondaryContainerLight,
    tertiary = BloomTertiaryLight,
    onTertiary = Color.White,
    tertiaryContainer = BloomTertiaryContainerLight,
    onTertiaryContainer = BloomOnTertiaryContainerLight,
    background = BloomBackgroundLight,
    onBackground = BloomTextPrimaryLight,
    surface = BloomSurfaceLight,
    onSurface = BloomTextPrimaryLight,
    surfaceVariant = BloomSurfaceVariantLight,
    onSurfaceVariant = BloomTextSecondaryLight,
    outline = BloomOutlineLight,
    error = BloomErrorLight,
    onError = Color.White,
    errorContainer = BloomErrorContainerLight,
    onErrorContainer = BloomOnErrorContainerLight,
)

private val DarkColors = darkColorScheme(
    primary = BloomPrimaryDark,
    onPrimary = BloomOnPrimaryDark,
    primaryContainer = BloomPrimaryContainerDark,
    onPrimaryContainer = BloomOnPrimaryContainerDark,
    secondary = BloomSecondaryDark,
    onSecondary = Color(0xFF042F22),
    secondaryContainer = BloomSecondaryContainerDark,
    onSecondaryContainer = BloomOnSecondaryContainerDark,
    tertiary = BloomTertiaryDark,
    onTertiary = Color(0xFF3D2800),
    tertiaryContainer = BloomTertiaryContainerDark,
    onTertiaryContainer = BloomOnTertiaryContainerDark,
    background = BloomBackgroundDark,
    onBackground = BloomTextPrimaryDark,
    surface = BloomSurfaceDark,
    onSurface = BloomTextPrimaryDark,
    surfaceVariant = BloomSurfaceVariantDark,
    onSurfaceVariant = BloomTextSecondaryDark,
    outline = BloomOutlineDark,
    error = BloomErrorDark,
    onError = Color(0xFF4C0519),
    errorContainer = BloomErrorContainerDark,
    onErrorContainer = BloomOnErrorContainerDark,
)

@Immutable
data class BloomExtendedColors(
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val goldAccent: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val lockedSurface: Color,
)

private val LightExtended = BloomExtendedColors(
    success = Color(0xFF047857),
    successContainer = Color(0xFFBDFFDF),
    onSuccessContainer = Color(0xFF003827),
    goldAccent = Color(0xFFD97706),
    goldContainer = Color(0xFFFFEDE3),
    onGoldContainer = Color(0xFF4D2600),
    lockedSurface = Color(0xFFF1F5F9),
)

private val DarkExtended = BloomExtendedColors(
    success = Color(0xFF34D399),
    successContainer = Color(0xFF064E3B),
    onSuccessContainer = Color(0xFFD1FAE5),
    goldAccent = Color(0xFFFBBF24),
    goldContainer = Color(0xFF452A04),
    onGoldContainer = Color(0xFFFEF3C7),
    lockedSurface = Color(0xFF283548),
)

val LocalBloomExtendedColors = staticCompositionLocalOf { LightExtended }

val BloomShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun LingoBloomTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val extended = if (darkTheme) DarkExtended else LightExtended

    CompositionLocalProvider(LocalBloomExtendedColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LingoBloomTypography,
            shapes = BloomShapes,
            content = content,
        )
    }
}
