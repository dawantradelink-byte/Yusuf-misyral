package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.DisposableEffect
import androidx.core.content.ContextCompat
import com.example.YusufLearnViewModel
import com.example.data.AssetLanguage
import com.example.ui.theme.ChunkyButton
import com.example.ui.theme.liquidGlass
import com.example.ui.theme.YusufColors

data class TalkBubble(
    val fromHero: Boolean,
    val text: String
)

private fun heroReplyBn(userText: String): String {
    val t = userText.lowercase()
    return when {
        listOf("সালাম", "হ্যালো", "হাই", "নমস্কার", "hello", "hi", "salam").any { t.contains(it) } ->
            "ওয়াই! আসসালামু আলাইকুম, সুপারহিরো ইউসুফ! আজ কী শিখবে? বলো তো, অ-তে কী?"
        listOf("কেমন আছ", "how are you").any { t.contains(it) } ->
            "আমি দুর্দান্ত আছি! তোমার মুখ দেখে আমার শক্তি দ্বিগুণ হয়ে গেছে! তুমি কেমন আছো?"
        listOf("ধন্যবাদ", "thank").any { t.contains(it) } ->
            "তোমাকেও ধন্যবাদ, হিরো! বন্ধুরা একে অপরকে সাহায্য করে!"
        listOf("ভালোবাস", "love", "ভালোবাসি").any { t.contains(it) } ->
            "আমিও তোমাকে ভালোবাসি, ছোট্ট সুপারহিরো! স্টার শিল্ড তোমার জন্য!"
        listOf("অ", "আ", "ই").any { t.startsWith(it) } ->
            "বাহ! তুমি বাংলা অক্ষর বলেছো! এবার বলো: ই-তে ইঁদুর! পারবে?"
        listOf("amar", "ami", "আমি").any { t.contains(it) } ->
            "খুব ভালো বললে! এবার পুরো বাক্যে বলো: আমি একজন সুপারহিরো!"
        t.any { it.isDigit() } ->
            "সংখ্যাও পারো! দারুণ তো! এবার ১ থেকে ৫ পর্যন্ত গুনো, গো!"
        t.length <= 2 ->
            "হুম... আরেকটু জোরে বলো, হিরো! আমি শুনতে চাই!"
        else -> listOf(
            "ওয়াও! তুমি খুব সুন্দর কথা বললে! এবার বলো: আ-তে আম!",
            "দারুণ! তোমার গলা তো সুপারহিরোর মতো! আরও বলো!",
            "বাহ বাহ! ওয়েব-ব্লাস্ট স্পিচ! এবার বলো: অ-তে অজগর!",
            "হি হি! তোমার সাথে কথা বলে আমার খুব মজা লাগছে! আর বলো না!"
        ).random()
    }
}

private fun heroReplyEn(userText: String): String {
    val t = userText.lowercase()
    return when {
        listOf("hello", "hi ", "hey", "salam").any { t.contains(it) } ->
            "Hello, superhero Yusuf! I am so happy! Say: A is for Apple!"
        listOf("how are you").any { t.contains(it) } ->
            "I feel super strong today! How are you, hero?"
        listOf("thank").any { t.contains(it) } ->
            "You are welcome, champ! Friends help friends!"
        listOf("love").any { t.contains(it) } ->
            "I love you too, little hero! Star shield for you!"
        t.any { it.isDigit() } ->
            "Numbers too! You are amazing! Now count one to five, go!"
        listOf("a ", "b ", "c ", "apple", "ball").any { t.contains(it) } ->
            "Beautiful phonics! Now say: B says buh, B is for Ball!"
        t.length <= 2 ->
            "Hmm... say it a little louder, hero! I want to hear you!"
        else -> listOf(
            "Wow! You speak so nicely! Now say: A is for Apple!",
            "Great job! Your voice is superhero strong! Say more!",
            "Hehe! Web-blast speech! Now say: B is for Ball!",
            "Talking with you is so much fun! Say another word, hero!"
        ).random()
    }
}

@Composable
fun TalkToHeroScreen(
    viewModel: YusufLearnViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isBangla = viewModel.language == AssetLanguage.BANGLA

    val bubbles = remember { mutableStateListOf<TalkBubble>() }
    var listening by remember { mutableStateOf(false) }
    var micError by remember { mutableStateOf<String?>(null) }
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var partialText by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (!granted) {
            micError = if (isBangla) "মাইক্রোফোনের অনুমতি দাও, তাহলেই আমি শুনতে পারবো!" else "Please allow the microphone so I can hear you!"
        }
    }

    val recognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }
    DisposableEffect(Unit) {
        onDispose { recognizer.destroy() }
    }

    fun heroSay(text: String) {
        bubbles.add(TalkBubble(fromHero = true, text = text))
        viewModel.voice.speak(text, viewModel.language)
    }

    fun startListening() {
        if (!hasMicPermission) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            micError = if (isBangla) "গুগল ভয়েস ইনস্টল করো, তাহলে আমি শুনতে পারবো!" else "Please install Google voice search so I can hear you!"
            return
        }
        micError = null
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isBangla) "bn-BD" else "en-US")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                listening = true
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                listening = false
            }
            override fun onError(error: Int) {
                listening = false
                micError = if (isBangla) "শুনতে পারিনি! আবার বলো, হিরো!" else "I could not hear you! Try again, hero!"
            }
            override fun onResults(results: Bundle?) {
                listening = false
                val spoken = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                if (!spoken.isNullOrBlank()) {
                    bubbles.add(TalkBubble(fromHero = false, text = spoken))
                    val reply = if (isBangla) heroReplyBn(spoken) else heroReplyEn(spoken)
                    viewModel.awardForTalk()
                    heroSay(reply)
                } else {
                    micError = if (isBangla) "কিছু শুনতে পারিনি, আবার চেষ্টা করো!" else "I heard nothing, try again!"
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                partialText = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull() ?: ""
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        recognizer.startListening(intent)
    }

    val listState = rememberLazyListState()
    LaunchedEffect(bubbles.size) {
        if (bubbles.isNotEmpty()) listState.animateScrollToItem(bubbles.size - 1)
    }
    LaunchedEffect(Unit) {
        if (bubbles.isEmpty()) {
            heroSay(
                if (isBangla) {
                    "হ্যালো ইউসুফ! আমি ক্যাপ্টেন ভাইব! মাইক বাটনে চাপ দিয়ে আমার সাথে কথা বলো!"
                } else {
                    "Hello Yusuf! I am Captain Vibe! Press the mic button and talk to me!"
                }
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(YusufColors.HeroPurple, YusufColors.HeroPurpleDark)
                )
            )
    ) {
        Surface(
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            color = Color.Transparent,
            modifier = Modifier.fillMaxWidth().liquidGlass(24.dp)
        ) {
            Row(
                modifier = Modifier.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Text("🦸", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.size(10.dp))
                Column {
                    Text(
                        if (isBangla) "ক্যাপ্টেন ভাইবের সাথে কথা" else "Talk to Captain Vibe",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        when {
                            listening && isBangla -> "🎙️ শুনছি... বলো হিরো!"
                            listening -> "🎙️ Listening... speak hero!"
                            isBangla -> "মাইকে চাপ দিয়ে বলো!"
                            else -> "Press the mic and speak!"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFCDE6FF)
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(bubbles) { bubble ->
                BubbleRow(bubble)
            }
        }

        if (partialText.isNotBlank()) {
            Text(
                partialText,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFB3E5FC),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
            )
        }
        micError?.let {
            Text(
                it,
                style = MaterialTheme.typography.labelMedium,
                color = YusufColors.CandyPink,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 4.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            PulseMicButton(
                listening = listening,
                isBangla = isBangla,
                onClick = { startListening() }
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun BubbleRow(bubble: TalkBubble) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (bubble.fromHero) Arrangement.Start else Arrangement.End
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 22.dp,
                topEnd = 22.dp,
                bottomStart = if (bubble.fromHero) 4.dp else 22.dp,
                bottomEnd = if (bubble.fromHero) 22.dp else 4.dp
            ),
            color = Color.Transparent,
            modifier = Modifier.widthIn(max = 300.dp).liquidGlass(22.dp)
        ) {
            Text(
                text = (if (bubble.fromHero) "🦸 " else "🧒 ") + bubble.text,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}

@Composable
private fun PulseMicButton(
    listening: Boolean,
    isBangla: Boolean,
    onClick: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "micPulse")
    val pulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = if (listening) 1.35f else 1.08f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "pulseScale"
    )
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "micPress"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .graphicsLayer {
                    scaleX = pulse * pressScale
                    scaleY = pulse * pressScale
                }
                .background(
                    Brush.radialGradient(
                        listOf(
                            Color(0x66FFD54F),
                            Color(0x00FFD54F)
                        )
                    ),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = Color.Transparent,
                modifier = Modifier
                    .size(76.dp)
                    .liquidGlass(38.dp)
                    .clickable(onClick = onClick)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.Mic,
                        contentDescription = "Mic",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            when {
                listening && isBangla -> "শুনছি... 🎙️"
                listening -> "Listening... 🎙️"
                isBangla -> "মাইকে চাপো!"
                else -> "Press mic!"
            },
            style = MaterialTheme.typography.labelLarge,
            color = Color.White
        )
    }
}
