package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HarborLightColorScheme = lightColorScheme(
    primary = HarborTeal,
    onPrimary = WhitePure,
    primaryContainer = HarborTealSoft,
    onPrimaryContainer = HarborTealDark,
    secondary = SunsetCoral,
    onSecondary = WhitePure,
    secondaryContainer = SunsetCoralSoft,
    onSecondaryContainer = SunsetCoralDark,
    tertiary = CoinGold,
    onTertiary = InkPrimary,
    tertiaryContainer = CoinGoldSoft,
    onTertiaryContainer = EspressoWood,
    background = SunlitCream,
    onBackground = InkPrimary,
    surface = WarmLinen,
    onSurface = InkPrimary,
    surfaceVariant = SandSurface,
    onSurfaceVariant = InkSecondary,
    error = DramaCrimson,
    onError = WhitePure,
    outline = BoardFrameGold
)

val HarborShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HarborSecretsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HarborLightColorScheme,
        typography = HarborTypography,
        shapes = HarborShapes,
        content = content
    )
}
