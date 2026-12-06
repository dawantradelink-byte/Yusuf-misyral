package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.YusufLearnViewModel
import com.example.ai.ProgressState
import com.example.data.SkinCatalog
import com.example.ui.components.PlayfulHeroCanvas
import com.example.ui.theme.CareMeter
import com.example.ui.theme.SectionTitle
import com.example.ui.theme.StatChip
import com.example.ui.theme.YusufColors
import com.example.ui.theme.plasmorphism

@Composable
fun HomeLearnScreen(
    viewModel: YusufLearnViewModel,
    onGoQuiz: () -> Unit,
    onGoGames: () -> Unit,
    onGoSongs: () -> Unit,
    onGoReport: () -> Unit
) {
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val lesson = viewModel.currentLesson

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
            SectionTitle("ইউসুফ লার্নিং অ্যাপ", "🦸")
            OutlinedButton(onClick = { viewModel.toggleLanguage() }) {
                Text(if (viewModel.language == com.example.data.AssetLanguage.BANGLA) "বাংলা 🇧🇩" else "English 🇺🇸")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatChip("🏅", "মেডেল", "${progress.medals}")
            StatChip("📚", "পাঠ", "${progress.totalLessons}")
            StatChip("🔥", "স্ট্রিক", "${progress.streakDays}")
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                CareMeter(progress.heroCareMeter)
                Spacer(Modifier.height(8.dp))
                Button(onClick = { viewModel.feedHero() }) {
                    Text("🍎 হিরোকে খাওয়াও")
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                if (lesson == null) {
                    Text("আজকের পাঠ শুরু করবে?", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(10.dp))
                    PlayfulHeroCanvas(
                        skin = SkinCatalog.forId(progress.activeSkin),
                        power = viewModel.heroPower,
                        modifier = Modifier.fillMaxWidth().height(140.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.startLesson() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = YusufColors.PlasmaPurple)
                    ) {
                        Text("🚀 পাঠ শুরু করো!")
                    }
                } else {
                    Text("🎯 আজকের পাঠ", style = MaterialTheme.typography.labelLarge)
                    Text(lesson.targetItem, style = MaterialTheme.typography.headlineLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(lesson.explanation, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(6.dp))
                    Text("🔊 ${lesson.phonicsTip}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { viewModel.lessonUnderstood() }) {
                            Text("✅ বুঝেছি!")
                        }
                        OutlinedButton(onClick = onGoQuiz) {
                            Text("❓ কুইজ")
                        }
                        OutlinedButton(onClick = { viewModel.startLesson() }) {
                            Text("➡️ পরের")
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onGoGames,
                modifier = Modifier.plasmorphism(corner = 22.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
            ) {
                Text("🎮 গেম আর্কেড", color = Color.White)
            }
            OutlinedButton(onClick = onGoSongs) {
                Text("🎵 গান")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onGoReport) {
                Text("📊 রিপোর্ট")
            }
            OutlinedButton(onClick = onGoQuiz) {
                Text("🏆 স্কিন ও ট্রফি")
            }
        }
    }
}


