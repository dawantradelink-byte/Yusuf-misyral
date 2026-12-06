package com.example.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.sin

fun Modifier.plasmorphism(
    corner: Dp = 28.dp,
    glow: Color = YusufColors.PlasmaPurple
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "plasmaGlow")
    val pulse by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "glowPulse"
    )
    this
        .drawBehind {
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(glow.copy(alpha = 0.35f * pulse), Color.Transparent),
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = size.maxDimension * 0.9f
                )
            )
        }
        .clip(RoundedCornerShape(corner))
        .background(
            brush = Brush.linearGradient(
                listOf(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f),
                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
                )
            )
        )
        .border(
            width = 1.5.dp,
            brush = Brush.linearGradient(
                listOf(
                    glow.copy(alpha = 0.7f * pulse),
                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
                )
            ),
            shape = RoundedCornerShape(corner)
        )
}

fun Modifier.playfulPress(): Modifier = composed {
    val pressed = remember { Animatable(1f) }
    graphicsLayer {
        scaleX = pressed.value
        scaleY = pressed.value
    }
}

@Composable
fun SectionTitle(text: String, emoji: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = emoji, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.size(8.dp))
        Text(text = text, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
fun StatChip(emoji: String, label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        tonalElevation = 3.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "$emoji $value", style = MaterialTheme.typography.titleLarge)
            Text(text = label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun CareMeter(care: Float) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = YusufColors.PlasmaYellow
            )
            Spacer(Modifier.size(6.dp))
            Text("হিরোর শক্তি", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { care.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(6.dp)),
            color = if (care > 0.5f) YusufColors.PlasmaGreen else YusufColors.PlasmaYellow
        )
    }
}

@Composable
fun FloatingOrb(size: Dp, color: Color, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "orb")
    val float by transition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Reverse),
        label = "orbFloat"
    )
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { translationY = float; alpha = 0.6f + 0.2f * sin(float) }
            .background(Brush.radialGradient(listOf(color.copy(alpha = 0.8f), Color.Transparent)), RoundedCornerShape(50))
    )
}
