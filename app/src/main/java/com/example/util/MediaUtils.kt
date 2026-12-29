package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.example.R
import com.example.model.DEFAULT_THUMB_BACKGROUNDS
import com.example.model.ThumbnailTextLayer
import com.example.model.VideoAspect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer

data class PickedMediaInfo(
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val durationMs: Long
)

data class ExportResult(
    val file: File,
    val contentUri: Uri,
    val label: String,
    val sizeBytes: Long
)

object MediaUtils {
    private val ALLOWED_EXPORT_MIME = setOf("image/png", "image/jpeg", "video/mp4", "text/plain")

    fun queryMediaInfo(context: Context, uri: Uri): PickedMediaInfo {
        var name = "Media_${System.currentTimeMillis()}"
        var size = 0L
        val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null, null, null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) name = cursor.getString(nameIdx) ?: name
                    if (sizeIdx >= 0) size = cursor.getLong(sizeIdx)
                }
            }
        }
        var duration = 0L
        if (mime.startsWith("video/") || mime.startsWith("audio/")) {
            runCatching {
                val mmr = MediaMetadataRetriever()
                mmr.setDataSource(context, uri)
                duration = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 0L
                mmr.release()
            }
        }
        return PickedMediaInfo(name, mime, size, duration)
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return if (mb >= 1.0) "%.1f MB".format(mb) else "%.0f KB".format(kb)
    }

    fun formatMs(ms: Long): String {
        val totalSec = (ms.coerceAtLeast(0L) / 1000L)
        val min = totalSec / 60L
        val sec = totalSec % 60L
        return "%02d:%02d".format(min, sec)
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun shareText(context: Context, subject: String, body: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        context.startActivity(Intent.createChooser(intent, "Share via"))
    }

    fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val safeMime = if (mimeType in ALLOWED_EXPORT_MIME) mimeType else "application/octet-stream"
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = safeMime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    suspend fun saveTextExport(
        context: Context,
        fileName: String,
        content: String
    ): ExportResult = withContext(Dispatchers.IO) {
        val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, safeName)
        file.writeText(content)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        ExportResult(file, uri, safeName, file.length())
    }

    suspend fun exportThumbnail(
        context: Context,
        designName: String,
        aspect: VideoAspect,
        backgroundId: String,
        subjectPhotoUri: String,
        subjectOffsetX: Float,
        subjectOffsetY: Float,
        subjectScale: Float,
        layers: List<ThumbnailTextLayer>,
        asJpg: Boolean
    ): Result<ExportResult> = withContext(Dispatchers.IO) {
        runCatching {
            val (width, height) = when (aspect) {
                VideoAspect.LANDSCAPE_16_9 -> 1280 to 720
                VideoAspect.PORTRAIT_9_16 -> 1080 to 1920
                VideoAspect.SQUARE_1_1 -> 1080 to 1080
            }
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            // 1. Background
            val bg = DEFAULT_THUMB_BACKGROUNDS.firstOrNull { it.id == backgroundId }
                ?: DEFAULT_THUMB_BACKGROUNDS.first()
            val bgRes = when (bg.id) {
                "neon_stage" -> R.drawable.img_thumb_neon
                "royal_gold" -> R.drawable.img_thumb_gold
                else -> 0
            }
            if (bgRes != 0) {
                val decoded = BitmapFactory.decodeResource(context.resources, bgRes)
                if (decoded != null) {
                    val srcRect = centerCropRect(decoded.width, decoded.height, width, height)
                    canvas.drawBitmap(decoded, srcRect, RectF(0f, 0f, width.toFloat(), height.toFloat()), null)
                    decoded.recycle()
                }
            } else {
                val gradPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, width.toFloat(), height.toFloat(),
                        bg.startHex.toInt(), bg.endHex.toInt(),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), gradPaint)
            }

            // 2. Uploaded subject photo (preserves identity & aspect ratio)
            if (subjectPhotoUri.isNotBlank()) {
                runCatching {
                    val uri = Uri.parse(subjectPhotoUri)
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        val subject = BitmapFactory.decodeStream(stream)
                        if (subject != null) {
                            val baseSize = minOf(width, height) * 0.62f * subjectScale.coerceIn(0.4f, 2.2f)
                            val ratio = subject.width.toFloat() / subject.height.coerceAtLeast(1).toFloat()
                            val drawW = if (ratio >= 1f) baseSize else baseSize * ratio
                            val drawH = if (ratio >= 1f) baseSize / ratio else baseSize
                            val cx = subjectOffsetX * width
                            val cy = subjectOffsetY * height
                            val dst = RectF(cx - drawW / 2f, cy - drawH / 2f, cx + drawW / 2f, cy + drawH / 2f)
                            val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                            canvas.drawBitmap(subject, null, dst, imgPaint)
                            subject.recycle()
                        }
                    }
                }
            }

            // Subtle dark cinematic bottom gradient so Hindi/Bhojpuri/English text pops clearly
            val vignette = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, height * 0.5f, 0f, height.toFloat(),
                    0x00000000, 0x9909090F.toInt(),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, height * 0.5f, width.toFloat(), height.toFloat(), vignette)

            // 3. Text layers with optional 3D extrusion, stroke & glow
            val baseTextPx = minOf(width, height) * 0.11f
            layers.forEach { layer ->
                if (layer.text.isBlank()) return@forEach
                val sizePx = baseTextPx * layer.scale.coerceIn(0.45f, 2.5f)
                val x = layer.xFraction * width
                val y = layer.yFraction * height
                val tf = if (layer.isBold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT

                val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = sizePx
                    typeface = tf
                    textAlign = Paint.Align.CENTER
                    color = layer.colorHex.toInt()
                }
                if (layer.enableGlow) {
                    fillPaint.setShadowLayer(sizePx * 0.25f, 0f, 0f, layer.glowHex.toInt())
                }
                val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = sizePx
                    typeface = tf
                    textAlign = Paint.Align.CENTER
                    style = Paint.Style.STROKE
                    strokeWidth = (sizePx * 0.12f).coerceAtLeast(3f)
                    strokeJoin = Paint.Join.ROUND
                    color = layer.strokeHex.toInt()
                }

                val lines = layer.text.split("\n")
                val lineHeight = sizePx * 1.15f
                val startY = y - ((lines.size - 1) * lineHeight) / 2f

                lines.forEachIndexed { idx, line ->
                    val ly = startY + idx * lineHeight
                    if (layer.enable3D) {
                        val depthPaint = Paint(fillPaint).apply {
                            clearShadowLayer()
                            color = 0xCC09090F.toInt()
                        }
                        for (step in 5 downTo 1) {
                            canvas.drawText(line, x + step * 2.5f, ly + step * 2.5f, depthPaint)
                        }
                    }
                    canvas.drawText(line, x, ly, strokePaint)
                    canvas.drawText(line, x, ly, fillPaint)
                }
            }

            // 4. Watermark tag (subtle)
            val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = minOf(width, height) * 0.025f
                color = 0x99FFD166.toInt()
                typeface = Typeface.DEFAULT_BOLD
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText("SAWAN AI STUDIO", width - 24f, height - 24f, tagPaint)

            val ext = if (asJpg) "jpg" else "png"
            val mime = if (asJpg) "image/jpeg" else "image/png"
            val format = if (asJpg) Bitmap.CompressFormat.JPEG else Bitmap.CompressFormat.PNG
            val quality = if (asJpg) 92 else 100
            val safeName = designName.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "sawan_thumb" }
            val fileName = "${safeName}_${System.currentTimeMillis()}.$ext"

            // Cache copy for FileProvider sharing
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val cacheFile = File(exportDir, fileName)
            FileOutputStream(cacheFile).use { out -> bitmap.compress(format, quality, out) }

            // Scoped MediaStore gallery save (zero broad storage permissions needed on API 29+)
            var savedUri: Uri = FileProvider.getUriForFile(
                context, "${context.packageName}.fileprovider", cacheFile
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, mime)
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/SawanAIStudio")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val itemUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (itemUri != null) {
                    resolver.openOutputStream(itemUri)?.use { out ->
                        bitmap.compress(format, quality, out)
                    }
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(itemUri, values, null, null)
                    savedUri = itemUri
                }
            }

            bitmap.recycle()
            ExportResult(cacheFile, savedUri, fileName, cacheFile.length())
        }
    }

    private fun centerCropRect(srcW: Int, srcH: Int, dstW: Int, dstH: Int): android.graphics.Rect {
        val srcRatio = srcW.toFloat() / srcH.toFloat()
        val dstRatio = dstW.toFloat() / dstH.toFloat()
        return if (srcRatio > dstRatio) {
            val cropW = (srcH * dstRatio).toInt()
            val left = (srcW - cropW) / 2
            android.graphics.Rect(left, 0, left + cropW, srcH)
        } else {
            val cropH = (srcW / dstRatio).toInt()
            val top = (srcH - cropH) / 2
            android.graphics.Rect(0, top, srcW, top + cropH)
        }
    }

    /**
     * Real local lossless MP4 trimmer using Android MediaExtractor + MediaMuxer.
     * Processes strictly on-device — never uploads private videos.
     */
    suspend fun trimLocalMp4(
        context: Context,
        sourceUri: Uri,
        startMs: Long,
        endMs: Long,
        outputBaseName: String,
        onProgress: (Float) -> Unit
    ): Result<ExportResult> = withContext(Dispatchers.IO) {
        runCatching {
            val safeName = outputBaseName.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "sawan_edit" }
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val outFile = File(exportDir, "${safeName}_${System.currentTimeMillis()}.mp4")

            val extractor = MediaExtractor()
            var muxer: MediaMuxer? = null
            try {
                extractor.setDataSource(context, sourceUri, null)
                muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

                val trackMap = HashMap<Int, Int>()
                var maxBufferSize = 256 * 1024
                for (i in 0 until extractor.trackCount) {
                    val format = extractor.getTrackFormat(i)
                    val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
                    if (mime.startsWith("video/") || mime.startsWith("audio/")) {
                        extractor.selectTrack(i)
                        val dstTrack = muxer.addTrack(format)
                        trackMap[i] = dstTrack
                        if (format.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                            maxBufferSize = maxOf(maxBufferSize, format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE))
                        }
                    }
                }
                check(trackMap.isNotEmpty()) { "No supported audio/video tracks found in this clip." }

                muxer.start()
                val startUs = startMs.coerceAtLeast(0L) * 1000L
                val endUs = endMs.coerceAtLeast(startMs + 200L) * 1000L
                val spanUs = (endUs - startUs).coerceAtLeast(1L)
                extractor.seekTo(startUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)

                val buffer = ByteBuffer.allocate(maxBufferSize)
                val bufferInfo = MediaCodec.BufferInfo()
                var baseTimeUs = -1L

                while (true) {
                    bufferInfo.offset = 0
                    bufferInfo.size = extractor.readSampleData(buffer, 0)
                    if (bufferInfo.size < 0) break

                    val sampleTimeUs = extractor.sampleTime
                    if (sampleTimeUs > endUs) break
                    if (sampleTimeUs >= startUs) {
                        if (baseTimeUs < 0L) baseTimeUs = sampleTimeUs
                        bufferInfo.presentationTimeUs = (sampleTimeUs - baseTimeUs).coerceAtLeast(0L)
                        bufferInfo.flags = extractor.sampleFlags
                        val dstTrack = trackMap[extractor.sampleTrackIndex]
                        if (dstTrack != null) {
                            muxer.writeSampleData(dstTrack, buffer, bufferInfo)
                        }
                        val pct = ((sampleTimeUs - startUs).toFloat() / spanUs.toFloat()).coerceIn(0f, 1f)
                        onProgress(pct)
                    }
                    if (!extractor.advance()) break
                }

                muxer.stop()
                onProgress(1f)
            } finally {
                runCatching { muxer?.release() }
                runCatching { extractor.release() }
            }

            // Copy to scoped Movies/SawanAIStudio gallery on API 29+
            var sharedUri: Uri = FileProvider.getUriForFile(
                context, "${context.packageName}.fileprovider", outFile
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, outFile.name)
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/SawanAIStudio")
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val itemUri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                if (itemUri != null) {
                    resolver.openOutputStream(itemUri)?.use { out ->
                        outFile.inputStream().use { inp -> inp.copyTo(out) }
                    }
                    values.clear()
                    values.put(MediaStore.Video.Media.IS_PENDING, 0)
                    resolver.update(itemUri, values, null, null)
                    sharedUri = itemUri
                }
            }
            ExportResult(outFile, sharedUri, outFile.name, outFile.length())
        }
    }
}
