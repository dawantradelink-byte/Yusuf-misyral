package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.HeroSkin
import com.example.data.SkinCatalog
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class HeroSuperpower { IDLE_HOVER, WEB_BLAST, STAR_SHIELD, CELEBRATE_FLIP }

@Composable
fun SuperHeroTeacherStage(
    skinId: String,
    power: HeroSuperpower,
    speech: String?,
    modifier: Modifier = Modifier,
    onTap: () -> Unit = {}
) {
    var x by remember { mutableFloatStateOf(40f) }
    var y by remember { mutableFloatStateOf(120f) }
    val skin = SkinCatalog.forId(skinId)

    Box(
        modifier = modifier
            .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
            .size(150.dp)
            .pointerInput(Unit) {
                detectDragGestures { change, drag ->
                    change.consume()
                    x = (x + drag.x).coerceIn(0f, 1200f)
                    y = (y + drag.y).coerceIn(0f, 2400f)
                }
            }
            .pointerInput(Unit) {
                detectTapGestures { onTap() }
            }
    ) {
        if (speech != null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.95f),
                tonalElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 64.dp)
            ) {
                Text(
                    text = speech,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF1A103D),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
        PlayfulHeroCanvas(
            skin = skin,
            power = power,
            modifier = Modifier
                .size(120.dp)
                .align(Alignment.TopStart)
        )
    }
}

@Composable
fun PlayfulHeroCanvas(
    skin: HeroSkin,
    power: HeroSuperpower,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "hero")
    val hover by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "hover"
    )
    val flap by transition.animateFloat(
        initialValue = -18f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(tween(280), RepeatMode.Reverse),
        label = "flap"
    )
    val flip = remember(power) { Animatable(0f) }
    LaunchedEffect(power) {
        if (power == HeroSuperpower.CELEBRATE_FLIP) {
            flip.snapTo(0f)
            flip.animateTo(360f, tween(900, easing = LinearEasing))
        }
    }
    val bodyColor = Color(skin.bodyColor)
    val capeColor = Color(skin.capeColor)

    Canvas(
        modifier = modifier.graphicsLayer {
            translationY = hover
            rotationY = flip.value
        }
    ) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        val glow = Brush.radialGradient(
            colors = listOf(bodyColor.copy(alpha = 0.35f), Color.Transparent),
            center = Offset(cx, h * 0.45f),
            radius = w * 0.75f
        )
        drawCircle(glow, radius = w * 0.55f, center = Offset(cx, h * 0.45f))

        if (power == HeroSuperpower.STAR_SHIELD) {
            val starPath = Path()
            val c = Offset(cx, h * 0.42f)
            for (i in 0 until 10) {
                val angle = Math.PI * i / 5.0 - Math.PI / 2
                val r = if (i % 2 == 0) w * 0.42f else w * 0.2f
                val p = Offset(
                    c.x + (r * cos(angle)).toFloat(),
                    c.y + (r * sin(angle)).toFloat()
                )
                if (i == 0) starPath.moveTo(p.x, p.y) else starPath.lineTo(p.x, p.y)
            }
            starPath.close()
            drawPath(starPath, Color(0xFFFFD54F).copy(alpha = 0.4f))
            drawPath(starPath, Color(0xFFFFD54F), style = Stroke(width = 3f))
        }

        rotate(
            degrees = flap * 0.3f,
            pivot = Offset(cx, h * 0.35f)
        ) {
            val cape = Path().apply {
                moveTo(cx - w * 0.16f, h * 0.3f)
                cubicTo(
                    cx - w * (0.45f + 0.05f * sin(flap * 0.2f)), h * 0.45f,
                    cx - w * 0.3f, h * 0.8f,
                    cx - w * 0.05f, h * 0.75f
                )
                lineTo(cx + w * 0.05f, h * 0.75f)
                cubicTo(
                    cx + w * 0.3f, h * 0.8f,
                    cx + w * (0.45f + 0.05f * sin(flap * 0.2f)), h * 0.45f,
                    cx + w * 0.16f, h * 0.3f
                )
                close()
            }
            drawPath(cape, capeColor)
        }

        drawRoundRect(
            color = bodyColor,
            topLeft = Offset(cx - w * 0.14f, h * 0.3f),
            size = Size(w * 0.28f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.09f)
        )
        drawCircle(Color(0xFFFFD54F), radius = w * 0.07f, center = Offset(cx, h * 0.44f))

        drawCircle(Color(0xFFFFE0B2), radius = w * 0.13f, center = Offset(cx, h * 0.2f))
        drawCircle(Color(0xFF212121), radius = w * 0.022f, center = Offset(cx - w * 0.05f, h * 0.19f))
        drawCircle(Color(0xFF212121), radius = w * 0.022f, center = Offset(cx + w * 0.05f, h * 0.19f))
        drawArc(
            color = Color(0xFF212121),
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx - w * 0.05f, h * 0.2f),
            size = Size(w * 0.1f, h * 0.06f),
            style = Stroke(width = 2.5f)
        )

        drawLine(
            color = bodyColor,
            start = Offset(cx - w * 0.12f, h * 0.36f),
            end = Offset(cx - w * 0.3f, h * (0.5f + 0.03f * sin(flap * 0.25f))),
            strokeWidth = w * 0.05f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = bodyColor,
            start = Offset(cx + w * 0.12f, h * 0.36f),
            end = Offset(cx + w * 0.3f, h * (0.5f - 0.03f * sin(flap * 0.25f))),
            strokeWidth = w * 0.05f,
            cap = StrokeCap.Round
        )

        if (power == HeroSuperpower.WEB_BLAST) {
            for (i in 0..2) {
                drawLine(
                    color = Color.White.copy(alpha = 0.9f - i * 0.25f),
                    start = Offset(cx + w * 0.28f, h * 0.4f),
                    end = Offset(w * (0.95f - i * 0.06f), h * (0.15f + i * 0.2f)),
                    strokeWidth = 3f
                )
            }
        }
    }
}
