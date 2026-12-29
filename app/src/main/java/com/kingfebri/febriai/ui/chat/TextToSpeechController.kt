package com.kingfebri.febriai.ui.chat

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class TextToSpeechController(
    context: Context,
    private val onSpeakingMessageChanged: (String?) -> Unit,
    private val onError: (String) -> Unit
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var isShutDown = false
    private var activeMessageId: String? = null
    private var pendingMessageId: String? = null
    private var pendingText: String? = null

    fun toggleSpeak(messageId: String, rawText: String) {
        runOnMain {
            if (isShutDown) return@runOnMain
            if (activeMessageId == messageId) {
                stop()
                return@runOnMain
            }

            val cleanText = stripMarkdownForSpeech(rawText)
            if (cleanText.isBlank()) {
                onError("Tidak ada teks yang dapat dibacakan.")
                return@runOnMain
            }

            if (tts == null) {
                pendingMessageId = messageId
                pendingText = cleanText
                initEngine()
                return@runOnMain
            }

            if (!isInitialized) {
                pendingMessageId = messageId
                pendingText = cleanText
                return@runOnMain
            }

            speakInternal(messageId, cleanText)
        }
    }

    fun stop() {
        runOnMain {
            pendingMessageId = null
            pendingText = null
            activeMessageId = null
            onSpeakingMessageChanged(null)
            try {
                tts?.stop()
            } catch (_: Exception) {
                // Abaikan error saat menghentikan TTS
            }
        }
    }

    fun shutdown() {
        runOnMain {
            isShutDown = true
            pendingMessageId = null
            pendingText = null
            activeMessageId = null
            onSpeakingMessageChanged(null)
            val engine = tts
            tts = null
            isInitialized = false
            if (engine != null) {
                try {
                    engine.stop()
                } catch (_: Exception) {
                    // Abaikan
                }
                try {
                    engine.shutdown()
                } catch (_: Exception) {
                    // Abaikan
                }
            }
        }
    }

    private fun initEngine() {
        try {
            tts = TextToSpeech(appContext) { status ->
                runOnMain {
                    if (isShutDown) return@runOnMain
                    if (status == TextToSpeech.SUCCESS) {
                        val engine = tts ?: return@runOnMain
                        val idLocale = Locale("id", "ID")
                        val langResult = engine.setLanguage(idLocale)
                        if (langResult == TextToSpeech.LANG_MISSING_DATA ||
                            langResult == TextToSpeech.LANG_NOT_SUPPORTED
                        ) {
                            engine.language = Locale.getDefault()
                        }
                        engine.setSpeechRate(1.0f)
                        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                runOnMain {
                                    if (!isShutDown && utteranceId != null) {
                                        activeMessageId = utteranceId
                                        onSpeakingMessageChanged(utteranceId)
                                    }
                                }
                            }

                            override fun onDone(utteranceId: String?) {
                                runOnMain {
                                    if (!isShutDown && activeMessageId == utteranceId) {
                                        activeMessageId = null
                                        onSpeakingMessageChanged(null)
                                    }
                                }
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                runOnMain {
                                    if (!isShutDown) {
                                        activeMessageId = null
                                        onSpeakingMessageChanged(null)
                                        onError("Gagal membacakan pesan. Pastikan layanan suara aktif di perangkat.")
                                    }
                                }
                            }

                            override fun onError(utteranceId: String?, errorCode: Int) {
                                runOnMain {
                                    if (!isShutDown) {
                                        activeMessageId = null
                                        onSpeakingMessageChanged(null)
                                        onError("Gagal membacakan pesan. Pastikan layanan suara aktif di perangkat.")
                                    }
                                }
                            }
                        })
                        isInitialized = true
                        val pId = pendingMessageId
                        val pText = pendingText
                        pendingMessageId = null
                        pendingText = null
                        if (pId != null && pText != null) {
                            speakInternal(pId, pText)
                        }
                    } else {
                        pendingMessageId = null
                        pendingText = null
                        activeMessageId = null
                        onSpeakingMessageChanged(null)
                        onError("Fitur baca keras belum tersedia di perangkat ini.")
                    }
                }
            }
        } catch (_: Exception) {
            pendingMessageId = null
            pendingText = null
            activeMessageId = null
            onSpeakingMessageChanged(null)
            onError("Fitur baca keras belum tersedia di perangkat ini.")
        }
    }

    private fun speakInternal(messageId: String, text: String) {
        val engine = tts ?: return
        try {
            val maxLen = TextToSpeech.getMaxSpeechInputLength().coerceAtLeast(3000)
            val truncated = if (text.length > maxLen) text.take(maxLen) else text
            activeMessageId = messageId
            onSpeakingMessageChanged(messageId)
            val result = engine.speak(truncated, TextToSpeech.QUEUE_FLUSH, null, messageId)
            if (result != TextToSpeech.SUCCESS) {
                activeMessageId = null
                onSpeakingMessageChanged(null)
                onError("Tidak dapat memulai pembacaan teks.")
            }
        } catch (_: Exception) {
            activeMessageId = null
            onSpeakingMessageChanged(null)
            onError("Tidak dapat memulai pembacaan teks.")
        }
    }

    private fun runOnMain(action: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action()
        } else {
            mainHandler.post(action)
        }
    }

    companion object {
        fun stripMarkdownForSpeech(raw: String): String {
            return raw
                .replace(Regex("```[\\s\\S]*?```"), " Berikut contoh blok kode. ")
                .replace(Regex("`([^`]*)`"), "$1")
                .replace(Regex("\\*\\*([^*]*)\\*\\*"), "$1")
                .replace(Regex("(?m)^#{1,3}\\s+"), "")
                .replace(Regex("(?m)^[-*•]\\s+"), "")
                .replace(Regex("\\s+"), " ")
                .trim()
        }
    }
}
