package com.kingfebri.febriai.ui.chat

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

class SpeechToTextController(
    context: Context,
    private val languageTag: String = DEFAULT_LANGUAGE_TAG,
    private val onListeningChanged: (Boolean) -> Unit,
    private val onPartialResult: (String) -> Unit,
    private val onFinalResult: (String) -> Unit,
    private val onError: (String) -> Unit
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private var speechRecognizer: SpeechRecognizer? = null
    private var isListening: Boolean = false
    private var isCancelledByUser: Boolean = false
    private var hasDeliveredResult: Boolean = false

    fun isAvailable(): Boolean {
        return try {
            SpeechRecognizer.isRecognitionAvailable(appContext)
        } catch (_: Exception) {
            false
        }
    }

    fun startListening() {
        runOnMain {
            if (!isAvailable()) {
                onListeningChanged(false)
                onError("Perangkat ini belum mendukung fitur input suara.")
                return@runOnMain
            }

            releaseRecognizerInternal()
            isCancelledByUser = false
            hasDeliveredResult = false

            val recognizer = try {
                SpeechRecognizer.createSpeechRecognizer(appContext)
            } catch (_: Exception) {
                onListeningChanged(false)
                onError("Perangkat ini belum mendukung fitur input suara.")
                return@runOnMain
            }

            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    if (!isCancelledByUser) {
                        isListening = true
                        onListeningChanged(true)
                    }
                }

                override fun onBeginningOfSpeech() {
                    if (!isCancelledByUser) {
                        isListening = true
                        onListeningChanged(true)
                    }
                }

                override fun onRmsChanged(rmsdB: Float) = Unit

                override fun onBufferReceived(buffer: ByteArray?) = Unit

                override fun onEndOfSpeech() {
                    // Tetap biarkan status selesai diproses pada onResults / onError
                }

                override fun onError(error: Int) {
                    val wasCancelled = isCancelledByUser
                    val alreadyDelivered = hasDeliveredResult
                    val alreadyReleased = speechRecognizer == null
                    releaseRecognizerInternal()
                    if (alreadyReleased || alreadyDelivered || wasCancelled) return
                    onError(mapErrorMessage(error))
                }

                override fun onResults(results: Bundle?) {
                    val matches = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        ?.trim()
                        .orEmpty()
                    val wasCancelled = isCancelledByUser
                    releaseRecognizerInternal()

                    if (wasCancelled) return

                    if (matches.isNotBlank()) {
                        hasDeliveredResult = true
                        onFinalResult(matches)
                    } else {
                        onError("Suara tidak dikenali. Coba ucapkan lebih jelas.")
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    if (isCancelledByUser) return
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        ?.trim()
                        .orEmpty()
                    if (partial.isNotBlank()) {
                        onPartialResult(partial)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })

            speechRecognizer = recognizer
            isListening = true
            onListeningChanged(true)

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag)
                putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, appContext.packageName)
            }

            try {
                recognizer.startListening(intent)
            } catch (_: SecurityException) {
                releaseRecognizerInternal()
                onError("Izin mikrofon ditolak. Aktifkan izin mikrofon untuk memakai input suara.")
            } catch (_: Exception) {
                releaseRecognizerInternal()
                onError("Gagal memulai layanan suara di perangkat ini.")
            }
        }
    }

    fun cancel(notifyCancelled: Boolean = true) {
        runOnMain {
            if (!isListening && speechRecognizer == null) return@runOnMain
            isCancelledByUser = true
            try {
                speechRecognizer?.cancel()
            } catch (_: Exception) {
                // Abaikan error pembersihan recognizer
            }
            releaseRecognizerInternal()
            if (notifyCancelled) {
                onError("Input suara dibatalkan.")
            }
        }
    }

    fun stopAndFinish() {
        runOnMain {
            if (!isListening) return@runOnMain
            try {
                speechRecognizer?.stopListening()
            } catch (_: Exception) {
                cancel(notifyCancelled = false)
            }
        }
    }

    fun destroy() {
        runOnMain {
            isCancelledByUser = true
            releaseRecognizerInternal()
        }
    }

    private fun releaseRecognizerInternal() {
        isListening = false
        onListeningChanged(false)
        val recognizer = speechRecognizer
        speechRecognizer = null
        if (recognizer != null) {
            try {
                recognizer.cancel()
            } catch (_: Exception) {
                // Abaikan
            }
            try {
                recognizer.destroy()
            } catch (_: Exception) {
                // Abaikan
            }
        }
    }

    private fun runOnMain(action: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action()
        } else {
            mainHandler.post(action)
        }
    }

    private fun mapErrorMessage(errorCode: Int): String = when (errorCode) {
        SpeechRecognizer.ERROR_AUDIO ->
            "Gagal merekam suara. Pastikan mikrofon tidak sedang dipakai aplikasi lain."

        SpeechRecognizer.ERROR_CLIENT ->
            "Input suara dibatalkan."

        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
            "Izin mikrofon ditolak. Aktifkan izin mikrofon di Pengaturan aplikasi."

        SpeechRecognizer.ERROR_NETWORK,
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
        ERROR_SERVER_DISCONNECTED ->
            "Jaringan bermasalah. Periksa koneksi internet kamu lalu coba lagi."

        SpeechRecognizer.ERROR_NO_MATCH ->
            "Suara tidak dikenali. Coba ucapkan lebih jelas dan dekat ke mikrofon."

        SpeechRecognizer.ERROR_RECOGNIZER_BUSY,
        ERROR_TOO_MANY_REQUESTS ->
            "Layanan suara sedang sibuk. Tunggu sebentar lalu coba lagi."

        SpeechRecognizer.ERROR_SERVER ->
            "Layanan suara sedang bermasalah. Coba lagi sebentar lagi."

        SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
            "Tidak ada suara terdeteksi. Ketuk mikrofon lalu langsung bicara."

        ERROR_LANGUAGE_NOT_SUPPORTED,
        ERROR_LANGUAGE_UNAVAILABLE ->
            "Bahasa Indonesia belum tersedia di layanan suara perangkat ini."

        ERROR_CANNOT_CHECK_SUPPORT ->
            "Perangkat ini tidak dapat memverifikasi layanan input suara."

        else ->
            "Gagal mengenali suara. Silakan coba lagi."
    }

    companion object {
        const val DEFAULT_LANGUAGE_TAG = "id-ID"

        // Konstanta numerik API 31+ agar tetap kompatibel dengan minSdk 24
        private const val ERROR_TOO_MANY_REQUESTS = 10
        private const val ERROR_SERVER_DISCONNECTED = 11
        private const val ERROR_LANGUAGE_NOT_SUPPORTED = 12
        private const val ERROR_LANGUAGE_UNAVAILABLE = 13
        private const val ERROR_CANNOT_CHECK_SUPPORT = 14

        fun appendTranscript(currentText: String, transcript: String): String {
            val clean = transcript.trim()
            if (clean.isEmpty()) return currentText
            return when {
                currentText.isBlank() -> clean
                currentText.endsWith(" ") || currentText.endsWith("\n") -> currentText + clean
                else -> "$currentText $clean"
            }
        }
    }
}
