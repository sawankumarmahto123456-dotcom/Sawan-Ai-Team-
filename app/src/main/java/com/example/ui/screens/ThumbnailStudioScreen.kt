package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.db.ThumbnailDesignEntity
import com.example.model.DEFAULT_THUMB_BACKGROUNDS
import com.example.model.ThumbnailTextLayer
import com.example.ui.ThumbnailEditorState
import com.example.ui.components.AspectSelectorChips
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.PurpleNeonButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DevanagariFont
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OutlineGlow
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PurpleNeon
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.StudioNavyElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.MediaUtils
import kotlin.math.roundToInt

private val SWATCH_COLORS = listOf(
    0xFFFFD166L, // Bright Gold
    0xFFFFFFFFL, // Pure White
    0xFFB366FFL, // Purple Neon
    0xFF38BDF8L, // Cyber Cyan
    0xFFFB7185L, // Vivid Rose
    0xFF4ADE80L  // Neon Green
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThumbnailStudioScreen(
    state: ThumbnailEditorState,
    savedDesigns: List<ThumbnailDesignEntity>,
    onUpdateState: ((ThumbnailEditorState) -> ThumbnailEditorState) -> Unit,
    onAddLayer: () -> Unit,
    onUpdateSelectedLayer: ((ThumbnailTextLayer) -> ThumbnailTextLayer) -> Unit,
    onDeleteSelectedLayer: () -> Unit,
    onSaveDesign: (Boolean) -> Unit,
    onLoadDesign: (ThumbnailDesignEntity) -> Unit,
    onExport: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val selectedLayer = state.layers.firstOrNull { it.id == state.selectedLayerId } ?: state.layers.firstOrNull()

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onUpdateState { it.copy(subjectPhotoUri = uri.toString()) }
        }
    }

    val bg = DEFAULT_THUMB_BACKGROUNDS.firstOrNull { it.id == state.backgroundId }
        ?: DEFAULT_THUMB_BACKGROUNDS.first()

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Thumbnail Studio",
                subtitle = "Drag text or photo • 3D Hindi/Bhojpuri titles • Real PNG/JPG export",
                badge = "DESIGN"
            )
        }

        // Live Interactive Canvas Preview
        item {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.5.dp, OutlineGlow, RoundedCornerShape(18.dp))
                    .aspectRatio(state.aspect.widthRatio / state.aspect.heightRatio)
                    .background(ObsidianBlack)
            ) {
                val canvasW = with(density) { maxWidth.toPx() }
                val canvasH = with(density) { maxHeight.toPx() }

                // Background
                when (bg.id) {
                    "neon_stage" -> Image(
                        painter = painterResource(R.drawable.img_thumb_neon),
                        contentDescription = "DJ Neon Stage background",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    "royal_gold" -> Image(
                        painter = painterResource(R.drawable.img_thumb_gold),
                        contentDescription = "Royal Gold background",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    else -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(bg.startHex), Color(bg.endHex))
                                )
                            )
                    )
                }

                // Uploaded Personal Photo (Draggable!)
                if (state.subjectPhotoUri.isNotBlank()) {
                    val imgSize = minOf(maxWidth, maxHeight) * 0.62f * state.subjectScale.coerceIn(0.4f, 2f)
                    AsyncImage(
                        model = Uri.parse(state.subjectPhotoUri),
                        contentDescription = "Uploaded subject photo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(imgSize)
                            .offset {
                                val pxSize = with(density) { imgSize.toPx() }
                                IntOffset(
                                    x = (state.subjectOffsetX * canvasW - pxSize / 2f).roundToInt(),
                                    y = (state.subjectOffsetY * canvasH - pxSize / 2f).roundToInt()
                                )
                            }
                            .pointerInput(canvasW, canvasH) {
                                detectDragGestures { change, drag ->
                                    change.consume()
                                    onUpdateState { cur ->
                                        cur.copy(
                                            subjectOffsetX = (cur.subjectOffsetX + drag.x / canvasW).coerceIn(0.1f, 0.9f),
                                            subjectOffsetY = (cur.subjectOffsetY + drag.y / canvasH).coerceIn(0.1f, 0.95f)
                                        )
                                    }
                                }
                            }
                    )
                }

                // Bottom readability gradient
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(maxHeight * 0.45f)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.6f)))
                        )
                )

                // Draggable 3D Text Layers (Devanagari + English)
                state.layers.forEach { layer ->
                    val isSelected = layer.id == state.selectedLayerId
                    val fontSizeSp = (28f * layer.scale.coerceIn(0.45f, 2.2f)).sp
                    val cx = layer.xFraction * canvasW
                    val cy = layer.yFraction * canvasH

                    Box(
                        modifier = Modifier
                            .offset { IntOffset((cx - 120f).roundToInt(), (cy - 40f).roundToInt()) }
                            .then(
                                if (isSelected) Modifier.border(
                                    1.dp, BrightGold.copy(alpha = 0.7f), RoundedCornerShape(6.dp)
                                ) else Modifier
                            )
                            .clickable { onUpdateState { it.copy(selectedLayerId = layer.id) } }
                            .pointerInput(layer.id, canvasW, canvasH) {
                                detectDragGestures { change, drag ->
                                    change.consume()
                                    onUpdateState { cur ->
                                        cur.copy(
                                            selectedLayerId = layer.id,
                                            layers = cur.layers.map { l ->
                                                if (l.id == layer.id) l.copy(
                                                    xFraction = (l.xFraction + drag.x / canvasW).coerceIn(0.12f, 0.88f),
                                                    yFraction = (l.yFraction + drag.y / canvasH).coerceIn(0.12f, 0.9f)
                                                ) else l
                                            }
                                        )
                                    }
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = layer.text,
                            textAlign = TextAlign.Center,
                            style = TextStyle(
                                fontFamily = DevanagariFont,
                                fontSize = fontSizeSp,
                                fontWeight = FontWeight.Bold,
                                color = Color(layer.colorHex),
                                shadow = if (layer.enableGlow || layer.enable3D) Shadow(
                                    color = if (layer.enableGlow) Color(layer.glowHex) else Color(0xCC09090F),
                                    offset = if (layer.enable3D) Offset(4f, 4f) else Offset.Zero,
                                    blurRadius = if (layer.enableGlow) 14f else 2f
                                ) else null
                            )
                        )
                    }
                }

                Text(
                    text = "SAWAN AI STUDIO",
                    style = MaterialTheme.typography.labelSmall,
                    color = BrightGold.copy(alpha = 0.7f),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                )
            }
        }

        // Photo & Aspect Controls
        item {
            StudioCard {
                OutlinedTextField(
                    value = state.designName,
                    onValueChange = { v -> onUpdateState { it.copy(designName = v) } },
                    label = { Text("Design Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                Spacer(Modifier.height(8.dp))
                AspectSelectorChips(
                    selected = state.aspect,
                    onSelect = { a -> onUpdateState { it.copy(aspect = a) } }
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PurpleNeonButton(
                        text = if (state.subjectPhotoUri.isBlank()) "Upload Photo" else "Change Photo",
                        icon = Icons.Outlined.AddPhotoAlternate,
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("thumb_upload_photo_button")
                    )
                    if (state.subjectPhotoUri.isNotBlank()) {
                        OutlinedButton(
                            onClick = { onUpdateState { it.copy(subjectPhotoUri = "") } },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Remove", color = CoralError)
                        }
                    }
                }
                if (state.subjectPhotoUri.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text("Photo Scale (drag photo on canvas to position)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Slider(
                        value = state.subjectScale,
                        onValueChange = { s -> onUpdateState { it.copy(subjectScale = s) } },
                        valueRange = 0.5f..1.8f,
                        colors = SliderDefaults.colors(thumbColor = BrightGold, activeTrackColor = PurpleNeon)
                    )
                }
            }
        }

        // Background Presets
        item {
            StudioCard {
                Text("Background Presets", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DEFAULT_THUMB_BACKGROUNDS) { preset ->
                        val active = preset.id == state.backgroundId
                        FilterChip(
                            selected = active,
                            onClick = { onUpdateState { it.copy(backgroundId = preset.id) } },
                            label = { Text(preset.label) }
                        )
                    }
                }
            }
        }

        // Text Layer Editor
        item {
            StudioCard(borderColor = PurpleNeon.copy(alpha = 0.35f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Text Layers (${state.layers.size})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Row {
                        IconButton(onClick = onAddLayer) {
                            Icon(Icons.Outlined.Add, contentDescription = "Add text layer", tint = BrightGold)
                        }
                        if (state.layers.size > 1) {
                            IconButton(onClick = onDeleteSelectedLayer) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete selected layer", tint = CoralError)
                            }
                        }
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.layers.forEachIndexed { idx, layer ->
                        FilterChip(
                            selected = layer.id == state.selectedLayerId,
                            onClick = { onUpdateState { it.copy(selectedLayerId = layer.id) } },
                            label = { Text("T${idx + 1}: ${layer.text.take(8).replace("\n", " ")}") }
                        )
                    }
                }
                if (selectedLayer != null) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = selectedLayer.text,
                        onValueChange = { txt -> onUpdateSelectedLayer { it.copy(text = txt) } },
                        label = { Text("Text (Hindi / Bhojpuri / English)") },
                        modifier = Modifier.fillMaxWidth().testTag("thumb_text_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PurpleNeon,
                            unfocusedBorderColor = OutlineSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Text Size", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Slider(
                        value = selectedLayer.scale,
                        onValueChange = { s -> onUpdateSelectedLayer { it.copy(scale = s) } },
                        valueRange = 0.45f..1.9f,
                        colors = SliderDefaults.colors(thumbColor = RoyalGold, activeTrackColor = PurpleNeon)
                    )
                    Text("Color", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SWATCH_COLORS.forEach { hex ->
                            val selected = selectedLayer.colorHex == hex
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        if (selected) 3.dp else 1.dp,
                                        if (selected) BrightGold else OutlineSubtle,
                                        CircleShape
                                    )
                                    .clickable { onUpdateSelectedLayer { it.copy(colorHex = hex) } }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("3D Depth", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            Spacer(Modifier.width(8.dp))
                            Switch(
                                checked = selectedLayer.enable3D,
                                onCheckedChange = { v -> onUpdateSelectedLayer { it.copy(enable3D = v) } }
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Neon Glow", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            Spacer(Modifier.width(8.dp))
                            Switch(
                                checked = selectedLayer.enableGlow,
                                onCheckedChange = { v -> onUpdateSelectedLayer { it.copy(enableGlow = v) } }
                            )
                        }
                    }
                }
            }
        }

        // Export & Save Buttons
        item {
            StudioCard(borderColor = RoyalGold.copy(alpha = 0.45f)) {
                Text("Export & Save Locally", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryGoldButton(
                        text = if (state.isExporting) "Saving…" else "Export PNG",
                        icon = Icons.Outlined.Download,
                        enabled = !state.isExporting,
                        onClick = { onExport(false) },
                        modifier = Modifier.weight(1f).testTag("thumb_export_png_button")
                    )
                    PurpleNeonButton(
                        text = if (state.isExporting) "Saving…" else "Export JPG",
                        icon = Icons.Outlined.Download,
                        enabled = !state.isExporting,
                        onClick = { onExport(true) },
                        modifier = Modifier.weight(1f).testTag("thumb_export_jpg_button")
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onSaveDesign(false) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save Version")
                    }
                    OutlinedButton(
                        onClick = { onSaveDesign(true) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save Template")
                    }
                }
                if (state.lastExport != null) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            val exp = state.lastExport
                            val mime = if (exp.label.endsWith(".jpg")) "image/jpeg" else "image/png"
                            MediaUtils.shareFile(context, exp.file, mime, "Share Thumbnail")
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null, tint = CyberCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("Share ${state.lastExport.label} (${MediaUtils.formatBytes(state.lastExport.sizeBytes)})", color = CyberCyan)
                    }
                }
            }
        }

        // Saved Versions & Templates
        if (savedDesigns.isNotEmpty()) {
            item {
                SectionHeader(title = "Saved Versions & Templates", subtitle = "Tap any item to reopen")
            }
            items(savedDesigns, key = { it.id }) { design ->
                StudioCard(onClick = { onLoadDesign(design) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(design.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                "${if (design.isTemplate) "Template" else "Version"} • ${design.aspectRatio}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Text("Open", style = MaterialTheme.typography.labelLarge, color = BrightGold)
                    }
                }
            }
        }
    }
}
