package com.kingfebri.febriai.ui.chat

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kingfebri.febriai.data.local.AttachmentProcessor
import com.kingfebri.febriai.data.local.ChatStorage
import com.kingfebri.febriai.data.model.ChatAttachment
import com.kingfebri.febriai.data.model.ChatMessage
import com.kingfebri.febriai.data.model.ChatSession
import com.kingfebri.febriai.data.model.FontScaleOption
import com.kingfebri.febriai.data.model.ResponsePersona
import com.kingfebri.febriai.data.model.Sender
import com.kingfebri.febriai.data.model.ThemeMode
import com.kingfebri.febriai.data.remote.GeminiApiClient
import com.kingfebri.febriai.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class ChatViewModel(
    private val repository: ChatRepository,
    private val attachmentProcessor: AttachmentProcessor
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        loadSavedData()
    }

    private fun loadSavedData() {
        viewModelScope.launch {
            val savedSessions = sortSessions(repository.loadSessions())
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
        viewModelScope.launch {
            repository.personaFlow.collect { persona ->
                _uiState.update { it.copy(persona = persona) }
            }
        }
        viewModelScope.launch {
            repository.fontScaleFlow.collect { scale ->
                _uiState.update { it.copy(fontScaleOption = scale) }
            }
        }
    }

    fun onInputChanged(newText: String) {
        _uiState.update { it.copy(inputText = newText) }
    }

    fun onAttachmentSelected(uri: Uri) {
        if (_uiState.value.isProcessingAttachment) return

        val previousPath = _uiState.value.pendingAttachment?.localPath
        _uiState.update {
            it.copy(
                isProcessingAttachment = true,
                attachmentError = null
            )
        }

        viewModelScope.launch {
            val result = attachmentProcessor.processUri(uri)
            result.fold(
                onSuccess = { attachment ->
                    if (!previousPath.isNullOrBlank()) {
                        attachmentProcessor.deleteLocalFile(previousPath)
                    }
                    _uiState.update {
                        it.copy(
                            pendingAttachment = attachment,
                            isProcessingAttachment = false,
                            attachmentError = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isProcessingAttachment = false,
                            attachmentError = error.message
                                ?: "Gagal membaca lampiran. Coba pilih file lain."
                        )
                    }
                }
            )
        }
    }

    fun removePendingAttachment() {
        val path = _uiState.value.pendingAttachment?.localPath
        _uiState.update {
            it.copy(
                pendingAttachment = null,
                attachmentError = null
            )
        }
        if (!path.isNullOrBlank()) {
            attachmentProcessor.deleteLocalFile(path)
        }
    }

    fun dismissAttachmentError() {
        _uiState.update { it.copy(attachmentError = null) }
    }

    fun onQuickPromptSelected(prompt: String) {
        sendMessage(rawText = prompt, attachment = null)
    }

    fun sendCurrentMessage() {
        val state = _uiState.value
        sendMessage(rawText = state.inputText, attachment = state.pendingAttachment)
    }

    fun startNewChat() {
        if (_uiState.value.isLoading) return
        val pendingPath = _uiState.value.pendingAttachment?.localPath
        _uiState.update {
            it.copy(
                activeSessionId = null,
                messages = emptyList(),
                inputText = "",
                pendingAttachment = null,
                attachmentError = null,
                animatingMessageId = null,
                lastFailedPrompt = null,
                lastFailedAttachment = null
            )
        }
        if (!pendingPath.isNullOrBlank()) {
            attachmentProcessor.deleteLocalFile(pendingPath)
        }
    }

    fun selectSession(sessionId: String) {
        if (_uiState.value.isLoading) return
        val session = _uiState.value.sessions.firstOrNull { it.id == sessionId } ?: return
        val pendingPath = _uiState.value.pendingAttachment?.localPath
        _uiState.update {
            it.copy(
                activeSessionId = session.id,
                messages = session.messages,
                inputText = "",
                pendingAttachment = null,
                attachmentError = null,
                animatingMessageId = null,
                lastFailedPrompt = null,
                lastFailedAttachment = null
            )
        }
        if (!pendingPath.isNullOrBlank()) {
            attachmentProcessor.deleteLocalFile(pendingPath)
        }
    }

    fun togglePinSession(sessionId: String) {
        val updatedSessions = sortSessions(
            _uiState.value.sessions.map { session ->
                if (session.id == sessionId) {
                    session.copy(isPinned = !session.isPinned)
                } else {
                    session
                }
            }
        )
        _uiState.update { it.copy(sessions = updatedSessions) }
        viewModelScope.launch {
            repository.saveSessions(updatedSessions)
        }
    }

    fun deleteSession(sessionId: String) {
        val currentState = _uiState.value
        val removedSession = currentState.sessions.firstOrNull { it.id == sessionId }
        val updatedSessions = sortSessions(currentState.sessions.filterNot { it.id == sessionId })
        val deletedActive = currentState.activeSessionId == sessionId

        removedSession?.messages?.forEach { msg ->
            attachmentProcessor.deleteLocalFile(msg.attachment?.localPath)
        }

        _uiState.update { state ->
            state.copy(
                sessions = updatedSessions,
                activeSessionId = if (deletedActive) null else state.activeSessionId,
                messages = if (deletedActive) emptyList() else state.messages,
                animatingMessageId = if (deletedActive) null else state.animatingMessageId,
                lastFailedPrompt = if (deletedActive) null else state.lastFailedPrompt,
                lastFailedAttachment = if (deletedActive) null else state.lastFailedAttachment
            )
        }

        viewModelScope.launch {
            repository.saveSessions(updatedSessions)
        }
    }

    fun markMessageAnimationDone(messageId: String) {
        _uiState.update { state ->
            if (state.animatingMessageId == messageId) {
                state.copy(animatingMessageId = null)
            } else {
                state
            }
        }
    }

    fun retryLastFailedMessage() {
        val state = _uiState.value
        val failedPrompt = state.lastFailedPrompt
        val failedAttachment = state.lastFailedAttachment
        if (failedPrompt == null && failedAttachment == null) return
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
                lastFailedPrompt = null,
                lastFailedAttachment = null
            )
        }

        viewModelScope.launch {
            repository.saveSessions(updatedSessions)
        }

        requestAiReply(
            sessionId = sessionId,
            history = cleanedMessages,
            prompt = failedPrompt.orEmpty(),
            attachment = failedAttachment
        )
    }

    private fun sendMessage(rawText: String, attachment: ChatAttachment?) {
        val text = rawText.trim()
        val currentState = _uiState.value
        if ((text.isEmpty() && attachment == null) || currentState.isLoading || currentState.isProcessingAttachment) return

        val sessionId = currentState.activeSessionId ?: UUID.randomUUID().toString()
        val userMessage = ChatMessage(
            text = text,
            sender = Sender.USER,
            attachment = attachment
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
                pendingAttachment = null,
                attachmentError = null,
                isLoading = true,
                animatingMessageId = null,
                lastFailedPrompt = null,
                lastFailedAttachment = null
            )
        }

        viewModelScope.launch {
            repository.saveSessions(updatedSessions)
        }

        requestAiReply(
            sessionId = sessionId,
            history = updatedMessages,
            prompt = text,
            attachment = attachment
        )
    }

    private fun requestAiReply(
        sessionId: String,
        history: List<ChatMessage>,
        prompt: String,
        attachment: ChatAttachment?
    ) {
        val activePersona = _uiState.value.persona
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val result = repository.sendMessage(
                history = history,
                newUserMessage = prompt,
                attachment = attachment,
                persona = activePersona
            )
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
                    animatingMessageId = if (isStillSameSession && !replyMessage.isError) replyMessage.id else null,
                    lastFailedPrompt = if (isStillSameSession && replyMessage.isError) prompt else null,
                    lastFailedAttachment = if (isStillSameSession && replyMessage.isError) attachment else null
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
        val firstUserMessage = messages.firstOrNull { it.sender == Sender.USER }
        val derivedTitle = when {
            !firstUserMessage?.text.isNullOrBlank() ->
                firstUserMessage!!.text.trim().replace("\n", " ").take(42)
            firstUserMessage?.attachment != null ->
                firstUserMessage.attachment.displayName.take(42)
            else -> "Obrolan baru"
        }

        val title = existing?.title?.takeIf { it.isNotBlank() && it != "Obrolan baru" }
            ?: derivedTitle.ifBlank { "Obrolan baru" }

        val updatedSession = ChatSession(
            id = sessionId,
            title = title,
            messages = messages,
            updatedAt = System.currentTimeMillis(),
            isPinned = existing?.isPinned ?: false
        )

        val remaining = sessions.filterNot { it.id == sessionId }
        return sortSessions(listOf(updatedSession) + remaining)
    }

    private fun sortSessions(sessions: List<ChatSession>): List<ChatSession> {
        return sessions.sortedWith(
            compareByDescending<ChatSession> { it.isPinned }
                .thenByDescending { it.updatedAt }
        )
    }

    fun requestClearHistory() {
        _uiState.update { it.copy(showClearHistoryDialog = true) }
    }

    fun dismissClearHistoryDialog() {
        _uiState.update { it.copy(showClearHistoryDialog = false) }
    }

    fun confirmClearHistory() {
        attachmentProcessor.clearAllAttachmentFiles()
        _uiState.update {
            it.copy(
                sessions = emptyList(),
                activeSessionId = null,
                messages = emptyList(),
                inputText = "",
                pendingAttachment = null,
                attachmentError = null,
                isLoading = false,
                animatingMessageId = null,
                showClearHistoryDialog = false,
                lastFailedPrompt = null,
                lastFailedAttachment = null
            )
        }
        viewModelScope.launch {
            repository.clearAllSessions()
        }
    }

    fun setThemeMode(themeMode: ThemeMode) {
        _uiState.update { it.copy(themeMode = themeMode) }
        viewModelScope.launch {
            repository.saveThemeMode(themeMode)
        }
    }

    fun setPersona(persona: ResponsePersona) {
        _uiState.update { it.copy(persona = persona) }
        viewModelScope.launch {
            repository.savePersona(persona)
        }
    }

    fun setFontScale(fontScale: FontScaleOption) {
        _uiState.update { it.copy(fontScaleOption = fontScale) }
        viewModelScope.launch {
            repository.saveFontScale(fontScale)
        }
    }

    fun cycleThemeMode() {
        setThemeMode(_uiState.value.themeMode.next())
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val appContext = context.applicationContext
            val repository = ChatRepository(
                apiClient = GeminiApiClient(),
                storage = ChatStorage(appContext)
            )
            val processor = AttachmentProcessor(appContext)
            return ChatViewModel(repository, processor) as T
        }
    }
}
