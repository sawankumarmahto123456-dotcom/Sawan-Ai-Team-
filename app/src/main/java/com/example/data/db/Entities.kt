package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "creator_projects")
data class CreatorProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val topic: String,
    val language: String,
    val durationLabel: String,
    val aspectRatio: String,
    val voiceoverPreference: String,
    val automationMode: String,
    val status: String,
    val scriptContent: String = "",
    val storyboardContent: String = "",
    val thumbnailPlan: String = "",
    val editorPlan: String = "",
    val socialPackContent: String = "",
    val captionsContent: String = "",
    val attachedMediaUris: String = "",
    val isPlaceholderAi: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_tasks")
data class AiTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId: Long = 0L,
    val agentType: String,
    val title: String,
    val inputPrompt: String,
    val outputContent: String = "",
    val status: String,
    val progressPercent: Int = 0,
    val isPlaceholder: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "thumbnail_designs")
data class ThumbnailDesignEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val aspectRatio: String,
    val backgroundId: String,
    val subjectPhotoUri: String = "",
    val subjectOffsetX: Float = 0.5f,
    val subjectOffsetY: Float = 0.55f,
    val subjectScale: Float = 1.0f,
    val textLayersJson: String,
    val isTemplate: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "media_assets")
data class MediaAssetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val uriString: String,
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val durationMs: Long = 0L,
    val mediaCategory: String, // "IMAGE", "VIDEO", "AUDIO", "EXPORT"
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "video_edit_projects")
data class VideoEditProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val aspectRatio: String,
    val clipsJson: String,
    val overlayText: String = "",
    val overlayColorHex: Long = 0xFFFFD166,
    val transition: String = "NONE",
    val bgMusicUri: String = "",
    val bgMusicName: String = "",
    val bgMusicVolume: Float = 0.4f,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "calendar_items")
data class CalendarItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val platform: String,
    val scheduledDate: String,
    val status: String,
    val notes: String = ""
)

@Entity(tableName = "local_users")
data class LocalUserEntity(
    @PrimaryKey val email: String,
    val displayName: String,
    val passwordHashBase64: String,
    val passwordSaltBase64: String,
    val createdAt: Long = System.currentTimeMillis()
)
