package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.YusufLearnViewModel
import com.example.data.AssetLanguage
import com.example.data.SkinCatalog
import com.example.ui.components.PlayfulHeroCanvas
import com.example.ui.theme.CareMeter
import com.example.ui.theme.ChunkyButton
import com.example.ui.theme.GradientActionCard
import com.example.ui.theme.liquidGlass
import com.example.ui.theme.StatChip
import com.example.ui.theme.YusufColors

private fun bnDigits(n: Int): String =
    n.toString().map { "০১২৩৪৫৬৭৮৯"[it - '0'] }.joinToString("")

@Composable
fun HomeLearnScreen(
    viewModel: YusufLearnViewModel,
    onGoQuiz: () -> Unit,
    onGoPath: () -> Unit,
    onGoGallery: () -> Unit,
    onGoVideoLib: () -> Unit,
    onGoGames: () -> Unit,
    onGoSongs: () -> Unit,
    onGoReport: () -> Unit,
    onGoTalk: () -> Unit
) {
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val lesson = viewModel.currentLesson
    val skin = SkinCatalog.forId(progress.activeSkin)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(YusufColors.HeroPurple, YusufColors.HeroPurpleDark)
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "সালাম, সুপার ইউসুফ! 👋",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            "আজ কী শিখবো?",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.25f),
                        onClick = { viewModel.toggleLanguage() }
                    ) {
                        Text(
                            if (viewModel.language == AssetLanguage.BANGLA) "🇧🇩" else "🇺🇸",
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatChip("🏅", "মেডেল", "${progress.medals}")
                    StatChip("📚", "পাঠ", "${progress.totalLessons}")
                    StatChip("🔥", "স্ট্রিক", "${progress.streakDays} দিন")
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = Color.Transparent,
                modifier = Modifier.liquidGlass(32.dp)
            ) {
                Column(Modifier.padding(18.dp)) {
                    if (lesson != null && viewModel.currentStepIndex >= 0) {
                        Text(
                            "🪜 ধাপ ${bnDigits(viewModel.currentStepIndex + 1)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = YusufColors.Sunshine
                        )
                    }
                    if (lesson == null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PlayfulHeroCanvas(
                                skin = skin,
                                power = viewModel.heroPower,
                                modifier = Modifier.size(110.dp)
                            )
                            Spacer(Modifier.size(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "তোমার সুপারহিরো শিক্ষক",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    "ট্যাপ করো, সে কথা বলবে! নতুন পাঠ শুরু করো!",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        ChunkyButton(
                            text = "পরের ধাপ শুরু করো!",
                            emoji = "🚀",
                            colors = listOf(YusufColors.CandyPink, YusufColors.SunsetOrange),
                            modifier = Modifier.fillMaxWidth(),
                            rainbow = true,
                            onClick = {
                                viewModel.startNextPathLesson()
                                onGoPath()
                            }
                        )
                    } else {
                        Text("🎯 আজকের পাঠ", style = MaterialTheme.typography.labelLarge)
                        Text(lesson.targetItem, style = MaterialTheme.typography.headlineLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(lesson.explanation, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "🔊 ${lesson.phonicsTip}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = YusufColors.HeroPurple
                        )
                        Spacer(Modifier.height(14.dp))
                        ChunkyButton(
                            text = "বুঝেছি! মেডেল দাও",
                            emoji = "✅",
                            colors = listOf(YusufColors.MintGreen, Color(0xFF2BB673)),
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { viewModel.lessonUnderstood() }
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                onClick = onGoQuiz,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    "❓ কুইজ দাও",
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                onClick = { viewModel.startLesson() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    "➡️ পরের পাঠ",
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                GradientActionCard(
                    emoji = "🎤",
                    title = "ক্যাপ্টেন ভাইবের সাথে কথা বলো!",
                    subtitle = "নতুন! মাইকে কথা বলো, হিরো উত্তর দেবে 🦸",
                    colors = listOf(Color(0xFFFF7043), Color(0xFFE64A19)),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onGoTalk
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GradientActionCard(
                        emoji = "❓",
                        title = "কুইজ",
                        subtitle = "মেডেল জিতো",
                        colors = listOf(YusufColors.SkyCyan, Color(0xFF2196C9)),
                        modifier = Modifier.weight(1f),
                        onClick = onGoQuiz
                    )
                    GradientActionCard(
                        emoji = "🎮",
                        title = "গেম",
                        subtitle = "রেস + ব্লাস্টার",
                        colors = listOf(YusufColors.HeroPurple, YusufColors.HeroPurpleDark),
                        modifier = Modifier.weight(1f),
                        onClick = onGoGames
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GradientActionCard(
                        emoji = "🎵",
                        title = "গান",
                        subtitle = "ছড়া ও কবিতা",
                        colors = listOf(YusufColors.CandyPink, Color(0xFFD94F86)),
                        modifier = Modifier.weight(1f),
                        onClick = onGoSongs
                    )
                    GradientActionCard(
                        emoji = "📊",
                        title = "রিপোর্ট",
                        subtitle = "তোমার অগ্রগতি",
                        colors = listOf(YusufColors.SunsetOrange, Color(0xFFE67E22)),
                        modifier = Modifier.weight(1f),
                        onClick = onGoReport
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GradientActionCard(
                        emoji = "🪜",
                        title = "ধাপে ধাপে",
                        subtitle = "পাঠের ম্যাপ",
                        colors = listOf(YusufColors.MintGreen, Color(0xFF2BB673)),
                        modifier = Modifier.weight(1f),
                        onClick = onGoPath
                    )
                    GradientActionCard(
                        emoji = "🖼️",
                        title = "গ্যালারি",
                        subtitle = "ভিডিও ও গান",
                        colors = listOf(YusufColors.SkyCyan, Color(0xFF2196C9)),
                        modifier = Modifier.weight(1f),
                        onClick = onGoGallery
                    )
                }
                GradientActionCard(
                    emoji = "📺",
                    title = "ভিডিও লাইব্রেরি",
                    subtitle = "ছড়া-কবিতা অটো-নামবে (অফলাইন)",
                    colors = listOf(Color(0xFFAB47BC), Color(0xFF7B1FA2)),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onGoVideoLib
                )
            }

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.Transparent,
                modifier = Modifier.liquidGlass(28.dp)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(skin.emoji, style = MaterialTheme.typography.headlineLarge)
                        Spacer(Modifier.size(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("পরা স্কিন: ${skin.name}", style = MaterialTheme.typography.titleMedium)
                            Text("🏆 ${progress.trophies.size} ট্রফি জিতেছে", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    CareMeter(progress.heroCareMeter)
                    Spacer(Modifier.height(10.dp))
                    ChunkyButton(
                        text = "খাওয়াও",
                        emoji = "🍎",
                        colors = listOf(Color(0xFFFF8A65), YusufColors.SunsetOrange),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { viewModel.feedHero() }
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
