package com.example.data.ai

import com.example.model.AgentType
import com.example.model.ContentLanguage
import com.example.model.VideoAspect
import kotlinx.coroutines.delay

data class AiGenerationResult(
    val content: String,
    val isPlaceholder: Boolean,
    val providerLabel: String
)

/**
 * Single AI gateway interface for all Sawan AI Studio agents.
 * Because Firebase setup was declined, this is backed by [PlaceholderAiRepository]
 * which returns clearly labeled sample templates without making external API calls
 * or embedding any API keys.
 */
interface AiRepository {
    val isLiveAiConnected: Boolean
    val statusNotice: String

    suspend fun generateScript(
        topic: String,
        language: ContentLanguage,
        duration: String,
        style: String
    ): AiGenerationResult

    suspend fun generateVideoStoryboard(
        topic: String,
        language: ContentLanguage,
        duration: String,
        aspect: VideoAspect,
        voiceoverPref: String
    ): AiGenerationResult

    suspend fun generateThumbnailPlan(
        topic: String,
        language: ContentLanguage,
        aspect: VideoAspect
    ): AiGenerationResult

    suspend fun generateEditorPlan(
        topic: String,
        duration: String,
        aspect: VideoAspect
    ): AiGenerationResult

    suspend fun generateSocialPack(
        topic: String,
        language: ContentLanguage,
        aspect: VideoAspect
    ): AiGenerationResult

    suspend fun generateCaptionsDraft(
        topic: String,
        language: ContentLanguage,
        duration: String
    ): AiGenerationResult

    suspend fun runAgentTask(
        agentType: AgentType,
        topic: String,
        language: ContentLanguage,
        duration: String,
        aspect: VideoAspect,
        voiceoverPref: String
    ): AiGenerationResult
}

class PlaceholderAiRepository : AiRepository {
    override val isLiveAiConnected: Boolean = false
    override val statusNotice: String =
        "Sample AI output — Firebase is disabled. Enable Firebase to connect live Gemini AI."

    private fun header(title: String): String =
        "[SAMPLE TEMPLATE • Firebase AI Not Connected]\n$title\n" +
            "━━━━━━━━━━━━━━━━━━━━━━\n"

    override suspend fun generateScript(
        topic: String,
        language: ContentLanguage,
        duration: String,
        style: String
    ): AiGenerationResult {
        delay(550)
        val cleanTopic = topic.ifBlank { "Creator Growth Story" }
        val body = when (language) {
            ContentLanguage.HINDI -> """
${header("Script Writer AI • हिन्दी ($duration • $style)")}
🎯 HOOK (0–4 सेकंड):
"रुकिए! $cleanTopic के बारे में जो सच 90% लोग नहीं जानते, वो आज इस वीडियो में साफ़ हो जाएगा।"

🎬 मुख्य स्क्रिप्ट:
[सीन 1 — क्लोज़-अप, हल्का गोल्डन लाइट]
नमस्कार दोस्तों! स्वागत है आपका Sawan Editor के साथ। आज हम बात कर रहे हैं "$cleanTopic" पर — एक ऐसा विषय जो हर क्रिएटर और दर्शक के दिल को छू जाता है।

[सीन 2 — बी-रोल / स्क्रीन विज़ुअल]
ध्यान से देखिए: सबसे पहली चीज़ होती है सही शुरुआत (Hook), दूसरी चीज़ साफ़ कहानी (Story), और तीसरी चीज़ दमदार भावना (Emotion)। जब ये तीनों साथ मिलते हैं, तो वीडियो सीधे दर्शकों के दिल में उतरता है।

[सीन 3 — तेज़ रिदम, कैप्शन हाइलाइट]
अगर आप भी "$cleanTopic" को अगले स्तर पर ले जाना चाहते हैं, तो आज ही इसे अपने स्टाइल में आज़माइए। छोटा कदम, बड़ा असर!

🎙️ VOICEOVER NOTE:
टोन: आत्मविश्वासी और भावुक • गति: मध्यम • मुख्य शब्दों पर हल्का पॉज़ दें।

🔥 ENDING / CTA:
"वीडियो पसंद आया हो तो Like करें, Comment में लिखें अपना अगला टॉपिक, और Follow करें Sawan Editor को!"
""".trimIndent()

            ContentLanguage.BHOJPURI -> """
${header("Script Writer AI • भोजपुरी ($duration • $style)")}
🎯 HOOK (0–4 सेकंड):
"अरे रुक जा भाई! $cleanTopic पर ई बात जवन आज बतावे वाला बानी, ऊ दिल खुश क देई!"

🎬 मुख्य स्क्रिप्ट (भोजपुरी):
[सीन 1 — हाई एनर्जी इंट्रो, पर्पल-गोल्ड ग्लो]
प्रणाम भोजपुरी जवार! स्वागत बा राउर सब के Sawan Editor में। आज के खास विषय बा — "$cleanTopic"।

[सीन 2 — स्टोरी & इमोशन]
देखऽ भाई, कामयाबी एक दिन में ना मिलेला, बाकिर सही सोच आ बढ़िया एडिटिंग से $cleanTopic के धमाका हर मोबाइल तक पहुँच सकेला। हर सीन में जान डालऽ, साफ़ आवाज़ राखऽ, आ दर्शक के अपनापन महसूस करावऽ।

[सीन 3 — क्लोज़िंग पंच]
अगर राउरो सपन बा कि कुछ अलग आ दमदार बनावल जाए, त आज से शुरुआत करीं। देसी अंदाज़, प्रोफेशनल क्वालिटी!

🎙️ VOICEOVER NOTE:
टोन: दमदार आ अपनापन भरल • बैकग्राउंड म्यूज़िक: हल्का ढोलक-लोफी बीट (12–18% वॉल्यूम)।

🔥 ENDING / CTA:
"वीडियो नीक लागल होखे त शेयर करीं, कमेंट में लिखीं 'जय भोजपुरी', आ जुड़ जाईं Sawan Editor से!"
""".trimIndent()

            ContentLanguage.ENGLISH -> """
${header("Script Writer AI • English ($duration • $style)")}
🎯 HOOK (0–4s):
"Stop scrolling — most creators get $cleanTopic completely wrong. Here is the simple blueprint."

🎬 NARRATION SCRIPT:
[Scene 1 — Tight shot, obsidian-gold studio backdrop]
Welcome back to Sawan Editor. Today we break down "$cleanTopic" into clear, actionable steps you can shoot and edit on your phone.

[Scene 2 — Visual storyboard / overlay text]
Step one: grab attention in the first three seconds with contrast and motion. Step two: keep every cut tight and match it to the narration beat. Step three: deliver a satisfying payoff that earns the replay.

[Scene 3 — Energetic recap]
Clean storytelling always outperforms heavy effects. Let your voice carry the emotion while subtitles reinforce every key phrase.

🎙️ VOICEOVER NOTE:
Tone: Warm, confident, punchy • Pace: Steady • Pause 0.4s before key reveals.

🔥 ENDING / CTA:
"Save this workflow, comment your next video idea, and follow Sawan Editor for more creator systems!"
""".trimIndent()
        }
        return AiGenerationResult(body, isPlaceholder = true, providerLabel = "Sample Template")
    }

    override suspend fun generateVideoStoryboard(
        topic: String,
        language: ContentLanguage,
        duration: String,
        aspect: VideoAspect,
        voiceoverPref: String
    ): AiGenerationResult {
        delay(550)
        val cleanTopic = topic.ifBlank { "Creator Showcase" }
        val text = """
${header("Video Creator AI • Storyboard & Prompt Plan")}
⚠️ NOTE: Storyboard & prompt plan only — no video file has been rendered.

Project: $cleanTopic
Format: ${aspect.label} (${aspect.targetUse}) • Target: $duration
Language: ${language.label} • Voiceover: $voiceoverPref

🎞️ SCENE-BY-SCENE PLAN:
• Scene 1 (0–4s) — Opening Hook
  Visual: High-contrast subject close-up against midnight navy & purple rim light.
  Image-to-Video Prompt: "Cinematic ${aspect.label} shot introducing $cleanTopic, dramatic purple neon and warm gold volumetric rim lighting, slow dolly push-in, crisp dark studio atmosphere, shallow depth of field."
  Camera: Slow zoom in (1.0x -> 1.12x) • Transition: Flash Cut

• Scene 2 (4–18s) — Main Concept
  Visual: Split frame with uploaded creator photo/clips + bold animated subtitles.
  Image-to-Video Prompt: "Dynamic creator studio desk showcasing $cleanTopic concept boards, soft cyan and violet reflections, smooth lateral pan, ultra clean editorial composition."
  Camera: Gentle slide left • Transition: Smooth Fade

• Scene 3 (18–40s) — Peak / Climax Moment
  Visual: Golden spark overlay + rhythmic cuts synced to audio beat.
  Image-to-Video Prompt: "High-energy showcase of $cleanTopic with subtle golden dust particles floating in dark navy shadows, crisp motion clarity, dramatic backlight."
  Camera: Subtle beat pulse • Transition: Whip Slide

• Scene 4 (Final 6s) — CTA & End Card
  Visual: Sawan Editor branding card with space for Subscribe / Follow sticker.
  Prompt: "Minimal obsidian black end frame with glowing gold frame border, clean center safe area for text and logo."

📋 EXPORT TIP: Copy these prompts into your configured video tool or shoot matching phone clips and assemble them locally in the Video Editor tab.
""".trimIndent()
        return AiGenerationResult(text, isPlaceholder = true, providerLabel = "Sample Template")
    }

    override suspend fun generateThumbnailPlan(
        topic: String,
        language: ContentLanguage,
        aspect: VideoAspect
    ): AiGenerationResult {
        delay(420)
        val cleanTopic = topic.ifBlank { "New Release" }
        val headline = when (language) {
            ContentLanguage.HINDI -> "सबसे बड़ा खुलासा!"
            ContentLanguage.BHOJPURI -> "बवाल हो गइल भाई!"
            ContentLanguage.ENGLISH -> "GAME CHANGER!"
        }
        val text = """
${header("Thumbnail Designer AI • Visual Blueprint")}
Canvas: ${aspect.label} (${aspect.targetUse})
Topic: $cleanTopic

🎨 LAYOUT RECIPE:
• Background Preset: DJ Neon Stage or Royal Gold (high dark-to-light contrast)
• Subject Placement: Right or center-right, scale 1.15x, preserve natural face & identity
• Primary 3D Headline: "$headline" (Bright Gold #FFD166 + Obsidian outline + Purple glow)
• Secondary Badge: "$cleanTopic" (White bold Devanagari / Space Grotesk text)

✅ QUICK ACTION: Open Thumbnail Studio to upload your photo, customize 3D title layers, and export real PNG/JPG files.
""".trimIndent()
        return AiGenerationResult(text, isPlaceholder = true, providerLabel = "Sample Template")
    }

    override suspend fun generateEditorPlan(
        topic: String,
        duration: String,
        aspect: VideoAspect
    ): AiGenerationResult {
        delay(400)
        val cleanTopic = topic.ifBlank { "Studio Edit" }
        val text = """
${header("Video Editor AI • Local Timeline Blueprint")}
Project: $cleanTopic • ${aspect.label} • $duration

✂️ RECOMMENDED CUT PLAN:
• 00:00–00:04 → Speed 1.0x | Punchy hook + big gold subtitle
• 00:04–00:18 → Speed 1.1x | Trim silences > 0.3s, add Fade transition
• 00:18–00:40 → Speed 1.0x | Lower BG music to 18% during voiceover
• Final 5s    → Speed 0.9x | End screen fade-out

🔊 AUDIO MIX:
• Primary Voice Track: 100% volume
• Background Music: 15%–22% (so speech stays crystal clear)

🔒 PRIVACY: Edit and trim clips directly on your device in the Video Editor tab — private videos are never uploaded.
""".trimIndent()
        return AiGenerationResult(text, isPlaceholder = true, providerLabel = "Sample Template")
    }

    override suspend fun generateSocialPack(
        topic: String,
        language: ContentLanguage,
        aspect: VideoAspect
    ): AiGenerationResult {
        delay(450)
        val cleanTopic = topic.ifBlank { "Creator Tips" }
        val titleLine = when (language) {
            ContentLanguage.HINDI -> "$cleanTopic | ये तरीका हर क्रिएटर को जानना चाहिए! 🔥"
            ContentLanguage.BHOJPURI -> "$cleanTopic | सुपरहिट अंदाज़ में पूरा वीडियो देखीं! 🔥"
            ContentLanguage.ENGLISH -> "$cleanTopic — The Complete Creator Guide You Need"
        }
        val caption = when (language) {
            ContentLanguage.HINDI -> "आज का वीडियो \"$cleanTopic\" आपको कैसा लगा? कमेंट में ज़रूर बताएं और दोस्तों के साथ शेयर करें!"
            ContentLanguage.BHOJPURI -> "कैसन लागल \"$cleanTopic\" पर ई नया वीडियो? कमेंट में प्यार लुटाईं आ शेयर करीं!"
            ContentLanguage.ENGLISH -> "Built with a simple workflow for \"$cleanTopic\". Save this post and drop your thoughts below!"
        }
        val tags = when (language) {
            ContentLanguage.BHOJPURI -> "#Bhojpuri #SawanEditor #BhojpuriDJ #ViralShorts #CreatorIndia #Editing #Trending"
            ContentLanguage.HINDI -> "#HindiCreator #SawanEditor #YouTubeShorts #VideoEditing #ReelsIndia #Trending"
            ContentLanguage.ENGLISH -> "#SawanEditor #CreatorStudio #VideoEditing #Shorts #Reels #ContentCreator"
        }
        val text = """
${header("Social Media AI • Publishing Kit")}
Format: ${aspect.label} (${aspect.targetUse})

▶️ YOUTUBE TITLE:
$titleLine

📝 YOUTUBE DESCRIPTION:
$caption

⏱️ Chapters:
00:00 Hook
00:05 Main Idea
00:25 Key Tips
00:50 Final Takeaway

📸 INSTAGRAM CAPTION:
$caption

#️⃣ HASHTAGS:
$tags

💡 SHORTS / REELS IDEAS:
1. "3 mistakes to avoid in $cleanTopic"
2. "Before vs After editing breakdown"
3. "Behind the scenes of making $cleanTopic"
""".trimIndent()
        return AiGenerationResult(text, isPlaceholder = true, providerLabel = "Sample Template")
    }

    override suspend fun generateCaptionsDraft(
        topic: String,
        language: ContentLanguage,
        duration: String
    ): AiGenerationResult {
        delay(380)
        val cleanTopic = topic.ifBlank { "Creator Video" }
        val text = when (language) {
            ContentLanguage.HINDI -> """
1
00:00:00,000 --> 00:00:03,500
नमस्कार दोस्तों, स्वागत है Sawan Editor में!

2
00:00:03,500 --> 00:00:08,000
आज हम बात करेंगे $cleanTopic के बारे में।

3
00:00:08,000 --> 00:00:13,000
वीडियो को अंत तक देखें और लाइक-शेयर करें!
""".trimIndent()

            ContentLanguage.BHOJPURI -> """
1
00:00:00,000 --> 00:00:03,500
प्रणाम जवार! स्वागत बा Sawan Editor में।

2
00:00:03,500 --> 00:00:08,000
आज के खास वीडियो बा $cleanTopic पर।

3
00:00:08,000 --> 00:00:13,000
वीडियो नीक लागल त शेयर जरूर करीं!
""".trimIndent()

            ContentLanguage.ENGLISH -> """
1
00:00:00,000 --> 00:00:03,500
Welcome back to Sawan Editor!

2
00:00:03,500 --> 00:00:08,000
Today we are diving into $cleanTopic ($duration).

3
00:00:08,000 --> 00:00:13,000
Save this video and follow for more creator guides!
""".trimIndent()
        }
        return AiGenerationResult(
            content = "[SAMPLE SRT DRAFT • Firebase AI Not Connected]\n$text",
            isPlaceholder = true,
            providerLabel = "Sample Template"
        )
    }

    override suspend fun runAgentTask(
        agentType: AgentType,
        topic: String,
        language: ContentLanguage,
        duration: String,
        aspect: VideoAspect,
        voiceoverPref: String
    ): AiGenerationResult {
        return when (agentType) {
            AgentType.SCRIPT_WRITER -> generateScript(topic, language, duration, "Emotional & Engaging")
            AgentType.VIDEO_CREATOR -> generateVideoStoryboard(topic, language, duration, aspect, voiceoverPref)
            AgentType.THUMBNAIL_DESIGNER -> generateThumbnailPlan(topic, language, aspect)
            AgentType.VIDEO_EDITOR -> generateEditorPlan(topic, duration, aspect)
            AgentType.SOCIAL_MEDIA -> generateSocialPack(topic, language, aspect)
            AgentType.VOICE_CAPTIONS -> generateCaptionsDraft(topic, language, duration)
        }
    }
}
