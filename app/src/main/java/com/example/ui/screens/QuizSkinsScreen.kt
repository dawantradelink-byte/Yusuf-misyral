package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.YusufLearnViewModel
import com.example.data.SkinCatalog
import com.example.ui.theme.ChunkyButton
import com.example.ui.theme.ConfettiBurst
import com.example.ui.theme.SectionTitle
import com.example.ui.theme.YusufColors

private val SkinTint = Color(0xFFEDE7FF)

@Composable
fun QuizSkinsScreen(viewModel: YusufLearnViewModel) {
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val lesson = viewModel.currentLesson
    var confettiTrigger by remember { mutableIntStateOf(0) }
    val lastResult = viewModel.lastQuizResult

    LaunchedEffect(lastResult) {
        if (lastResult == true) confettiTrigger++
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionTitle("কুইজ ও পুরস্কার", "🏆")
            Surface(shape = RoundedCornerShape(22.dp), color = YusufColors.Sunshine) {
                Text(
                    "🏅 ${progress.medals} মেডেল",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        if (lesson == null) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp)) {
                    Text("প্রথমে একটা পাঠ শুরু করো!", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))
                    ChunkyButton(
                        text = "পাঠ শুরু করো",
                        emoji = "🚀",
                        colors = listOf(YusufColors.SkyCyan, Color(0xFF2196C9)),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { viewModel.startLesson() }
                    )
                }
            }
        } else {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp)) {
                    Text(lesson.quizQuestion, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(14.dp))
                    lesson.quizOptions.forEachIndexed { index, option ->
                        ChunkyButton(
                            text = option,
                            emoji = "",
                            colors = if (index % 2 == 0) {
                                listOf(YusufColors.SkyCyan, Color(0xFF2196C9))
                            } else {
                                listOf(YusufColors.CandyPink, Color(0xFFD94F86))
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            onClick = { viewModel.answerQuiz(index) }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    when (lastResult) {
                        true -> {
                            ConfettiBurst(trigger = confettiTrigger)
                            Text(
                                "🎉 সঠিক! ${lesson.rewardMedal}",
                                color = Color(0xFF2E7D32),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        false -> Text(
                            "😅 আবার চেষ্টা করো, হিরো! ভুল থেকেই শেখা হয়!",
                            color = Color(0xFFC62828),
                            style = MaterialTheme.typography.titleMedium
                        )
                        null -> {}
                    }
                }
            }
        }

        SectionTitle("স্কিন দোকান", "🎨")
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(SkinCatalog.skins) { skin ->
                val unlocked = skin.id in progress.unlockedSkins
                val active = progress.activeSkin == skin.id
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = if (active) SkinTint else MaterialTheme.colorScheme.surface,
                    shadowElevation = 3.dp,
                    onClick = { if (unlocked) viewModel.equipSkin(skin.id) }
                ) {
                    Column(
                        Modifier
                            .padding(14.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(skin.emoji, style = MaterialTheme.typography.headlineLarge)
                        Text(skin.name, style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = when {
                                active -> "✅ পরা আছে"
                                unlocked -> "ট্যাপ করে পরো"
                                else -> "🔒 ${skin.requiredMedals} মেডেল"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (unlocked) YusufColors.HeroPurple else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }

        SectionTitle("ট্রফি তাক", "🏆")
        if (progress.trophies.isEmpty()) {
            Text("মেডেল জিতলেই ট্রফি মিলবে! 💪", style = MaterialTheme.typography.bodyLarge)
        } else {
            Text("  " + progress.trophies.joinToString("   "), style = MaterialTheme.typography.bodyLarge)
        }
        Spacer(Modifier.height(24.dp))
    }
}
