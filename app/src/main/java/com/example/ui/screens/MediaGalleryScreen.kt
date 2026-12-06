package com.example.ui.screens

import android.media.MediaPlayer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.YusufLearnViewModel
import com.example.data.AssetLanguage
import com.example.ui.theme.ChunkyButton
import com.example.ui.theme.SectionTitle
import com.example.ui.theme.YusufColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

private fun fileSizeMb(file: File): String =
    String.format(Locale.US, "%.1f MB", file.length() / (1024f * 1024f))

@Composable
fun MediaGalleryScreen(
    viewModel: YusufLearnViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var videos by remember { mutableStateOf(viewModel.pack.poemVideos()) }
    var audios by remember { mutableStateOf(viewModel.pack.galleryAudio()) }
    var selectedVideo by remember { mutableStateOf<File?>(null) }
    var playingAudio by remember { mutableStateOf<File?>(null) }
    var importMessage by remember { mutableStateOf<String?>(null) }

    fun refresh() {
        videos = viewModel.pack.poemVideos()
        audios = viewModel.pack.galleryAudio()
    }

    val exoPlayer = remember { ExoPlayer.Builder(context).build() }
    val audioPlayer = remember { MediaPlayer() }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
            audioPlayer.release()
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val imported = withContext(Dispatchers.IO) {
                    viewModel.pack.importMedia(context, uri)
                }
                importMessage = if (imported != null) {
                    "✅ নামিয়ে ফেলেছি: ${imported.name}"
                } else {
                    "😞 আনা গেল না, আবার চেষ্টা করো!"
                }
                refresh()
            }
        }
    }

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
            SectionTitle("মিডিয়া গ্যালারি", "🖼️")
            OutlinedButton(onClick = onBack) {
                Text("🏠 হোম")
            }
        }

        Spacer(Modifier.height(8.dp))

        ChunkyButton(
            text = "ফোন থেকে ভিডিও/গান আনো",
            emoji = "➕",
            colors = listOf(YusufColors.HeroPurple, YusufColors.HeroPurpleDark),
            rainbow = true,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                importLauncher.launch(arrayOf("video/*", "audio/*"))
            }
        )

        importMessage?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodyMedium,
                color = YusufColors.MintGreen,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        selectedVideo?.let { video ->
            Spacer(Modifier.height(10.dp))
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(Color.Black, RoundedCornerShape(20.dp)),
                factory = { ctx -> PlayerView(ctx) },
                update = { view -> view.player = exoPlayer }
            )
            DisposableEffect(video) {
                exoPlayer.setMediaItem(MediaItem.fromUri(android.net.Uri.fromFile(video)))
                exoPlayer.prepare()
                exoPlayer.play()
                onDispose { exoPlayer.stop() }
            }
        }

        if (videos.isEmpty() && audios.isEmpty()) {
            Card(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                Text(
                    "গ্যালারি এখনো খালি! 😅\n\n➕ বাটনে চাপো, তারপর তোমার পছন্দের ভিডিও বা গান বাছো — সেটা এখানেই জমা হয়ে যাবে, নেট ছাড়াও দেখা যাবে!\n\nকম্পিউটার দিয়েও রাখা যায়:\nAndroid/data/com.example.yusuflearningapp/files/yusuf_packs/videos_poems/",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(videos, key = { it.absolutePath }) { file ->
                    MediaCard(
                        emoji = "🎬",
                        title = file.name,
                        subtitle = "ভিডিও • ${fileSizeMb(file)}",
                        selected = selectedVideo == file,
                        onClick = {
                            playingAudio = null
                            runCatching { audioPlayer.stop() }
                            selectedVideo = if (selectedVideo == file) null else file
                        },
                        onDelete = {
                            file.delete()
                            if (selectedVideo == file) selectedVideo = null
                            refresh()
                        }
                    )
                }
                items(audios, key = { it.file.absolutePath }) { audio ->
                    MediaCard(
                        emoji = if (audio.kind == "praise") "🗣️" else "🎵",
                        title = audio.file.name,
                        subtitle = "অডিও • " + if (audio.language == AssetLanguage.BANGLA) "বাংলা" else "English",
                        selected = playingAudio == audio.file,
                        onClick = {
                            selectedVideo = null
                            exoPlayer.stop()
                            runCatching { audioPlayer.stop() }
                            audioPlayer.reset()
                            runCatching {
                                audioPlayer.setDataSource(audio.file.absolutePath)
                                audioPlayer.prepare()
                                audioPlayer.start()
                                playingAudio = audio.file
                            }
                        },
                        onDelete = {
                            runCatching { audioPlayer.stop() }
                            audio.file.delete()
                            if (playingAudio == audio.file) playingAudio = null
                            refresh()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MediaCard(
    emoji: String,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(onClick = onClick) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.35f)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            if (selected) YusufColors.SkyCyan else YusufColors.HeroPurple.copy(alpha = 0.25f),
                            Color.Transparent
                        )
                    )
                )
        ) {
            Text(
                emoji,
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.align(Alignment.Center)
            )
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.45f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(30.dp)
                    .clickable { onDelete() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("✖", style = MaterialTheme.typography.labelMedium, color = Color.White)
                }
            }
        }
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
