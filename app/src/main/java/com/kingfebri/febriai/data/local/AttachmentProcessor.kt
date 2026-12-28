package com.kingfebri.febriai.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import com.kingfebri.febriai.data.model.ChatAttachment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

class AttachmentProcessor(private val context: Context) {

    companion object {
        private const val ATTACHMENTS_DIR = "attachments"
        private const val MAX_IMAGE_DIMENSION_PX = 1280
        private const val TARGET_MAX_IMAGE_BYTES = 450 * 1024 // ~450 KB
        private const val INITIAL_JPEG_QUALITY = 82
        private const val MIN_JPEG_QUALITY = 42
        private const val JPEG_QUALITY_STEP = 10
        private const val MAX_DOCUMENT_BYTES = 4 * 1024 * 1024L // 4 MB
        private const val MAX_TEXT_CHARS = 60_000

        fun formatFileSize(bytes: Long): String {
            return when {
                bytes < 1024 -> "$bytes B"
                bytes < 1024 * 1024 -> "${bytes / 1024} KB"
                else -> String.format(Locale.getDefault(), "%.1f MB", bytes / (1024.0 * 1024.0))
            }
        }

        fun loadBitmapFromAttachment(attachment: ChatAttachment): Bitmap? {
            if (!attachment.isImage) return null
            return try {
                val path = attachment.localPath
                if (!path.isNullOrBlank()) {
                    val file = File(path)
                    if (file.exists()) {
                        return BitmapFactory.decodeFile(file.absolutePath)
                    }
                }
                val base64 = attachment.base64Data
                if (!base64.isNullOrBlank()) {
                    val bytes = Base64.decode(base64, Base64.DEFAULT)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                } else {
                    null
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    suspend fun processUri(uri: Uri): Result<ChatAttachment> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val displayName = resolveDisplayName(uri)
            val mimeType = resolveMimeType(uri, displayName)
            val isImage = mimeType.startsWith("image/")

            if (isImage) {
                processImage(uri, displayName)
            } else {
                processDocument(uri, displayName, mimeType)
            }
        }
    }

    fun deleteLocalFile(path: String?) {
        if (path.isNullOrBlank()) return
        try {
            val file = File(path)
            if (file.exists()) file.delete()
        } catch (_: Exception) {
        }
    }

    fun clearAllAttachmentFiles() {
        try {
            val dir = File(context.filesDir, ATTACHMENTS_DIR)
            if (dir.exists()) {
                dir.listFiles()?.forEach { it.delete() }
            }
        } catch (_: Exception) {
        }
    }

    private fun processImage(uri: Uri, displayName: String): ChatAttachment {
        val resolver = context.contentResolver

        // Baca dimensi terlebih dahulu agar hemat memori pada foto resolusi tinggi
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        } ?: throw IllegalStateException("Tidak dapat membuka gambar yang dipilih.")

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw IllegalStateException("Format gambar tidak didukung atau file rusak.")
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(
                width = bounds.outWidth,
                height = bounds.outHeight,
                maxDimension = MAX_IMAGE_DIMENSION_PX
            )
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        val sampledBitmap = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: throw IllegalStateException("Gagal membaca gambar yang dipilih.")

        val resizedBitmap = scaleDownIfNeeded(sampledBitmap, MAX_IMAGE_DIMENSION_PX)
        if (resizedBitmap !== sampledBitmap) {
            sampledBitmap.recycle()
        }

        val compressedBytes = compressToJpeg(resizedBitmap)
        resizedBitmap.recycle()

        val id = UUID.randomUUID().toString()
        val previewDir = File(context.filesDir, ATTACHMENTS_DIR).apply { mkdirs() }
        val previewFile = File(previewDir, "$id.jpg")
        previewFile.writeBytes(compressedBytes)

        val base64 = Base64.encodeToString(compressedBytes, Base64.NO_WRAP)
        return ChatAttachment(
            id = id,
            displayName = displayName,
            mimeType = "image/jpeg",
            isImage = true,
            sizeBytes = compressedBytes.size.toLong(),
            localPath = previewFile.absolutePath,
            base64Data = base64
        )
    }

    private fun processDocument(uri: Uri, displayName: String, mimeType: String): ChatAttachment {
        val resolver = context.contentResolver
        val reportedSize = resolveFileSize(uri)
        if (reportedSize != null && reportedSize > MAX_DOCUMENT_BYTES) {
            throw IllegalStateException(
                "Ukuran file terlalu besar (${formatFileSize(reportedSize)}). Maksimal 4 MB."
            )
        }

        val bytes = resolver.openInputStream(uri)?.use { input ->
            readBytesWithLimit(input, MAX_DOCUMENT_BYTES)
        } ?: throw IllegalStateException("Tidak dapat membuka file yang dipilih.")

        if (bytes.isEmpty()) {
            throw IllegalStateException("File kosong dan tidak dapat dilampirkan.")
        }

        val isTextLike = isTextMimeType(mimeType, displayName)
        return if (isTextLike) {
            val decodedText = bytes.toString(Charsets.UTF_8).trim()
            val trimmedText = if (decodedText.length > MAX_TEXT_CHARS) {
                decodedText.take(MAX_TEXT_CHARS) + "\n\n[...isi file dipotong agar pengiriman tetap cepat...]"
            } else {
                decodedText
            }
            ChatAttachment(
                displayName = displayName,
                mimeType = mimeType,
                isImage = false,
                sizeBytes = bytes.size.toLong(),
                textContent = trimmedText
            )
        } else {
            val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            ChatAttachment(
                displayName = displayName,
                mimeType = mimeType,
                isImage = false,
                sizeBytes = bytes.size.toLong(),
                base64Data = base64
            )
        }
    }

    private fun compressToJpeg(bitmap: Bitmap): ByteArray {
        val output = ByteArrayOutputStream()
        var quality = INITIAL_JPEG_QUALITY
        do {
            output.reset()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)
            quality -= JPEG_QUALITY_STEP
        } while (output.size() > TARGET_MAX_IMAGE_BYTES && quality >= MIN_JPEG_QUALITY)
        return output.toByteArray()
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDimension: Int): Int {
        var sampleSize = 1
        val largest = max(width, height)
        while ((largest / sampleSize) > maxDimension * 2) {
            sampleSize *= 2
        }
        return sampleSize
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val largest = max(width, height)
        if (largest <= maxDimension) return bitmap

        val ratio = maxDimension.toFloat() / largest.toFloat()
        val newWidth = (width * ratio).roundToInt().coerceAtLeast(1)
        val newHeight = (height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    private fun readBytesWithLimit(input: java.io.InputStream, maxBytes: Long): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read == -1) break
            total += read
            if (total > maxBytes) {
                throw IllegalStateException("Ukuran file melebihi batas maksimal 4 MB.")
            }
            output.write(buffer, 0, read)
        }
        return output.toByteArray()
    }

    private fun resolveDisplayName(uri: Uri): String {
        val cursor = context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )
        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) {
                    val name = it.getString(index)?.trim()
                    if (!name.isNullOrBlank()) return name
                }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { "lampiran" } ?: "lampiran"
    }

    private fun resolveFileSize(uri: Uri): Long? {
        val cursor = context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.SIZE),
            null,
            null,
            null
        )
        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(OpenableColumns.SIZE)
                if (index >= 0 && !it.isNull(index)) {
                    return it.getLong(index)
                }
            }
        }
        return null
    }

    private fun resolveMimeType(uri: Uri, displayName: String): String {
        val fromResolver = context.contentResolver.getType(uri)?.trim()
        if (!fromResolver.isNullOrBlank()) return fromResolver

        val ext = displayName.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return when (ext) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "gif" -> "image/gif"
            "pdf" -> "application/pdf"
            "txt", "md", "log" -> "text/plain"
            "csv" -> "text/csv"
            "json" -> "application/json"
            "xml" -> "application/xml"
            else -> "application/octet-stream"
        }
    }

    private fun isTextMimeType(mimeType: String, displayName: String): Boolean {
        val lowerMime = mimeType.lowercase(Locale.ROOT)
        val ext = displayName.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return lowerMime.startsWith("text/") ||
            lowerMime == "application/json" ||
            lowerMime == "application/xml" ||
            ext in setOf("txt", "md", "csv", "json", "xml", "kt", "java", "py", "js", "ts", "html", "css", "log")
    }
}
