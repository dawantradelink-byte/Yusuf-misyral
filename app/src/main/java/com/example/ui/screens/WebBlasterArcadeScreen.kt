package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.YusufLearnViewModel
import com.example.data.AssetLanguage
import kotlinx.coroutines.isActive
import kotlin.random.Random

private data class Bubble(
    val letter: String,
    var x: Float,
    var y: Float,
    var vy: Float,
    val radius: Float,
    val isTarget: Boolean,
    var webbed: Boolean = false
)

@Composable
fun WebBlasterArcadeScreen(viewModel: YusufLearnViewModel, onBack: () -> Unit) {
    val bubbles = remember { mutableStateListOf<Bubble>() }
    var score by remember { mutableIntStateOf(0) }
    var target by remember { mutableStateOf("A") }
    var running by remember { mutableStateOf(true) }
    var lastFrame by remember { mutableLongStateOf(0L) }
    var spawnTimer by remember { mutableFloatStateOf(0f) }
    var widthPx by remember { mutableFloatStateOf(800f) }
    var heightPx by remember { mutableFloatStateOf(600f) }
    val random = remember { Random(11) }
    val alphabet = remember { listOf("A", "B", "C", "অ", "আ", "ই", "১", "২") }

    fun spawn() {
        val isTarget = random.nextInt(3) == 0
        val letter = if (isTarget) target else alphabet[random.nextInt(alphabet.size)]
        bubbles.add(
            Bubble(
                letter = letter,
                x = random.nextFloat() * (widthPx - 120f) + 60f,
                y = -60f,
                vy = 90f + random.nextFloat() * 60f,
                radius = 52f,
                isTarget = isTarget
            )
        )
    }

    fun reset() {
        bubbles.clear()
        score = 0
        running = true
        lastFrame = 0L
        target = alphabet[random.nextInt(alphabet.size)]
    }

    LaunchedEffect(running) {
        while (isActive && running) {
            withFrameNanos { now ->
                if (lastFrame == 0L) {
                    lastFrame = now
                    return@withFrameNanos
                }
                val dt = (now - lastFrame) / 1_000_000_000f
                lastFrame = now
                spawnTimer += dt
                if (spawnTimer > 1.1f) {
                    spawnTimer = 0f
                    spawn()
                }
                val it = bubbles.listIterator()
                while (it.hasNext()) {
                    val b = it.next()
                    b.y += b.vy * dt
                    if (b.webbed) {
                        b.vy = 0f
                    }
                    if (b.y > heightPx + 80f) {
                        if (b.isTarget && !b.webbed) {
                            score = (score - 5).coerceAtLeast(0)
                        }
                        it.remove()
                    }
                }
            }
        }
    }

    LaunchedEffect(running) {
        if (!running && score != 0) viewModel.finishBlaster(score)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("🕷️ ওয়েব-ব্লাস্টার (IQ)", style = MaterialTheme.typography.titleLarge)
            Text("স্কোর: $score", style = MaterialTheme.typography.titleLarge)
        }
        Text("লক্ষ্য: \"$target\" বাবলে আঙুল দাও! ভুল হলে স্কোর কমবে।", style = MaterialTheme.typography.bodyMedium)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp)
                .pointerInput(target) {
                    detectTapGestures { tap ->
                        val hit = bubbles.firstOrNull { b ->
                            !b.webbed &&
                                (tap - Offset(b.x, b.y)).getDistance() <= b.radius * 1.3f
                        }
                        if (hit != null) {
                            hit.webbed = true
                            if (hit.isTarget) {
                                score += 10
                                viewModel.heroPower =
                                    com.example.ui.components.HeroSuperpower.WEB_BLAST
                                target = alphabet[random.nextInt(alphabet.size)]
                            } else {
                                score = (score - 5).coerceAtLeast(0)
                            }
                        }
                    }
                }
        ) {
            widthPx = size.width
            heightPx = size.height
            drawRect(Color(0xFF141428))
            bubbles.forEach { b ->
                val color = if (b.isTarget) Color(0xFF69F0AE) else Color(0xFF7C4DFF)
                drawCircle(color.copy(alpha = 0.85f), radius = b.radius, center = Offset(b.x, b.y))
                drawCircle(
                    Color.White.copy(alpha = 0.4f),
                    radius = b.radius,
                    center = Offset(b.x, b.y),
                    style = Stroke(width = 3f)
                )
                if (b.webbed) {
                    for (i in 0 until 6) {
                        val angle = Math.PI * i / 3.0
                        drawLine(
                            Color.White,
                            start = Offset(b.x, b.y),
                            end = Offset(
                                b.x + (b.radius * kotlin.math.cos(angle)).toFloat(),
                                b.y + (b.radius * kotlin.math.sin(angle)).toFloat()
                            ),
                            strokeWidth = 2f
                        )
                    }
                }
                drawContext.canvas.nativeCanvas.apply {
                    val paint = android.graphics.Paint().apply {
                        isAntiAlias = true
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = b.radius * 0.9f
                        setColor(0xFFFFFFFF.toInt())
                        isFakeBoldText = true
                    }
                    drawText(b.letter, b.x, b.y + b.radius * 0.3f, paint)
                }
            }
        }

        if (!running) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🏁 শেষ! স্কোর: $score", style = MaterialTheme.typography.titleLarge)
                    Text("প্রতি ২০ স্কোরে ১টা মেডেল! 🏅", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { reset(); running = true }) {
                            Text("🔁 আবার খেলো")
                        }
                        OutlinedButton(onClick = onBack) {
                            Text("🏠 হোমে ফেরো")
                        }
                    }
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { running = false }) {
                    Text("⏸️ থামাও")
                }
                OutlinedButton(onClick = onBack) {
                    Text("🏠 হোম")
                }
            }
        }
    }
}
