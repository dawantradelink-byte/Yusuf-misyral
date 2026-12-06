package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import com.example.data.AssetLanguage
import com.example.data.LocalAssetPackManager
import java.io.File
import java.util.Locale

class VoiceAndMusicEngine(context: Context) {

    private val pack = LocalAssetPackManager(context)
    private var mediaPlayer: MediaPlayer? = null

    private var ttsReady = false
    private var tts: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        ttsReady = status == TextToSpeech.SUCCESS
    }

    fun speak(text: String, language: AssetLanguage) {
        if (!ttsReady) return
        val locale = if (language == AssetLanguage.BANGLA) {
            val bd = Locale("bn", "BD")
            if (tts.isLanguageAvailable(bd) >= TextToSpeech.LANG_AVAILABLE) bd else Locale("bn", "IN")
        } else {
            Locale.US
        }
        runCatching {
            tts.language = locale
            tts.setPitch(1.25f)
            tts.setSpeechRate(0.92f)
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "yusuf_voice_${System.nanoTime()}")
        }
    }

    fun playClip(file: File) {
        stopClip()
        runCatching {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                start()
                setOnCompletionListener { mp -> mp.release() }
            }
        }
    }

    fun speakWithPackFirst(text: String, language: AssetLanguage, clipKey: String? = null) {
        val clip = clipKey?.let { pack.phonicsClip(language, it) } ?: pack.randomPraiseClip(language)
        if (clip != null) playClip(clip) else speak(text, language)
    }

    fun stopClip() {
        mediaPlayer?.let { mp -> runCatching { mp.stop(); mp.release() } }
        mediaPlayer = null
    }

    fun stopAll() {
        stopClip()
        runCatching { tts.stop() }
    }

    fun shutdown() {
        stopAll()
        runCatching { tts.shutdown() }
    }
}
