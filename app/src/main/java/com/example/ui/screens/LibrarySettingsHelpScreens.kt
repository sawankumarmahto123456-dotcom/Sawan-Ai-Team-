package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PermMedia
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VideoFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StudioSettings
import com.example.data.db.CreatorProjectEntity
import com.example.data.db.MediaAssetEntity
import com.example.model.AutomationMode
import com.example.model.ContentLanguage
import com.example.model.StudioSection
import com.example.model.TaskStatus
import com.example.model.VideoAspect
import com.example.ui.components.AccentBadge
import com.example.ui.components.AiPlaceholderBanner
import com.example.ui.components.AspectSelectorChips
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LanguageSelectorChips
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.PurpleNeonButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PurpleNeon
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.StudioNavyElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.MediaUtils
import kotlinx.coroutines.launch

@Composable
fun MyProjectsScreen(
    projects: List<CreatorProjectEntity>,
    selectedProjectId: Long?,
    onSelectProject: (Long?) -> Unit,
    onDeleteProject: (Long) -> Unit,
    onCreateNew: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val viewing = projects.firstOrNull { it.id == selectedProjectId }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "My Projects",
                subtitle = "Combined scripts, storyboards, thumbnail plans & social kits",
                badge = "${projects.size}"
            )
        }
        item { AiPlaceholderBanner(compact = true) }

        if (projects.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.FolderOpen,
                    title = "No saved projects yet",
                    description = "Launch Sawan AI Manager to generate and combine your first full project package.",
                    actionLabel = "Open AI Manager",
                    onAction = onCreateNew
                )
            }
        } else {
            items(projects, key = { it.id }) { proj ->
                val status = TaskStatus.entries.firstOrNull { it.name == proj.status } ?: TaskStatus.COMPLETED
                StudioCard(onClick = { onSelectProject(proj.id) }) {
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
                        IconButton(onClick = { onDeleteProject(proj.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete project", tint = CoralError)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Tap to inspect & export combined project blueprint",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrightGold
                    )
                }
            }
        }
    }

    if (viewing != null) {
        val fullBundle = buildString {
            appendLine("# ${viewing.title}")
            appendLine("Language: ${viewing.language} | Duration: ${viewing.durationLabel} | Aspect: ${viewing.aspectRatio}")
            appendLine("NOTE: Sample template output (Firebase AI disabled).")
            appendLine()
            if (viewing.scriptContent.isNotBlank()) appendLine(viewing.scriptContent).appendLine()
            if (viewing.storyboardContent.isNotBlank()) appendLine(viewing.storyboardContent).appendLine()
            if (viewing.thumbnailPlan.isNotBlank()) appendLine(viewing.thumbnailPlan).appendLine()
            if (viewing.editorPlan.isNotBlank()) appendLine(viewing.editorPlan).appendLine()
            if (viewing.socialPackContent.isNotBlank()) appendLine(viewing.socialPackContent).appendLine()
            if (viewing.captionsContent.isNotBlank()) appendLine(viewing.captionsContent)
        }
        AlertDialog(
            onDismissRequest = { onSelectProject(null) },
            containerColor = StudioNavyElevated,
            title = { Text(viewing.title, color = TextPrimary) },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    item {
                        Text(fullBundle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        val exp = MediaUtils.saveTextExport(
                            context,
                            "${viewing.title.take(20)}_bundle.txt",
                            fullBundle
                        )
                        MediaUtils.shareFile(context, exp.file, "text/plain", "Share Project Package")
                    }
                }) { Text("Export & Share", color = BrightGold) }
            },
            dismissButton = {
                TextButton(onClick = { onSelectProject(null) }) { Text("Close", color = TextSecondary) }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MediaLibraryScreen(
    assets: List<MediaAssetEntity>,
    onImportMedia: (Uri, String) -> Unit,
    onDeleteAsset: (Long) -> Unit
) {
    val context = LocalContext.current
    var filter by rememberSaveable { mutableStateOf("ALL") }

    val visualPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris -> uris.forEach { onImportMedia(it, "IMAGE") } }

    val audioPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportMedia(uri, "AUDIO") }

    val filtered = assets.filter { filter == "ALL" || it.mediaCategory == filter }
    val totalBytes = assets.sumOf { it.sizeBytes }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Media Library",
                subtitle = "Local-only storage • ${assets.size} files • ${MediaUtils.formatBytes(totalBytes)}",
                badge = "PRIVATE"
            )
        }
        item {
            StudioCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryGoldButton(
                        text = "Import Photo/Video",
                        icon = Icons.Outlined.AddPhotoAlternate,
                        onClick = {
                            visualPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                    PurpleNeonButton(
                        text = "Audio",
                        icon = Icons.Outlined.AudioFile,
                        onClick = { audioPicker.launch(arrayOf("audio/*")) }
                    )
                }
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ALL", "IMAGE", "VIDEO", "AUDIO", "EXPORT").forEach { cat ->
                        FilterChip(
                            selected = filter == cat,
                            onClick = { filter = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.PermMedia,
                    title = "No media in this category",
                    description = "Import photos, clips, or audio using Android's zero-permission picker."
                )
            }
        } else {
            items(filtered, key = { it.id }) { asset ->
                val icon = when (asset.mediaCategory) {
                    "VIDEO" -> Icons.Outlined.VideoFile
                    "AUDIO" -> Icons.Outlined.AudioFile
                    "EXPORT" -> Icons.Outlined.Download
                    else -> Icons.Outlined.Image
                }
                StudioCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(StudioNavyElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = CyberCyan)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                asset.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${asset.mediaCategory} • ${MediaUtils.formatBytes(asset.sizeBytes)}" +
                                    if (asset.durationMs > 0L) " • ${MediaUtils.formatMs(asset.durationMs)}" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        IconButton(onClick = {
                            runCatching {
                                val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                    type = asset.mimeType.ifBlank { "*/*" }
                                    putExtra(android.content.Intent.EXTRA_STREAM, Uri.parse(asset.uriString))
                                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(android.content.Intent.createChooser(intent, "Share Media"))
                            }
                        }) {
                            Icon(Icons.Outlined.Share, contentDescription = "Share media", tint = BrightGold)
                        }
                        IconButton(onClick = { onDeleteAsset(asset.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove media", tint = CoralError)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: StudioSettings,
    onUpdateName: (String) -> Unit,
    onUpdateLanguage: (ContentLanguage) -> Unit,
    onUpdateAspect: (VideoAspect) -> Unit,
    onUpdateMode: (AutomationMode) -> Unit,
    onResetUsage: () -> Unit,
    onOpenAccount: () -> Unit
) {
    var nameDraft by remember(settings.creatorName) { mutableStateOf(settings.creatorName) }
    val creditRemainingRatio = (settings.creditsRemaining.toFloat() / settings.dailyCreditLimit.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Settings",
                subtitle = "Studio profile, defaults, free-first quota & cloud status",
                badge = "FREE-FIRST"
            )
        }
        item {
            StudioCard {
                Text("Creator Profile (Local Device)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        label = { Text("Display Name / Brand") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = OutlineSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    PrimaryGoldButton(text = "Save", onClick = { onUpdateName(nameDraft) })
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onOpenAccount,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(
                        if (settings.isSignedIn) "Email Account: ${settings.signedInEmail}"
                        else "Email Login / Create Account",
                        color = BrightGold
                    )
                }
            }
        }
        item {
            StudioCard {
                Text("Default Language", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                LanguageSelectorChips(selected = settings.defaultLanguage, onSelect = onUpdateLanguage)
                Spacer(Modifier.height(12.dp))
                Text("Default Aspect Ratio", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                AspectSelectorChips(selected = settings.defaultAspect, onSelect = onUpdateAspect)
                Spacer(Modifier.height(12.dp))
                Text("Default Automation Mode", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AutomationMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.automationMode == mode,
                            onClick = { onUpdateMode(mode) },
                            label = { Text(mode.label) }
                        )
                    }
                }
            }
        }
        item {
            StudioCard(borderColor = RoyalGold.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Daily Free AI Credits", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    AccentBadge(
                        text = "${settings.creditsRemaining}/${settings.dailyCreditLimit}",
                        accent = BrightGold,
                        container = GoldContainer
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Paid APIs Active: NONE • Auto-billing: BLOCKED • Local editors: 0 credits",
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldSuccess
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { creditRemainingRatio },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                    color = if (creditRemainingRatio <= 0.15f) CoralError else BrightGold,
                    trackColor = StudioNavyElevated
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Used today: ${settings.creditsUsedToday} credits • Auto-resets daily (${settings.lastCreditResetDay})\n" +
                        "Costs: Script 5 • Storyboard 8 • Thumbnail Plan 4 • Editor Plan 4 • Social 5 • Captions 4",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onResetUsage,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reset Today's 500 Credits")
                }
            }
        }
        item {
            StudioCard(borderColor = PurpleNeon.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Firebase Cloud & Live Gemini AI", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    AccentBadge("Not Enabled", accent = BrightGold, container = GoldContainer)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "You declined Firebase setup earlier, so this app runs safely in local-only mode using Room storage and clearly labeled sample AI templates. Ask to enable Firebase anytime to unlock Google Sign-In, cloud sync across Android & Web, and live Gemini AI via Firebase AI Logic (no API key needed).",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun HelpTutorialsScreen(onNavigate: (StudioSection) -> Unit) {
    val guides = listOf(
        "1. Start with Sawan AI Manager" to
            "Type your video topic in Hindi, Bhojpuri, or English. Pick Automatic Mode (combines all outputs) or Manual Approval Mode (you approve each step). Tap Start All Tasks.",
        "2. Create 3D Thumbnails (PNG/JPG)" to
            "Open Thumbnail Studio → Upload your photo (face & identity stay natural) → Drag text & photo on the canvas → Toggle 3D Depth & Neon Glow → Tap Export PNG or Export JPG to save straight to your phone Gallery.",
        "3. Edit Videos Privately On-Device" to
            "Open Video Editor → Pick a local video → Adjust Trim Start/End, Speed, Volume, Split clips, or attach Background Music → Tap Export Selected Clip (MP4). Your private videos never leave your phone.",
        "4. Voiceover Preview & Subtitles (.SRT)" to
            "Open Voice & Captions → Use Preview Audio (on-device Text-to-Speech) or tap the Mic button to dictate captions → Edit timing/text → Tap Export .SRT.",
        "5. Enable Live Gemini AI & Cloud Sync" to
            "Because Firebase setup was declined, AI agents currently return clearly marked sample templates. When you are ready, enable Firebase in AI Studio to connect live Gemini AI, Google Sign-In, and cloud Firestore syncing securely.",
        "6. How to Install the Android App (Non-Coder Guide)" to
            "In AI Studio, open the menu/settings and select Export → Build APK or Download ZIP. Copy the APK to your Android phone, open it, allow 'Install from this source' if prompted, and tap Install.",
        "7. How to Publish the Companion Website / PWA" to
            "For a separate React + TypeScript PWA sharing the same Firebase project, create a web app project in AI Studio connected to the same Firebase Project ID, verify Firestore rules, and click Publish to generate your live shareable link."
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Help & Tutorials",
                subtitle = "Simple non-coder guide for Sawan AI Studio",
                badge = "GUIDE"
            )
        }
        items(guides) { (title, body) ->
            StudioCard {
                Text(title, style = MaterialTheme.typography.titleMedium, color = BrightGold)
                Spacer(Modifier.height(6.dp))
                Text(body, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
        item {
            PrimaryGoldButton(
                text = "Back to Home Dashboard",
                onClick = { onNavigate(StudioSection.DASHBOARD) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
