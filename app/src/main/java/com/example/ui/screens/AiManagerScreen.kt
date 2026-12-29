package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.db.AiTaskEntity
import com.example.model.AgentType
import com.example.model.AutomationMode
import com.example.model.ContentLanguage
import com.example.model.StudioSection
import com.example.model.TaskStatus
import com.example.model.VideoAspect
import com.example.ui.ManagerRunState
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
import com.example.ui.theme.OutlineGlow
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PurpleDeepContainer
import com.example.ui.theme.PurpleNeon
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.StudioNavyElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiManagerScreen(
    defaultLanguage: ContentLanguage,
    defaultAspect: VideoAspect,
    automationMode: AutomationMode,
    managerState: ManagerRunState,
    tasks: List<AiTaskEntity>,
    creditsRemaining: Int,
    dailyCreditLimit: Int,
    onChangeMode: (AutomationMode) -> Unit,
    onStartAll: (String, ContentLanguage, String, VideoAspect, String, AutomationMode, List<String>) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onCancel: () -> Unit,
    onApproveTask: (AiTaskEntity) -> Unit,
    onRejectTask: (AiTaskEntity) -> Unit,
    onEditTask: (AiTaskEntity, String) -> Unit,
    onRegenerateTask: (AiTaskEntity) -> Unit,
    onMediaAttached: (android.net.Uri) -> Unit
) {
    var topic by rememberSaveable { mutableStateOf("") }
    var language by rememberSaveable { mutableStateOf(defaultLanguage) }
    var aspect by rememberSaveable { mutableStateOf(defaultAspect) }
    var duration by rememberSaveable { mutableStateOf("60s Reel") }
    var voiceoverPref by rememberSaveable { mutableStateOf("Emotional Male Voiceover") }
    val attachedUris = remember { mutableStateListOf<String>() }
    var editingTask by remember { mutableStateOf<AiTaskEntity?>(null) }
    var editingText by remember { mutableStateOf("") }

    val mediaPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        uris.forEach {
            attachedUris.add(it.toString())
            onMediaAttached(it)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // AI Manager Identity Card
        item {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_ai_manager_orb)
            } else null

            StudioCard(borderColor = PurpleNeon.copy(alpha = 0.45f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AsyncImage(
                        model = R.drawable.img_ai_manager_orb,
                        contentDescription = "Sawan AI Manager orb",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, RoyalGold, CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        AccentBadge("ORCHESTRATOR • 6 AGENTS")
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "SAWAN AI MANAGER",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            "Delegates work, tracks progress & never spends money or publishes without approval.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        item { AiPlaceholderBanner(compact = true) }

        // Automation Mode Switcher
        item {
            StudioCard {
                Text("Automation Mode", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AutomationMode.entries.forEach { mode ->
                        val selected = mode == automationMode
                        FilterChip(
                            selected = selected,
                            onClick = { onChangeMode(mode) },
                            label = { Text(mode.label, maxLines = 1) },
                            modifier = Modifier.testTag("mode_chip_${mode.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = BrightGold,
                                containerColor = StudioNavyElevated,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = OutlineSubtle,
                                selectedBorderColor = RoyalGold
                            )
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    automationMode.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Video Creation Workflow Intake
        item {
            StudioCard(borderColor = OutlineGlow.copy(alpha = 0.55f)) {
                Text(
                    "New Multi-Agent Project",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Video Topic (Hindi / Bhojpuri / English)") },
                    placeholder = { Text("e.g., Bhojpuri DJ Remix Teaser or Editing Tips") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manager_topic_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurpleNeon,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    singleLine = false,
                    minLines = 2,
                    maxLines = 3
                )
                Spacer(Modifier.height(10.dp))
                Text("Language", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                LanguageSelectorChips(selected = language, onSelect = { language = it })

                Spacer(Modifier.height(10.dp))
                Text("Aspect Ratio", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                AspectSelectorChips(selected = aspect, onSelect = { aspect = it })

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it },
                        label = { Text("Duration") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = OutlineSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    OutlinedTextField(
                        value = voiceoverPref,
                        onValueChange = { voiceoverPref = it },
                        label = { Text("Voiceover") },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = OutlineSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }

                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        mediaPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("manager_attach_media_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, tint = CyberCyan)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (attachedUris.isEmpty()) "Attach Photos or Clips (Local Picker)"
                        else "${attachedUris.size} media file(s) attached locally",
                        color = CyberCyan
                    )
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Workflow cost: ${com.example.data.AiCreditCosts.FULL_WORKFLOW} credits (6 agents)",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    AccentBadge(
                        text = "$creditsRemaining/$dailyCreditLimit left",
                        accent = BrightGold,
                        container = GoldContainer
                    )
                }
                Spacer(Modifier.height(8.dp))
                // Workflow Action Buttons
                PrimaryGoldButton(
                    text = "Start All Tasks",
                    icon = Icons.Outlined.PlayArrow,
                    enabled = (!managerState.isRunning || managerState.isPaused) && creditsRemaining >= 4,
                    onClick = {
                        onStartAll(
                            topic,
                            language,
                            duration,
                            aspect,
                            voiceoverPref,
                            automationMode,
                            attachedUris.toList()
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manager_start_all_button")
                )

                if (managerState.isRunning || managerState.message.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = StudioNavyElevated,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                managerState.message.ifBlank { "Idle" },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                            if (managerState.isRunning) {
                                Spacer(Modifier.height(8.dp))
                                if (!managerState.isPaused) {
                                    LinearProgressIndicator(
                                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(999.dp)),
                                        color = PurpleNeon,
                                        trackColor = ObsidianBlack
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (!managerState.isPaused) {
                                        OutlinedButton(
                                            onClick = onPause,
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Outlined.Pause, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Pause")
                                        }
                                    } else {
                                        PurpleNeonButton(
                                            text = "Resume",
                                            icon = Icons.Outlined.PlayArrow,
                                            onClick = onResume,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = onCancel,
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralError),
                                        border = BorderStroke(1.dp, CoralError.copy(alpha = 0.6f))
                                    ) {
                                        Icon(Icons.Outlined.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Cancel")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active Task Queue & Approval Controls
        item {
            SectionHeader(
                title = "Task Queue & Approvals",
                subtitle = "Approve, reject, edit, or regenerate any output"
            )
        }

        if (tasks.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.SmartToy,
                    title = "No tasks queued yet",
                    description = "Enter a video topic above and tap Start All Tasks to delegate work across all 6 agents."
                )
            }
        } else {
            items(tasks.take(18), key = { it.id }) { task ->
                val status = TaskStatus.entries.firstOrNull { it.name == task.status } ?: TaskStatus.PENDING
                StudioCard(borderColor = if (status == TaskStatus.AWAITING_APPROVAL) RoyalGold.copy(alpha = 0.6f) else OutlineSubtle) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                task.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "Progress ${task.progressPercent}% • Sample template",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        StatusPill(status)
                    }

                    if (task.outputContent.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            color = ObsidianBlack,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = task.outputContent.take(360) + if (task.outputContent.length > 360) "…" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onApproveTask(task) },
                            modifier = Modifier.heightIn(min = 48.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldSuccess),
                            border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.5f))
                        ) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Approve")
                        }
                        OutlinedButton(
                            onClick = { onRejectTask(task) },
                            modifier = Modifier.heightIn(min = 48.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralError),
                            border = BorderStroke(1.dp, CoralError.copy(alpha = 0.5f))
                        ) {
                            Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Reject")
                        }
                        OutlinedButton(
                            onClick = {
                                editingTask = task
                                editingText = task.outputContent
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Edit")
                        }
                        OutlinedButton(
                            onClick = { onRegenerateTask(task) },
                            modifier = Modifier.heightIn(min = 48.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BrightGold),
                            border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.5f))
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Regenerate")
                        }
                    }
                }
            }
        }
    }

    if (editingTask != null) {
        val currentTask = editingTask!!
        AlertDialog(
            onDismissRequest = { editingTask = null },
            containerColor = StudioNavyElevated,
            title = { Text("Edit Result", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = editingText,
                    onValueChange = { editingText = it },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 320.dp),
                    label = { Text("Agent Output") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurpleNeon,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onEditTask(currentTask, editingText)
                    editingTask = null
                }) { Text("Save & Approve", color = BrightGold) }
            },
            dismissButton = {
                TextButton(onClick = { editingTask = null }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
fun AiTeamScreen(
    onOpenAgent: (StudioSection) -> Unit
) {
    val agents = listOf(
        Triple(AgentType.VIDEO_CREATOR, StudioSection.VIDEO_CREATOR, PurpleNeon),
        Triple(AgentType.THUMBNAIL_DESIGNER, StudioSection.THUMBNAIL_STUDIO, BrightGold),
        Triple(AgentType.VIDEO_EDITOR, StudioSection.VIDEO_EDITOR, CyberCyan),
        Triple(AgentType.SCRIPT_WRITER, StudioSection.SCRIPT_WRITER, EmeraldSuccess),
        Triple(AgentType.SOCIAL_MEDIA, StudioSection.SOCIAL_MEDIA, BrightGold),
        Triple(AgentType.VOICE_CAPTIONS, StudioSection.VOICE_CAPTIONS, CyberCyan)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "My AI Team",
                subtitle = "6 specialized independent agents managed by Sawan AI Manager",
                badge = "TEAM"
            )
        }
        item { AiPlaceholderBanner(compact = true) }
        items(agents) { (agent, section, color) ->
            StudioCard(
                borderColor = color.copy(alpha = 0.4f),
                onClick = { onOpenAgent(section) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(color.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.SmartToy, contentDescription = agent.agentName, tint = color)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(agent.agentName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(agent.role, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    AccentBadge(agent.badge, accent = color, container = PurpleDeepContainer)
                }
            }
        }
    }
}
