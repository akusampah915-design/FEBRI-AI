package com.kingfebri.febriai.data.remote

import com.kingfebri.febriai.BuildConfig
import com.kingfebri.febriai.data.model.ChatMessage
import com.kingfebri.febriai.data.model.Sender
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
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
        private const val PLACEHOLDER_KEY = "YOUR_GEMINI_API_KEY_HERE"
        private const val MAX_HISTORY_MESSAGES = 20

        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        private const val SYSTEM_INSTRUCTION =
            "Kamu adalah KING FEBRI (FEBRI AI), asisten chat AI pribadi yang ramah, cerdas, jelas, ringkas, dan membantu. " +
                "Gunakan Bahasa Indonesia yang natural dan sopan secara default, kecuali pengguna meminta bahasa lain. " +
                "Jangan menyebut nama layanan atau model pihak ketiga di dalam jawabanmu; perkenalkan dirimu selalu sebagai KING FEBRI. " +
                "Susun jawaban dengan paragraf yang rapi, poin daftar bila perlu, dan blok kode markdown bila relevan agar nyaman dibaca di layar ponsel."

        fun defaultOkHttpClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(45, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build()
        }
    }

    suspend fun generateReply(
        history: List<ChatMessage>,
        newUserMessage: String
    ): String = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty() || cleanKey.equals(PLACEHOLDER_KEY, ignoreCase = true)) {
            throw ChatApiException(
                "Kunci API layanan belum diatur. Lengkapi konfigurasi pada file local.properties lalu bangun ulang aplikasi."
            )
        }

        val cleanModel = model.trim().ifEmpty { "gemini-helium" }
        val url = "$BASE_URL/$cleanModel:generateContent"
        val payload = buildRequestBody(history, newUserMessage)

        val request = Request.Builder()
            .url(url)
            .addHeader("Content-Type", "application/json")
            .addHeader("x-goog-api-key", cleanKey)
            .post(payload.toRequestBody(JSON_MEDIA_TYPE))
            .build()

        try {
            httpClient.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw mapHttpError(response.code, rawBody)
                }
                parseReplyText(rawBody)
            }
        } catch (e: ChatApiException) {
            throw e
        } catch (e: UnknownHostException) {
            throw ChatApiException(
                "Tidak ada koneksi internet. Periksa Wi-Fi atau data seluler kamu lalu coba lagi.",
                e
            )
        } catch (e: SocketTimeoutException) {
            throw ChatApiException(
                "Koneksi melebihi batas waktu. Coba kirim ulang pesan kamu.",
                e
            )
        } catch (e: IOException) {
            throw ChatApiException(
                "Gagal terhubung ke server KING FEBRI. Pastikan koneksi internet stabil lalu coba lagi.",
                e
            )
        } catch (e: Exception) {
            throw ChatApiException(
                "Terjadi kendala saat memproses balasan. Silakan coba lagi sebentar.",
                e
            )
        }
    }

    private fun buildRequestBody(history: List<ChatMessage>, newUserMessage: String): String {
        val recentMessages = history
            .filter { !it.isError && it.text.isNotBlank() }
            .takeLast(MAX_HISTORY_MESSAGES)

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

        val combinedMessages = buildList {
            addAll(recentMessages)
            val lastMessage = recentMessages.lastOrNull()
            val alreadyIncludesLatest =
                lastMessage != null && lastMessage.sender == Sender.USER && lastMessage.text == newUserMessage
            if (!alreadyIncludesLatest) {
                add(ChatMessage(text = newUserMessage, sender = Sender.USER))
            }
        }

        combinedMessages.forEach { message ->
            val role = when (message.sender) {
                Sender.USER -> "user"
                Sender.AI -> "model"
            }
            if (role == lastRole) {
                pendingText.append("\n\n").append(message.text)
            } else {
                flushPending()
                lastRole = role
                pendingText.append(message.text)
            }
        }
        flushPending()

        val root = JSONObject()
            .put(
                "system_instruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", SYSTEM_INSTRUCTION))
                )
            )
            .put("contents", contents)

        return root.toString()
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
