package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.YusufLearnViewModel
import com.example.ai.KidPath
import com.example.ui.theme.ChunkyButton
import com.example.ui.theme.SectionTitle
import com.example.ui.theme.YusufColors
import kotlin.math.sin

private fun bnDigits(n: Int): String =
    n.toString().map { "০১২৩৪৫৬৭৮৯"[it - '0'] }.joinToString("")

@Composable
fun LessonPathScreen(
    viewModel: YusufLearnViewModel,
    onStartLesson: (Int) -> Unit,
    onFreePractice: () -> Unit,
    onBack: () -> Unit
) {
    val progress by viewModel.progress.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionTitle("পাঠের পথ", "🪜")
            OutlinedButton(onClick = onBack) {
                Text("🏠 হোম")
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Column(Modifier.padding(14.dp)) {
                Text(
                    "🎯 এখন: ধাপ ${bnDigits(progress.pathProgress + 1)} / ${bnDigits(KidPath.totalSteps)}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "কুইজ জিতলে পরের ধাপ খুলে যাবে! 🔒➡️⭐",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            itemsIndexed(KidPath.steps) { index, step ->
                val state = when {
                    index < progress.pathProgress -> PathNodeState.DONE
                    index == progress.pathProgress -> PathNodeState.CURRENT
                    else -> PathNodeState.LOCKED
                }
                val waveX = (sin(index * 0.9) * 56).dp
                PathNode(
                    number = index + 1,
                    emoji = step.emoji,
                    state = state,
                    modifier = Modifier.offset(x = waveX)
                ) {
                    viewModel.startStepLesson(index)
                    if (state != PathNodeState.LOCKED) onStartLesson(index)
                }
                if (index != KidPath.steps.lastIndex) {
                    Box(
                        modifier = Modifier
                            .size(width = 6.dp, height = 26.dp)
                            .background(
                                Color.White.copy(alpha = 0.55f),
                                RoundedCornerShape(3.dp)
                            )
                    )
                }
            }
        }

        ChunkyButton(
            text = "ফ্রি প্র্যাকটিস (AI বাছবে)",
            emoji = "🤖",
            colors = listOf(YusufColors.SkyCyan, Color(0xFF2196C9)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            onClick = {
                viewModel.startLesson()
                onFreePractice()
            }
        )
        Spacer(Modifier.height(20.dp))
    }
}

enum class PathNodeState { DONE, CURRENT, LOCKED }

@Composable
fun PathNode(
    number: Int,
    emoji: String,
    state: PathNodeState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val pulse = rememberInfiniteTransition(label = "pathPulse")
    val scale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (state == PathNodeState.CURRENT) 1.12f else 1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "pathScale"
    )
    val (colors, icon, border) = when (state) {
        PathNodeState.DONE -> Triple(
            listOf(YusufColors.MintGreen, Color(0xFF2BB673)),
            "✓",
            Color.White.copy(alpha = 0.7f)
        )
        PathNodeState.CURRENT -> Triple(
            listOf(YusufColors.Sunshine, YusufColors.SunsetOrange),
            "⭐",
            Color.White
        )
        PathNodeState.LOCKED -> Triple(
            listOf(Color(0xFF9E9E9E), Color(0xFF616161)),
            "🔒",
            Color.White.copy(alpha = 0.35f)
        )
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .size(88.dp)
                .background(Brush.verticalGradient(colors), CircleShape)
                .border(4.dp, border, CircleShape)
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(icon, style = MaterialTheme.typography.headlineSmall)
                Text(
                    emoji,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (state == PathNodeState.LOCKED) Color.White.copy(alpha = 0.5f) else Color.White
                )
            }
        }
        Text(
            "ধাপ ${bnDigits(number)}",
            style = MaterialTheme.typography.labelMedium,
            color = if (state == PathNodeState.LOCKED) Color.White.copy(alpha = 0.5f) else Color.White,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
