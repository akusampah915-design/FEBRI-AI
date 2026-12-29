package com.kingfebri.febriai.data.remote

import android.util.Base64
import com.kingfebri.febriai.BuildConfig
import com.kingfebri.febriai.data.model.ChatAttachment
import com.kingfebri.febriai.data.model.ChatMessage
import com.kingfebri.febriai.data.model.Sender
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

class ChatApiException(message: String, cause: Throwable? = null) : Exception(message, cause)

class GeminiApiClient(
    private val apiKey: String = BuildConfig.GEMINI_API_KEY,
    private val model: String = BuildConfig.GEMINI_MODEL,
    private val httpClient: OkHttpClient = defaultOkHttpClient()
) {
    companion object {
        private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
        private const val DEFAULT_MODEL = "gemini-3.5-flash-lite"
        private const val PLACEHOLDER_KEY = "YOUR_GEMINI_API_KEY_HERE"
        private const val MAX_HISTORY_MESSAGES = 12
        private const val MAX_RETRIES = 2
        private const val INITIAL_RETRY_DELAY_MS = 700L

        private val RETRYABLE_HTTP_CODES = setOf(429, 500, 502, 503, 504)
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        private const val SYSTEM_INSTRUCTION =
            "Kamu adalah KING FEBRI, asisten chat AI berbahasa Indonesia yang ramah, jelas, dan ringkas. " +
                "Jawab langsung ke inti tanpa bertele-tele, kecuali pengguna meminta penjelasan detail. " +
                "Gunakan paragraf pendek, poin daftar, atau blok kode markdown bila perlu. " +
                "Jangan menyebut nama model atau layanan pihak ketiga; perkenalkan dirimu selalu sebagai KING FEBRI."

        fun defaultOkHttpClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(20, TimeUnit.SECONDS)
                .callTimeout(75, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build()
        }
    }

    suspend fun generateReply(
        history: List<ChatMessage>,
        newUserMessage: String,
        attachment: ChatAttachment? = null,
        personaInstruction: String? = null
    ): String = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty() || cleanKey.equals(PLACEHOLDER_KEY, ignoreCase = true)) {
            throw ChatApiException(
                "Kunci API layanan belum diatur. Lengkapi konfigurasi pada file local.properties lalu bangun ulang aplikasi."
            )
        }

        val cleanModel = model.trim().ifEmpty { DEFAULT_MODEL }
        val url = "$BASE_URL/$cleanModel:generateContent"
        val payload = buildRequestBody(history, newUserMessage, attachment, personaInstruction)

        val request = Request.Builder()
            .url(url)
            .addHeader("Content-Type", "application/json")
            .addHeader("x-goog-api-key", cleanKey)
            .post(payload.toRequestBody(JSON_MEDIA_TYPE))
            .build()

        executeRequestWithRetry(request)
    }

    private suspend fun executeRequestWithRetry(request: Request): String {
        var lastError: ChatApiException? = null

        for (attempt in 0..MAX_RETRIES) {
            try {
                val reply = httpClient.newCall(request).execute().use { response ->
                    val rawBody = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val mappedError = mapHttpError(response.code, rawBody)
                        if (response.code in RETRYABLE_HTTP_CODES && attempt < MAX_RETRIES) {
                            lastError = mappedError
                            return@use null
                        }
                        throw mappedError
                    }
                    parseReplyText(rawBody)
                }

                if (reply != null) {
                    return reply
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ChatApiException) {
                throw e
            } catch (e: UnknownHostException) {
                throw ChatApiException(
                    "Tidak ada koneksi internet. Periksa Wi-Fi atau data seluler kamu lalu coba lagi.",
                    e
                )
            } catch (e: SocketTimeoutException) {
                val timeoutError = ChatApiException(
                    "Koneksi melebihi batas waktu. Coba kirim ulang pesan kamu.",
                    e
                )
                if (attempt == MAX_RETRIES) throw timeoutError
                lastError = timeoutError
            } catch (e: IOException) {
                val ioError = ChatApiException(
                    "Gagal terhubung ke server KING FEBRI. Pastikan koneksi internet stabil lalu coba lagi.",
                    e
                )
                if (attempt == MAX_RETRIES) throw ioError
                lastError = ioError
            } catch (e: Exception) {
                throw ChatApiException(
                    "Terjadi kendala saat memproses balasan. Silakan coba lagi sebentar.",
                    e
                )
            }

            // Jeda bertahap singkat sebelum mencoba ulang error sementara
            val waitMs = INITIAL_RETRY_DELAY_MS * (attempt + 1)
            delay(waitMs)
        }

        throw lastError ?: ChatApiException(
            "Server KING FEBRI sedang sibuk. Silakan coba lagi dalam beberapa saat."
        )
    }

    private fun buildRequestBody(
        history: List<ChatMessage>,
        newUserMessage: String,
        currentAttachment: ChatAttachment?,
        personaInstruction: String?
    ): String {
        val recentMessages = history
            .filter { !it.isError && (it.text.isNotBlank() || it.attachment != null) }
            .takeLast(MAX_HISTORY_MESSAGES)

        // Pisahkan giliran terakhir dari riwayat jika sudah berisi pesan pengguna yang sama
        val lastMessage = recentMessages.lastOrNull()
        val historyWithoutCurrent = if (
            lastMessage != null &&
            lastMessage.sender == Sender.USER &&
            lastMessage.text == newUserMessage &&
            (currentAttachment == null || lastMessage.attachment?.id == currentAttachment.id)
        ) {
            recentMessages.dropLast(1)
        } else {
            recentMessages
        }

        val contents = JSONArray()
        var lastRole: String? = null
        val pendingText = StringBuilder()

        fun flushPending() {
            val role = lastRole ?: return
            if (pendingText.isNotEmpty()) {
                contents.put(createContentObject(role, pendingText.toString()))
                pendingText.clear()
            }
        }

        historyWithoutCurrent.forEach { message ->
            val role = when (message.sender) {
                Sender.USER -> "user"
                Sender.AI -> "model"
            }
            val formattedText = buildHistoryMessageText(message)
            if (formattedText.isBlank()) return@forEach

            if (role == lastRole) {
                pendingText.append("\n\n").append(formattedText)
            } else {
                flushPending()
                lastRole = role
                pendingText.append(formattedText)
            }
        }

        // Lampiran biner/teks selalu dikirim pada giliran pengguna terbaru
        val currentParts = buildCurrentTurnParts(newUserMessage, currentAttachment)
        if (lastRole == "user" && currentAttachment == null) {
            pendingText.append("\n\n").append(newUserMessage)
            flushPending()
        } else {
            flushPending()
            contents.put(
                JSONObject()
                    .put("role", "user")
                    .put("parts", currentParts)
            )
        }

        val finalSystemInstruction = if (!personaInstruction.isNullOrBlank()) {
            "$SYSTEM_INSTRUCTION $personaInstruction"
        } else {
            SYSTEM_INSTRUCTION
        }

        val root = JSONObject()
            .put(
                "system_instruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", finalSystemInstruction))
                )
            )
            .put("contents", contents)

        return root.toString()
    }

    private fun buildHistoryMessageText(message: ChatMessage): String {
        val att = message.attachment
        return when {
            att != null && message.text.isNotBlank() ->
                "[Lampiran: ${att.displayName}]\n${message.text}"
            att != null ->
                "[Lampiran: ${att.displayName}]"
            else ->
                message.text
        }
    }

    private fun buildCurrentTurnParts(
        userText: String,
        attachment: ChatAttachment?
    ): JSONArray {
        val parts = JSONArray()

        if (attachment != null) {
            val inlineBase64 = resolveInlineBase64(attachment)
            when {
                !inlineBase64.isNullOrBlank() -> {
                    val inlineData = JSONObject()
                        .put("mime_type", attachment.mimeType)
                        .put("data", inlineBase64)
                    parts.put(JSONObject().put("inline_data", inlineData))
                }
                !attachment.textContent.isNullOrBlank() -> {
                    parts.put(
                        JSONObject().put(
                            "text",
                            "Isi file \"${attachment.displayName}\":\n${attachment.textContent}"
                        )
                    )
                }
            }
        }

        val effectivePrompt = when {
            userText.isNotBlank() -> userText
            attachment?.isImage == true -> "Tolong jelaskan isi gambar ini dengan jelas dan ringkas."
            attachment != null -> "Tolong rangkum dan jelaskan poin utama dari file ini."
            else -> ""
        }

        if (effectivePrompt.isNotBlank()) {
            parts.put(JSONObject().put("text", effectivePrompt))
        }

        return parts
    }

    private fun resolveInlineBase64(attachment: ChatAttachment): String? {
        if (!attachment.base64Data.isNullOrBlank()) return attachment.base64Data
        val path = attachment.localPath ?: return null
        return try {
            val file = File(path)
            if (file.exists() && file.length() > 0L) {
                Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun createContentObject(role: String, text: String): JSONObject {
        return JSONObject()
            .put("role", role)
            .put("parts", JSONArray().put(JSONObject().put("text", text)))
    }

    private fun parseReplyText(rawBody: String): String {
        val json = JSONObject(rawBody)
        val candidates = json.optJSONArray("candidates")

        if (candidates == null || candidates.length() == 0) {
            val blockReason = json.optJSONObject("promptFeedback")?.optString("blockReason").orEmpty()
            if (blockReason.isNotBlank()) {
                throw ChatApiException(
                    "Maaf, pesan ini tidak dapat diproses. Coba ubah kalimat pertanyaanmu."
                )
            }
            throw ChatApiException(
                "KING FEBRI belum menghasilkan balasan untuk pesan tersebut. Coba ajukan pertanyaan lain."
            )
        }

        val content = candidates.optJSONObject(0)?.optJSONObject("content")
        val parts = content?.optJSONArray("parts")
        val builder = StringBuilder()

        if (parts != null) {
            for (i in 0 until parts.length()) {
                val partText = parts.optJSONObject(i)?.optString("text").orEmpty()
                if (partText.isNotEmpty()) {
                    if (builder.isNotEmpty()) builder.append("\n")
                    builder.append(partText)
                }
            }
        }

        val finalText = builder.toString().trim()
        if (finalText.isEmpty()) {
            throw ChatApiException(
                "Balasan yang diterima kosong. Coba kirim ulang pertanyaan kamu."
            )
        }
        return finalText
    }

    private fun mapHttpError(statusCode: Int, rawBody: String): ChatApiException {
        val lowerBody = rawBody.lowercase()

        return when {
            statusCode == 400 && (
                lowerBody.contains("api_key_invalid") ||
                    lowerBody.contains("api key not valid")
                ) -> ChatApiException(
                "Kunci API tidak valid. Periksa kembali konfigurasi di local.properties."
            )

            statusCode == 401 || statusCode == 403 -> ChatApiException(
                "Akses ke layanan AI ditolak. Pastikan kunci API aktif dan memiliki izin yang sesuai."
            )

            statusCode == 404 -> ChatApiException(
                "Layanan model yang dikonfigurasi tidak ditemukan. Periksa pengaturan di local.properties."
            )

            statusCode == 413 -> ChatApiException(
                "Ukuran lampiran terlalu besar untuk dikirim. Coba pilih foto atau file yang lebih kecil."
            )

            statusCode == 429 -> ChatApiException(
                "Batas permintaan atau kuota sedang tercapai. Tunggu beberapa saat lalu coba lagi."
            )

            statusCode in 500..599 -> ChatApiException(
                "Server KING FEBRI sedang sibuk. Silakan coba lagi dalam beberapa saat."
            )

            else -> ChatApiException(
                "Permintaan belum dapat diproses (kode $statusCode). Coba lagi beberapa saat."
            )
        }
    }
}
