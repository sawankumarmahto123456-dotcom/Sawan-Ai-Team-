package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.JsonCodec
import com.example.model.ContentLanguage
import com.example.model.SubtitleCue
import com.example.ui.components.AiPlaceholderBanner
import com.example.ui.components.LanguageSelectorChips
import com.example.ui.components.PrimaryGoldButton
import com.example.ui.components.PurpleNeonButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PurpleNeon
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.MediaUtils
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun VoiceCaptionsScreen(
    defaultLanguage: ContentLanguage,
    cues: List<SubtitleCue>,
    onAddCue: (String, Float, Float) -> Unit,
    onUpdateCue: (String, String) -> Unit,
    onDeleteCue: (String) -> Unit,
    onGenerateSampleCaptions: (String, ContentLanguage) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var language by rememberSaveable { mutableStateOf(defaultLanguage) }
    var voiceoverText by rememberSaveable {
        mutableStateOf("नमस्कार दोस्तों! स्वागत है आपका Sawan AI Studio में।")
    }
    var speechRate by remember { mutableFloatStateOf(1.0f) }
    var speechPitch by remember { mutableFloatStateOf(1.0f) }
    var speechStatus by remember { mutableStateOf("Ready for on-device Voiceover & Speech-to-Text") }
    var isListening by remember { mutableStateOf(false) }
    var newCueText by rememberSaveable { mutableStateOf("") }
    var captionTopic by rememberSaveable { mutableStateOf("") }

    // Real Android TextToSpeech engine
    val ttsHolder = remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsHolder.value = instance
            }
        }
        onDispose {
            instance.stop()
            instance.shutdown()
            ttsHolder.value = null
        }
    }

    // Real Android SpeechRecognizer
    val recognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }
    DisposableEffect(recognizer) {
        onDispose { recognizer?.destroy() }
    }

    fun startDictation() {
        val sr = recognizer
        if (sr == null) {
            speechStatus = "Speech recognition service unavailable on this device."
            return
        }
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { speechStatus = "Listening… speak now" }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) {
                isListening = false
                speechStatus = "Speech capture stopped (code $error). Try again or type manually."
            }
            override fun onResults(results: Bundle?) {
                isListening = false
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!spoken.isNullOrBlank()) {
                    val nextStart = cues.lastOrNull()?.endSec ?: 0f
                    onAddCue(spoken, nextStart, nextStart + 4f)
                    voiceoverText = spoken
                    speechStatus = "Captured caption: \"$spoken\""
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.localeTag)
        }
        isListening = true
        sr.startListening(intent)
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startDictation()
        } else {
            speechStatus = "Microphone permission denied — you can still type captions or use TTS preview."
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Voice & Captions",
                subtitle = "On-device Text-to-Speech preview, live Speech-to-Text & SRT export",
                badge = "AUDIO"
            )
        }
        item { AiPlaceholderBanner(compact = true) }

        // Voiceover TTS Card
        item {
            StudioCard(borderColor = CyberCyan.copy(alpha = 0.45f)) {
                Text("Voiceover Audio Preview (On-Device TTS)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                LanguageSelectorChips(selected = language, onSelect = { language = it })
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = voiceoverText,
                    onValueChange = { voiceoverText = it },
                    label = { Text("Narration Text") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                Spacer(Modifier.height(6.dp))
                Text("Speed: ${"%.1f".format(speechRate)}x", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Slider(value = speechRate, onValueChange = { speechRate = it }, valueRange = 0.6f..1.6f)
                Text("Pitch: ${"%.1f".format(speechPitch)}x", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Slider(value = speechPitch, onValueChange = { speechPitch = it }, valueRange = 0.7f..1.4f)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryGoldButton(
                        text = "Preview Audio",
                        icon = Icons.Outlined.PlayArrow,
                        onClick = {
                            val tts = ttsHolder.value
                            if (tts == null) {
                                speechStatus = "TTS engine initializing — please tap again."
                            } else {
                                tts.language = Locale.forLanguageTag(language.localeTag)
                                tts.setSpeechRate(speechRate)
                                tts.setPitch(speechPitch)
                                tts.speak(voiceoverText, TextToSpeech.QUEUE_FLUSH, null, "sawan_tts")
                                speechStatus = "Playing on-device voiceover (${language.label})"
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("voice_preview_tts_button")
                    )
                    OutlinedButton(
                        onClick = {
                            ttsHolder.value?.stop()
                            speechStatus = "Audio stopped"
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Outlined.Stop, contentDescription = "Stop audio")
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        if (isListening) {
                            recognizer?.stopListening()
                            isListening = false
                            speechStatus = "Stopped listening"
                        } else {
                            val granted = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) startDictation()
                            else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("voice_mic_dictate_button"),
                    border = BorderStroke(1.dp, if (isListening) CoralError else PurpleNeon)
                ) {
                    Icon(Icons.Outlined.Mic, contentDescription = null, tint = if (isListening) CoralError else PurpleNeon)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (isListening) "Stop Listening" else "Speak to Create Caption (Mic)",
                        color = if (isListening) CoralError else PurpleNeon
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(speechStatus, style = MaterialTheme.typography.bodySmall, color = BrightGold)
            }
        }

        // Sample Caption Generator + Add Manual Cue
        item {
            StudioCard {
                Text("Subtitle Editor & .SRT Export", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = captionTopic,
                        onValueChange = { captionTopic = it },
                        label = { Text("Topic for sample subtitles") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PurpleNeon,
                            unfocusedBorderColor = OutlineSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    PurpleNeonButton(
                        text = "Draft",
                        icon = Icons.Outlined.AutoAwesome,
                        onClick = { onGenerateSampleCaptions(captionTopic.ifBlank { "Creator Video" }, language) }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newCueText,
                        onValueChange = { newCueText = it },
                        label = { Text("Add caption line") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = OutlineSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    IconButton(onClick = {
                        val start = cues.lastOrNull()?.endSec ?: 0f
                        onAddCue(newCueText, start, start + 4f)
                        newCueText = ""
                    }) {
                        Icon(Icons.Outlined.Add, contentDescription = "Add subtitle cue", tint = BrightGold)
                    }
                }
                Spacer(Modifier.height(8.dp))
                PrimaryGoldButton(
                    text = "Export & Share .SRT Subtitles",
                    icon = Icons.Outlined.Download,
                    enabled = cues.isNotEmpty(),
                    onClick = {
                        scope.launch {
                            val srt = JsonCodec.cuesToSrt(cues)
                            val exp = MediaUtils.saveTextExport(
                                context,
                                "sawan_captions_${System.currentTimeMillis()}.srt",
                                srt
                            )
                            MediaUtils.shareFile(context, exp.file, "text/plain", "Share SRT Subtitles")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        items(cues, key = { it.id }) { cue ->
            StudioCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${JsonCodec.formatSrtTime(cue.startSec)} → ${JsonCodec.formatSrtTime(cue.endSec)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                    IconButton(onClick = { onDeleteCue(cue.id) }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete subtitle", tint = CoralError)
                    }
                }
                OutlinedTextField(
                    value = cue.text,
                    onValueChange = { onUpdateCue(cue.id, it) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurpleNeon,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }
        }
    }
}
