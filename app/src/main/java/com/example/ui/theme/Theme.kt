package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SkyAzure,
    onPrimary = Color.White,
    primaryContainer = SkyContainerLight,
    onPrimaryContainer = SkyAzureDark,
    secondary = AmberGold,
    onSecondary = DeepSlateText,
    secondaryContainer = AmberContainerLight,
    onSecondaryContainer = Color(0xFF92400E),
    tertiary = EmeraldPrimary,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainerLight,
    onTertiaryContainer = EmeraldDark,
    error = BerryCoral,
    onError = Color.White,
    errorContainer = BerryContainerLight,
    onErrorContainer = Color(0xFFB91C1C),
    background = WarmIvoryBg,
    onBackground = DeepSlateText,
    surface = PureWhiteSurface,
    onSurface = DeepSlateText,
    surfaceVariant = SoftSandSurfaceVariant,
    onSurfaceVariant = MutedSlateText,
    surfaceContainerLowest = PureWhiteSurface,
    surfaceContainerLow = PureWhiteSurface,
    surfaceContainer = SoftSandSurfaceVariant,
    surfaceContainerHigh = Color(0xFFE3EAF3),
    surfaceContainerHighest = Color(0xFFD9E3EE),
    outline = OutlineLight
)

private val DarkColorScheme = darkColorScheme(
    primary = SkyAzure,
    onPrimary = Color.White,
    primaryContainer = SkyContainerDark,
    onPrimaryContainer = Color(0xFFBFDBFE),
    secondary = AmberGold,
    onSecondary = Color(0xFF2B1C00),
    secondaryContainer = AmberContainerDark,
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = EmeraldPrimary,
    onTertiary = Color(0xFF042F1E),
    tertiaryContainer = EmeraldContainerDark,
    onTertiaryContainer = Color(0xFFA7F3D0),
    error = BerryCoral,
    onError = Color.White,
    errorContainer = BerryContainerDark,
    onErrorContainer = Color(0xFFFECACA),
    background = DeepIndigoBg,
    onBackground = CrispIvoryText,
    surface = ElevatedSlateSurface,
    onSurface = CrispIvoryText,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = MutedCoolText,
    surfaceContainerLowest = DeepIndigoBg,
    surfaceContainerLow = ElevatedSlateSurface,
    surfaceContainer = Color(0xFF212C39),
    surfaceContainerHigh = SlateSurfaceVariant,
    surfaceContainerHighest = Color(0xFF304051),
    outline = OutlineDark
)

val BulbulShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BulbulTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = BulbulShapes
    ) {
        CompositionLocalProvider(
            LocalContentColor provides colorScheme.onBackground,
            content = content
        )
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    BulbulTheme(darkTheme = darkTheme, content = content)
}
