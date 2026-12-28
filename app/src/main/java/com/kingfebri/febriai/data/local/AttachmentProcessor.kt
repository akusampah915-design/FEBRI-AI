package com.kingfebri.febriai.data.local

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.util.Base64
import com.kingfebri.febriai.data.model.ChatAttachment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileNotFoundException
import java.io.InputStream
import java.nio.ByteBuffer
import java.util.Locale
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

class AttachmentProcessor(private val context: Context) {

    companion object {
        private const val ATTACHMENTS_DIR = "attachments"
        private const val MAX_IMAGE_DIMENSION_PX = 1280
        private const val TARGET_MAX_IMAGE_BYTES = 450 * 1024 // ~450 KB
        private const val MAX_RAW_IMAGE_BYTES = 20 * 1024 * 1024L // 20 MB sebelum kompresi
        private const val INITIAL_JPEG_QUALITY = 82
        private const val MIN_JPEG_QUALITY = 40
        private const val JPEG_QUALITY_STEP = 10
        private const val MAX_DOCUMENT_BYTES = 4 * 1024 * 1024L // 4 MB
        private const val MAX_TEXT_CHARS = 60_000

        private val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "heif")
        private val TEXT_EXTENSIONS = setOf(
            "txt", "md", "csv", "json", "xml", "kt", "java", "py", "js", "ts", "html", "css", "log"
        )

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
        try {
            // Simpan izin baca bila provider mendukung (mis. OpenDocument)
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Wajar untuk URI sementara dari pemilih foto/galeri
            }

            val displayName = resolveDisplayName(uri)
            val mimeType = resolveMimeType(uri, displayName)
            val ext = displayName.substringAfterLast('.', "").lowercase(Locale.ROOT)
            val isImage = mimeType.startsWith("image/", ignoreCase = true) || ext in IMAGE_EXTENSIONS

            val attachment = if (isImage) {
                processImage(uri, displayName, mimeType)
            } else {
                processDocument(uri, displayName, mimeType)
            }
            Result.success(attachment)
        } catch (e: SecurityException) {
            Result.failure(
                IllegalStateException(
                    "Izin akses file ditolak atau sudah kedaluwarsa. Pilih ulang foto/file dari perangkat.",
                    e
                )
            )
        } catch (e: FileNotFoundException) {
            Result.failure(
                IllegalStateException(
                    "File tidak ditemukan atau belum terunduh di perangkat. Pastikan file tersedia lalu coba lagi.",
                    e
                )
            )
        } catch (e: OutOfMemoryError) {
            Result.failure(
                IllegalStateException(
                    "Ukuran gambar terlalu besar untuk diproses. Coba pilih gambar yang lebih kecil.",
                    e
                )
            )
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    e.message?.takeIf { it.isNotBlank() }
                        ?: "Gagal membuka lampiran. Coba pilih foto atau file lain.",
                    e
                )
            )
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

    /**
     * Membaca stream URI satu kali ke memori agar aman dari kehilangan izin URI sementara
     * atau provider yang menolak openInputStream() lebih dari sekali.
     */
    private fun processImage(uri: Uri, displayName: String, originalMimeType: String): ChatAttachment {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { input ->
            readBytesWithLimit(
                input = input,
                maxBytes = MAX_RAW_IMAGE_BYTES,
                limitMessage = "Ukuran foto terlalu besar (maksimal 20 MB sebelum kompresi)."
            )
        } ?: throw IllegalStateException("Tidak dapat membuka gambar yang dipilih.")

        if (rawBytes.isEmpty()) {
            throw IllegalStateException("File gambar kosong atau belum selesai diunduh.")
        }

        val bitmap = decodeBitmapSafely(rawBytes)
            ?: throw IllegalStateException(
                "Format gambar ($originalMimeType) tidak dapat dibaca. Coba pilih foto JPG, PNG, atau WebP."
            )

        val resizedBitmap = scaleDownIfNeeded(bitmap, MAX_IMAGE_DIMENSION_PX)
        if (resizedBitmap !== bitmap) {
            bitmap.recycle()
        }

        val compressedBytes = compressToJpeg(resizedBitmap)
        resizedBitmap.recycle()

        if (compressedBytes.isEmpty()) {
            throw IllegalStateException("Gagal mengompres gambar yang dipilih.")
        }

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

    private fun decodeBitmapSafely(rawBytes: ByteArray): Bitmap? {
        // Jalur utama: BitmapFactory dari ByteArray dengan downsampling hemat memori
        val fromFactory = try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
            if (bounds.outWidth > 0 && bounds.outHeight > 0) {
                val options = BitmapFactory.Options().apply {
                    inSampleSize = calculateInSampleSize(
                        width = bounds.outWidth,
                        height = bounds.outHeight,
                        maxDimension = MAX_IMAGE_DIMENSION_PX
                    )
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, options)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }

        if (fromFactory != null) return fromFactory

        // Fallback Android 9+ (API 28+) untuk HEIC/HEIF/AVIF & rotasi EXIF otomatis
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return try {
                val source = ImageDecoder.createSource(ByteBuffer.wrap(rawBytes))
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val largest = max(info.size.width, info.size.height)
                    if (largest > MAX_IMAGE_DIMENSION_PX) {
                        val ratio = MAX_IMAGE_DIMENSION_PX.toFloat() / largest.toFloat()
                        val targetW = (info.size.width * ratio).roundToInt().coerceAtLeast(1)
                        val targetH = (info.size.height * ratio).roundToInt().coerceAtLeast(1)
                        decoder.setTargetSize(targetW, targetH)
                    }
                }
            } catch (_: Exception) {
                null
            }
        }

        return null
    }

    private fun processDocument(uri: Uri, displayName: String, mimeType: String): ChatAttachment {
        val reportedSize = resolveFileSize(uri)
        if (reportedSize != null && reportedSize > MAX_DOCUMENT_BYTES) {
            throw IllegalStateException(
                "Ukuran file terlalu besar (${formatFileSize(reportedSize)}). Maksimal 4 MB."
            )
        }

        val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
            readBytesWithLimit(
                input = input,
                maxBytes = MAX_DOCUMENT_BYTES,
                limitMessage = "Ukuran file melebihi batas maksimal 4 MB."
            )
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

    private fun readBytesWithLimit(
        input: InputStream,
        maxBytes: Long,
        limitMessage: String
    ): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(16 * 1024)
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read == -1) break
            total += read
            if (total > maxBytes) {
                throw IllegalStateException(limitMessage)
            }
            output.write(buffer, 0, read)
        }
        return output.toByteArray()
    }

    private fun resolveDisplayName(uri: Uri): String {
        try {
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
                    if (index >= 0 && !it.isNull(index)) {
                        val name = it.getString(index)?.trim()
                        if (!name.isNullOrBlank()) return name
                    }
                }
            }
        } catch (_: Exception) {
        }
        return uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { "lampiran" } ?: "lampiran"
    }

    private fun resolveFileSize(uri: Uri): Long? {
        return try {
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
            null
        } catch (_: Exception) {
            null
        }
    }

    private fun resolveMimeType(uri: Uri, displayName: String): String {
        val fromResolver = try {
            context.contentResolver.getType(uri)?.trim()
        } catch (_: Exception) {
            null
        }
        if (!fromResolver.isNullOrBlank() && fromResolver != "*/*") return fromResolver

        val ext = displayName.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return when (ext) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "gif" -> "image/gif"
            "bmp" -> "image/bmp"
            "heic" -> "image/heic"
            "heif" -> "image/heif"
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
            ext in TEXT_EXTENSIONS
    }
}
