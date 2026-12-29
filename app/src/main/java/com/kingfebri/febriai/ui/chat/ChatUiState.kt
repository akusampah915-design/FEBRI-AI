package com.kingfebri.febriai.ui.chat

import com.kingfebri.febriai.data.model.ChatAttachment
import com.kingfebri.febriai.data.model.ChatMessage
import com.kingfebri.febriai.data.model.ChatSession
import com.kingfebri.febriai.data.model.FontScaleOption
import com.kingfebri.febriai.data.model.ResponsePersona
import com.kingfebri.febriai.data.model.ThemeMode

data class QuickPrompt(
    val title: String,
    val subtitle: String,
    val prompt: String
)

data class ChatUiState(
    val sessions: List<ChatSession> = emptyList(),
    val activeSessionId: String? = null,
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val pendingAttachment: ChatAttachment? = null,
    val isProcessingAttachment: Boolean = false,
    val attachmentError: String? = null,
    val isLoading: Boolean = false,
    val showClearHistoryDialog: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val persona: ResponsePersona = ResponsePersona.CASUAL,
    val fontScaleOption: FontScaleOption = FontScaleOption.NORMAL,
    val animatingMessageId: String? = null,
    val lastFailedPrompt: String? = null,
    val lastFailedAttachment: ChatAttachment? = null
) {
    val canSend: Boolean
        get() = (inputText.isNotBlank() || pendingAttachment != null) &&
            !isLoading &&
            !isProcessingAttachment
}

val DefaultQuickPrompts = listOf(
    QuickPrompt(
        title = "Ide konten",
        subtitle = "Konsep video pendek",
        prompt = "Berikan 5 ide konten video pendek yang menarik dan mudah dibuat untuk pemula."
    ),
    QuickPrompt(
        title = "Tulis pesan",
        subtitle = "Tindak lanjut kerja",
        prompt = "Bantu tulis pesan WhatsApp yang sopan dan ringkas untuk menindaklanjuti lamaran kerja."
    ),
    QuickPrompt(
        title = "Jelaskan konsep",
        subtitle = "Bahasa sederhana",
        prompt = "Jelaskan secara sederhana bagaimana cara kerja kecerdasan buatan dengan contoh sehari-hari."
    ),
    QuickPrompt(
        title = "Bantu kode",
        subtitle = "Contoh Kotlin rapi",
        prompt = "Buatkan contoh fungsi Kotlin singkat untuk memvalidasi alamat email beserta penjelasannya."
    )
)
