package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.YusufLearnViewModel
import com.example.ui.components.YouTubeKidsVideoPlayer
import com.example.ui.theme.SectionTitle

data class RhymeVideo(val title: String, val videoId: String)

val banglaRhymes = listOf(
    RhymeVideo("নটবোল্ড কবিতা", "M7IQZECPK-o"),
    RhymeVideo("ছোট্ট ছেলেদের গান", "rMLBOiVwzrM"),
    RhymeVideo("Bangla Nursery Rhymes", "8P5SD7HLExw")
)

val englishRhymes = listOf(
    RhymeVideo("Wheels On The Bus", "WKbCVhwsCQ0"),
    RhymeVideo("ABC Song", "75pFE9a2bOk"),
    RhymeVideo("Counting 1-10", "DR-cfDsHCGA")
)

@Composable
fun SongsRhymesScreen(viewModel: YusufLearnViewModel, onBack: () -> Unit) {
    var selectedVideo by remember { mutableStateOf<RhymeVideo?>(null) }
    var showOffline by remember { mutableStateOf(false) }
    val offlineVideos = remember { viewModel.pack.poemVideos() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build()
    }
    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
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
            SectionTitle("গান ও কবিতা", "🎵")
            OutlinedButton(onClick = onBack) {
                Text("🏠 হোম")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { showOffline = false }) {
                Text("📺 ইউটিউব")
            }
            OutlinedButton(onClick = { showOffline = true }) {
                Text("📥 অফলাইন কবিতা (${offlineVideos.size})")
            }
        }

        if (showOffline) {
            if (offlineVideos.isEmpty()) {
                Card(Modifier.fillMaxWidth()) {
                    Text(
                        "অফলাইন কবিতা ভিডিও পাওয়া যায়নি।\n\nAndroid/data/com.example.yusuflearningapp/files/yusuf_packs/videos_poems/ ফোল্ডারে MP4 রাখো!",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                AndroidView(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    factory = { ctx -> PlayerView(ctx) },
                    update = { view -> view.player = exoPlayer }
                )
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(offlineVideos) { file ->
                        Card(onClick = {
                            exoPlayer.setMediaItem(MediaItem.fromUri(android.net.Uri.fromFile(file)))
                            exoPlayer.prepare()
                            exoPlayer.play()
                        }) {
                            Text(
                                "🎬 ${file.name}",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.fillMaxWidth().padding(14.dp)
                            )
                        }
                    }
                }
            }
        } else {
            selectedVideo?.let { video ->
                YouTubeKidsVideoPlayer(
                    videoId = video.videoId,
                    lifecycleOwner = lifecycleOwner
                )
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(banglaRhymes + englishRhymes) { video ->
                    Card(onClick = { selectedVideo = video }) {
                        Text(
                            "${if (video in banglaRhymes) "🇧🇩" else "🇺🇸"} ${video.title}",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.fillMaxWidth().padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}
