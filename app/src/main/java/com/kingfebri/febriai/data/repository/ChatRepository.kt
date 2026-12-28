package com.kingfebri.febriai.data.repository

import com.kingfebri.febriai.data.local.ChatStorage
import com.kingfebri.febriai.data.model.ChatAttachment
import com.kingfebri.febriai.data.model.ChatMessage
import com.kingfebri.febriai.data.model.ChatSession
import com.kingfebri.febriai.data.model.ThemeMode
import com.kingfebri.febriai.data.remote.GeminiApiClient
import kotlinx.coroutines.flow.Flow

class ChatRepository(
    private val apiClient: GeminiApiClient,
    private val storage: ChatStorage
) {
    val themeModeFlow: Flow<ThemeMode> = storage.themeModeFlow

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

    suspend fun sendMessage(
        history: List<ChatMessage>,
        newUserMessage: String,
        attachment: ChatAttachment? = null
    ): Result<String> {
        return runCatching {
            apiClient.generateReply(
                history = history,
                newUserMessage = newUserMessage,
                attachment = attachment
            )
        }
    }
}
