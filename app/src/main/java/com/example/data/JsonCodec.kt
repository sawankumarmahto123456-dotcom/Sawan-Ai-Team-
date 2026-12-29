package com.example.data

import com.example.model.EditorTransition
import com.example.model.SubtitleCue
import com.example.model.ThumbnailTextLayer
import com.example.model.VideoClipItem
import org.json.JSONArray
import org.json.JSONObject

object JsonCodec {
    fun encodeTextLayers(layers: List<ThumbnailTextLayer>): String {
        val arr = JSONArray()
        layers.forEach { layer ->
            arr.put(JSONObject().apply {
                put("id", layer.id)
                put("text", layer.text)
                put("x", layer.xFraction.toDouble())
                put("y", layer.yFraction.toDouble())
                put("scale", layer.scale.toDouble())
                put("colorHex", layer.colorHex)
                put("strokeHex", layer.strokeHex)
                put("glowHex", layer.glowHex)
                put("enable3D", layer.enable3D)
                put("enableGlow", layer.enableGlow)
                put("isBold", layer.isBold)
            })
        }
        return arr.toString()
    }

    fun decodeTextLayers(json: String): List<ThumbnailTextLayer> {
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                ThumbnailTextLayer(
                    id = obj.optString("id", "layer_$i"),
                    text = obj.optString("text", "TITLE"),
                    xFraction = obj.optDouble("x", 0.5).toFloat(),
                    yFraction = obj.optDouble("y", 0.45).toFloat(),
                    scale = obj.optDouble("scale", 1.0).toFloat(),
                    colorHex = obj.optLong("colorHex", 0xFFFFD166),
                    strokeHex = obj.optLong("strokeHex", 0xFF09090F),
                    glowHex = obj.optLong("glowHex", 0xFFB366FF),
                    enable3D = obj.optBoolean("enable3D", true),
                    enableGlow = obj.optBoolean("enableGlow", true),
                    isBold = obj.optBoolean("isBold", true)
                )
            }
        }.getOrDefault(emptyList())
    }

    fun encodeClips(clips: List<VideoClipItem>): String {
        val arr = JSONArray()
        clips.forEach { clip ->
            arr.put(JSONObject().apply {
                put("id", clip.id)
                put("uri", clip.uriString)
                put("title", clip.title)
                put("durationMs", clip.durationMs)
                put("trimStartMs", clip.trimStartMs)
                put("trimEndMs", clip.trimEndMs)
                put("speed", clip.speed.toDouble())
                put("volume", clip.volume.toDouble())
            })
        }
        return arr.toString()
    }

    fun decodeClips(json: String): List<VideoClipItem> {
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                val dur = obj.optLong("durationMs", 0L)
                VideoClipItem(
                    id = obj.optString("id", "clip_$i"),
                    uriString = obj.optString("uri", ""),
                    title = obj.optString("title", "Clip ${i + 1}"),
                    durationMs = dur,
                    trimStartMs = obj.optLong("trimStartMs", 0L),
                    trimEndMs = obj.optLong("trimEndMs", dur),
                    speed = obj.optDouble("speed", 1.0).toFloat(),
                    volume = obj.optDouble("volume", 1.0).toFloat()
                )
            }
        }.getOrDefault(emptyList())
    }

    fun formatSrtTime(seconds: Float): String {
        val totalMs = (seconds.coerceAtLeast(0f) * 1000f).toLong()
        val hrs = totalMs / 3_600_000L
        val mins = (totalMs % 3_600_000L) / 60_000L
        val secs = (totalMs % 60_000L) / 1000L
        val ms = totalMs % 1000L
        return "%02d:%02d:%02d,%03d".format(hrs, mins, secs, ms)
    }

    fun cuesToSrt(cues: List<SubtitleCue>): String {
        return cues.mapIndexed { idx, cue ->
            "${idx + 1}\n${formatSrtTime(cue.startSec)} --> ${formatSrtTime(cue.endSec)}\n${cue.text}"
        }.joinToString("\n\n")
    }

    fun parseTransition(name: String): EditorTransition =
        EditorTransition.entries.firstOrNull { it.name == name } ?: EditorTransition.NONE
}
