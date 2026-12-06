# Yusuf Learning App (Mistral AI Edition) 🦸

ইউসুফের জন্য AI-চালিত বাংলা-ইংরেজি শেখার অ্যাপ — সুপারহিরো শিক্ষক, গেম, কুইজ, স্কিন ও ট্রফি সহ!

## ✨ Features
- 🦸 **Playful Superhero Teacher** — ভাসমান, টেনে সরানো যায় (draggable), ৪টা সুপারপাওয়ার (hover, web-blast, star-shield, celebrate-flip), মজার কথা বলে
- 🧠 **Self-Evolving AI Brain** — Gemini 2.5 Flash (Firebase VertexAI) + অফলাইন fallback curriculum; দুর্বল টপিক আগে পড়ায়
- 🔊 **Soft Voice** — bn-BD/en-US TTS + `yusuf_packs/` MP3/OGG clips (4-tier voice router)
- 🏎️ **Racing Game** — delta-time loop (withFrameNanos), 3-lane, স্কোর → মেডেল
- 🕷️ **Web-Blaster Arcade (IQ builder)** — অক্ষর/সংখ্যা বাবল ব্লাস্ট
- 🏆 **Quiz → Medal → Skin/Trophy unlock** (4 skins: default, web ally, cosmic, nova)
- 📊 **Progress Report** — medals, streak, best scores, hero care meter (DataStore persistence)
- 🎵 **Songs & Rhymes** — YouTube player + offline poem videos (Media3/ExoPlayer)

## 📦 Install APK
`app/build/outputs/apk/debug/app-debug.apk` (arm64-v8a, ~83MB)

ফোনে ইনস্টল: APK কপি → ফোনে খোলো → "Unknown sources" allow → Install.

## 📁 Asset Pack (>1GB support)
Path: `Android/data/com.example.yusuflearningapp/files/yusuf_packs/`
```
yusuf_packs/
  models_3d/        hero_default.glb, hero_ally_01.glb, hero_skin_cosmic.glb
  audio_bn_bd/      phonics/, praise/
  audio_en_us/      phonics/, praise/
  videos_poems/     offline MP4 poems
```
Scan/validate করতে: `LocalAssetPackManager(context).scan().summary()`

## 🔑 Firebase (optional)
`app/google-services.json` এখন placeholder। আসল Gemini AI চালু করতে Firebase Console থেকে নিজের `google-services.json` বসাও — না দিলেও অ্যাপ অফলাইন curriculum দিয়ে কাজ করবে।

## 🔨 Build
```bash
gradle assembleDebug   # Gradle 8.10.2, AGP 8.7.3, Kotlin 2.0.21, JDK 17
```

## 🧪 Voice pack generator
```bash
pip install edge-tts
python3 scripts/build_phonics_pack.py
```
