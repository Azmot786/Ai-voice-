package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AcousticTeal
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.VoiceLime
import com.example.ui.theme.VoiceRose
import com.example.ui.theme.VoiceSky
import com.example.ui.theme.VoiceViolet

enum class VoiceLanguageGroup(
    val id: String,
    val label: String,
    val nativeLabel: String,
    val defaultLangCode: String,
) {
    BENGALI("bn", "Bengali", "বাংলা", "bn-IN"),
    HINDI("hi", "Hindi", "हिन्दी", "hi-IN"),
    ENGLISH("en", "English", "English", "en-US"),
}

data class VoiceProfile(
    val id: String,
    val displayName: String,
    val tone: String,
    val category: String,
    val accentColor: Color,
    val languageGroup: VoiceLanguageGroup = VoiceLanguageGroup.ENGLISH,
    val roleLabel: String = "",
    val genderTag: String = "",
    val characterHint: String = "",
    val featured: Boolean = false,
    val key: String = id,
)

data class LanguageOption(
    val code: String,
    val label: String,
    val nativeLabel: String,
    val shortBadge: String,
)

data class StylePreset(
    val id: String,
    val label: String,
    val instruction: String,
)

data class ExpressionTag(
    val tag: String,
    val label: String,
)

data class SampleScript(
    val id: String,
    val title: String,
    val languageCode: String,
    val voiceId: String,
    val styleId: String,
    val text: String,
)

data class SpeakerProfile(
    val id: String,
    val name: String,
    val voiceId: String,
    val colorIndex: Int = 0,
    val characterKey: String = "",
)

data class DialogueLine(
    val id: Long,
    val speakerId: String,
    val text: String,
)

data class SampleDialogue(
    val id: String,
    val title: String,
    val languageCode: String,
    val speakers: List<SpeakerProfile>,
    val lines: List<Pair<Int, String>>,
)

object VoiceCatalog {

    val speakerColors: List<Color> = listOf(
        ElectricCoral,
        AcousticTeal,
        StudioAmber,
        VoiceViolet,
        VoiceRose,
        VoiceSky,
    )

    fun speakerColor(index: Int): Color = speakerColors[index.mod(speakerColors.size)]

    val multiVoiceProfile = VoiceProfile(
        id = "Multi",
        displayName = "Multi-Cast",
        tone = "Dialogue Mode",
        category = "Podcast",
        accentColor = AcousticTeal,
        key = "multi_cast",
    )

    val allVoices: List<VoiceProfile> = CharacterCatalog.allCharacters

    val voiceCategories: List<String> = CharacterCatalog.categories

    val featuredVoices: List<VoiceProfile> = allVoices.filter { it.featured }

    fun voicesForGroup(group: VoiceLanguageGroup): List<VoiceProfile> =
        allVoices.filter { it.languageGroup == group }

    fun groupForLanguageCode(code: String): VoiceLanguageGroup = when {
        code.startsWith("bn", ignoreCase = true) -> VoiceLanguageGroup.BENGALI
        code.startsWith("en", ignoreCase = true) -> VoiceLanguageGroup.ENGLISH
        else -> VoiceLanguageGroup.HINDI
    }

    fun findCharacter(keyOrVoiceId: String): VoiceProfile {
        if (keyOrVoiceId.startsWith("Multi", ignoreCase = true) || keyOrVoiceId.contains("+")) {
            return multiVoiceProfile
        }
        return allVoices.firstOrNull { it.key == keyOrVoiceId }
            ?: allVoices.firstOrNull { it.id.equals(keyOrVoiceId, ignoreCase = true) }
            ?: allVoices.first()
    }

    fun findVoice(id: String): VoiceProfile = findCharacter(id)

    val languages: List<LanguageOption> = listOf(
        LanguageOption("bn-IN", "Bengali", "বাংলা", "BN"),
        LanguageOption("hi-IN", "Hindi", "हिन्दी", "HI"),
        LanguageOption("en-IN", "English (India)", "English IN", "IN"),
        LanguageOption("en-US", "English (US)", "English US", "US"),
        LanguageOption("ur-PK", "Urdu", "اردو", "UR"),
        LanguageOption("ta-IN", "Tamil", "தமிழ்", "TA"),
        LanguageOption("te-IN", "Telugu", "తెలుగు", "TE"),
        LanguageOption("mr-IN", "Marathi", "मराठी", "MR"),
        LanguageOption("gu-IN", "Gujarati", "ગુજરાતી", "GU"),
        LanguageOption("pa-IN", "Punjabi", "ਪੰਜਾਬੀ", "PA"),
        LanguageOption("es-ES", "Spanish", "Español", "ES"),
        LanguageOption("ar-XA", "Arabic", "العربية", "AR"),
    )

    fun findLanguage(code: String): LanguageOption =
        languages.firstOrNull { it.code == code } ?: languages.first()

    val styles: List<StylePreset> = listOf(
        StylePreset("natural", "Natural", ""),
        StylePreset("excited", "Excited", "[excited] "),
        StylePreset("storyteller", "Storyteller", "[warmly, storytelling tone] "),
        StylePreset("news", "News Anchor", "[professional, crisp news anchor tone] "),
        StylePreset("calm", "Calm & Soft", "[calm, soothing voice] "),
        StylePreset("whisper", "Whisper", "[whispering] "),
        StylePreset("dramatic", "Dramatic", "[dramatic, cinematic tone] "),
        StylePreset("cheerful", "Cheerful", "[cheerfully, smiling] "),
    )

    fun findStyle(id: String): StylePreset =
        styles.firstOrNull { it.id == id } ?: styles.first()

    val expressionTags: List<ExpressionTag> = listOf(
        ExpressionTag("[laughs]", "Laugh"),
        ExpressionTag("[chuckles]", "Chuckle"),
        ExpressionTag("[whispering]", "Whisper"),
        ExpressionTag("[excited]", "Excited"),
        ExpressionTag("[warmly]", "Warmly"),
        ExpressionTag("[curious]", "Curious"),
        ExpressionTag("[sighs]", "Sigh"),
        ExpressionTag("[short pause]", "Pause"),
        ExpressionTag("[gasp]", "Gasp"),
        ExpressionTag("[serious]", "Serious"),
        ExpressionTag("[sadly]", "Sadly"),
        ExpressionTag("[slowly]", "Slowly"),
        ExpressionTag("[clears throat]", "Ahem"),
    )

    val sampleScripts: List<SampleScript> = listOf(
        // Bengali samples
        SampleScript(
            id = "bengali_youtube",
            title = "বাংলা YouTube",
            languageCode = "bn-IN",
            voiceId = "Aoede",
            styleId = "excited",
            text = "নমস্কার বন্ধুরা! আজকের এই ভিডিওতে আমরা এমন একটি দারুণ বিষয় নিয়ে আলোচনা করব, যা আপনার দৈনন্দিন জীবনকে আরও সহজ করে তুলবে। [short pause] তাহলে চলুন শুরু করা যাক!",
        ),
        SampleScript(
            id = "bengali_story",
            title = "বাংলা গল্প",
            languageCode = "bn-IN",
            voiceId = "Sulafat",
            styleId = "storyteller",
            text = "ভোরের প্রথম আলো যখন শান্ত নদীর জলে এসে পড়ল, তখন চারপাশটা এক অদ্ভুত সোনালি রঙে ভরে উঠল। [short pause] আর ঠিক সেখান থেকেই শুরু হলো আমাদের গল্প।",
        ),
        // Hindi samples
        SampleScript(
            id = "hindi_intro",
            title = "YouTube Hindi",
            languageCode = "hi-IN",
            voiceId = "Puck",
            styleId = "excited",
            text = "नमस्कार दोस्तों! आज की इस वीडियो में हम जानेंगे एक ऐसी कमाल की तकनीक के बारे में, जो आपकी ज़िंदगी को और भी आसान बना देगी। तो चलिए शुरू करते हैं!",
        ),
        SampleScript(
            id = "hinglish_reel",
            title = "Hinglish Reel",
            languageCode = "hi-IN",
            voiceId = "Zephyr",
            styleId = "cheerful",
            text = "Hello doston! Kya aapko pata hai ki ab aap apne phone se studio-quality AI voice bana sakte ho? Sirf text likho, apna favourite voice chuno, aur ek tap mein audio ready!",
        ),
        SampleScript(
            id = "story_hindi",
            title = "Hindi Story",
            languageCode = "hi-IN",
            voiceId = "Charon",
            styleId = "storyteller",
            text = "एक शांत पहाड़ी गाँव में, जब सूरज की पहली किरण बर्फ़ पर पड़ती थी, तब पूरा आसमान सुनहरा हो जाता था। [short pause] और वहीं से शुरू हुई एक अनोखी कहानी।",
        ),
        // English samples
        SampleScript(
            id = "english_promo",
            title = "English Promo",
            languageCode = "en-US",
            voiceId = "Iapetus",
            styleId = "dramatic",
            text = "Every great story deserves a voice that stops the scroll. [short pause] Welcome to the future of sound, crafted right from your pocket.",
        ),
        SampleScript(
            id = "english_podcast",
            title = "English Podcast",
            languageCode = "en-IN",
            voiceId = "Algieba",
            styleId = "cheerful",
            text = "Hey everyone, welcome back to the show! [chuckles] Today we are diving into how creators are turning simple scripts into studio-grade audio in seconds.",
        ),
    )

    fun samplesForGroup(group: VoiceLanguageGroup): List<SampleScript> =
        sampleScripts.filter { groupForLanguageCode(it.languageCode) == group }

    val sampleDialogues: List<SampleDialogue> = listOf(
        SampleDialogue(
            id = "bengali_podcast",
            title = "বাংলা Podcast",
            languageCode = "bn-IN",
            speakers = listOf(
                SpeakerProfile("sp_1", "Arjun", "Gacrux", 1),
                SpeakerProfile("sp_2", "Riya", "Aoede", 0),
            ),
            lines = listOf(
                0 to "[warmly] নমস্কার বন্ধুরা, আমাদের নতুন বাংলা পডকাস্টে আপনাদের স্বাগতম!",
                1 to "[excited] আজকে আমরা দারুণ একটা বিষয় নিয়ে কথা বলব—কীভাবে AI আমাদের কাজ আরও সহজ করছে।",
                0 to "[curious] সত্যিই কি মাত্র কয়েক সেকেন্ডে স্টুডিও ভয়েস তৈরি করা যায়?",
                1 to "[chuckles] একদম! শুধু বাংলায় লিখুন আর আপনার পছন্দের ভয়েস বেছে নিন।",
            ),
        ),
        SampleDialogue(
            id = "hindi_podcast",
            title = "Hindi Podcast",
            languageCode = "hi-IN",
            speakers = listOf(
                SpeakerProfile("sp_1", "Aman", "Puck", 0),
                SpeakerProfile("sp_2", "Priya", "Sulafat", 1),
            ),
            lines = listOf(
                0 to "[excited] स्वागत है दोस्तों हमारे नए पॉडकास्ट में! प्रिया, आज का टॉपिक सुनकर तो सब हैरान हो जाएँगे।",
                1 to "[chuckles] बिल्कुल अमन! [short pause] आज हम बात करेंगे कि AI हमारे काम करने का तरीका कैसे बदल रहा है।",
                0 to "[curious] तो क्या सच में क्रिएटर्स का समय आधा हो जाएगा?",
                1 to "[warmly] सौ प्रतिशत! सही टूल्स और थोड़ी समझदारी से कोई भी स्टूडियो जैसी क्वालिटी बना सकता है।",
            ),
        ),
        SampleDialogue(
            id = "hinglish_reel_chat",
            title = "Hinglish Chat",
            languageCode = "hi-IN",
            speakers = listOf(
                SpeakerProfile("sp_1", "Rohan", "Fenrir", 0),
                SpeakerProfile("sp_2", "Meera", "Aoede", 1),
            ),
            lines = listOf(
                0 to "[excited] Yaar Meera, tune ye naya voice app try kiya kya?",
                1 to "[laughs] Haan! Ek hi script mein do alag speakers daal diye, aur bilkul real podcast jaisa sound kar raha tha!",
                0 to "[curious] Aur emotions kaise add kiye?",
                1 to "[whispering] Bas ek tap Auto-Tag par kiya... [short pause] [cheerfully] aur saare emotions khud set ho gaye!",
            ),
        ),
        SampleDialogue(
            id = "english_trailer",
            title = "Story Scene",
            languageCode = "en-US",
            speakers = listOf(
                SpeakerProfile("sp_1", "Narrator", "Charon", 3),
                SpeakerProfile("sp_2", "Maya", "Leda", 4),
            ),
            lines = listOf(
                0 to "[dramatic] Midnight fell over the silent city. [short pause] One last signal flickered on the screen.",
                1 to "[whispering] Wait... did you hear that? [gasp] Someone is replying to our message.",
                0 to "[serious] It wasn't a glitch. It was the beginning.",
            ),
        ),
    )

    val voiceTips: List<Pair<String, String>> = listOf(
        "ElevenLabs-Style Auto-Tag" to "Tap Auto-Tag to let AI automatically inject [laughs], [whispering], [excited], and [short pause] without changing your words.",
        "Multi-Speaker Podcast Mode" to "Switch to Multi-Speaker, add up to 30 speakers with unique voices, and build full conversations or stories.",
        "Natural Pauses" to "Use commas, ellipses (...), or [short pause] to give your voiceover breathing room and rhythm.",
        "Hindi & Hinglish Friendly" to "Write in Devanagari (हिन्दी) for crisp native pronunciation, or natural Roman Hinglish for casual reels.",
    )
}
