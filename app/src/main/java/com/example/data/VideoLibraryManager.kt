package com.example.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class CatalogVideo(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val category: String = "rhyme",
    val file: String,
    val bytes: Long = 0L,
    val license: String = "",
    val artist: String = "",
    val page: String = "",
    val url: String
)

@Serializable
data class VideoCatalog(
    val version: Int = 0,
    val updatedAt: String = "",
    val videos: List<CatalogVideo> = emptyList()
)

data class VideoDownloadState(
    val progress: Float = 0f,
    val status: VideoStatus = VideoStatus.IDLE
)

enum class VideoStatus { IDLE, PENDING, DOWNLOADING, DONE, FAILED }

class VideoLibraryManager(
    private val context: Context,
    private val pack: LocalAssetPackManager
) {

    private val json = Json { ignoreUnknownKeys = true }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _catalog = MutableStateFlow(VideoCatalog())
    val catalog: StateFlow<VideoCatalog> = _catalog.asStateFlow()

    private val _downloadStates = MutableStateFlow<Map<String, VideoDownloadState>>(emptyMap())
    val downloadStates: StateFlow<Map<String, VideoDownloadState>> = _downloadStates.asStateFlow()

    private val _autoUpdateStatus = MutableStateFlow("")
    val autoUpdateStatus: StateFlow<String> = _autoUpdateStatus.asStateFlow()

    private val pending = MutableStateFlow<List<String>>(emptyList())
    private var workerStarted = false

    fun initialize() {
        val bundled = runCatching {
            context.assets.open(BUNDLED_ASSET).bufferedReader().use { it.readText() }
        }.mapOrNull { text ->
            runCatching { json.decodeFromString<VideoCatalog>(text) }.getOrNull()
        }
        _catalog.value = bundled ?: VideoCatalog()
        autoUpdate()
    }

    private fun autoUpdate() {
        scope.launch {
            _autoUpdateStatus.value = "🔄 নতুন ভিডিও খোঁজা হচ্ছে..."
            val remote = runCatching { fetchCatalog(REMOTE_CATALOG_URL) }.getOrNull()
            if (remote != null && remote.version > _catalog.value.version) {
                _catalog.value = remote
                _autoUpdateStatus.value = "✨ নতুন ভিডিও পাওয়া গেছে! নামানো শুরু..."
            } else if (remote != null) {
                _autoUpdateStatus.value = "✅ লাইব্রেরি হালনাগাদ (সংস্করণ ${remote.version})"
            } else {
                _autoUpdateStatus.value = "📡 অফলাইন — পরে আবার চেক হবে"
            }
            val missing = _catalog.value.videos.filter { !isDownloaded(it) }
            if (missing.isNotEmpty()) enqueueAll(missing.map { it.id })
        }
    }

    private fun fetchCatalog(urlString: String): VideoCatalog? {
        val connection = URL(urlString).openConnection() as HttpURLConnection
        connection.connectTimeout = 10_000
        connection.readTimeout = 10_000
        return try {
            if (connection.responseCode !in 200..299) return null
            connection.inputStream.bufferedReader().use { reader ->
                json.decodeFromString<VideoCatalog>(reader.readText())
            }
        } finally {
            connection.disconnect()
        }
    }

    fun isDownloaded(video: CatalogVideo): Boolean {
        val file = File(pack.videosDir(), video.file)
        return file.isFile && file.length() == video.bytes && video.bytes > 0L
    }

    fun fileFor(video: CatalogVideo): File = File(pack.videosDir(), video.file)

    fun enqueueAll(ids: List<String>) {
        pending.value = (pending.value + ids).distinct()
        startWorker()
    }

    fun enqueue(id: String) = enqueueAll(listOf(id))

    fun downloadAll() = enqueueAll(_catalog.value.videos.map { it.id })

    private fun startWorker() {
        if (workerStarted) return
        workerStarted = true
        scope.launch {
            while (true) {
                val id = pending.value.firstOrNull()
                if (id == null) {
                    delay(600)
                } else {
                    pending.value = pending.value - id
                    downloadOne(id)
                }
            }
        }
    }

    private suspend fun downloadOne(id: String) {
        val video = _catalog.value.videos.firstOrNull { it.id == id } ?: return
        if (isDownloaded(video)) {
            _downloadStates.value = _downloadStates.value + (id to VideoDownloadState(1f, VideoStatus.DONE))
            return
        }
        _downloadStates.value = _downloadStates.value + (id to VideoDownloadState(0f, VideoStatus.DOWNLOADING))
        val dest = File(pack.videosDir(), video.file + ".part")
        val finalFile = fileFor(video)
        var ok = false
        repeat(2) { attempt ->
            if (ok) return@repeat
            try {
                val connection = URL(video.url).openConnection() as HttpURLConnection
                connection.connectTimeout = 15_000
                connection.readTimeout = 30_000
                connection.instanceFollowRedirects = true
                try {
                    val total = connection.contentLengthLong.takeIf { it > 0 } ?: video.bytes
                    connection.inputStream.use { input ->
                        dest.outputStream().use { output ->
                            val buffer = ByteArray(READ_BUFFER)
                            var read = 0L
                            var sinceUpdate = 0
                            while (true) {
                                val n = input.read(buffer)
                                if (n < 0) break
                                output.write(buffer, 0, n)
                                read += n
                                sinceUpdate += n
                                if (sinceUpdate > PROGRESS_CHUNK) {
                                    sinceUpdate = 0
                                    _downloadStates.value = _downloadStates.value +
                                        (id to VideoDownloadState(
                                            (read.toFloat() / total.toFloat()).coerceIn(0f, 1f),
                                            VideoStatus.DOWNLOADING
                                        ))
                                }
                            }
                        }
                    }
                    if (dest.length() > 0) {
                        if (finalFile.exists()) finalFile.delete()
                        ok = dest.renameTo(finalFile)
                    }
                } finally {
                    connection.disconnect()
                }
            } catch (_: Throwable) {
                if (attempt == 1) {
                    _downloadStates.value = _downloadStates.value +
                        (id to VideoDownloadState(0f, VideoStatus.FAILED))
                }
                delay(3_000)
            }
        }
        if (ok) {
            dest.delete()
            _downloadStates.value = _downloadStates.value + (id to VideoDownloadState(1f, VideoStatus.DONE))
        }
    }

    companion object {
        private const val BUNDLED_ASSET = "video_catalog.json"
        const val REMOTE_CATALOG_URL =
            "https://raw.githubusercontent.com/dawantradelink-byte/Yusuf-misyral/main/video_library/videos_catalog.json"
        private const val READ_BUFFER = 262144
        private const val PROGRESS_CHUNK = 262144
    }
}

private inline fun <T, R> Result<T>.mapOrNull(transform: (T) -> R): R? =
    runCatching { transform(getOrThrow()) }.getOrNull()
