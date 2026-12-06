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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.YusufLearnViewModel
import kotlinx.coroutines.isActive
import kotlin.math.sin
import kotlin.random.Random

private data class Obstacle(
    val lane: Int,
    var y: Float,
    val emojiIndex: Int
)

@Composable
fun GamesArcadeScreen(viewModel: YusufLearnViewModel, onBack: () -> Unit) {
    var lane by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var speed by remember { mutableFloatStateOf(420f) }
    var running by remember { mutableStateOf(true) }
    var lastFrame by remember { mutableLongStateOf(0L) }
    var spawnTimer by remember { mutableFloatStateOf(0f) }
    var canvasHeightPx by remember { mutableFloatStateOf(600f) }
    val obstacles = remember { mutableStateListOf<Obstacle>() }
    val random = remember { Random(7) }
    val roadMarks = remember { mutableStateListOf<Float>().apply { addAll(listOf(0f, 0.33f, 0.66f)) } }

    fun reset() {
        lane = 1
        score = 0
        speed = 420f
        obstacles.clear()
        running = true
        lastFrame = 0L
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
                if (spawnTimer > 0.9f) {
                    spawnTimer = 0f
                    obstacles.add(Obstacle(random.nextInt(3), -0.1f * canvasHeightPx, random.nextInt(3)))
                }
                val iterator = obstacles.listIterator()
                while (iterator.hasNext()) {
                    val o = iterator.next()
                    o.y += speed * dt
                    if (o.y > canvasHeightPx) {
                        iterator.remove()
                        score += 10
                        speed += 6f
                    } else if (o.lane == lane && o.y > canvasHeightPx * 0.72f && o.y < canvasHeightPx * 0.92f) {
                        running = false
                    }
                }
                for (i in roadMarks.indices) {
                    roadMarks[i] = (roadMarks[i] + speed * dt / canvasHeightPx) % 1f
                }
            }
        }
    }

    LaunchedEffect(running) {
        if (!running && score > 0) viewModel.finishRace(score)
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
            Text("🏎️ সুপারহিরো রেস", style = MaterialTheme.typography.titleLarge)
            Text("স্কোর: $score", style = MaterialTheme.typography.titleLarge)
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val third = size.width / 3f
                        lane = when {
                            offset.x < third -> 0
                            offset.x < third * 2 -> 1
                            else -> 2
                        }
                    }
                }
        ) {
            canvasHeightPx = size.height
            val w = size.width
            val laneWidth = w / 3f

            drawRect(Color(0xFF2B2B3A))
            for (i in 0 until 3) {
                drawRect(
                    color = if (i == lane) Color(0xFF3A3A52) else Color(0xFF32324A),
                    topLeft = Offset(i * laneWidth + 4f, 0f),
                    size = Size(laneWidth - 8f, size.height)
                )
            }
            roadMarks.forEachIndexed { index, t ->
                for (laneIdx in 0..2) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.5f),
                        topLeft = Offset(laneIdx * laneWidth + laneWidth / 2f - 3f, t * size.height),
                        size = Size(6f, size.height * 0.06f),
                        cornerRadius = CornerRadius(6f)
                    )
                }
            }

            obstacles.forEach { o ->
                val cx = o.lane * laneWidth + laneWidth / 2f
                drawCircle(
                    color = when (o.emojiIndex) {
                        0 -> Color(0xFFEF5350)
                        1 -> Color(0xFFFFCA28)
                        else -> Color(0xFF66BB6A)
                    },
                    radius = laneWidth * 0.28f,
                    center = Offset(cx, o.y)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.35f),
                    radius = laneWidth * 0.12f,
                    center = Offset(cx - laneWidth * 0.08f, o.y - laneWidth * 0.08f)
                )
            }

            val heroX = lane * laneWidth + laneWidth / 2f
            val heroY = size.height * 0.82f
            rotate(degrees = 4f * sin(score * 0.1f), pivot = Offset(heroX, heroY)) {
                drawRoundRect(
                    color = Color(0xFF7C4DFF),
                    topLeft = Offset(heroX - laneWidth * 0.25f, heroY - 60f),
                    size = Size(laneWidth * 0.5f, 120f),
                    cornerRadius = CornerRadius(24f)
                )
                drawCircle(Color(0xFFFFE0B2), radius = 26f, center = Offset(heroX, heroY - 80f))
                drawCircle(
                    Color(0xFF00E5FF).copy(alpha = 0.6f),
                    radius = 40f,
                    center = Offset(heroX, heroY + 70f)
                )
            }
        }

        if (!running) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("💥 ক্র্যাশ! স্কোর: $score", style = MaterialTheme.typography.titleLarge)
                    Text("প্রতি ৫০ স্কোরে ১টা মেডেল! 🏅", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { reset() }) {
                            Text("🔁 আবার খেলো")
                        }
                        OutlinedButton(onClick = onBack) {
                            Text("🏠 হোমে ফেরো")
                        }
                    }
                }
            }
        }

        Text(
            "👆 রাস্তায় ট্যাপ করো: বাঁয়ে / মাঝে / ডানে — বাধা এড়িয়ে যাও!",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
