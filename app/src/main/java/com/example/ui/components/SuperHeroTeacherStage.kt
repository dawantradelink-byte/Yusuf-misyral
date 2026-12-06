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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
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
            .size(160.dp)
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
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = 4.dp,
                    bottomEnd = 18.dp
                ),
                color = Color.White,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp)
            ) {
                Text(
                    text = speech,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF2D2350),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
        PlayfulHeroCanvas(
            skin = skin,
            power = power,
            modifier = Modifier
                .size(140.dp)
                .align(Alignment.BottomStart)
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
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "hover"
    )
    val wave by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing)),
        label = "wave"
    )
    val blinkClock by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing)),
        label = "blink"
    )
    val shieldSpin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing)),
        label = "shield"
    )
    val celebrate = remember { Animatable(1f) }
    LaunchedEffect(power) {
        if (power == HeroSuperpower.CELEBRATE_FLIP) {
            celebrate.snapTo(0f)
            celebrate.animateTo(1f, tween(1100, easing = LinearEasing))
        } else {
            celebrate.snapTo(1f)
        }
    }
    val confettiColors = remember(skin.id) {
        listOf(
            Color(0xFFFF6FB5), Color(0xFFFFD54F), Color(0xFF69F0AE),
            Color(0xFF00E5FF), Color(0xFFB388FF)
        )
    }
    val confettiSeeds = remember(skin.id) {
        (0 until 26).map {
            Triple(Math.random().toFloat(), Math.random().toFloat(), Math.random().toFloat())
        }
    }

    val body = Color(skin.bodyColor)
    val bodyDark = darken(body, 0.72f)
    val bodyLight = lighten(body, 1.25f)
    val cape = Color(skin.capeColor)
    val capeDark = darken(cape, 0.7f)
    val accent = Color(0xFFFFD54F)

    Canvas(
        modifier = modifier.graphicsLayer {
            translationY = hover
            rotationZ = if (power == HeroSuperpower.CELEBRATE_FLIP) 360f * celebrate.value else 0f
        }
    ) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val isCelebrating = power == HeroSuperpower.CELEBRATE_FLIP && celebrate.value < 1f

        drawGroundShadow(cx, h, hover)
        drawAura(cx, h, body, wave)

        if (power == HeroSuperpower.STAR_SHIELD) {
            drawStarShield(cx, h * 0.46f, shieldSpin, accent)
        }
        if (isCelebrating) {
            drawConfetti(cx, h * 0.4f, celebrate.value, confettiSeeds, confettiColors)
        }

        val armSwing = sin(wave) * 0.12f
        val armLeftAngle = when {
            power == HeroSuperpower.CELEBRATE_FLIP -> -2.5f
            else -> 2.35f + armSwing
        }
        val armRightAngle = when {
            power == HeroSuperpower.CELEBRATE_FLIP -> -0.65f
            power == HeroSuperpower.WEB_BLAST -> 0.05f
            else -> 0.8f - armSwing
        }

        drawCape(cx, h, cape, capeDark, wave)
        drawLeg(cx, cx - w * 0.10f, h * 0.72f, w, h, bodyDark, cape)
        drawLeg(cx, cx + w * 0.10f, h * 0.72f, w, h, bodyDark, cape)

        drawTorso(cx, h, w, body, bodyDark, bodyLight, accent)
        drawRimLights(cx, h, w, bodyLight)
        drawArm(cx, h, w, body, bodyLight, cape, angle = armLeftAngle, left = true)
        drawArm(cx, h, w, body, bodyLight, cape, angle = armRightAngle, left = false)

        drawHead(cx, h, w, power, blinkClock, wave, accent)
        if (power == HeroSuperpower.WEB_BLAST) {
            drawWebShot(cx, h, w)
        }
        drawSparkles(cx, h, w, wave, accent)
    }
}

private fun DrawScope.drawGroundShadow(cx: Float, h: Float, hover: Float) {
    val shrink = 1f - (hover + 8f) / 48f
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.Black.copy(alpha = 0.18f), Color.Transparent),
            center = Offset(cx, h * 0.96f),
            radius = 60f * shrink
        ),
        topLeft = Offset(cx - 46f * shrink, h * 0.93f),
        size = Size(92f * shrink, 16f)
    )
}

private fun DrawScope.drawAura(cx: Float, h: Float, body: Color, wave: Float) {
    val w = size.width
    val bloom = 0.22f + 0.08f * sin(wave)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(body.copy(alpha = bloom * 0.5f), Color.Transparent),
            center = Offset(cx, h * 0.48f)
        ),
        radius = w * 0.62f,
        center = Offset(cx, h * 0.48f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(body.copy(alpha = bloom), Color.Transparent),
            center = Offset(cx, h * 0.48f)
        ),
        radius = w * 0.46f,
        center = Offset(cx, h * 0.48f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
            center = Offset(cx, h * 0.48f)
        ),
        radius = w * 0.30f,
        center = Offset(cx, h * 0.48f)
    )
}

private fun DrawScope.drawRimLights(cx: Float, h: Float, w: Float, bodyLight: Color) {
    drawArc(
        brush = Brush.sweepGradient(
            0f to Color.Transparent,
            0.4f to bodyLight.copy(alpha = 0.85f),
            0.75f to Color.Transparent,
            1f to Color.Transparent
        ),
        startAngle = 120f,
        sweepAngle = 200f,
        useCenter = false,
        topLeft = Offset(cx - w * 0.155f, h * 0.40f),
        size = Size(w * 0.31f, h * 0.33f),
        style = Stroke(width = 5f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawCape(cx: Float, h: Float, cape: Color, capeDark: Color, wave: Float) {
    val w = size.width
    val flutter = sin(wave * 1.7f) * 0.06f
    val path = Path().apply {
        moveTo(cx - w * 0.17f, h * 0.34f)
        cubicTo(
            cx - w * (0.52f + flutter), h * 0.42f,
            cx - w * (0.38f - flutter), h * 0.75f,
            cx - w * 0.06f, h * 0.74f
        )
        lineTo(cx + w * 0.06f, h * 0.74f)
        cubicTo(
            cx + w * (0.38f + flutter), h * 0.75f,
            cx + w * (0.52f + flutter), h * 0.42f,
            cx + w * 0.17f, h * 0.34f
        )
        close()
    }
    drawPath(path, Brush.verticalGradient(listOf(cape, capeDark), startY = h * 0.3f, endY = h * 0.8f))
}

private fun DrawScope.drawLeg(cx: Float, legX: Float, topY: Float, w: Float, h: Float, bodyDark: Color, cape: Color) {
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(bodyDark, cape)),
        topLeft = Offset(legX - w * 0.045f, topY),
        size = Size(w * 0.09f, h * 0.14f),
        cornerRadius = CornerRadius(w * 0.04f)
    )
    drawRoundRect(
        color = Color(0xFF37324E),
        topLeft = Offset(legX - w * 0.06f, topY + h * 0.115f),
        size = Size(w * 0.12f, h * 0.055f),
        cornerRadius = CornerRadius(w * 0.05f)
    )
}

private fun DrawScope.drawTorso(
    cx: Float, h: Float, w: Float,
    body: Color, bodyDark: Color, bodyLight: Color, accent: Color
) {
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(bodyLight, body, bodyDark)),
        topLeft = Offset(cx - w * 0.155f, h * 0.40f),
        size = Size(w * 0.31f, h * 0.33f),
        cornerRadius = CornerRadius(w * 0.13f)
    )
    drawCircle(
        brush = Brush.radialGradient(listOf(accent, Color(0xFFFFB300))),
        radius = w * 0.075f,
        center = Offset(cx, h * 0.52f)
    )
    val bolt = Path().apply {
        moveTo(cx + w * 0.012f, h * 0.475f)
        lineTo(cx - w * 0.022f, h * 0.528f)
        lineTo(cx + w * 0.002f, h * 0.528f)
        lineTo(cx - w * 0.012f, h * 0.568f)
        lineTo(cx + w * 0.024f, h * 0.512f)
        lineTo(cx + w * 0.001f, h * 0.512f)
        close()
    }
    drawPath(bolt, Color(0xFF7A5A00))
}

private fun DrawScope.drawArm(
    cx: Float, h: Float, w: Float,
    body: Color, bodyLight: Color, cape: Color,
    angle: Float, left: Boolean
) {
    val shoulderX = cx + (if (left) -w * 0.14f else w * 0.14f)
    val shoulderY = h * 0.44f
    val handX = shoulderX + cos(angle) * w * 0.22f * (if (left) -1f else 1f)
    val handY = shoulderY + sin(angle) * h * 0.22f
    drawLine(
        brush = Brush.linearGradient(listOf(bodyLight, body)),
        start = Offset(shoulderX, shoulderY),
        end = Offset(handX, handY),
        strokeWidth = w * 0.075f,
        cap = StrokeCap.Round
    )
    drawCircle(Color(0xFFFF6FB5), radius = w * 0.062f, center = Offset(handX, handY))
    drawCircle(
        Color.White.copy(alpha = 0.35f),
        radius = w * 0.022f,
        center = Offset(handX - w * 0.015f, handY - w * 0.02f)
    )
}

private fun DrawScope.drawHead(
    cx: Float, h: Float, w: Float,
    power: HeroSuperpower, blinkClock: Float, wave: Float, accent: Color
) {
    val headR = w * 0.185f
    val headY = h * 0.245f
    val tilt = sin(wave) * 0.04f
    withTransform({ rotate(degrees = tilt * 30f, pivot = Offset(cx, headY)) }) {
        val skinTone = Color(0xFFFFE3C2)
        val skinShade = Color(0xFFF3C89E)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(skinTone, skinShade),
                center = Offset(cx - headR * 0.3f, headY - headR * 0.35f),
                radius = headR * 2.1f
            ),
            radius = headR,
            center = Offset(cx, headY)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.5f), Color.Transparent),
                center = Offset(cx - headR * 0.35f, headY - headR * 0.45f)
            ),
            radius = headR * 0.55f,
            center = Offset(cx - headR * 0.35f, headY - headR * 0.45f)
        )

        val hair = Path().apply {
            moveTo(cx - headR * 0.9f, headY - headR * 0.35f)
            quadraticBezierTo(cx, headY - headR * 1.5f, cx + headR * 0.9f, headY - headR * 0.35f)
            quadraticBezierTo(cx, headY - headR * 0.75f, cx - headR * 0.9f, headY - headR * 0.35f)
            close()
        }
        drawPath(hair, Color(0xFF3B2A1A))
        drawCircle(
            color = Color(0xFF3B2A1A),
            radius = headR * 0.14f,
            center = Offset(cx + headR * 0.25f, headY - headR * 0.92f)
        )

        val maskTop = headY - headR * 0.42f
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(darken(Color(0xFF6C4DF6), 0.9f), Color(0xFF3D2E8C)),
                startY = maskTop,
                endY = maskTop + headR
            ),
            topLeft = Offset(cx - headR * 0.98f, maskTop),
            size = Size(headR * 1.96f, headR * 0.78f),
            cornerRadius = CornerRadius(headR * 0.42f)
        )

        val blinkT = if (blinkClock > 0.93f) (blinkClock - 0.93f) / 0.07f else 1f
        val eyeOpen = if (power == HeroSuperpower.STAR_SHIELD && blinkClock < 0.5f) 0.25f else blinkT
        val eyeWhiteH = headR * 0.30f * eyeOpen
        val lookX = sin(wave * 0.6f) * headR * 0.08f

        val eyeL = Offset(cx - headR * 0.36f, headY - headR * 0.05f)
        val eyeR = Offset(cx + headR * 0.36f, headY - headR * 0.05f)

        drawOval(Color.White, topLeft = Offset(eyeL.x - headR * 0.17f, eyeL.y - eyeWhiteH / 2f), size = Size(headR * 0.34f, eyeWhiteH))
        drawOval(Color.White, topLeft = Offset(eyeR.x - headR * 0.17f, eyeR.y - eyeWhiteH / 2f), size = Size(headR * 0.34f, eyeWhiteH))
        if (eyeOpen > 0.3f) {
            val pupilR = headR * 0.10f
            drawCircle(Color(0xFF2D2350), pupilR, Offset(eyeL.x + lookX, eyeL.y))
            drawCircle(Color(0xFF2D2350), pupilR, Offset(eyeR.x + lookX, eyeR.y))
            drawCircle(Color.White, pupilR * 0.35f, Offset(eyeL.x + lookX - pupilR * 0.35f, eyeL.y - pupilR * 0.4f))
            drawCircle(Color.White, pupilR * 0.35f, Offset(eyeR.x + lookX - pupilR * 0.35f, eyeR.y - pupilR * 0.4f))
        }

        val browY = headY - headR * 0.34f
        val browTilt = when (power) {
            HeroSuperpower.WEB_BLAST -> 14f
            else -> -4f
        }
        drawLine(
            Color(0xFF3B2A1A),
            Offset(eyeL.x - headR * 0.16f, browY + (if (power == HeroSuperpower.WEB_BLAST) headR * 0.08f else 0f)),
            Offset(eyeL.x + headR * 0.16f, browY - headR * 0.04f),
            strokeWidth = headR * 0.08f,
            cap = StrokeCap.Round
        )
        drawLine(
            Color(0xFF3B2A1A),
            Offset(eyeR.x - headR * 0.16f, browY - headR * 0.04f),
            Offset(eyeR.x + headR * 0.16f, browY + (if (power == HeroSuperpower.WEB_BLAST) headR * 0.08f else 0f)),
            strokeWidth = headR * 0.08f,
            cap = StrokeCap.Round
        )

        drawCircle(Color(0xFFFFB3C7).copy(alpha = 0.55f), headR * 0.12f, Offset(cx - headR * 0.62f, headY + headR * 0.28f))
        drawCircle(Color(0xFFFFB3C7).copy(alpha = 0.55f), headR * 0.12f, Offset(cx + headR * 0.62f, headY + headR * 0.28f))

        val mouthY = headY + headR * 0.42f
        if (power == HeroSuperpower.CELEBRATE_FLIP) {
            drawOval(
                Color(0xFF8C2F39),
                topLeft = Offset(cx - headR * 0.22f, mouthY - headR * 0.14f),
                size = Size(headR * 0.44f, headR * 0.28f)
            )
            drawOval(
                Color(0xFFFF8A9B),
                topLeft = Offset(cx - headR * 0.13f, mouthY - headR * 0.02f),
                size = Size(headR * 0.26f, headR * 0.12f)
            )
        } else {
            drawArc(
                Color(0xFF8C2F39),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - headR * 0.26f, mouthY - headR * 0.2f),
                size = Size(headR * 0.52f, headR * 0.34f),
                style = Stroke(width = headR * 0.07f, cap = StrokeCap.Round)
            )
        }

        drawRoundRect(
            brush = Brush.verticalGradient(listOf(accent, Color(0xFFFFB300))),
            topLeft = Offset(cx - headR * 0.06f, headY - headR * 1.28f),
            size = Size(headR * 0.12f, headR * 0.28f),
            cornerRadius = CornerRadius(headR * 0.06f)
        )
    }
}

private fun DrawScope.drawWebShot(cx: Float, h: Float, w: Float) {
    val start = Offset(cx + w * 0.3f, h * 0.5f)
    val end = Offset(w * 0.98f, h * 0.28f)
    drawLine(Color.White, start, end, strokeWidth = 5f, cap = StrokeCap.Round)
    val webCx = end
    for (i in 0 until 8) {
        val a = Math.PI * 2.0 * i / 8.0
        drawLine(
            Color.White.copy(alpha = 0.85f),
            webCx,
            Offset(webCx.x + (cos(a) * w * 0.1f).toFloat(), webCx.y + (sin(a) * w * 0.1f).toFloat()),
            strokeWidth = 2.5f
        )
    }
    for (r in 1..2) {
        drawCircle(
            Color.White.copy(alpha = 0.7f),
            radius = w * 0.04f * r,
            center = webCx,
            style = Stroke(2f)
        )
    }
}

private fun DrawScope.drawStarShield(cx: Float, cy: Float, spin: Float, accent: Color) {
    val w = size.width
    rotate(spin, pivot = Offset(cx, cy)) {
        val star = Path()
        for (i in 0 until 10) {
            val a = Math.PI * i / 5.0 - Math.PI / 2
            val r = if (i % 2 == 0) w * 0.5f else w * 0.24f
            val p = Offset(cx + (r * cos(a)).toFloat(), cy + (r * sin(a)).toFloat())
            if (i == 0) star.moveTo(p.x, p.y) else star.lineTo(p.x, p.y)
        }
        star.close()
        drawPath(star, accent.copy(alpha = 0.30f))
        drawPath(star, accent, style = Stroke(4f))
    }
}

private fun DrawScope.drawConfetti(
    cx: Float, cy: Float, progress: Float,
    seeds: List<Triple<Float, Float, Float>>,
    colors: List<Color>
) {
    seeds.forEachIndexed { i, (angle01, dist01, size01) ->
        val angle = angle01 * 2f * Math.PI.toFloat()
        val dist = dist01 * size.width * 0.55f * progress
        val p = Offset(cx + cos(angle) * dist, cy + sin(angle) * dist * 0.8f)
        drawCircle(
            colors[i % colors.size].copy(alpha = (1f - progress).coerceIn(0f, 1f)),
            radius = 4f + size01 * 5f,
            center = p
        )
    }
}

private fun DrawScope.drawSparkles(cx: Float, h: Float, w: Float, wave: Float, accent: Color) {
    for (i in 0 until 5) {
        val a = wave + i * 1.26f
        val p = Offset(
            cx + (cos(a.toDouble()).toFloat() * w * 0.42f),
            h * 0.45f + (sin(a.toDouble()).toFloat() * h * 0.4f)
        )
        val s = 3f + 2f * (1f + sin(a * 2f)) / 2f
        drawLine(accent.copy(alpha = 0.8f), Offset(p.x - s, p.y), Offset(p.x + s, p.y), 2.5f)
        drawLine(accent.copy(alpha = 0.8f), Offset(p.x, p.y - s), Offset(p.x, p.y + s), 2.5f)
    }
}

private fun darken(color: Color, factor: Float): Color = Color(
    red = color.red * factor,
    green = color.green * factor,
    blue = color.blue * factor,
    alpha = color.alpha
)

private fun lighten(color: Color, factor: Float): Color = Color(
    red = (color.red * factor).coerceAtMost(1f),
    green = (color.green * factor).coerceAtMost(1f),
    blue = (color.blue * factor).coerceAtMost(1f),
    alpha = color.alpha
)
