package com.example.ai

import com.google.firebase.FirebaseApp
import com.google.firebase.vertexai.FirebaseVertexAI
import com.google.firebase.vertexai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

data class CurriculumItem(
    val id: String,
    val target: String,
    val emoji: String,
    val banglaText: String,
    val englishText: String,
    val phonicsBn: String,
    val phonicsEn: String,
    val quizBn: String,
    val quizEn: String,
    val options: List<String>,
    val correctIndex: Int
)

object KidCurriculum {

    val items: List<CurriculumItem> = listOf(
        CurriculumItem(
            id = "bn_swor_o", target = "অ", emoji = "🐊",
            banglaText = "অ-তে অজগর! অজগর খুব বড় সাপ।",
            englishText = "In Bangla, 'অ' sounds like 'aw'. Ajgar means python!",
            phonicsBn = "অ... অ-তে অজগর!",
            phonicsEn = "Aw... Aw like Ajgar!",
            quizBn = "কোনটা 'অ' দিয়ে শুরু হয়?",
            quizEn = "Which one starts with the Bangla letter 'অ'?",
            options = listOf("🐊 অজগর", "🍎 আম", "🐘 হাতি"),
            correctIndex = 0
        ),
        CurriculumItem(
            id = "bn_swor_aa", target = "আ", emoji = "🍎",
            banglaText = "আ-তে আম! আম মিষ্টি ও রসালো।",
            englishText = "'আ' sounds like 'aa' as in 'aam' (mango).",
            phonicsBn = "আ... আ-তে আম! সাবাশ ইউসুফ!",
            phonicsEn = "Aa... Aa for Aam, mango!",
            quizBn = "কোনটা 'আ' দিয়ে শুরু হয়?",
            quizEn = "Which one starts with the Bangla letter 'আ'?",
            options = listOf("🐘 হাতি", "🍎 আম", "🚗 গাড়ি"),
            correctIndex = 1
        ),
        CurriculumItem(
            id = "bn_swor_i", target = "ই", emoji = "🐭",
            banglaText = "ই-তে ইঁদুর! ইঁদুর ছোট্ট ও দ্রুত দৌড়ায়।",
            englishText = "'ই' sounds like 'ee' as in 'indur' (mouse).",
            phonicsBn = "ই... ই-তে ইঁদুর!",
            phonicsEn = "Ee... Ee like Indur!",
            quizBn = "কোনটা 'ই' দিয়ে শুরু হয়?",
            quizEn = "Which one starts with the Bangla letter 'ই'?",
            options = listOf("🐭 ইঁদুর", "🍌 কলা", "☀️ সূর্য"),
            correctIndex = 0
        ),
        CurriculumItem(
            id = "bn_num_1", target = "১", emoji = "🐱",
            banglaText = "একটা বিড়াল! এক মানে একটা।",
            englishText = "One cat! 'Ek' means one in Bangla.",
            phonicsBn = "একটা বিড়াল! মিয়াঁও!",
            phonicsEn = "Ek ta biral! One cat!",
            quizBn = "একটা বিড়াল মানে কয়টা?",
            quizEn = "How many is 'ek' (১)?",
            options = listOf("১", "২", "৩"),
            correctIndex = 0
        ),
        CurriculumItem(
            id = "bn_num_2", target = "২", emoji = "🐧",
            banglaText = "দুইটা পেংগুইন! দুই মানে দুইটা।",
            englishText = "Two penguins! 'Dui' means two in Bangla.",
            phonicsBn = "দুইটা পেংগুইন! দেখো দুইজন!",
            phonicsEn = "Dui ta penguin! Two penguins!",
            quizBn = "দুইটা পেংগুইন মানে কয়টা?",
            quizEn = "How many is 'dui' (২)?",
            options = listOf("৩", "১", "২"),
            correctIndex = 2
        ),
        CurriculumItem(
            id = "en_a", target = "A", emoji = "🍎",
            banglaText = "A হলো Apple! A বলে 'আয়'।",
            englishText = "A! A says ah, A is for Apple!",
            phonicsBn = "A! A says ah!",
            phonicsEn = "A! A says ah, A is for Apple!",
            quizBn = "A কোনটার জন্য?",
            quizEn = "A is for...?",
            options = listOf("🍎 Apple", "⚽ Ball", "🐱 Cat"),
            correctIndex = 0
        ),
        CurriculumItem(
            id = "en_b", target = "B", emoji = "⚽",
            banglaText = "B হলো Ball! B বলে 'ব'।",
            englishText = "B! B says buh, B is for Ball!",
            phonicsBn = "B! B says buh!",
            phonicsEn = "B! B says buh, B is for Ball!",
            quizBn = "B কোনটার জন্য?",
            quizEn = "B is for...?",
            options = listOf("🍎 Apple", "⚽ Ball", "🐶 Dog"),
            correctIndex = 1
        ),
        CurriculumItem(
            id = "en_c", target = "C", emoji = "🐱",
            banglaText = "C হলো Cat! C বলে 'ক'।",
            englishText = "C! C says kuh, C is for Cat!",
            phonicsBn = "C! C says kuh!",
            phonicsEn = "C! C says kuh, C is for Cat!",
            quizBn = "C কোনটার জন্য?",
            quizEn = "C is for...?",
            options = listOf("🐱 Cat", "🍎 Apple", "⚽ Ball"),
            correctIndex = 0
        ),
        CurriculumItem(
            id = "color_red", target = "লাল", emoji = "🔴",
            banglaText = "লাল রং! আগুনের মতো লাল।",
            englishText = "Red color! Like fire and apples!",
            phonicsBn = "লাল... লাল আগুন!",
            phonicsEn = "Red! Red like a fire truck!",
            quizBn = "আপেল কোন রং?",
            quizEn = "What color is an apple?",
            options = listOf("🔴 লাল", "🔵 নীল", "🟢 সবুজ"),
            correctIndex = 0
        ),
        CurriculumItem(
            id = "color_sky", target = "নীল", emoji = "🔵",
            banglaText = "নীল রং! আকাশের মতো নীল।",
            englishText = "Blue color! Like the sky and the sea!",
            phonicsBn = "নীল... নীল আকাশ!",
            phonicsEn = "Blue! Blue like the sky!",
            quizBn = "আকাশ কোন রং?",
            quizEn = "What color is the sky?",
            options = listOf("🟢 সবুজ", "🔵 নীল", "🔴 লাল"),
            correctIndex = 1
        )
    )

    fun nextUnfinished(completed: List<String>): CurriculumItem =
        items.firstOrNull { it.id !in completed } ?: items.random()
}

object KidPath {
    val steps: List<CurriculumItem> = listOf(
        KidCurriculum.items.first { it.id == "bn_swor_o" },
        KidCurriculum.items.first { it.id == "bn_swor_aa" },
        KidCurriculum.items.first { it.id == "bn_swor_i" },
        KidCurriculum.items.first { it.id == "bn_num_1" },
        KidCurriculum.items.first { it.id == "bn_num_2" },
        KidCurriculum.items.first { it.id == "en_a" },
        KidCurriculum.items.first { it.id == "en_b" },
        KidCurriculum.items.first { it.id == "en_c" },
        KidCurriculum.items.first { it.id == "color_red" },
        KidCurriculum.items.first { it.id == "color_sky" }
    )
    val totalSteps: Int = steps.size
}

class SelfEvolvingTeacherBrain {

    private val json = Json { ignoreUnknownKeys = true }

    private val gemini = try {
        FirebaseVertexAI.getInstance(FirebaseApp.getInstance()).generativeModel(
            modelName = "gemini-2.5-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                temperature = 0.6f
            }
        )
    } catch (_: Throwable) {
        null
    }

    suspend fun nextLesson(done: List<String>, weak: List<String>, lang: String): AdaptiveLessonPlan =
        withContext(Dispatchers.IO) {
            val fromCloud = try {
                generateWithGemini(done, weak, lang)
            } catch (_: Throwable) {
                null
            }
            fromCloud ?: buildLocalLesson(done, weak, lang)
        }

    private fun generateWithGemini(done: List<String>, weak: List<String>, lang: String): AdaptiveLessonPlan? {
        val model = gemini ?: return null
        val prompt = """
            Role: Friendly Superhero AI Teacher for child Yusuf.
            Lang: $lang (bn-BD Bangladeshi Bangla or en-US US English).
            Done: $done | Weak: $weak.
            Return strict JSON matching fields: lessonId, language, targetItem, explanation, phonicsTip, quizQuestion, quizOptions (3 items), correctIndex (0-2), rewardMedal.
            Keep sentences short, joyful, and easy.
        """.trimIndent()
        val contentClass = try {
            Class.forName("com.google.firebase.vertexai.type.content")
        } catch (_: Throwable) {
            return null
        }
        val content = contentClass.getDeclaredConstructor(
            String::class.java, String::class.java
        ).newInstance("user", prompt)
        val response = model.javaClass.methods
            .firstOrNull { it.name == "generateContent" && it.parameterTypes.size == 1 }
            ?.invoke(model, content) ?: return null
        val text = response.javaClass.methods
            .firstOrNull { it.name == "getText" }
            ?.invoke(response) as? String ?: return null
        return json.decodeFromString<AdaptiveLessonPlan>(text)
    }

    private fun buildLocalLesson(done: List<String>, weak: List<String>, lang: String): AdaptiveLessonPlan {
        val isBangla = lang.startsWith("bn")
        val item = weak.firstOrNull { weakId -> KidCurriculum.items.any { it.id == weakId } }
            ?.let { weakId -> KidCurriculum.items.first { it.id == weakId } }
            ?: KidCurriculum.nextUnfinished(done)
        return lessonForItem(item, isBangla)
    }

    fun lessonForStep(stepIndex: Int, lang: String): AdaptiveLessonPlan {
        val item = KidPath.steps[stepIndex.coerceIn(0, KidPath.totalSteps - 1)]
        return lessonForItem(item, lang.startsWith("bn"))
    }

    private fun lessonForItem(item: CurriculumItem, isBangla: Boolean): AdaptiveLessonPlan {
        val praise = if (isBangla) "মেডেল পেলে ইউসুফ!" else "Medal earned, Yusuf!"
        return AdaptiveLessonPlan(
            lessonId = item.id,
            language = if (isBangla) "bn-BD" else "en-US",
            targetItem = "${item.emoji} ${item.target}",
            explanation = if (isBangla) item.banglaText else item.englishText,
            phonicsTip = if (isBangla) item.phonicsBn else item.phonicsEn,
            quizQuestion = if (isBangla) item.quizBn else item.quizEn,
            quizOptions = item.options,
            correctIndex = item.correctIndex,
            rewardMedal = praise
        )
    }

    companion object {
        val funnyPraiseBn = listOf(
            "দারুণ হয়েছে ইউসুফ! তুমি তো আসল সুপারহিরো!",
            "ওয়াও! ওয়েব-ব্লাস্ট! সাবাশ!",
            "হি হি হি! ভুল হলেও সমস্যা নেই, আবার চেষ্টা করো!",
            "অসাধারণ! হাসতে হাসতে পেটে ব্যথা হয়ে গেল!",
            "সুপার ইউসুফ! তারার শিল্ড তোমার জন্য!"
        )
        val funnyPraiseEn = listOf(
            "Amazing, Yusuf! You are a real superhero!",
            "Wow! Web-blast! Awesome job!",
            "Hehe! Wrong is okay, try again, hero!",
            "Super! My tummy hurts from laughing!",
            "Super Yusuf! Star shield for you!"
        )
    }
}
