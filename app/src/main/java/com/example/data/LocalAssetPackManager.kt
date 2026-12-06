package com.example.data

import android.content.Context
import android.net.Uri
import java.io.File

enum class AssetLanguage(val dirName: String) {
    BANGLA("audio_bn_bd"),
    ENGLISH("audio_en_us");

    companion object {
        fun fromBcp47(bcp47: String): AssetLanguage =
            if (bcp47.startsWith("bn")) BANGLA else ENGLISH
    }
}

enum class AssetCategory(val dirName: String) {
    MODELS_3D("models_3d"),
    PHONICS("phonics"),
    PRAISE("praise"),
    POEM_VIDEOS("videos_poems")
}

data class AssetPackIssue(
    val path: String,
    val reason: String
)

data class AssetPackScanReport(
    val rootDir: String,
    val exists: Boolean,
    val totalBytes: Long,
    val heroModels: List<String>,
    val allyModels: List<String>,
    val skinModels: List<String>,
    val phonicsBnBd: List<String>,
    val phonicsEnUs: List<String>,
    val praiseBnBd: List<String>,
    val praiseEnUs: List<String>,
    val poemVideos: List<String>,
    val issues: List<AssetPackIssue>
) {
    val isUsable: Boolean
        get() = exists &&
            heroModels.isNotEmpty() &&
            issues.none { it.reason.startsWith("MISSING") }

    fun summary(): String = buildString {
        appendLine("Root: $rootDir (exists=$exists, ${totalBytes / (1024 * 1024)} MB)")
        appendLine("Hero models: ${heroModels.size}")
        appendLine("Ally models: ${allyModels.size}")
        appendLine("Skin models: ${skinModels.size}")
        appendLine("Phonics bn-BD: ${phonicsBnBd.size}")
        appendLine("Phonics en-US: ${phonicsEnUs.size}")
        appendLine("Praise bn-BD: ${praiseBnBd.size}")
        appendLine("Praise en-US: ${praiseEnUs.size}")
        appendLine("Poem videos: ${poemVideos.size}")
        appendLine("Issues: ${issues.size}")
        issues.forEach { appendLine(" - [${it.reason}] ${it.path}") }
        appendLine("Usable: $isUsable")
    }
}

class LocalAssetPackManager(context: Context) {

    private val root: File = File(context.getExternalFilesDir(null), PACK_ROOT)

    fun ensureRoot(): File {
        AssetCategory.entries.forEach { category ->
            File(root, category.dirName).mkdirs()
        }
        AssetLanguage.entries.forEach { language ->
            File(File(root, language.dirName), AssetCategory.PHONICS.dirName).mkdirs()
            File(File(root, language.dirName), AssetCategory.PRAISE.dirName).mkdirs()
        }
        return root
    }

    fun rootDir(): File = root

    fun scan(): AssetPackScanReport {
        val issues = mutableListOf<AssetPackIssue>()

        if (!root.exists()) {
            issues.add(AssetPackIssue(root.absolutePath, "MISSING: pack root does not exist"))
            return AssetPackScanReport(
                rootDir = root.absolutePath,
                exists = false,
                totalBytes = 0L,
                heroModels = emptyList(),
                allyModels = emptyList(),
                skinModels = emptyList(),
                phonicsBnBd = emptyList(),
                phonicsEnUs = emptyList(),
                praiseBnBd = emptyList(),
                praiseEnUs = emptyList(),
                poemVideos = emptyList(),
                issues = issues
            )
        }

        val models = validFiles(AssetCategory.MODELS_3D.dirName, setOf("glb"), issues)
        val phonicsBnBd = validFiles(
            pathOf(AssetLanguage.BANGLA, AssetCategory.PHONICS), AUDIO_EXTENSIONS, issues
        )
        val phonicsEnUs = validFiles(
            pathOf(AssetLanguage.ENGLISH, AssetCategory.PHONICS), AUDIO_EXTENSIONS, issues
        )
        val praiseBnBd = validFiles(
            pathOf(AssetLanguage.BANGLA, AssetCategory.PRAISE), AUDIO_EXTENSIONS, issues
        )
        val praiseEnUs = validFiles(
            pathOf(AssetLanguage.ENGLISH, AssetCategory.PRAISE), AUDIO_EXTENSIONS, issues
        )
        val videos = validFiles(AssetCategory.POEM_VIDEOS.dirName, VIDEO_EXTENSIONS, issues)

        val heroes = models.filter { it.name.startsWith("hero_default", ignoreCase = true) }
        if (heroes.isEmpty()) {
            issues.add(
                AssetPackIssue(
                    File(root, AssetCategory.MODELS_3D.dirName).absolutePath,
                    "MISSING: hero_default*.glb not found"
                )
            )
        }
        if (phonicsBnBd.isEmpty()) {
            issues.add(
                AssetPackIssue(
                    File(root, pathOf(AssetLanguage.BANGLA, AssetCategory.PHONICS)).absolutePath,
                    "MISSING: no bn-BD phonics clips (.mp3/.ogg)"
                )
            )
        }
        if (phonicsEnUs.isEmpty()) {
            issues.add(
                AssetPackIssue(
                    File(root, pathOf(AssetLanguage.ENGLISH, AssetCategory.PHONICS)).absolutePath,
                    "MISSING: no en-US phonics clips (.mp3/.ogg)"
                )
            )
        }

        val invalidModels = modelsDir().listFiles()?.filter { file ->
            file.isFile && file.extension.lowercase() != "glb" && file.extension.lowercase() != "gltf"
        }.orEmpty()
        invalidModels.forEach { file ->
            issues.add(AssetPackIssue(file.absolutePath, "INVALID: 3D models must be .glb/.gltf"))
        }

        return AssetPackScanReport(
            rootDir = root.absolutePath,
            exists = true,
            totalBytes = folderSize(root),
            heroModels = heroes.map { it.name },
            allyModels = models.filter { it.name.startsWith("hero_ally", ignoreCase = true) }.map { it.name },
            skinModels = models.filter { it.name.startsWith("hero_skin", ignoreCase = true) }.map { it.name },
            phonicsBnBd = phonicsBnBd.map { it.name },
            phonicsEnUs = phonicsEnUs.map { it.name },
            praiseBnBd = praiseBnBd.map { it.name },
            praiseEnUs = praiseEnUs.map { it.name },
            poemVideos = videos.map { it.name },
            issues = issues
        )
    }

    fun phonicsClips(language: AssetLanguage): Map<String, File> {
        val dir = File(root, pathOf(language, AssetCategory.PHONICS))
        return dir.listFiles()
            ?.filter { it.isFile && it.extension.lowercase() in AUDIO_EXTENSIONS }
            ?.associateBy { it.nameWithoutExtension.lowercase() }
            .orEmpty()
    }

    fun phonicsClip(language: AssetLanguage, key: String): File? =
        phonicsClips(language)[key.lowercase()]

    fun praiseClips(language: AssetLanguage): List<File> {
        val dir = File(root, pathOf(language, AssetCategory.PRAISE))
        return dir.listFiles()
            ?.filter { it.isFile && it.extension.lowercase() in AUDIO_EXTENSIONS }
            .orEmpty()
    }

    fun randomPraiseClip(language: AssetLanguage): File? =
        praiseClips(language).randomOrNull()

    fun heroSkins(): List<File> =
        modelsDir().listFiles()
            ?.filter { it.isFile && it.name.startsWith("hero_", ignoreCase = true) }
            .orEmpty()

    fun defaultHero(): File? =
        modelsDir().listFiles()
            ?.firstOrNull { it.isFile && it.name.startsWith("hero_default", ignoreCase = true) }
            ?: heroSkins().firstOrNull()

    fun poemVideos(): List<File> {
        val dir = File(root, AssetCategory.POEM_VIDEOS.dirName)
        return dir.listFiles()
            ?.filter { it.isFile && it.extension.lowercase() in VIDEO_EXTENSIONS }
            .orEmpty()
    }

    fun videosDir(): File = File(root, AssetCategory.POEM_VIDEOS.dirName).apply { mkdirs() }

    data class GalleryAudio(val file: File, val language: AssetLanguage, val kind: String)

    fun galleryAudio(): List<GalleryAudio> {
        val result = mutableListOf<GalleryAudio>()
        AssetLanguage.entries.forEach { language ->
            File(root, pathOf(language, AssetCategory.PHONICS)).listFiles()
                ?.filter { it.isFile && it.extension.lowercase() in AUDIO_EXTENSIONS }
                ?.forEach { result.add(GalleryAudio(it, language, "phonics")) }
            File(root, pathOf(language, AssetCategory.PRAISE)).listFiles()
                ?.filter { it.isFile && it.extension.lowercase() in AUDIO_EXTENSIONS }
                ?.forEach { result.add(GalleryAudio(it, language, "praise")) }
        }
        return result.sortedBy { it.file.name }
    }

    fun importMedia(context: Context, uri: Uri): File? {
        val dir = videosDir()
        val originalName = queryDisplayName(context, uri)
            ?: "import_${System.currentTimeMillis()}.mp4"
        val safeName = originalName.replace(Regex("[^A-Za-z0-9._\\- ]"), "_")
        var dest = File(dir, safeName)
        var counter = 1
        while (dest.exists()) {
            val base = dest.nameWithoutExtension
            val ext = dest.extension.ifBlank { "mp4" }
            dest = File(dir, "$base ($counter).$ext")
            counter++
        }
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            dest
        }.getOrNull()
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && index >= 0) cursor.getString(index) else null
        }
    }.getOrNull()

    fun totalPackSizeBytes(): Long = folderSize(root)

    private fun modelsDir(): File = File(root, AssetCategory.MODELS_3D.dirName)

    private fun pathOf(language: AssetLanguage, category: AssetCategory): String =
        language.dirName + File.separator + category.dirName

    private fun validFiles(
        relativeDir: String,
        extensions: Set<String>,
        issues: MutableList<AssetPackIssue>
    ): List<File> {
        val dir = File(root, relativeDir)
        if (!dir.exists()) {
            issues.add(AssetPackIssue(dir.absolutePath, "MISSING: folder $relativeDir/"))
            return emptyList()
        }
        if (!dir.isDirectory) {
            issues.add(AssetPackIssue(dir.absolutePath, "INVALID: $relativeDir is not a directory"))
            return emptyList()
        }
        val files = dir.listFiles()?.filter { it.isFile && it.extension.lowercase() in extensions }.orEmpty()
        files.forEach { file ->
            if (file.length() == 0L) {
                issues.add(AssetPackIssue(file.absolutePath, "INVALID: empty file"))
            }
        }
        return files.filterNot { it.length() == 0L }
    }

    private fun folderSize(folder: File): Long =
        folder.walkTopDown()
            .filter { it.isFile }
            .sumOf { it.length() }

    companion object {
        const val PACK_ROOT = "yusuf_packs"
        val AUDIO_EXTENSIONS = setOf("mp3", "ogg")
        val VIDEO_EXTENSIONS = setOf("mp4", "webm", "mkv")
    }
}
