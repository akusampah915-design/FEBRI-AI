package com.kingfebri.febriai.ui.chat

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kingfebri.febriai.data.local.ChatStorage
import com.kingfebri.febriai.data.model.ChatMessage
import com.kingfebri.febriai.data.model.ChatSession
import com.kingfebri.febriai.data.model.Sender
import com.kingfebri.febriai.data.remote.GeminiApiClient
import com.kingfebri.febriai.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class ChatViewModel(
    private val repository: ChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        loadSavedData()
    }

    private fun loadSavedData() {
        viewModelScope.launch {
            val savedSessions = repository.loadSessions()
            _uiState.update { state ->
                if (state.sessions.isEmpty() && state.messages.isEmpty()) {
                    val latest = savedSessions.firstOrNull()
                    state.copy(
                        sessions = savedSessions,
                        activeSessionId = latest?.id,
                        messages = latest?.messages.orEmpty()
                    )
                } else {
                    state
                }
            }
        }
        viewModelScope.launch {
            repository.themeModeFlow.collect { mode ->
                _uiState.update { it.copy(themeMode = mode) }
            }
        }
    }

    fun onInputChanged(newText: String) {
        _uiState.update { it.copy(inputText = newText) }
    }

    fun onQuickPromptSelected(prompt: String) {
        sendMessage(prompt)
    }

    fun sendCurrentMessage() {
        sendMessage(_uiState.value.inputText)
    }

    fun startNewChat() {
        if (_uiState.value.isLoading) return
        _uiState.update {
            it.copy(
                activeSessionId = null,
                messages = emptyList(),
                inputText = "",
                lastFailedPrompt = null
            )
        }
    }

    fun selectSession(sessionId: String) {
        if (_uiState.value.isLoading) return
        val session = _uiState.value.sessions.firstOrNull { it.id == sessionId } ?: return
        _uiState.update {
            it.copy(
                activeSessionId = session.id,
                messages = session.messages,
                inputText = "",
                lastFailedPrompt = null
            )
        }
    }

    fun deleteSession(sessionId: String) {
        val currentState = _uiState.value
        val updatedSessions = currentState.sessions.filterNot { it.id == sessionId }
        val deletedActive = currentState.activeSessionId == sessionId

        _uiState.update { state ->
            state.copy(
                sessions = updatedSessions,
                activeSessionId = if (deletedActive) null else state.activeSessionId,
                messages = if (deletedActive) emptyList() else state.messages,
                lastFailedPrompt = if (deletedActive) null else state.lastFailedPrompt
            )
        }

        viewModelScope.launch {
            repository.saveSessions(updatedSessions)
        }
    }

    fun retryLastFailedMessage() {
        val state = _uiState.value
        val failedPrompt = state.lastFailedPrompt ?: return
        val sessionId = state.activeSessionId ?: return
        if (state.isLoading) return

        val cleanedMessages = state.messages.dropLastWhile { it.isError }
        val updatedSessions = upsertSession(
            sessions = state.sessions,
            sessionId = sessionId,
            messages = cleanedMessages
        )

        _uiState.update {
            it.copy(
                sessions = updatedSessions,
                messages = cleanedMessages,
                lastFailedPrompt = null
            )
        }

        viewModelScope.launch {
            repository.saveSessions(updatedSessions)
        }

        requestAiReply(sessionId = sessionId, history = cleanedMessages, prompt = failedPrompt)
    }

    private fun sendMessage(rawText: String) {
        val text = rawText.trim()
        val currentState = _uiState.value
        if (text.isEmpty() || currentState.isLoading) return

        val sessionId = currentState.activeSessionId ?: UUID.randomUUID().toString()
        val userMessage = ChatMessage(
            text = text,
            sender = Sender.USER
        )
        val updatedMessages = currentState.messages + userMessage
        val updatedSessions = upsertSession(
            sessions = currentState.sessions,
            sessionId = sessionId,
            messages = updatedMessages
        )

        _uiState.update {
            it.copy(
                sessions = updatedSessions,
                activeSessionId = sessionId,
                messages = updatedMessages,
                inputText = "",
                isLoading = true,
                lastFailedPrompt = null
            )
        }

        viewModelScope.launch {
            repository.saveSessions(updatedSessions)
        }

        requestAiReply(sessionId = sessionId, history = updatedMessages, prompt = text)
    }

    private fun requestAiReply(
        sessionId: String,
        history: List<ChatMessage>,
        prompt: String
    ) {
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val result = repository.sendMessage(history = history, newUserMessage = prompt)
            val replyMessage = result.fold(
                onSuccess = { replyText ->
                    ChatMessage(
                        text = replyText,
                        sender = Sender.AI,
                        isError = false
                    )
                },
                onFailure = { error ->
                    ChatMessage(
                        text = error.message
                            ?: "Maaf, terjadi gangguan saat memproses pesan. Silakan coba lagi.",
                        sender = Sender.AI,
                        isError = true
                    )
                }
            )

            val stateNow = _uiState.value
            val isStillSameSession = stateNow.activeSessionId == sessionId
            val targetBaseMessages = if (isStillSameSession) stateNow.messages else history
            val newMessages = targetBaseMessages + replyMessage
            val updatedSessions = upsertSession(
                sessions = stateNow.sessions,
                sessionId = sessionId,
                messages = newMessages
            )

            _uiState.update {
                it.copy(
                    sessions = updatedSessions,
                    messages = if (isStillSameSession) newMessages else it.messages,
                    isLoading = false,
                    lastFailedPrompt = if (isStillSameSession && replyMessage.isError) prompt else null
                )
            }
            repository.saveSessions(updatedSessions)
        }
    }

    private fun upsertSession(
        sessions: List<ChatSession>,
        sessionId: String,
        messages: List<ChatMessage>
    ): List<ChatSession> {
        val existing = sessions.firstOrNull { it.id == sessionId }
        val title = existing?.title?.takeIf { it.isNotBlank() && it != "Obrolan baru" }
            ?: messages.firstOrNull { it.sender == Sender.USER }
                ?.text
                ?.trim()
                ?.replace("\n", " ")
                ?.take(42)
                ?.ifBlank { "Obrolan baru" }
            ?: "Obrolan baru"

        val updatedSession = ChatSession(
            id = sessionId,
            title = title,
            messages = messages,
            updatedAt = System.currentTimeMillis()
        )

        val remaining = sessions.filterNot { it.id == sessionId }
        return (listOf(updatedSession) + remaining).sortedByDescending { it.updatedAt }
    }

    fun requestClearHistory() {
        _uiState.update { it.copy(showClearHistoryDialog = true) }
    }

    fun dismissClearHistoryDialog() {
        _uiState.update { it.copy(showClearHistoryDialog = false) }
    }

    fun confirmClearHistory() {
        _uiState.update {
            it.copy(
                sessions = emptyList(),
                activeSessionId = null,
                messages = emptyList(),
                inputText = "",
                isLoading = false,
                showClearHistoryDialog = false,
                lastFailedPrompt = null
            )
        }
        viewModelScope.launch {
            repository.clearAllSessions()
        }
    }

    fun cycleThemeMode() {
        val nextMode = _uiState.value.themeMode.next()
        _uiState.update { it.copy(themeMode = nextMode) }
        viewModelScope.launch {
            repository.saveThemeMode(nextMode)
        }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val appContext = context.applicationContext
            val repository = ChatRepository(
                apiClient = GeminiApiClient(),
                storage = ChatStorage(appContext)
            )
            return ChatViewModel(repository) as T
        }
    }
}
