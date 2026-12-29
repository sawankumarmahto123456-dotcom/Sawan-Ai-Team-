package com.example.ui.screens

import android.media.PlaybackParams
import android.net.Uri
import android.os.Build
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.db.VideoEditProjectEntity
import com.example.model.EditorTransition
import com.example.model.VideoClipItem
import com.example.ui.VideoEditorState
import com.example.ui.components.AspectSelectorChips
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.PurpleNeonButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OutlineGlow
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PurpleDeepContainer
import com.example.ui.theme.PurpleNeon
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.StudioNavyCard
import com.example.ui.theme.StudioNavyElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.MediaUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VideoEditorScreen(
    state: VideoEditorState,
    savedProjects: List<VideoEditProjectEntity>,
    onSetTitle: (String) -> Unit,
    onAddVideoUri: (Uri) -> Unit,
    onAttachAudioUri: (Uri) -> Unit,
    onSelectClip: (String) -> Unit,
    onUpdateSelectedClip: ((VideoClipItem) -> VideoClipItem) -> Unit,
    onSplitSelected: () -> Unit,
    onDeleteSelected: () -> Unit,
    onUpdateSettings: ((VideoEditorState) -> VideoEditorState) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSaveProject: () -> Unit,
    onLoadProject: (VideoEditProjectEntity) -> Unit,
    onExportTrimmedMp4: () -> Unit
) {
    val context = LocalContext.current
    val activeClip = state.clips.firstOrNull { it.id == state.selectedClipId } ?: state.clips.firstOrNull()
    var isPlaying by remember { mutableStateOf(false) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

    val videoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onAddVideoUri(uri) }

    val audioPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onAttachAudioUri(uri) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Video Editor",
                subtitle = "100% local on-device editing • Private videos never leave your phone",
                badge = "LOCAL"
            )
        }

        // Top action bar: Title, Undo/Redo, Save
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = state.projectTitle,
                    onValueChange = onSetTitle,
                    label = { Text("Project Title") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurpleNeon,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                IconButton(onClick = onUndo, enabled = state.undoStack.isNotEmpty()) {
                    Icon(
                        Icons.AutoMirrored.Outlined.Undo,
                        contentDescription = "Undo",
                        tint = if (state.undoStack.isNotEmpty()) BrightGold else TextSecondary
                    )
                }
                IconButton(onClick = onRedo, enabled = state.redoStack.isNotEmpty()) {
                    Icon(
                        Icons.AutoMirrored.Outlined.Redo,
                        contentDescription = "Redo",
                        tint = if (state.redoStack.isNotEmpty()) BrightGold else TextSecondary
                    )
                }
                IconButton(onClick = onSaveProject) {
                    Icon(Icons.Outlined.Save, contentDescription = "Save editing project", tint = CyberCyan)
                }
            }
        }

        // Live Video Preview Player
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.5.dp, OutlineGlow, RoundedCornerShape(18.dp))
                    .background(Color.Black)
                    .aspectRatio(
                        if (state.aspect.heightRatio > state.aspect.widthRatio) 9f / 11f
                        else state.aspect.widthRatio / state.aspect.heightRatio
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (activeClip != null) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).also { vv ->
                                videoViewRef = vv
                                vv.setOnPreparedListener { mp ->
                                    mp.isLooping = true
                                    mp.setVolume(activeClip.volume, activeClip.volume)
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                        runCatching {
                                            mp.playbackParams = PlaybackParams().setSpeed(activeClip.speed)
                                        }
                                    }
                                    vv.seekTo(activeClip.trimStartMs.toInt())
                                    if (isPlaying) vv.start()
                                }
                            }
                        },
                        update = { vv ->
                            val targetUri = Uri.parse(activeClip.uriString)
                            if (vv.tag != activeClip.uriString) {
                                vv.tag = activeClip.uriString
                                vv.setVideoURI(targetUri)
                            }
                            if (isPlaying && !vv.isPlaying) vv.start()
                            if (!isPlaying && vv.isPlaying) vv.pause()
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                    if (state.overlayText.isNotBlank()) {
                        Surface(
                            color = ObsidianBlack.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 18.dp)
                        ) {
                            Text(
                                text = state.overlayText,
                                color = Color(state.overlayColorHex),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                } else {
                    EmptyStateCard(
                        icon = Icons.Outlined.VideoLibrary,
                        title = "Import a video to start editing",
                        description = "All trimming & previews run locally on your device with zero uploads.",
                        actionLabel = "Pick Local Video",
                        onAction = {
                            videoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        }
                    )
                }
            }
        }

        // Playback + Import Buttons
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PurpleNeonButton(
                    text = "Add Video",
                    icon = Icons.Outlined.Add,
                    onClick = {
                        videoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    },
                    modifier = Modifier.weight(1f).testTag("editor_add_video_button")
                )
                OutlinedButton(
                    onClick = { audioPicker.launch(arrayOf("audio/*")) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.MusicNote, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("BG Music", color = CyberCyan, maxLines = 1)
                }
                if (activeClip != null) {
                    PrimaryGoldButton(
                        text = if (isPlaying) "Pause" else "Play",
                        icon = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        onClick = {
                            isPlaying = !isPlaying
                            videoViewRef?.let { if (isPlaying) it.start() else it.pause() }
                        }
                    )
                }
            }
        }

        // Timeline Clips Track
        if (state.clips.isNotEmpty()) {
            item {
                StudioCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Timeline (${state.clips.size} clip(s))", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Row {
                            IconButton(onClick = onSplitSelected) {
                                Icon(Icons.Outlined.ContentCut, contentDescription = "Split clip", tint = BrightGold)
                            }
                            IconButton(onClick = onDeleteSelected) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete clip", tint = CoralError)
                            }
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.clips, key = { it.id }) { clip ->
                            val selected = clip.id == activeClip?.id
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) PurpleDeepContainer else StudioNavyElevated,
                                border = BorderStroke(1.dp, if (selected) BrightGold else OutlineSubtle),
                                onClick = { onSelectClip(clip.id) }
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Text(
                                        clip.title.take(18),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${MediaUtils.formatMs(clip.trimStartMs)} → ${MediaUtils.formatMs(clip.trimEndMs)} (${clip.speed}x)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrightGold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Trim / Speed / Volume Controls for Selected Clip
        if (activeClip != null) {
            item {
                StudioCard {
                    Text("Cut / Trim, Speed & Volume", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    val maxDur = activeClip.durationMs.coerceAtLeast(1000L).toFloat()
                    Text(
                        "Trim Start: ${MediaUtils.formatMs(activeClip.trimStartMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Slider(
                        value = activeClip.trimStartMs.toFloat().coerceIn(0f, maxDur),
                        onValueChange = { v ->
                            onUpdateSelectedClip {
                                it.copy(trimStartMs = v.toLong().coerceAtMost(it.trimEndMs - 300L))
                            }
                        },
                        valueRange = 0f..maxDur,
                        colors = SliderDefaults.colors(thumbColor = BrightGold, activeTrackColor = PurpleNeon)
                    )
                    Text(
                        "Trim End: ${MediaUtils.formatMs(activeClip.trimEndMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Slider(
                        value = activeClip.trimEndMs.toFloat().coerceIn(0f, maxDur),
                        onValueChange = { v ->
                            onUpdateSelectedClip {
                                it.copy(trimEndMs = v.toLong().coerceAtLeast(it.trimStartMs + 300L))
                            }
                        },
                        valueRange = 0f..maxDur,
                        colors = SliderDefaults.colors(thumbColor = BrightGold, activeTrackColor = CyberCyan)
                    )
                    Text(
                        "Volume: ${(activeClip.volume * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Slider(
                        value = activeClip.volume,
                        onValueChange = { vol -> onUpdateSelectedClip { it.copy(volume = vol) } },
                        valueRange = 0f..1f
                    )
                    Text("Speed", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                            FilterChip(
                                selected = activeClip.speed == spd,
                                onClick = { onUpdateSelectedClip { it.copy(speed = spd) } },
                                label = { Text("${spd}x") }
                            )
                        }
                    }
                }
            }
        }

        // Aspect, Overlay Text, Transitions & BG Music
        item {
            StudioCard {
                Text("Crop / Aspect, Overlay & Transitions", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                AspectSelectorChips(
                    selected = state.aspect,
                    onSelect = { a -> onUpdateSettings { it.copy(aspect = a) } }
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.overlayText,
                    onValueChange = { txt -> onUpdateSettings { it.copy(overlayText = txt) } },
                    label = { Text("Live Preview Subtitle / Text Overlay") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurpleNeon,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                Spacer(Modifier.height(8.dp))
                Text("Transition Style", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EditorTransition.entries.forEach { tr ->
                        FilterChip(
                            selected = state.transition == tr,
                            onClick = { onUpdateSettings { it.copy(transition = tr) } },
                            label = { Text(tr.label) }
                        )
                    }
                }
                if (state.bgMusicName != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "BG Music: ${state.bgMusicName} (${(state.bgMusicVolume * 100).toInt()}%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberCyan
                    )
                    Slider(
                        value = state.bgMusicVolume,
                        onValueChange = { v -> onUpdateSettings { it.copy(bgMusicVolume = v) } },
                        valueRange = 0f..1f
                    )
                }
            }
        }

        // Real Local MP4 Export Card
        item {
            StudioCard(borderColor = RoyalGold.copy(alpha = 0.45f)) {
                Text("Export Trimmed MP4 (On-Device)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Lossless local trim via Android MediaMuxer saves directly to Movies/SawanAIStudio. Overlays, transitions & BG music remain saved in the project blueprint.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(10.dp))
                if (state.isExporting) {
                    LinearProgressIndicator(
                        progress = { state.exportProgress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                        color = BrightGold,
                        trackColor = StudioNavyElevated
                    )
                    Spacer(Modifier.height(8.dp))
                }
                PrimaryGoldButton(
                    text = if (state.isExporting) "Exporting ${(state.exportProgress * 100).toInt()}%…" else "Export Selected Clip (MP4)",
                    icon = Icons.Outlined.Download,
                    enabled = activeClip != null && !state.isExporting,
                    onClick = onExportTrimmedMp4,
                    modifier = Modifier.fillMaxWidth().testTag("editor_export_mp4_button")
                )
                if (state.lastExport != null) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            MediaUtils.shareFile(
                                context,
                                state.lastExport.file,
                                "video/mp4",
                                "Share Exported Video"
                            )
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null, tint = CyberCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("Share ${state.lastExport.label}", color = CyberCyan)
                    }
                }
            }
        }

        // Saved Editing Projects
        if (savedProjects.isNotEmpty()) {
            item {
                SectionHeader(title = "Saved Editing Projects", subtitle = "Tap to reopen timeline")
            }
            items(savedProjects, key = { it.id }) { proj ->
                StudioCard(onClick = { onLoadProject(proj) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(proj.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(proj.aspectRatio, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Text("Open", style = MaterialTheme.typography.labelLarge, color = BrightGold)
                    }
                }
            }
        }
    }
}
