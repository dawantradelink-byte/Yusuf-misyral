package com.example

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AdaptiveLessonPlan
import com.example.ai.SelfEvolvingTeacherBrain
import com.example.audio.VoiceAndMusicEngine
import com.example.data.AssetLanguage
import com.example.data.LearningRepository
import com.example.data.LocalAssetPackManager
import com.example.data.SkinCatalog
import com.example.ui.components.HeroSuperpower
import kotlinx.coroutines.launch
import java.io.File

class YusufLearnViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = LearningRepository.get(app)
    private val brain = SelfEvolvingTeacherBrain()
    val pack = LocalAssetPackManager(app)
    val voice = VoiceAndMusicEngine(app)

    val progress = repo.state

    var language by mutableStateOf(AssetLanguage.BANGLA)
        private set

    var currentLesson by mutableStateOf<AdaptiveLessonPlan?>(null)
        private set

    var heroPower by mutableStateOf(HeroSuperpower.IDLE_HOVER)

    var heroSpeech by mutableStateOf<String?>(null)

    var lastQuizResult by mutableStateOf<Boolean?>(null)
        private set

    init {
        pack.ensureRoot()
    }

    fun toggleLanguage() {
        language = if (language == AssetLanguage.BANGLA) AssetLanguage.ENGLISH else AssetLanguage.BANGLA
        heroSpeech = null
    }

    private fun langCode(): String =
        if (language == AssetLanguage.BANGLA) "bn-BD" else "en-US"

    fun startLesson() {
        viewModelScope.launch {
            heroPower = HeroSuperpower.IDLE_HOVER
            val s = progress.value
            val lesson = brain.nextLesson(s.completedTopics, s.struggledTopics, langCode())
            currentLesson = lesson
            heroSpeech = lesson.explanation
            voice.speakWithPackFirst(lesson.phonicsTip, language)
        }
    }

    fun lessonUnderstood() {
        currentLesson?.let { repo.markLessonDone(it.lessonId) }
        heroPower = HeroSuperpower.CELEBRATE_FLIP
        val praise = if (language == AssetLanguage.BANGLA) {
            SelfEvolvingTeacherBrain.funnyPraiseBn.random()
        } else {
            SelfEvolvingTeacherBrain.funnyPraiseEn.random()
        }
        heroSpeech = praise
        voice.speakWithPackFirst(praise, language)
    }

    fun answerQuiz(index: Int) {
        val lesson = currentLesson ?: return
        if (index == lesson.correctIndex) {
            lastQuizResult = true
            repo.awardMedal()
            repo.update { s -> s.copy(struggledTopics = s.struggledTopics - lesson.lessonId) }
            heroPower = HeroSuperpower.CELEBRATE_FLIP
            val unlocked = SkinCatalog.skins.firstOrNull {
                progress.value.medals >= it.requiredMedals && it.id !in progress.value.unlockedSkins
            }
            heroSpeech = if (unlocked != null) {
                if (language == AssetLanguage.BANGLA) {
                    "নতুন স্কিন আনলক হলো: ${unlocked.name}! ${lesson.rewardMedal}"
                } else {
                    "New skin unlocked: ${unlocked.name}! ${lesson.rewardMedal}"
                }
            } else {
                lesson.rewardMedal
            }
            voice.speakWithPackFirst(heroSpeech ?: lesson.rewardMedal, language)
        } else {
            lastQuizResult = false
            repo.markStruggle(lesson.lessonId)
            heroPower = HeroSuperpower.WEB_BLAST
            heroSpeech = if (language == AssetLanguage.BANGLA) {
                "হি হি! আবার চেষ্টা করো, হিরো! ভুল থেকেই শেখা হয়!"
            } else {
                "Hehe! Try again, hero! We learn from mistakes!"
            }
            voice.speak(heroSpeech ?: "", language)
        }
    }

    fun clearQuizResult() {
        lastQuizResult = null
    }

    fun equipSkin(skinId: String) {
        repo.equipSkin(skinId)
        heroPower = HeroSuperpower.STAR_SHIELD
        val skin = SkinCatalog.forId(skinId)
        heroSpeech = if (language == AssetLanguage.BANGLA) {
            "${skin.name} পরেছি! দেখো কেমন লাগছে!"
        } else {
            "Wearing ${skin.name}!"
        }
    }

    fun feedHero() {
        repo.feedHero()
        heroPower = HeroSuperpower.IDLE_HOVER
        heroSpeech = if (language == AssetLanguage.BANGLA) {
            "ইয়াম ইয়াম! ধন্যবাদ ইউসুফ!"
        } else {
            "Yum yum! Thanks Yusuf!"
        }
    }

    fun heroTap() {
        val praise = if (language == AssetLanguage.BANGLA) {
            SelfEvolvingTeacherBrain.funnyPraiseBn.random()
        } else {
            SelfEvolvingTeacherBrain.funnyPraiseEn.random()
        }
        heroSpeech = praise
        heroPower = HeroSuperpower.WEB_BLAST
        voice.speakWithPackFirst(praise, language)
    }

    fun finishRace(score: Int) {
        repo.recordRace(score)
        val medal = score / 50
        repeat(medal) { repo.awardMedal() }
    }

    fun finishBlaster(score: Int) {
        repo.recordBlaster(score)
        val medal = score / 20
        repeat(medal) { repo.awardMedal() }
    }

    fun packReport(): String = pack.scan().summary()

    fun defaultHeroGlb(): File? = pack.defaultHero()

    override fun onCleared() {
        voice.shutdown()
        super.onCleared()
    }
}
