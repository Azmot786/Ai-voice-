package com.example.data

import com.example.ui.theme.AcousticTeal
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.VoiceLime
import com.example.ui.theme.VoiceRose
import com.example.ui.theme.VoiceSky
import com.example.ui.theme.VoiceViolet

/**
 * 100 original voice character personas mapped to the 30 official Gemini 3.1 Flash TTS
 * prebuilt studio voices. Each character has a unique [VoiceProfile.key], an expressive
 * style/delivery hint, and a language group (Bengali: 34, Hindi: 36, English: 30).
 *
 * Note: All characters are original archetypes (romantic hero, action hero, storyteller,
 * news anchor, RJ, etc.) — no real-person or celebrity impersonations.
 */
object CharacterCatalog {

    val allCharacters: List<VoiceProfile> = listOf(
        // ==================== BENGALI (বাংলা) — 34 CHARACTERS ====================
        VoiceProfile("Gacrux", "Arjun", "Charismatic & Punchy", "Hero", ElectricCoral, VoiceLanguageGroup.BENGALI, "বাংলা Mass Hero", "M", "[charismatic, bold Bengali cinema hero delivery] ", featured = true, key = "bn_01"),
        VoiceProfile("Sulafat", "Riya", "Warm & Natural", "Story", StudioAmber, VoiceLanguageGroup.BENGALI, "বাংলা Storyteller", "F", "[warmly, natural Bengali storyteller] ", featured = true, key = "bn_02"),
        VoiceProfile("Aoede", "Ananya", "Breezy & Melodic", "Creator", VoiceRose, VoiceLanguageGroup.BENGALI, "বাংলা Melodic", "F", "[cheerfully, expressive Bengali voice] ", featured = true, key = "bn_03"),
        VoiceProfile("Algenib", "Rudra", "Deep & Intense", "Horror", VoiceViolet, VoiceLanguageGroup.BENGALI, "বাংলা Thriller", "M", "[suspenseful, deep Bengali midnight thriller narrator] ", featured = true, key = "bn_04"),
        VoiceProfile("Enceladus", "Tanmoy", "Soft & Soulful", "Poetry", AcousticTeal, VoiceLanguageGroup.BENGALI, "বাংলা Poetry", "M", "[soft, soulful Bengali poetry recitation] ", featured = true, key = "bn_05"),
        VoiceProfile("Sadaltager", "Debashish", "Clear & Trusted", "News", VoiceSky, VoiceLanguageGroup.BENGALI, "বাংলা News Anchor", "M", "[clear, authoritative Bengali news anchor] ", featured = true, key = "bn_06"),
        VoiceProfile("Achird", "Sourav", "Warm & Chatty", "Creator", VoiceLime, VoiceLanguageGroup.BENGALI, "বাংলা Vlogger", "M", "[friendly, upbeat Bengali YouTube vlogger] ", featured = true, key = "bn_07"),
        VoiceProfile("Despina", "Ishita", "Smooth & Silky", "Story", VoiceViolet, VoiceLanguageGroup.BENGALI, "বাংলা Romantic", "F", "[soft, romantic Bengali narration] ", featured = true, key = "bn_08"),
        VoiceProfile("Fenrir", "Bikram", "Bold & Roaring", "Hero", ElectricCoral, VoiceLanguageGroup.BENGALI, "বাংলা Action Hero", "M", "[powerful, heroic Bengali action dialogue] ", key = "bn_09"),
        VoiceProfile("Orus", "Prosen", "Steady & Majestic", "Hero", StudioAmber, VoiceLanguageGroup.BENGALI, "বাংলা Classic Star", "M", "[cultured, commanding Bengali film hero tone] ", key = "bn_10"),
        VoiceProfile("Vindemiatrix", "Priyanka", "Gentle & Caring", "Story", VoiceRose, VoiceLanguageGroup.BENGALI, "বাংলা Audiobook", "F", "[gentle, caring Bengali audiobook narrator] ", key = "bn_11"),
        VoiceProfile("Achernar", "Mousumi", "Calm & Tender", "Poetry", VoiceViolet, VoiceLanguageGroup.BENGALI, "বাংলা Soft Verse", "F", "[tender, soothing Bengali poetic voice] ", key = "bn_12"),
        VoiceProfile("Puck", "Ritwik", "Lively & Fun", "Comedy", ElectricCoral, VoiceLanguageGroup.BENGALI, "বাংলা Comedy", "M", "[playful, witty Bengali comedian timing] ", key = "bn_13"),
        VoiceProfile("Zephyr", "Soham", "Bright & Youthful", "Creator", VoiceLime, VoiceLanguageGroup.BENGALI, "বাংলা Reels", "M", "[bright, youthful Bengali reels creator] ", key = "bn_14"),
        VoiceProfile("Kore", "Swastika", "Firm & Sharp", "News", AcousticTeal, VoiceLanguageGroup.BENGALI, "বাংলা Reporter", "F", "[crisp, sharp Bengali TV reporter] ", key = "bn_15"),
        VoiceProfile("Charon", "Satyajit", "Rich & Cinematic", "Story", VoiceSky, VoiceLanguageGroup.BENGALI, "বাংলা Documentary", "M", "[deep, dignified Bengali documentary narrator] ", key = "bn_16"),
        VoiceProfile("Umbriel", "Subham", "Relaxed & Easy", "Podcast", VoiceLime, VoiceLanguageGroup.BENGALI, "বাংলা Adda Host", "M", "[relaxed, natural Bengali adda podcast host] ", key = "bn_17"),
        VoiceProfile("Leda", "Trisha", "Crisp & Bubbly", "Creator", VoiceRose, VoiceLanguageGroup.BENGALI, "বাংলা Lifestyle", "F", "[bubbly, enthusiastic Bengali creator] ", key = "bn_18"),
        VoiceProfile("Algieba", "Abir", "Smooth & Charming", "Hero", StudioAmber, VoiceLanguageGroup.BENGALI, "বাংলা Romantic Lead", "M", "[smooth, charming Bengali romantic hero] ", key = "bn_19"),
        VoiceProfile("Laomedeia", "Shreya", "Cheerful & Sweet", "Kids", VoiceRose, VoiceLanguageGroup.BENGALI, "বাংলা Kids Story", "F", "[cheerful, expressive Bengali bedtime story voice] ", key = "bn_20"),
        VoiceProfile("Iapetus", "Koushik", "Clear & Fast", "News", VoiceSky, VoiceLanguageGroup.BENGALI, "বাংলা Sports", "M", "[excited, crisp Bengali cricket commentator] ", key = "bn_21"),
        VoiceProfile("Alnilam", "Raghav", "Firm & Wise", "Motivation", AcousticTeal, VoiceLanguageGroup.BENGALI, "বাংলা Life Coach", "M", "[inspiring, steady Bengali motivational speaker] ", key = "bn_22"),
        VoiceProfile("Pulcherrima", "Nandini", "Bright & Forward", "Podcast", ElectricCoral, VoiceLanguageGroup.BENGALI, "বাংলা Radio RJ", "F", "[warm, lively Kolkata FM RJ style] ", key = "bn_23"),
        VoiceProfile("Sadachbia", "Joydeep", "Animated & Funny", "Comedy", StudioAmber, VoiceLanguageGroup.BENGALI, "বাংলা Mimic Style", "M", "[animated, theatrical Bengali comic voice] ", key = "bn_24"),
        VoiceProfile("Schedar", "Pranab", "Even & Respectful", "Story", VoiceSky, VoiceLanguageGroup.BENGALI, "বাংলা History", "M", "[calm, scholarly Bengali history narrator] ", key = "bn_25"),
        VoiceProfile("Callirrhoe", "Poulomi", "Easy-going", "Podcast", AcousticTeal, VoiceLanguageGroup.BENGALI, "বাংলা Chat Show", "F", "[warm, conversational Bengali friend tone] ", key = "bn_26"),
        VoiceProfile("Erinome", "Sritama", "Articulate", "Creator", AcousticTeal, VoiceLanguageGroup.BENGALI, "বাংলা Educator", "F", "[clear, patient Bengali teacher voice] ", key = "bn_27"),
        VoiceProfile("Rasalgethi", "Anirban", "Deep & Analytical", "Horror", VoiceSky, VoiceLanguageGroup.BENGALI, "বাংলা Detective", "M", "[calm, intriguing Bengali detective narrator] ", key = "bn_28"),
        VoiceProfile("Autonoe", "Sreemoyee", "Bright & Warm", "Story", ElectricCoral, VoiceLanguageGroup.BENGALI, "বাংলা Festive", "F", "[joyful, festive Bengali narration] ", key = "bn_29"),
        VoiceProfile("Zubenelgenubi", "Sayan", "Casual & Real", "Creator", VoiceLime, VoiceLanguageGroup.BENGALI, "বাংলা Tech", "M", "[casual, clear Bengali tech reviewer] ", key = "bn_30"),
        VoiceProfile("Enceladus", "Devika", "Whispery & Eerie", "Horror", VoiceViolet, VoiceLanguageGroup.BENGALI, "বাংলা Ghost Tale", "F", "[soft, eerie Bengali suspense storyteller] ", key = "bn_31"),
        VoiceProfile("Gacrux", "Bappa", "Elder & Warm", "Motivation", StudioAmber, VoiceLanguageGroup.BENGALI, "বাংলা Dadu Voice", "M", "[warm, wise elderly Bengali grandfather tone] ", key = "bn_32"),
        VoiceProfile("Puck", "Chotu", "Playful & Cute", "Kids", VoiceLime, VoiceLanguageGroup.BENGALI, "বাংলা Cartoon", "M", "[playful, energetic cartoon character voice] ", key = "bn_33"),
        VoiceProfile("Vindemiatrix", "Kalyani", "Serene & Devoted", "Poetry", StudioAmber, VoiceLanguageGroup.BENGALI, "বাংলা Devotional", "F", "[peaceful, devotional Bengali chanting tone] ", key = "bn_34"),

        // ==================== HINDI (हिन्दी) — 36 CHARACTERS ====================
        VoiceProfile("Charon", "Armaan", "Velvet & Romantic", "Hero", ElectricCoral, VoiceLanguageGroup.HINDI, "Bollywood Romantic", "M", "[charismatic, husky romantic Hindi hero with warm emotional pauses] ", featured = true, key = "hi_01"),
        VoiceProfile("Puck", "Aarav", "Upbeat & Energetic", "Creator", VoiceLime, VoiceLanguageGroup.HINDI, "Hindi YouTube", "M", "[energetic, friendly Indian YouTuber] ", featured = true, key = "hi_02"),
        VoiceProfile("Kore", "Kavya", "Firm & Confident", "News", AcousticTeal, VoiceLanguageGroup.HINDI, "Hindi News Anchor", "F", "[crisp, confident Indian news anchor] ", featured = true, key = "hi_03"),
        VoiceProfile("Fenrir", "Rohan", "Bold & Massy", "Hero", VoiceViolet, VoiceLanguageGroup.HINDI, "Hindi Action Hero", "M", "[bold, high-energy Hindi mass action hero dialogue] ", featured = true, key = "hi_04"),
        VoiceProfile("Orus", "Rajesh", "Deep & Commanding", "Hero", StudioAmber, VoiceLanguageGroup.HINDI, "Classic Baritone", "M", "[deep, dignified legendary Hindi baritone narrator] ", featured = true, key = "hi_05"),
        VoiceProfile("Zephyr", "Kabir", "Bright & Stylish", "Creator", VoiceSky, VoiceLanguageGroup.HINDI, "Hinglish Reel", "M", "[bright, youthful Hinglish reel creator] ", featured = true, key = "hi_06"),
        VoiceProfile("Laomedeia", "Diya", "Upbeat & Cheerful", "Creator", VoiceRose, VoiceLanguageGroup.HINDI, "Hindi Lifestyle", "F", "[cheerfully, lively Indian female creator] ", featured = true, key = "hi_07"),
        VoiceProfile("Algenib", "Veer", "Gravelly & Fierce", "Horror", ElectricCoral, VoiceLanguageGroup.HINDI, "Crime & Thriller", "M", "[gravelly, intense Hindi crime thriller narrator] ", featured = true, key = "hi_08"),
        VoiceProfile("Algieba", "Sameer", "Smooth & Charming", "Hero", StudioAmber, VoiceLanguageGroup.HINDI, "Romantic Shayari", "M", "[silky, poetic romantic Hindi shayari voice] ", key = "hi_09"),
        VoiceProfile("Sulafat", "Naina", "Warm & Soulful", "Story", VoiceRose, VoiceLanguageGroup.HINDI, "Hindi Kahani", "F", "[warmly, expressive Hindi storyteller] ", key = "hi_10"),
        VoiceProfile("Enceladus", "Zoya", "Soft & Breathy", "Podcast", VoiceViolet, VoiceLanguageGroup.HINDI, "Late-Night RJ", "F", "[intimate, soft late-night Mumbai FM RJ tone] ", key = "hi_11"),
        VoiceProfile("Alnilam", "Meera", "Steady & Clear", "News", AcousticTeal, VoiceLanguageGroup.HINDI, "Hindi Anchor", "F", "[professional, calm Hindi broadcast anchor] ", key = "hi_12"),
        VoiceProfile("Pulcherrima", "Neha", "Crisp & Expressive", "Creator", ElectricCoral, VoiceLanguageGroup.HINDI, "Hindi Ad Voice", "F", "[expressive, catchy Indian commercial voiceover] ", key = "hi_13"),
        VoiceProfile("Gacrux", "Rudra Pratap", "Rich & Royal", "Hero", StudioAmber, VoiceLanguageGroup.HINDI, "Historical King", "M", "[royal, thunderous Hindi historical drama voice] ", key = "hi_14"),
        VoiceProfile("Sadachbia", "Bunty", "Fast & Hilarious", "Comedy", VoiceLime, VoiceLanguageGroup.HINDI, "Hindi Comedy", "M", "[animated, witty Hindi comedy timing] ", key = "hi_15"),
        VoiceProfile("Iapetus", "Vikramaditya", "Sharp & Thrilling", "News", VoiceSky, VoiceLanguageGroup.HINDI, "Cricket Commentator", "M", "[thrilling, fast-paced Hindi cricket commentary] ", key = "hi_16"),
        VoiceProfile("Sadaltager", "Vivek", "Wise & Powerful", "Motivation", AcousticTeal, VoiceLanguageGroup.HINDI, "Hindi Motivator", "M", "[passionate, powerful Hindi motivational speaker] ", key = "hi_17"),
        VoiceProfile("Despina", "Aanya", "Silky & Calm", "Motivation", VoiceViolet, VoiceLanguageGroup.HINDI, "Hindi Meditation", "F", "[calm, soothing Hindi meditation guide] ", key = "hi_18"),
        VoiceProfile("Achird", "Kunal", "Friendly & Real", "Podcast", StudioAmber, VoiceLanguageGroup.HINDI, "Hindi Podcast", "M", "[relaxed, engaging Hindi podcast host] ", key = "hi_19"),
        VoiceProfile("Rasalgethi", "Samar", "Serious & Crisp", "Story", VoiceSky, VoiceLanguageGroup.HINDI, "Hindi Facts", "M", "[intriguing, clear Hindi documentary & facts narrator] ", key = "hi_20"),
        VoiceProfile("Aoede", "Roshni", "Melodic & Joyful", "Kids", VoiceRose, VoiceLanguageGroup.HINDI, "Hindi Kids Tale", "F", "[joyful, expressive Hindi children story voice] ", key = "hi_21"),
        VoiceProfile("Vindemiatrix", "Savitri", "Kind & Devotional", "Poetry", StudioAmber, VoiceLanguageGroup.HINDI, "Bhakti & Katha", "F", "[serene, devotional Hindi katha narrator] ", key = "hi_22"),
        VoiceProfile("Schedar", "Harsh", "Balanced & Clear", "Creator", VoiceSky, VoiceLanguageGroup.HINDI, "Tech Explainer", "M", "[balanced, knowledgeable Hindi tech reviewer] ", key = "hi_23"),
        VoiceProfile("Zubenelgenubi", "Raju", "Desi & Relatable", "Comedy", VoiceLime, VoiceLanguageGroup.HINDI, "Desi Comedy", "M", "[funny, casual street-smart Hindi character] ", key = "hi_24"),
        VoiceProfile("Leda", "Tanya", "Trendy & Crisp", "Creator", VoiceRose, VoiceLanguageGroup.HINDI, "Hinglish Fashion", "F", "[trendy, confident Hinglish lifestyle creator] ", key = "hi_25"),
        VoiceProfile("Callirrhoe", "Pooja", "Warm & Casual", "Podcast", AcousticTeal, VoiceLanguageGroup.HINDI, "Hindi Talk Show", "F", "[easy-going, friendly Hindi talk show host] ", key = "hi_26"),
        VoiceProfile("Erinome", "Shikha", "Clear & Patient", "Creator", AcousticTeal, VoiceLanguageGroup.HINDI, "Hindi Teacher", "F", "[clear, articulate Hindi teacher & explainer] ", key = "hi_27"),
        VoiceProfile("Autonoe", "Simmi", "Bright & Cheerful", "Creator", ElectricCoral, VoiceLanguageGroup.HINDI, "Festive Promo", "F", "[bright, celebratory Indian festive promo voice] ", key = "hi_28"),
        VoiceProfile("Achernar", "Radhika", "Gentle & Sad", "Story", VoiceViolet, VoiceLanguageGroup.HINDI, "Emotional Drama", "F", "[tender, deeply emotional Hindi drama voice] ", key = "hi_29"),
        VoiceProfile("Umbriel", "Manoj", "Calm & Rustic", "Story", VoiceLime, VoiceLanguageGroup.HINDI, "Village Story", "M", "[warm, rustic North Indian village storyteller] ", key = "hi_30"),
        VoiceProfile("Algenib", "Kaal", "Dark & Chilling", "Horror", VoiceViolet, VoiceLanguageGroup.HINDI, "Hindi Horror", "M", "[dark, chilling whispered Hindi horror narrator] ", key = "hi_31"),
        VoiceProfile("Puck", "Golu", "Energetic Kid", "Kids", ElectricCoral, VoiceLanguageGroup.HINDI, "Cartoon Kid", "M", "[cute, lively Hindi cartoon kid voice] ", key = "hi_32"),
        VoiceProfile("Orus", "Maharaj", "Ancient & Deep", "Poetry", StudioAmber, VoiceLanguageGroup.HINDI, "Epic Mythology", "M", "[grand, solemn Hindi mythology narrator] ", key = "hi_33"),
        VoiceProfile("Fenrir", "Tiger", "Fierce & Loud", "Hero", ElectricCoral, VoiceLanguageGroup.HINDI, "Trailer Voice", "M", "[explosive, booming Hindi movie trailer announcer] ", key = "hi_34"),
        VoiceProfile("Zephyr", "Rocky", "Hype & Fast", "Creator", VoiceLime, VoiceLanguageGroup.HINDI, "Gaming Caster", "M", "[fast, hyped Indian gaming livestream voice] ", key = "hi_35"),
        VoiceProfile("Charon", "Dada Ji", "Old & Wise", "Story", StudioAmber, VoiceLanguageGroup.HINDI, "Grandpa Tales", "M", "[warm, nostalgic elderly Indian grandfather] ", key = "hi_36"),

        // ==================== ENGLISH (INDIA & GLOBAL) — 30 CHARACTERS ====================
        VoiceProfile("Leda", "Tara", "Youthful & Crisp", "Creator", VoiceRose, VoiceLanguageGroup.ENGLISH, "Indian EN Social", "F", "[crisp, youthful Indian English creator] ", featured = true, key = "en_01"),
        VoiceProfile("Algieba", "Siddharth", "Smooth & Polished", "Podcast", StudioAmber, VoiceLanguageGroup.ENGLISH, "Indian EN Podcast", "M", "[smooth, polished Indian English host] ", featured = true, key = "en_02"),
        VoiceProfile("Erinome", "Shruti", "Articulate & Clear", "Creator", AcousticTeal, VoiceLanguageGroup.ENGLISH, "EN Explainer", "F", "[clear, articulate Indian English educator] ", featured = true, key = "en_03"),
        VoiceProfile("Iapetus", "Aditya", "Sharp & Cinematic", "Hero", VoiceSky, VoiceLanguageGroup.ENGLISH, "EN Trailer", "M", "[sharp, cinematic movie trailer narrator] ", featured = true, key = "en_04"),
        VoiceProfile("Rasalgethi", "Neil", "Clear & Trusted", "News", VoiceSky, VoiceLanguageGroup.ENGLISH, "EN News Anchor", "M", "[clear, authoritative broadcast news tone] ", featured = true, key = "en_05"),
        VoiceProfile("Callirrhoe", "Simran", "Easy-going", "Podcast", AcousticTeal, VoiceLanguageGroup.ENGLISH, "EN Casual Host", "F", "[relaxed, friendly conversational tone] ", featured = true, key = "en_06"),
        VoiceProfile("Schedar", "Karan", "Even & Balanced", "Story", VoiceSky, VoiceLanguageGroup.ENGLISH, "EN Documentary", "M", "[balanced, calm documentary narrator] ", featured = true, key = "en_07"),
        VoiceProfile("Sadachbia", "Nikhil", "Lively & Animated", "Creator", StudioAmber, VoiceLanguageGroup.ENGLISH, "EN YouTuber", "M", "[lively, animated tech & culture creator] ", featured = true, key = "en_08"),
        VoiceProfile("Autonoe", "Aisha", "Bright & Warm", "Creator", ElectricCoral, VoiceLanguageGroup.ENGLISH, "EN Brand Voice", "F", "[warm, confident global brand announcer] ", key = "en_09"),
        VoiceProfile("Zubenelgenubi", "Varun", "Casual & Relatable", "Podcast", VoiceLime, VoiceLanguageGroup.ENGLISH, "Startup Founder", "M", "[casual, sharp Indian startup founder tone] ", key = "en_10"),
        VoiceProfile("Charon", "Marcus", "Deep & Dramatic", "Hero", VoiceViolet, VoiceLanguageGroup.ENGLISH, "Epic Narrator", "M", "[deep, resonant epic film narrator] ", key = "en_11"),
        VoiceProfile("Kore", "Elena", "Firm & Executive", "News", AcousticTeal, VoiceLanguageGroup.ENGLISH, "EN Business", "F", "[confident, crisp corporate presenter] ", key = "en_12"),
        VoiceProfile("Puck", "Leo", "Upbeat & Quirky", "Comedy", ElectricCoral, VoiceLanguageGroup.ENGLISH, "EN Comedy", "M", "[upbeat, witty comedy narrator] ", key = "en_13"),
        VoiceProfile("Sulafat", "Maya", "Warm & Poetic", "Story", StudioAmber, VoiceLanguageGroup.ENGLISH, "EN Audiobook", "F", "[warmly, immersive fiction audiobook voice] ", key = "en_14"),
        VoiceProfile("Aoede", "Aria", "Melodic & Light", "Poetry", VoiceRose, VoiceLanguageGroup.ENGLISH, "EN Lyrical", "F", "[breezy, melodic storytelling voice] ", key = "en_15"),
        VoiceProfile("Despina", "Serena", "Silky & Calm", "Motivation", VoiceViolet, VoiceLanguageGroup.ENGLISH, "EN Sleep & Calm", "F", "[whisper-soft, soothing sleep meditation guide] ", key = "en_16"),
        VoiceProfile("Fenrir", "Titan", "Bold & Fierce", "Hero", ElectricCoral, VoiceLanguageGroup.ENGLISH, "EN Action Promo", "M", "[fierce, high-impact sports & action promo] ", key = "en_17"),
        VoiceProfile("Algenib", "Vance", "Gravelly & Noir", "Horror", VoiceViolet, VoiceLanguageGroup.ENGLISH, "EN Mystery Noir", "M", "[dark, gravelly detective mystery narrator] ", key = "en_18"),
        VoiceProfile("Orus", "Arthur", "Authoritative", "Motivation", StudioAmber, VoiceLanguageGroup.ENGLISH, "EN Keynote", "M", "[commanding, inspirational keynote speaker] ", key = "en_19"),
        VoiceProfile("Gacrux", "Victor", "Mature & Rich", "Story", AcousticTeal, VoiceLanguageGroup.ENGLISH, "EN History", "M", "[rich, distinguished history documentary voice] ", key = "en_20"),
        VoiceProfile("Zephyr", "Chloe", "Bright & Fresh", "Creator", VoiceLime, VoiceLanguageGroup.ENGLISH, "EN Shorts", "F", "[bright, energetic short-form creator] ", key = "en_21"),
        VoiceProfile("Vindemiatrix", "Grace", "Gentle & Kind", "Kids", VoiceRose, VoiceLanguageGroup.ENGLISH, "EN Bedtime", "F", "[gentle, reassuring children bedtime narrator] ", key = "en_22"),
        VoiceProfile("Sadaltager", "Noah", "Smart & Analytical", "Creator", VoiceSky, VoiceLanguageGroup.ENGLISH, "EN Science", "M", "[curious, knowledgeable science explainer] ", key = "en_23"),
        VoiceProfile("Enceladus", "Nova", "Airy & Futuristic", "Horror", VoiceViolet, VoiceLanguageGroup.ENGLISH, "EN Sci-Fi AI", "F", "[calm, airy futuristic sci-fi assistant voice] ", key = "en_24"),
        VoiceProfile("Achird", "Liam", "Warm & Friendly", "Podcast", StudioAmber, VoiceLanguageGroup.ENGLISH, "EN Mentor", "M", "[warm, encouraging friendly mentor] ", key = "en_25"),
        VoiceProfile("Alnilam", "Claire", "Steady & Direct", "News", AcousticTeal, VoiceLanguageGroup.ENGLISH, "EN Finance", "F", "[crisp, trustworthy financial analyst] ", key = "en_26"),
        VoiceProfile("Laomedeia", "Zoe", "Peppy & Fun", "Kids", VoiceRose, VoiceLanguageGroup.ENGLISH, "EN Animation", "F", "[animated, cheerful cartoon character voice] ", key = "en_27"),
        VoiceProfile("Pulcherrima", "Rhea", "Expressive & Bold", "Creator", ElectricCoral, VoiceLanguageGroup.ENGLISH, "EN Luxury Ad", "F", "[smooth, alluring luxury commercial voice] ", key = "en_28"),
        VoiceProfile("Achernar", "Iris", "Soft & Thoughtful", "Poetry", VoiceViolet, VoiceLanguageGroup.ENGLISH, "EN Poetry", "F", "[quiet, reflective poetry reading] ", key = "en_29"),
        VoiceProfile("Umbriel", "Ryan", "Chill & Casual", "Comedy", VoiceLime, VoiceLanguageGroup.ENGLISH, "EN Gaming", "M", "[relaxed, humorous esports & gaming host] ", key = "en_30"),
    )

    val categories: List<String> = listOf(
        "All", "Hero", "Story", "Creator", "News", "Podcast", "Comedy", "Horror", "Motivation", "Poetry", "Kids",
    )
}
