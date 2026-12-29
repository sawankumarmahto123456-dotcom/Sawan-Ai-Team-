package com.example.model

enum class StudioSection(val title: String, val shortTitle: String, val subtitle: String) {
    DASHBOARD("Home Dashboard", "Home", "Overview, quick tools & usage"),
    AI_MANAGER("Sawan AI Manager", "Manager", "Multi-agent workflow orchestrator"),
    AI_TEAM("My AI Team", "AI Team", "6 specialized creator agents"),
    VIDEO_CREATOR("Video Creator", "Video Plan", "Concepts, storyboards & scene prompts"),
    THUMBNAIL_STUDIO("Thumbnail Studio", "Thumbnail", "YouTube, IG & Bhojpuri DJ designer"),
    VIDEO_EDITOR("Video Editor", "Editor", "Local timeline, trim, speed & export"),
    SCRIPT_WRITER("Script Writer", "Scripts", "Hindi, Bhojpuri & English narration"),
    VOICE_CAPTIONS("Voice & Captions", "Voice/Sub", "Speech-to-text, SRT & TTS preview"),
    SOCIAL_MEDIA("Social Media Studio", "Social", "Titles, tags, calendar & checklist"),
    MY_PROJECTS("My Projects", "Projects", "Saved workspaces & task packages"),
    MEDIA_LIBRARY("Media Library", "Media", "Imported photos, videos & audio"),
    SETTINGS("Settings", "Settings", "Preferences, quota & Firebase info"),
    ACCOUNT("Email Account", "Account", "Local email sign-in & profile"),
    HELP("Help & Tutorials", "Help", "Non-coder publish & install guide")
}

enum class ContentLanguage(val label: String, val nativeLabel: String, val localeTag: String) {
    HINDI("Hindi", "हिन्दी", "hi-IN"),
    BHOJPURI("Bhojpuri", "भोजपुरी", "hi-IN"),
    ENGLISH("English", "English", "en-US")
}

enum class VideoAspect(val label: String, val widthRatio: Float, val heightRatio: Float, val targetUse: String) {
    PORTRAIT_9_16("9:16", 9f, 16f, "Reels / Shorts"),
    LANDSCAPE_16_9("16:9", 16f, 9f, "YouTube"),
    SQUARE_1_1("1:1", 1f, 1f, "Instagram Post")
}

enum class AutomationMode(val label: String, val description: String) {
    AUTOMATIC("Automatic Mode", "AI Manager queues and combines independent agent outputs automatically."),
    MANUAL_APPROVAL("Manual Approval", "Pauses after every key step for your Approve, Reject, or Edit decision.")
}

enum class AgentType(val agentName: String, val role: String, val badge: String) {
    VIDEO_CREATOR("Video Creator AI", "Concepts, storyboards & scene prompts", "STORY"),
    THUMBNAIL_DESIGNER("Thumbnail Designer AI", "YouTube, Reels & Bhojpuri DJ layouts", "DESIGN"),
    VIDEO_EDITOR("Video Editor AI", "Local timeline plan & cut notes", "EDIT"),
    SCRIPT_WRITER("Script Writer AI", "Emotional Hindi, Bhojpuri & English scripts", "SCRIPT"),
    SOCIAL_MEDIA("Social Media AI", "Titles, captions, hashtags & checklist", "GROWTH"),
    VOICE_CAPTIONS("Voice & Caption AI", "Narration cues, subtitles & SRT flow", "AUDIO")
}

enum class TaskStatus(val label: String) {
    PENDING("Pending"),
    RUNNING("Running"),
    PAUSED("Paused"),
    AWAITING_APPROVAL("Needs Approval"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}

data class ThumbnailTextLayer(
    val id: String,
    val text: String,
    val xFraction: Float = 0.5f,
    val yFraction: Float = 0.45f,
    val scale: Float = 1.0f,
    val colorHex: Long = 0xFFFFD166,
    val strokeHex: Long = 0xFF09090F,
    val glowHex: Long = 0xFFB366FF,
    val enable3D: Boolean = true,
    val enableGlow: Boolean = true,
    val isBold: Boolean = true
)

data class ThumbnailPresetBg(
    val id: String,
    val label: String,
    val isDrawable: Boolean,
    val startHex: Long,
    val endHex: Long
)

val DEFAULT_THUMB_BACKGROUNDS = listOf(
    ThumbnailPresetBg("neon_stage", "DJ Neon Stage", true, 0xFF1A0933, 0xFF091D38),
    ThumbnailPresetBg("royal_gold", "Royal Gold", true, 0xFF1F1606, 0xFF1A0933),
    ThumbnailPresetBg("obsidian_purple", "Purple Abyss", false, 0xFF09090F, 0xFF3E1168),
    ThumbnailPresetBg("cyber_navy", "Cyber Navy", false, 0xFF060E24, 0xFF0C4A6E),
    ThumbnailPresetBg("crimson_dj", "DJ Fire Pulse", false, 0xFF2B0714, 0xFF7C2D12),
    ThumbnailPresetBg("emerald_dark", "Emerald Night", false, 0xFF071A17, 0xFF0F3D3E)
)

data class VideoClipItem(
    val id: String,
    val uriString: String,
    val title: String,
    val durationMs: Long,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = durationMs,
    val speed: Float = 1.0f,
    val volume: Float = 1.0f
)

data class SubtitleCue(
    val id: String,
    val startSec: Float,
    val endSec: Float,
    val text: String
)

enum class EditorTransition(val label: String) {
    NONE("None"),
    FADE("Fade"),
    SLIDE("Slide"),
    FLASH("Flash")
}

data class VideoEditorSnapshot(
    val clips: List<VideoClipItem>,
    val aspect: VideoAspect,
    val overlayText: String,
    val overlayColorHex: Long,
    val transition: EditorTransition,
    val bgMusicUri: String?,
    val bgMusicName: String?,
    val bgMusicVolume: Float
)

data class ChecklistItem(
    val id: String,
    val label: String,
    val done: Boolean = false
)

val DEFAULT_PUBLISH_CHECKLIST = listOf(
    ChecklistItem("hook", "Strong 3-second opening hook confirmed"),
    ChecklistItem("thumb", "High-contrast thumbnail exported (PNG/JPG)"),
    ChecklistItem("audio", "Voiceover & background music balanced"),
    ChecklistItem("captions", "Subtitles reviewed for Hindi/Bhojpuri spelling"),
    ChecklistItem("title", "Title & hashtags tailored for target platform"),
    ChecklistItem("rights", "Music and media usage rights verified"),
    ChecklistItem("approval", "Final creator approval given before publishing")
)
