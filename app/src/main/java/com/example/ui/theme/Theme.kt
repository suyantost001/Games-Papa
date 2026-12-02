package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val KebunLightColorScheme = lightColorScheme(
    primary = MeadowGreen,
    onPrimary = Color.White,
    primaryContainer = MeadowLight,
    onPrimaryContainer = LeafDeep,
    secondary = SunGold,
    onSecondary = BarkBrown,
    secondaryContainer = Color(0xFFFFF0B8),
    onSecondaryContainer = BarkBrown,
    tertiary = BerryCoral,
    onTertiary = Color.White,
    tertiaryContainer = BerrySoft,
    onTertiaryContainer = Color(0xFF7A1C24),
    background = CreamBg,
    onBackground = BarkBrown,
    surface = WarmCard,
    onSurface = BarkBrown,
    surfaceVariant = Color(0xFFF3EBD8),
    onSurfaceVariant = Color(0xFF5D4638),
    outline = SoftOutline
)

val KebunShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun KebunCeriaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = KebunLightColorScheme,
        typography = KebunTypography,
        shapes = KebunShapes,
        content = content
    )
}
