package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.db.CalendarItemEntity
import com.example.model.ChecklistItem
import com.example.model.ContentLanguage
import com.example.model.VideoAspect
import com.example.ui.components.AccentBadge
import com.example.ui.components.AiPlaceholderBanner
import com.example.ui.components.AspectSelectorChips
import com.example.ui.components.LanguageSelectorChips
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.PurpleNeonButton
import com.example.ui.components.SectionHeader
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
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer
import com.example.util.MediaUtils
import kotlinx.coroutines.launch

@Composable
fun ScriptWriterScreen(
    defaultLanguage: ContentLanguage,
    output: String,
    isBusy: Boolean,
    onGenerate: (String, ContentLanguage, String, String) -> Unit,
    onEditOutput: (String) -> Unit
) {
    val context = LocalContext.current
    var topic by rememberSaveable { mutableStateOf("") }
    var language by rememberSaveable { mutableStateOf(defaultLanguage) }
    var duration by rememberSaveable { mutableStateOf("60s Short") }
    var style by rememberSaveable { mutableStateOf("Emotional & Engaging") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Script Writer AI",
                subtitle = "Hindi, Bhojpuri & English narration with hooks and CTAs",
                badge = "SCRIPT"
            )
        }
        item { AiPlaceholderBanner(compact = true) }
        item {
            StudioCard {
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Script Topic") },
                    placeholder = { Text("e.g., गांव से शहर तक एक क्रिएटर का सफर") },
                    modifier = Modifier.fillMaxWidth().testTag("script_topic_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurpleNeon,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    minLines = 2
                )
                Spacer(Modifier.height(10.dp))
                LanguageSelectorChips(selected = language, onSelect = { language = it })
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it },
                        label = { Text("Format / Length") },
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
                        value = style,
                        onValueChange = { style = it },
                        label = { Text("Tone") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = OutlineSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }
                Spacer(Modifier.height(12.dp))
                PrimaryGoldButton(
                    text = if (isBusy) "Generating…" else "Generate Script",
                    icon = Icons.Outlined.AutoAwesome,
                    enabled = !isBusy,
                    onClick = { onGenerate(topic, language, duration, style) },
                    modifier = Modifier.fillMaxWidth().testTag("generate_script_button")
                )
            }
        }

        if (isBusy) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = PurpleNeon)
                }
            }
        }

        if (output.isNotBlank()) {
            item {
                StudioCard(borderColor = PurpleNeon.copy(alpha = 0.45f)) {
                    Text("Editable Script Output", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = output,
                        onValueChange = onEditOutput,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 240.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PurpleNeon,
                            unfocusedBorderColor = OutlineSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { MediaUtils.copyToClipboard(context, "Script", output) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copy")
                        }
                        PurpleNeonButton(
                            text = "Share Script",
                            icon = Icons.Outlined.Share,
                            onClick = { MediaUtils.shareText(context, "Sawan AI Studio Script", output) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VideoCreatorScreen(
    defaultLanguage: ContentLanguage,
    defaultAspect: VideoAspect,
    output: String,
    isBusy: Boolean,
    onGenerate: (String, ContentLanguage, String, VideoAspect, String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var topic by rememberSaveable { mutableStateOf("") }
    var language by rememberSaveable { mutableStateOf(defaultLanguage) }
    var aspect by rememberSaveable { mutableStateOf(defaultAspect) }
    var duration by rememberSaveable { mutableStateOf("45s") }
    var voicePref by rememberSaveable { mutableStateOf("Energetic Hindi Voice") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Video Creator AI",
                subtitle = "Concepts, storyboards & scene-by-scene image-to-video prompts",
                badge = "STORYBOARD"
            )
        }
        item {
            Surface(
                color = WarningContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Honest Notice: Generates storyboard plans & scene prompts only — no video file is rendered here. Use Video Editor to assemble & trim real local clips.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarningAmber,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
        item { AiPlaceholderBanner(compact = true) }
        item {
            StudioCard {
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Video Concept / Topic") },
                    placeholder = { Text("e.g., Bhojpuri Festival Music Promo") },
                    modifier = Modifier.fillMaxWidth().testTag("video_creator_topic_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurpleNeon,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                Spacer(Modifier.height(10.dp))
                LanguageSelectorChips(selected = language, onSelect = { language = it })
                Spacer(Modifier.height(8.dp))
                AspectSelectorChips(selected = aspect, onSelect = { aspect = it })
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        value = voicePref,
                        onValueChange = { voicePref = it },
                        label = { Text("Voiceover Pref") },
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
                Spacer(Modifier.height(12.dp))
                PrimaryGoldButton(
                    text = if (isBusy) "Planning…" else "Build Storyboard & Prompts",
                    icon = Icons.Outlined.AutoAwesome,
                    enabled = !isBusy,
                    onClick = { onGenerate(topic, language, duration, aspect, voicePref) },
                    modifier = Modifier.fillMaxWidth().testTag("generate_storyboard_button")
                )
            }
        }
        if (output.isNotBlank()) {
            item {
                StudioCard(borderColor = CyberCyan.copy(alpha = 0.45f)) {
                    Text("Downloadable Storyboard Instructions", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    Text(output, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { MediaUtils.copyToClipboard(context, "Storyboard", output) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Copy")
                        }
                        PurpleNeonButton(
                            text = "Export .TXT",
                            icon = Icons.Outlined.Download,
                            onClick = {
                                scope.launch {
                                    val exp = MediaUtils.saveTextExport(
                                        context,
                                        "sawan_storyboard_${System.currentTimeMillis()}.txt",
                                        output
                                    )
                                    MediaUtils.shareFile(context, exp.file, "text/plain", "Share Storyboard")
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SocialMediaStudioScreen(
    defaultLanguage: ContentLanguage,
    defaultAspect: VideoAspect,
    output: String,
    isBusy: Boolean,
    checklist: List<ChecklistItem>,
    calendarItems: List<CalendarItemEntity>,
    onGenerate: (String, ContentLanguage, VideoAspect) -> Unit,
    onToggleChecklist: (String) -> Unit,
    onAddCalendar: (String, String, String, String) -> Unit,
    onToggleCalendarStatus: (CalendarItemEntity) -> Unit,
    onDeleteCalendar: (Long) -> Unit
) {
    val context = LocalContext.current
    var topic by rememberSaveable { mutableStateOf("") }
    var language by rememberSaveable { mutableStateOf(defaultLanguage) }
    var aspect by rememberSaveable { mutableStateOf(defaultAspect) }

    var calTitle by rememberSaveable { mutableStateOf("") }
    var calPlatform by rememberSaveable { mutableStateOf("YouTube") }
    var calDate by rememberSaveable { mutableStateOf("Friday") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Social Media Studio",
                subtitle = "Titles, descriptions, hashtags, calendar & publishing checklist",
                badge = "GROWTH"
            )
        }
        item { AiPlaceholderBanner(compact = true) }
        item {
            StudioCard {
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Video Topic") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                Spacer(Modifier.height(8.dp))
                LanguageSelectorChips(selected = language, onSelect = { language = it })
                Spacer(Modifier.height(6.dp))
                AspectSelectorChips(selected = aspect, onSelect = { aspect = it })
                Spacer(Modifier.height(10.dp))
                PrimaryGoldButton(
                    text = if (isBusy) "Creating…" else "Generate Titles, Captions & Tags",
                    icon = Icons.Outlined.AutoAwesome,
                    enabled = !isBusy,
                    onClick = { onGenerate(topic, language, aspect) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        if (output.isNotBlank()) {
            item {
                StudioCard(borderColor = RoyalGold.copy(alpha = 0.4f)) {
                    Text(output, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { MediaUtils.copyToClipboard(context, "Social Pack", output) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Copy")
                        }
                        PurpleNeonButton(
                            text = "Share Pack",
                            icon = Icons.Outlined.Share,
                            onClick = { MediaUtils.shareText(context, "Social Media Kit", output) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Content Calendar
        item {
            SectionHeader(title = "Content Calendar", subtitle = "Plan uploads — never auto-publishes without you")
        }
        item {
            StudioCard {
                OutlinedTextField(
                    value = calTitle,
                    onValueChange = { calTitle = it },
                    label = { Text("Planned Post Title") },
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
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("YouTube", "Shorts", "Instagram", "Reels").forEach { plat ->
                        FilterChip(
                            selected = calPlatform == plat,
                            onClick = { calPlatform = plat },
                            label = { Text(plat) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = calDate,
                        onValueChange = { calDate = it },
                        label = { Text("Target Day") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = OutlineSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    PurpleNeonButton(
                        text = "Add",
                        icon = Icons.Outlined.Add,
                        onClick = {
                            onAddCalendar(calTitle, calPlatform, calDate, "")
                            calTitle = ""
                        }
                    )
                }
            }
        }
        items(calendarItems, key = { "cal_${it.id}" }) { item ->
            StudioCard(onClick = { onToggleCalendarStatus(item) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            "${item.platform} • ${item.scheduledDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    AccentBadge(
                        item.status,
                        accent = if (item.status == "Ready") EmeraldSuccess else BrightGold,
                        container = if (item.status == "Ready") GoldContainer else StudioNavyElevated
                    )
                    IconButton(onClick = { onDeleteCalendar(item.id) }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete scheduled post", tint = CoralError)
                    }
                }
            }
        }

        // Publishing Checklist
        item {
            SectionHeader(title = "Publishing Checklist", subtitle = "Approve every check before posting")
        }
        item {
            StudioCard {
                checklist.forEach { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleChecklist(entry.id) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = entry.done,
                            onCheckedChange = { onToggleChecklist(entry.id) },
                            colors = CheckboxDefaults.colors(checkedColor = EmeraldSuccess)
                        )
                        Text(
                            entry.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (entry.done) EmeraldSuccess else TextPrimary
                        )
                    }
                }
            }
        }
    }
}
