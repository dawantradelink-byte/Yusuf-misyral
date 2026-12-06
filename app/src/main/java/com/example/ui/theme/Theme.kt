package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

object YusufColors {
    val PlasmaPurple = Color(0xFF7C4DFF)
    val PlasmaPink = Color(0xFFFF6FB5)
    val PlasmaCyan = Color(0xFF00E5FF)
    val PlasmaYellow = Color(0xFFFFD54F)
    val PlasmaGreen = Color(0xFF69F0AE)
    val DeepSpace = Color(0xFF1A103D)
    val NightInk = Color(0xFF241A54)
    val CloudWhite = Color(0xFFF8F7FF)
}

private val LightColors = lightColorScheme(
    primary = YusufColors.PlasmaPurple,
    secondary = YusufColors.PlasmaPink,
    tertiary = YusufColors.PlasmaCyan,
    background = YusufColors.CloudWhite,
    surface = Color.White,
    onPrimary = Color.White,
    onBackground = YusufColors.DeepSpace
)

private val DarkColors = darkColorScheme(
    primary = YusufColors.PlasmaPurple,
    secondary = YusufColors.PlasmaPink,
    tertiary = YusufColors.PlasmaCyan,
    background = YusufColors.DeepSpace,
    surface = YusufColors.NightInk,
    onPrimary = Color.White,
    onBackground = YusufColors.CloudWhite
)

val PlayfulTypography = Typography().let { base ->
    base.copy(
        headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
        headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold)
    )
}

@Composable
fun YusufTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = PlayfulTypography,
        content = content
    )
}
