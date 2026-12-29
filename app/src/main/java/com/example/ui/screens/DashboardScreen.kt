package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.PermMedia
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.VideoSettings
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.StudioSettings
import com.example.data.db.AiTaskEntity
import com.example.data.db.CreatorProjectEntity
import com.example.data.db.MediaAssetEntity
import com.example.model.StudioSection
import com.example.model.TaskStatus
import com.example.ui.components.AccentBadge
import com.example.ui.components.AiPlaceholderBanner
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricTile
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OutlineGlow
import com.example.ui.theme.PurpleDeepContainer
import com.example.ui.theme.PurpleNeon
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.StudioNavyCard
import com.example.ui.theme.StudioNavyElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.MediaUtils

private data class QuickTool(
    val section: StudioSection,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun DashboardScreen(
    settings: StudioSettings,
    projects: List<CreatorProjectEntity>,
    tasks: List<AiTaskEntity>,
    mediaAssets: List<MediaAssetEntity>,
    onNavigate: (StudioSection) -> Unit,
    onOpenProject: (Long) -> Unit
) {
    val totalMediaBytes = mediaAssets.sumOf { it.sizeBytes }
    val creditRemainingRatio = (settings.creditsRemaining.toFloat() / settings.dailyCreditLimit.toFloat()).coerceIn(0f, 1f)

    val quickTools = listOf(
        QuickTool(StudioSection.AI_MANAGER, "AI Manager", "Orchestrate 6 agents", Icons.Outlined.SmartToy, PurpleNeon),
        QuickTool(StudioSection.THUMBNAIL_STUDIO, "Thumbnail Studio", "3D Hindi & DJ covers", Icons.Outlined.Brush, BrightGold),
        QuickTool(StudioSection.VIDEO_EDITOR, "Video Editor", "Local trim & preview", Icons.Outlined.VideoSettings, CyberCyan),
        QuickTool(StudioSection.SCRIPT_WRITER, "Script Writer", "Hindi/Bhojpuri/EN", Icons.Outlined.TextFields, EmeraldSuccess),
        QuickTool(StudioSection.VIDEO_CREATOR, "Video Creator", "Storyboard & prompts", Icons.Outlined.MovieCreation, PurpleNeon),
        QuickTool(StudioSection.VOICE_CAPTIONS, "Voice & Captions", "STT, TTS & SRT", Icons.Outlined.ClosedCaption, CyberCyan),
        QuickTool(StudioSection.SOCIAL_MEDIA, "Social Studio", "Tags, titles & calendar", Icons.Outlined.Share, BrightGold),
        QuickTool(StudioSection.AI_TEAM, "My AI Team", "All 6 creator agents", Icons.Outlined.Groups, PurpleNeon),
        QuickTool(StudioSection.MEDIA_LIBRARY, "Media Library", "Photos, clips & audio", Icons.Outlined.PermMedia, EmeraldSuccess),
        QuickTool(StudioSection.MY_PROJECTS, "My Projects", "Saved packages", Icons.Outlined.FolderOpen, BrightGold),
        QuickTool(StudioSection.SETTINGS, "Settings", "Mode & free quota", Icons.Outlined.Settings, CyberCyan),
        QuickTool(StudioSection.HELP, "Help & Guide", "Publish & install", Icons.Outlined.HelpOutline, PurpleNeon)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        item {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_studio_hero)
            } else null

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, OutlineGlow.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_studio_hero,
                    contentDescription = "Sawan AI Studio hero banner",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9.5f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBlack.copy(alpha = 0.25f),
                                    ObsidianBlack.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AccentBadge("SAWAN EDITOR", accent = BrightGold, container = GoldContainer)
                        AccentBadge("FREE-FIRST", accent = EmeraldSuccess, container = Color(0xFF0E3020))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "SAWAN AI STUDIO",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Welcome back, ${settings.creatorName}. Create scripts, storyboards, 3D thumbnails & local video edits.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(12.dp))
                    PrimaryGoldButton(
                        text = "Launch AI Manager",
                        icon = Icons.Outlined.AutoAwesome,
                        onClick = { onNavigate(StudioSection.AI_MANAGER) },
                        modifier = Modifier.testTag("hero_launch_manager_button")
                    )
                }
            }
        }

        // Honest Firebase / Sample AI Notice
        item {
            AiPlaceholderBanner()
        }

        // Studio Metrics Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    label = "Projects",
                    value = projects.size.toString(),
                    icon = Icons.Outlined.FolderOpen,
                    accent = BrightGold,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Tasks",
                    value = tasks.size.toString(),
                    icon = Icons.Outlined.SmartToy,
                    accent = PurpleNeon,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Local Media",
                    value = MediaUtils.formatBytes(totalMediaBytes),
                    icon = Icons.Outlined.PermMedia,
                    accent = CyberCyan,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Daily 500 Free AI Credits Card
        item {
            StudioCard(borderColor = RoyalGold.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Daily Free AI Credits",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    AccentBadge(
                        text = "${settings.creditsRemaining}/${settings.dailyCreditLimit} left",
                        accent = BrightGold,
                        container = GoldContainer
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { creditRemainingRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = if (creditRemainingRatio <= 0.15f) Color(0xFFF87171) else BrightGold,
                    trackColor = StudioNavyElevated
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (settings.creditsRemaining <= 0) {
                        "Today's 500 free credits used. Resets automatically tomorrow — Thumbnail & Video Editors stay free."
                    } else {
                        "Used today: ${settings.creditsUsedToday} • Resets daily • Local editing: 0 credits • Exports: ${settings.localExportsCount}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // All Studio Tools Grid (2 columns)
        item {
            SectionHeader(
                title = "Creator Workspace",
                subtitle = "All 12 tools ready — local editing works offline",
                badge = "STUDIO"
            )
        }

        items(quickTools.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { tool ->
                    StudioCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_card_${tool.section.name.lowercase()}"),
                        borderColor = tool.accent.copy(alpha = 0.28f),
                        onClick = { onNavigate(tool.section) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(tool.accent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(tool.icon, contentDescription = tool.title, tint = tool.accent, modifier = Modifier.size(22.dp))
                            }
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            tool.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            tool.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        // Recent Projects
        item {
            SectionHeader(
                title = "Recent Projects",
                subtitle = "Combined agent packages stored on your device"
            )
        }

        if (projects.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No creator projects yet",
                    description = "Use Sawan AI Manager to generate a complete script, storyboard, thumbnail blueprint, and social pack.",
                    actionLabel = "Start First Project",
                    onAction = { onNavigate(StudioSection.AI_MANAGER) }
                )
            }
        } else {
            items(projects.take(3), key = { it.id }) { proj ->
                val status = TaskStatus.entries.firstOrNull { it.name == proj.status } ?: TaskStatus.COMPLETED
                StudioCard(onClick = { onOpenProject(proj.id) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                proj.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${proj.language} • ${proj.durationLabel} • ${proj.aspectRatio}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        StatusPill(status)
                    }
                }
            }
        }

        // Recent Task History
        if (tasks.isNotEmpty()) {
            item {
                SectionHeader(title = "Task History", subtitle = "Latest agent actions")
            }
            items(tasks.take(5), key = { "task_${it.id}" }) { task ->
                val st = TaskStatus.entries.firstOrNull { it.name == task.status } ?: TaskStatus.PENDING
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(StudioNavyCard)
                        .border(1.dp, OutlineGlow.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(PurpleNeon)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            task.title,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "Sample mode • ${task.progressPercent}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    StatusPill(st)
                }
            }
        }
    }
}
