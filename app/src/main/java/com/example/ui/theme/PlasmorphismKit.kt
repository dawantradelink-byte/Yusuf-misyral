package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.sin

fun Modifier.plasmorphism(
    corner: Dp = 28.dp,
    glow: Color = YusufColors.HeroPurple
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

@Composable
fun ChunkyButton(
    text: String,
    emoji: String,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    rainbow: Boolean = false,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = 0.32f,
            stiffness = 620f
        ),
        label = "chunkyPress"
    )
    val hueShift by rememberInfiniteTransition(label = "hue").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(5000), RepeatMode.Restart),
        label = "hueShift"
    )
    val activeColors = if (rainbow) {
        listOf(
            Color.hsv(hueShift, 0.75f, 1f),
            Color.hsv((hueShift + 60f) % 360f, 0.75f, 1f),
            Color.hsv((hueShift + 120f) % 360f, 0.75f, 1f)
        )
    } else {
        colors
    }
    val sweep by rememberInfiniteTransition(label = "sweep").animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Restart),
        label = "glossSweep"
    )
    val alpha = if (enabled) 1f else 0.5f

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .drawBehind {
                val last = activeColors.last()
                val shadowColor = Color(
                    red = last.red * 0.55f,
                    green = last.green * 0.55f,
                    blue = last.blue * 0.55f
                )
                drawRoundRect(
                    color = shadowColor,
                    topLeft = Offset(0f, 8f),
                    size = size,
                    cornerRadius = CornerRadius(26f)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(activeColors),
                    size = size.copy(height = size.height - 8f),
                    cornerRadius = CornerRadius(26f)
                )
                drawRoundRect(
                    brush = Brush.linearGradient(
                        0.0f to Color.Transparent,
                        0.5f to Color.White.copy(alpha = 0.35f),
                        1.0f to Color.Transparent,
                        start = Offset(size.width * sweep, 0f),
                        end = Offset(size.width * (sweep + 0.35f), size.height)
                    ),
                    topLeft = Offset.Zero,
                    size = size.copy(height = size.height - 8f),
                    cornerRadius = CornerRadius(26f)
                )
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(vertical = 14.dp, horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$emoji  $text",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            textAlign = TextAlign.Center
        )
    }
}

fun Modifier.liquidGlass(corner: Dp = 28.dp): Modifier = composed {
    this
        .clip(RoundedCornerShape(corner))
        .background(
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.62f),
                    Color.White.copy(alpha = 0.28f),
                    Color.White.copy(alpha = 0.50f)
                )
            )
        )
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.95f),
                    Color.White.copy(alpha = 0.25f),
                    Color.White.copy(alpha = 0.7f)
                )
            ),
            shape = RoundedCornerShape(corner)
        )
        .drawBehind {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.45f), Color.Transparent),
                    startY = 0f,
                    endY = size.height * 0.45f
                ),
                size = size.copy(height = size.height * 0.45f),
                cornerRadius = CornerRadius(corner.toPx())
            )
        }
}

@Composable
fun AnimatedGlassBackdrop(content: @Composable () -> Unit) {
    val transition = rememberInfiniteTransition(label = "backdrop")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000), RepeatMode.Reverse),
        label = "bgShift"
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    0f to lerpC(Color(0xFFF6F3FF), Color(0xFFEDE7FF), shift),
                    0.5f to lerpC(Color(0xFFFFF0F6), Color(0xFFE8F7FF), shift),
                    1f to lerpC(Color(0xFFE8F9FF), Color(0xFFF3E8FF), shift)
                )
            )
    ) {
        FloatingOrb(140.dp, YusufColors.SkyCyan.copy(alpha = 0.35f), Modifier.align(Alignment.TopEnd).padding(top = 60.dp))
        FloatingOrb(110.dp, YusufColors.CandyPink.copy(alpha = 0.3f), Modifier.align(Alignment.CenterStart).padding(start = 10.dp))
        FloatingOrb(160.dp, YusufColors.HeroPurple.copy(alpha = 0.25f), Modifier.align(Alignment.BottomEnd).padding(bottom = 120.dp))
        FloatingOrb(90.dp, YusufColors.Sunshine.copy(alpha = 0.4f), Modifier.align(Alignment.BottomStart).padding(start = 30.dp, bottom = 60.dp))
        content()
    }
}

private fun lerpC(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = 1f
)

@Composable
fun GradientActionCard(
    emoji: String,
    title: String,
    subtitle: String,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cardPress"
    )
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                val last = colors.last()
                val shadowColor = Color(
                    red = last.red * 0.6f,
                    green = last.green * 0.6f,
                    blue = last.blue * 0.6f
                )
                drawRoundRect(shadowColor, Offset(0f, 6f), size, CornerRadius(30f))
                drawRoundRect(
                    Brush.verticalGradient(colors),
                    size = size.copy(height = size.height - 6f),
                    cornerRadius = CornerRadius(30f)
                )
                drawCircle(
                    Color.White.copy(alpha = 0.22f),
                    radius = 44f,
                    center = Offset(size.width - 30f, 32f)
                )
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(16.dp)
    ) {
        Column {
            Text(emoji, style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(6.dp))
            Text(title, style = MaterialTheme.typography.titleLarge, color = Color.White)
            Text(
                subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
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
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.size(6.dp))
            Column {
                Text(value, style = MaterialTheme.typography.titleLarge)
                Text(label, style = MaterialTheme.typography.labelSmall)
            }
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
                tint = YusufColors.Sunshine
            )
            Spacer(Modifier.size(6.dp))
            Text("হিরোর শক্তি", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { care.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(8.dp)),
            color = if (care > 0.5f) YusufColors.MintGreen else YusufColors.SunsetOrange,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
fun ConfettiBurst(trigger: Int) {
    val progress = remember { Animatable(1f) }
    val seeds = remember {
        (0 until 40).map { Triple(Math.random().toFloat(), Math.random().toFloat(), Math.random().toFloat()) }
    }
    val palette = listOf(
        YusufColors.CandyPink,
        YusufColors.Sunshine,
        YusufColors.MintGreen,
        YusufColors.SkyCyan,
        YusufColors.HeroPurple
    )
    LaunchedEffect(trigger) {
        if (trigger > 0) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(1400))
        }
    }
    Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
        if (progress.value < 1f) {
            val p = progress.value
            seeds.forEachIndexed { i, (a01, d01, s01) ->
                val fall = p * size.height * (0.6f + d01 * 0.6f)
                val x = a01 * size.width + sin(p * 8f + i.toFloat()) * 18f
                val y = -20f + fall
                drawCircle(
                    palette[i % palette.size].copy(alpha = (1f - p).coerceIn(0f, 1f)),
                    radius = 5f + s01 * 7f,
                    center = Offset(x, y)
                )
            }
        }
    }
}

@Composable
fun FloatingOrb(size: Dp, color: Color, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "orb")
    val float by transition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(tween(2400), RepeatMode.Reverse),
        label = "orbFloat"
    )
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { translationY = float; alpha = 0.55f + 0.2f * sin(float) }
            .background(
                Brush.radialGradient(listOf(color.copy(alpha = 0.8f), Color.Transparent)),
                CircleShape
            )
    )
}
