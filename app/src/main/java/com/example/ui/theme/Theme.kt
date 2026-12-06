package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

object YusufColors {
    val HeroPurple = Color(0xFF6C4DF6)
    val HeroPurpleDark = Color(0xFF3D2E8C)
    val CandyPink = Color(0xFFFF6FB5)
    val SkyCyan = Color(0xFF4DD9FF)
    val Sunshine = Color(0xFFFFD54F)
    val MintGreen = Color(0xFF3DDC84)
    val DeepSpace = Color(0xFF241A54)
    val NightInk = Color(0xFF2D2350)
    val CloudWhite = Color(0xFFF6F3FF)
    val LavenderMist = Color(0xFFEDE7FF)
    val SunsetOrange = Color(0xFFFF9800)
}

private val LightColors = lightColorScheme(
    primary = YusufColors.HeroPurple,
    secondary = YusufColors.CandyPink,
    tertiary = YusufColors.SkyCyan,
    background = YusufColors.CloudWhite,
    surface = Color.White,
    surfaceVariant = YusufColors.LavenderMist,
    onPrimary = Color.White,
    onBackground = YusufColors.DeepSpace,
    onSurface = YusufColors.NightInk
)

private val DarkColors = darkColorScheme(
    primary = YusufColors.HeroPurple,
    secondary = YusufColors.CandyPink,
    tertiary = YusufColors.SkyCyan,
    background = YusufColors.DeepSpace,
    surface = YusufColors.NightInk,
    surfaceVariant = YusufColors.HeroPurpleDark,
    onPrimary = Color.White,
    onBackground = YusufColors.CloudWhite,
    onSurface = YusufColors.CloudWhite
)

val PlayfulTypography = Typography().let { base ->
    base.copy(
        headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
        headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold),
        headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.Bold)
    )
}

val PlayfulShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(32.dp)
)

@Composable
fun YusufTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = PlayfulTypography,
        shapes = PlayfulShapes,
        content = content
    )
}
