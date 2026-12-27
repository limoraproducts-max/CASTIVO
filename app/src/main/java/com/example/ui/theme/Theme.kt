package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SurfaceHighest = androidx.compose.ui.graphics.Color(0xFF2C2923)

private val CastivoColorScheme = darkColorScheme(
    primary = LuxuryGold,
    onPrimary = DeepBlack,
    primaryContainer = AntiqueGold,
    onPrimaryContainer = PureWhite,
    secondary = ChampagneGold,
    onSecondary = DeepBlack,
    secondaryContainer = CharcoalElevated,
    onSecondaryContainer = ChampagneGold,
    tertiary = VerifiedEmerald,
    onTertiary = DeepBlack,
    background = DeepBlack,
    onBackground = PureWhite,
    surface = ObsidianSurface,
    onSurface = PureWhite,
    surfaceVariant = DarkGrey,
    onSurfaceVariant = MutedSilver,
    surfaceContainerLowest = DeepBlack,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = DarkGrey,
    surfaceContainerHigh = CharcoalElevated,
    surfaceContainerHighest = SurfaceHighest,
    outline = GoldBorder,
    outlineVariant = BorderHairline,
    error = ErrorCrimson,
    onError = DeepBlack,
    errorContainer = ErrorCrimsonBg,
    onErrorContainer = ErrorCrimson,
)

val CastivoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CastivoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CastivoColorScheme,
        typography = CastivoTypography,
        shapes = CastivoShapes,
        content = content
    )
}
