package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.YusufLearnViewModel
import com.example.data.CatalogVideo
import com.example.data.VideoStatus
import com.example.ui.theme.ChunkyButton
import com.example.ui.theme.SectionTitle
import com.example.ui.theme.YusufColors
import java.io.File
import java.util.Locale

private fun bnDigits(n: Int): String =
    n.toString().map { "০১২৩৪৫৬৭৮৯"[it - '0'] }.joinToString("")

private fun categoryEmoji(category: String): String = when (category) {
    "bangla" -> "🇧🇩"
    "arabic" -> "🕌"
    "english" -> "🔤"
    "numbers" -> "🔢"
    "math" -> "➕"
    "rhyme" -> "🎵"
    "song" -> "🎤"
    "story" -> "📖"
    "science" -> "🚀"
    "animal" -> "🐘"
    "colors" -> "🎨"
    "body" -> "🧒"
    "culture" -> "🌏"
    "hygiene" -> "🧼"
    else -> "🎬"
}

private data class FilterChip(val label: String, val categories: Set<String>)

private val filterChips = listOf(
    FilterChip("সব", emptySet()),
    FilterChip("বাংলা", setOf("bangla")),
    FilterChip("ইংরেজি", setOf("english")),
    FilterChip("আরবি", setOf("arabic")),
    FilterChip("সংখ্যা-গণিত", setOf("numbers", "math")),
    FilterChip("ছড়া-গান", setOf("rhyme", "song", "story")),
    FilterChip("বিজ্ঞান-প্রাণী", setOf("science", "animal", "culture")),
    FilterChip("রং-স্বাস্থ্য", setOf("colors", "body", "hygiene"))
)

private fun mb(bytes: Long): String =
    String.format(Locale.US, "%.1f MB", bytes / (1024f * 1024f))

@Composable
fun VideoLibraryScreen(
    viewModel: YusufLearnViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val library = viewModel.videoLibrary
    val catalog by library.catalog.collectAsStateWithLifecycle()
    val downloadStates by library.downloadStates.collectAsStateWithLifecycle()
    val autoStatus by library.autoUpdateStatus.collectAsStateWithLifecycle()

    var playingFile by remember { mutableStateOf<File?>(null) }
    var autoStarted by remember { mutableStateOf(false) }
    var selectedChip by remember { mutableStateOf(0) }

    val exoPlayer = remember { ExoPlayer.Builder(context).build() }
    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    LaunchedEffect(catalog.version) {
        if (!autoStarted && catalog.videos.isNotEmpty()) {
            autoStarted = true
            val missing = catalog.videos.filter { !library.isDownloaded(it) }
            if (missing.isNotEmpty()) library.enqueueAll(missing.map { it.id })
        }
    }

    val doneCount = catalog.videos.count { library.isDownloaded(it) }
    val totalSteps = catalog.videos.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionTitle("ভিডিও লাইব্রেরি", "📺")
            OutlinedButton(onClick = onBack) {
                Text("🏠 হোম")
            }
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Column(Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
                Text(
                    "✅ নামানো হয়েছে: ধাপ ${bnDigits(doneCount)} / ${bnDigits(totalSteps)} • অটো-আপডেট চালু 🔄",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    autoStatus,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (doneCount < totalSteps) {
            ChunkyButton(
                text = "সব ভিডিও নামাও",
                emoji = "⬇️",
                colors = listOf(YusufColors.MintGreen, Color(0xFF2BB673)),
                modifier = Modifier.fillMaxWidth(),
                onClick = { library.downloadAll() }
            )
        }

        playingFile?.let { file ->
            Spacer(Modifier.height(8.dp))
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(Color.Black, RoundedCornerShape(20.dp)),
                factory = { ctx -> PlayerView(ctx) },
                update = { view -> view.player = exoPlayer }
            )
            DisposableEffect(file) {
                exoPlayer.setMediaItem(MediaItem.fromUri(android.net.Uri.fromFile(file)))
                exoPlayer.prepare()
                exoPlayer.play()
                onDispose { exoPlayer.stop() }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            filterChips.forEachIndexed { index, chip ->
                val active = selectedChip == index
                Surface(
                    shape = CircleShape,
                    color = if (active) YusufColors.HeroPurple else Color.White.copy(alpha = 0.25f),
                    onClick = { selectedChip = index }
                ) {
                    Text(
                        chip.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) Color.White else Color.Black.copy(alpha = 0.7f),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        val shownVideos = run {
            val cats = filterChips[selectedChip].categories
            if (cats.isEmpty()) catalog.videos else catalog.videos.filter { it.category in cats }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(shownVideos, key = { it.id }) { video ->
                VideoLibraryItem(
                    video = video,
                    state = downloadStates[video.id],
                    downloaded = library.isDownloaded(video),
                    file = library.fileFor(video),
                    playing = playingFile == library.fileFor(video),
                    onPlay = {
                        playingFile = if (playingFile == library.fileFor(video)) null else library.fileFor(video)
                    },
                    onRetry = { library.enqueue(video.id) },
                    onDelete = {
                        if (playingFile == library.fileFor(video)) playingFile = null
                        library.fileFor(video).delete()
                    }
                )
            }
            items(listOf("license"), key = { "footer_$it" }) { _ ->
                Text(
                    "সব ভিডিও কপিরাইট-মুক্ত (Wikimedia Commons, CC লাইসেন্স)। প্রতিটার ভেতরে লেখক ও লাইসেন্স লেখা আছে।",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun VideoLibraryItem(
    video: CatalogVideo,
    state: com.example.data.VideoDownloadState?,
    downloaded: Boolean,
    file: File,
    playing: Boolean,
    onPlay: () -> Unit,
    onRetry: () -> Unit,
    onDelete: () -> Unit
) {
    val status = if (downloaded) VideoStatus.DONE else (state?.status ?: VideoStatus.IDLE)
    Card(onClick = { if (status == VideoStatus.DONE) onPlay() else onRetry() }) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(categoryEmoji(video.category), style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.size(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        video.titleBn,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${video.titleEn} • ${mb(video.bytes)} • ${video.license}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                when (status) {
                    VideoStatus.DONE -> {
                        Text(if (playing) "⏸️" else "▶️", style = MaterialTheme.typography.titleLarge)
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.35f),
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .size(26.dp)
                                .clickable { onDelete() }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("✖", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                        }
                    }
                    VideoStatus.DOWNLOADING -> Text("⬇️", style = MaterialTheme.typography.titleLarge)
                    VideoStatus.PENDING -> Text("⏳", style = MaterialTheme.typography.titleLarge)
                    VideoStatus.FAILED -> Text("⚠️", style = MaterialTheme.typography.titleLarge)
                    VideoStatus.IDLE -> Text("⬇️", style = MaterialTheme.typography.titleLarge)
                }
            }
            if (status == VideoStatus.DOWNLOADING) {
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { state?.progress ?: 0f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = YusufColors.SkyCyan
                )
                Text(
                    "নামানো হচ্ছে... ${((state?.progress ?: 0f) * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}
