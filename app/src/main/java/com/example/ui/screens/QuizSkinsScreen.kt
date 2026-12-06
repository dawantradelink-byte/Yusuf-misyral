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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.YusufLearnViewModel
import com.example.data.SkinCatalog
import com.example.ui.theme.SectionTitle

private val SkinTint = Color(0xFFE8E0FF)

@Composable
fun QuizSkinsScreen(viewModel: YusufLearnViewModel) {
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val lesson = viewModel.currentLesson

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionTitle("কুইজ, স্কিন ও ট্রফি", "🏆")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatChipSafe("🏅 ${progress.medals}", "মেডেল")
            StatChipSafe("📚 ${progress.totalLessons}", "পাঠ")
        }

        if (lesson == null) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("প্রথমে একটা পাঠ শুরু করো!", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { viewModel.startLesson() }) {
                        Text("🚀 পাঠ শুরু করো")
                    }
                }
            }
        } else {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(lesson.quizQuestion, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))
                    lesson.quizOptions.forEachIndexed { index, option ->
                        Button(
                            onClick = { viewModel.answerQuiz(index) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(option)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    when (viewModel.lastQuizResult) {
                        true -> Text(
                            "🎉 সঠিক! ${lesson.rewardMedal}",
                            color = Color(0xFF2E7D32),
                            style = MaterialTheme.typography.titleMedium
                        )
                        false -> Text(
                            "😅 আবার চেষ্টা করো, হিরো!",
                            color = Color(0xFFC62828),
                            style = MaterialTheme.typography.titleMedium
                        )
                        null -> {}
                    }
                    if (viewModel.lastQuizResult != null) {
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { viewModel.clearQuizResult() }) {
                                Text("🔁 আবার")
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.clearQuizResult()
                                    viewModel.startLesson()
                                }
                            ) {
                                Text("➡️ নতুন পাঠ")
                            }
                        }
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
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(SkinCatalog.skins) { skin ->
                val unlocked = skin.id in progress.unlockedSkins
                val active = progress.activeSkin == skin.id
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (active) SkinTint else MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp,
                    onClick = { if (unlocked) viewModel.equipSkin(skin.id) }
                ) {
                    Column(
                        Modifier.padding(12.dp).fillMaxWidth(),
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
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }

        SectionTitle("ট্রফি তাক", "🏆")
        if (progress.trophies.isEmpty()) {
            Text("মেডেল জিতলেই ট্রফি মিলবে! 💪", style = MaterialTheme.typography.bodyLarge)
        } else {
            progress.trophies.forEach { trophy ->
                Text("  $trophy", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun StatChipSafe(value: String, label: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        tonalElevation = 3.dp
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}
