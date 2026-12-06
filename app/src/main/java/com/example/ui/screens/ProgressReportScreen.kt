package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.YusufLearnViewModel
import com.example.ui.theme.CareMeter
import com.example.ui.theme.SectionTitle

@Composable
fun ProgressReportScreen(viewModel: YusufLearnViewModel, onBack: () -> Unit) {
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val packReport = rememberPackReport(viewModel)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SectionTitle("প্রোগ্রেস রিপোর্ট", "📊")
            OutlinedButton(onClick = onBack) {
                Text("🏠 হোম")
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ReportRow("🏅 মোট মেডেল", "${progress.medals}")
                ReportRow("📚 শেষ করা পাঠ", "${progress.totalLessons}")
                ReportRow("✅ সঠিক কুইজ", "${progress.totalQuizCorrect}")
                ReportRow("🔥 রোজ খেলার স্ট্রিক", "${progress.streakDays} দিন")
                ReportRow("🏎️ সেরা রেস স্কোর", "${progress.bestRaceScore}")
                ReportRow("🕷️ সেরা ব্লাস্টার স্কোর", "${progress.bestBlasterScore}")
                ReportRow("🎯 শেখা টপিক", "${progress.completedTopics.size}")
                ReportRow("💪 একটু কষ্ট হচ্ছে", "${progress.struggledTopics.size}")
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CareMeter(progress.heroCareMeter)
                Text("🏆 ট্রফি: ${progress.trophies.size}টি", style = MaterialTheme.typography.bodyLarge)
                progress.trophies.forEach { Text("  $it") }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Text(
                "📦 অফলাইন প্যাক রিপোর্ট\n$packReport",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Composable
private fun rememberPackReport(viewModel: YusufLearnViewModel): String =
    androidx.compose.runtime.remember { viewModel.packReport() }

@Composable
private fun ReportRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}
