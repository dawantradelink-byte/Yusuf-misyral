package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ai.KidPath
import com.example.ai.ProgressState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.time.LocalDate

private val Context.yusufDataStore by preferencesDataStore(name = "yusuf_progress")

class LearningRepository private constructor(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(ProgressState())
    val state: StateFlow<ProgressState> = _state.asStateFlow()

    init {
        scope.launch { load() }
    }

    private suspend fun load() {
        val prefs = context.yusufDataStore.data.first()
        val saved = prefs[KEY_STATE]
        val loaded = if (saved.isNullOrBlank()) ProgressState() else runCatching {
            json.decodeFromString<ProgressState>(saved)
        }.getOrDefault(ProgressState())
        _state.value = rollDailyStreak(loaded)
    }

    private fun rollDailyStreak(loaded: ProgressState): ProgressState {
        val today = LocalDate.now().toString()
        if (loaded.lastPlayDate == today) return loaded
        val yesterday = LocalDate.now().minusDays(1).toString()
        return loaded.copy(
            streakDays = if (loaded.lastPlayDate == yesterday) loaded.streakDays + 1 else 1,
            lastPlayDate = today
        )
    }

    fun update(transform: (ProgressState) -> ProgressState) {
        val next = transform(_state.value)
        _state.value = next
        scope.launch {
            context.yusufDataStore.edit { prefs ->
                prefs[KEY_STATE] = json.encodeToString(ProgressState.serializer(), next)
                prefs[KEY_CARE] = next.heroCareMeter
            }
        }
    }

    fun markLessonDone(lessonId: String) = update { s ->
        s.copy(
            completedTopics = (s.completedTopics + lessonId).distinct(),
            totalLessons = s.totalLessons + 1,
            heroCareMeter = (s.heroCareMeter + 0.05f).coerceAtMost(1f)
        )
    }

    fun markStruggle(lessonId: String) = update { s ->
        s.copy(struggledTopics = (s.struggledTopics + lessonId).distinct())
    }

    fun awardMedal() = update { s ->
        val medals = s.medals + 1
        val newlyUnlocked = SkinCatalog.skins
            .filter { medals >= it.requiredMedals && it.id !in s.unlockedSkins }
            .map { it.id }
        val trophies = SkinCatalog.skins
            .filter { medals >= it.requiredMedals }
            .map { "🏆 ${it.name}" }
        s.copy(
            medals = medals,
            unlockedSkins = (s.unlockedSkins + newlyUnlocked).distinct(),
            trophies = trophies.distinct(),
            totalQuizCorrect = s.totalQuizCorrect + 1
        )
    }

    fun equipSkin(skinId: String) = update { s ->
        if (skinId in s.unlockedSkins) s.copy(activeSkin = skinId) else s
    }

    fun completePathStep(stepIndex: Int) = update { s ->
        if (stepIndex == s.pathProgress) {
            s.copy(pathProgress = (s.pathProgress + 1).coerceAtMost(KidPath.totalSteps))
        } else s
    }

    fun recordRace(score: Int) = update { s ->
        s.copy(bestRaceScore = maxOf(s.bestRaceScore, score))
    }

    fun recordBlaster(score: Int) = update { s ->
        s.copy(bestBlasterScore = maxOf(s.bestBlasterScore, score))
    }

    fun feedHero() = update { s ->
        s.copy(heroCareMeter = (s.heroCareMeter + 0.1f).coerceAtMost(1f))
    }

    companion object {
        private val KEY_STATE = stringPreferencesKey("progress_json")
        private val KEY_CARE = floatPreferencesKey("hero_care")

        @Volatile
        private var instance: LearningRepository? = null

        fun get(context: Context): LearningRepository =
            instance ?: synchronized(this) {
                instance ?: LearningRepository(context.applicationContext).also { instance = it }
            }
    }
}

data class HeroSkin(
    val id: String,
    val name: String,
    val emoji: String,
    val requiredMedals: Int,
    val bodyColor: Long,
    val capeColor: Long
)

object SkinCatalog {
    val skins = listOf(
        HeroSkin("hero_default", "সাধারণ হিরো", "🦸", 0, 0xFF7C4DFF, 0xFFFF6FB5),
        HeroSkin("hero_ally_01", "ওয়েব মিত্র", "🕷️", 3, 0xFFEF5350, 0xFF263238),
        HeroSkin("hero_skin_cosmic", "কসমিক তারা", "🌟", 8, 0xFF00E5FF, 0xFFFFD54F),
        HeroSkin("hero_nova", "নোভা বিস্ফোরণ", "💥", 15, 0xFFFF9800, 0xFF7C4DFF)
    )

    fun forId(id: String): HeroSkin = skins.firstOrNull { it.id == id } ?: skins.first()
}
