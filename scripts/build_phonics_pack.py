import asyncio
import os

import edge_tts

VOICES = {
    "bn-BD": ("bn-BD-NabanitaNeural", "-10%", "+4Hz"),
    "en-US": ("en-US-JennyNeural", "-8%", "+3Hz"),
}

SAMPLES = {
    "bn-BD": {
        "o": "অ... অ-তে অজগর! দারুণ!",
        "aa": "আ... আ-তে আম! সাবাশ ইউসুফ!",
    },
    "en-US": {
        "a": "A! A says ah, A is for Apple!",
        "b": "B! B says buh, B is for Ball!",
    },
}


async def main():
    for lang, (voice, rate, pitch) in VOICES.items():
        out_dir = f"yusuf_packs/audio_{lang.lower().replace('-', '_')}/phonics"
        os.makedirs(out_dir, exist_ok=True)
        for key, text in SAMPLES[lang].items():
            await edge_tts.Communicate(text, voice, rate=rate, pitch=pitch).save(
                f"{out_dir}/{key}.mp3"
            )
            print(f"Saved {out_dir}/{key}.mp3")


if __name__ == "__main__":
    asyncio.run(main())
