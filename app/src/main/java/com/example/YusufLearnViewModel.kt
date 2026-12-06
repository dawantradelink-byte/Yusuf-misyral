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
import com.example.data.VideoLibraryManager
import com.example.ai.KidPath
import com.example.ui.components.HeroSuperpower
import kotlinx.coroutines.launch
import java.io.File

class YusufLearnViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = LearningRepository.get(app)
    private val brain = SelfEvolvingTeacherBrain()
    val pack = LocalAssetPackManager(app)
    val voice = VoiceAndMusicEngine(app)
    val videoLibrary = VideoLibraryManager(app, pack)

    val progress = repo.state

    var language by mutableStateOf(AssetLanguage.BANGLA)
        private set

    var currentLesson by mutableStateOf<AdaptiveLessonPlan?>(null)
        private set

    var heroPower by mutableStateOf(HeroSuperpower.IDLE_HOVER)

    var heroSpeech by mutableStateOf<String?>(null)

    var lastQuizResult by mutableStateOf<Boolean?>(null)
        private set

    private var talkCount = 0

    var currentStepIndex by mutableStateOf(-1)
        private set

    init {
        pack.ensureRoot()
        videoLibrary.initialize()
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
            currentStepIndex = -1
            heroSpeech = lesson.explanation
            voice.speakWithPackFirst(lesson.phonicsTip, language)
        }
    }

    fun startStepLesson(stepIndex: Int) {
        val s = progress.value
        if (stepIndex > s.pathProgress) {
            heroPower = HeroSuperpower.WEB_BLAST
            heroSpeech = if (language == AssetLanguage.BANGLA) {
                "এই ধাপ এখনো বন্ধ! আগের ধাপের কুইজ জিতে আয়, হিরো! 🔒"
            } else {
                "This step is locked! Win the quiz of the previous step first, hero! 🔒"
            }
            voice.speak(heroSpeech ?: "", language)
            return
        }
        viewModelScope.launch {
            heroPower = HeroSuperpower.IDLE_HOVER
            val lesson = brain.lessonForStep(stepIndex, langCode())
            currentLesson = lesson
            currentStepIndex = stepIndex
            heroSpeech = lesson.explanation
            voice.speakWithPackFirst(lesson.phonicsTip, language)
        }
    }

    fun startNextPathLesson() {
        val next = progress.value.pathProgress.coerceAtMost(KidPath.totalSteps - 1)
        startStepLesson(next)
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
            val stepDone = currentStepIndex in 0 until KidPath.totalSteps
            if (stepDone) repo.completePathStep(currentStepIndex)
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
            } else if (stepDone && progress.value.pathProgress <= currentStepIndex + 1) {
                if (language == AssetLanguage.BANGLA) {
                    if (progress.value.pathProgress >= KidPath.totalSteps) {
                        "🎉 তুমি পুরো পাঠের পথ জিতে নিয়েছে, ইউসুফ! তুমি আসল সুপারহিরো!"
                    } else {
                        "ধাপ ${currentStepIndex + 2} খুলে গেছে! 🪜 ${lesson.rewardMedal}"
                    }
                } else {
                    if (progress.value.pathProgress >= KidPath.totalSteps) {
                        "🎉 You finished the whole lesson path, Yusuf! Real superhero!"
                    } else {
                        "Step ${currentStepIndex + 2} unlocked! 🪜 ${lesson.rewardMedal}"
                    }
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

    fun awardForTalk() {
        talkCount++
        if (talkCount % 3 == 0) repo.awardMedal()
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
