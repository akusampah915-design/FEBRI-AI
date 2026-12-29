package com.kingfebri.febriai.data.repository

import com.kingfebri.febriai.data.local.ChatStorage
import com.kingfebri.febriai.data.model.ChatAttachment
import com.kingfebri.febriai.data.model.ChatMessage
import com.kingfebri.febriai.data.model.ChatSession
import com.kingfebri.febriai.data.model.FontScaleOption
import com.kingfebri.febriai.data.model.ResponsePersona
import com.kingfebri.febriai.data.model.ThemeMode
import com.kingfebri.febriai.data.remote.GeminiApiClient
import kotlinx.coroutines.flow.Flow

class ChatRepository(
    private val apiClient: GeminiApiClient,
    private val storage: ChatStorage
) {
    val themeModeFlow: Flow<ThemeMode> = storage.themeModeFlow
    val personaFlow: Flow<ResponsePersona> = storage.personaFlow
    val fontScaleFlow: Flow<FontScaleOption> = storage.fontScaleFlow

    suspend fun loadSessions(): List<ChatSession> = storage.loadSessions()

    suspend fun saveSessions(sessions: List<ChatSession>) {
        storage.saveSessions(sessions)
    }

    suspend fun clearAllSessions() {
        storage.clearAllSessions()
    }

    suspend fun saveThemeMode(themeMode: ThemeMode) {
        storage.saveThemeMode(themeMode)
    }

    suspend fun savePersona(persona: ResponsePersona) {
        storage.savePersona(persona)
    }

    suspend fun saveFontScale(fontScale: FontScaleOption) {
        storage.saveFontScale(fontScale)
    }

    suspend fun sendMessage(
        history: List<ChatMessage>,
        newUserMessage: String,
        attachment: ChatAttachment? = null,
        persona: ResponsePersona = ResponsePersona.CASUAL
    ): Result<String> {
        return runCatching {
            apiClient.generateReply(
                history = history,
                newUserMessage = newUserMessage,
                attachment = attachment,
                personaInstruction = persona.instructionSuffix
            )
        }
    }
}
