package com.kingfebri.febriai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kingfebri.febriai.ui.chat.ChatScreen
import com.kingfebri.febriai.ui.chat.ChatViewModel
import com.kingfebri.febriai.ui.theme.FebriAiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val chatViewModel: ChatViewModel = viewModel(
                factory = ChatViewModel.Factory(applicationContext)
            )
            val uiState by chatViewModel.uiState.collectAsStateWithLifecycle()

            FebriAiTheme(
                themeMode = uiState.themeMode,
                fontScaleOption = uiState.fontScaleOption
            ) {
                ChatScreen(
                    uiState = uiState,
                    onInputChanged = chatViewModel::onInputChanged,
                    onSendClick = chatViewModel::sendCurrentMessage,
                    onAttachmentSelected = chatViewModel::onAttachmentSelected,
                    onRemoveAttachment = chatViewModel::removePendingAttachment,
                    onDismissAttachmentError = chatViewModel::dismissAttachmentError,
                    onQuickPromptClick = chatViewModel::onQuickPromptSelected,
                    onRetryClick = chatViewModel::retryLastFailedMessage,
                    onNewChatClick = chatViewModel::startNewChat,
                    onSelectSession = chatViewModel::selectSession,
                    onTogglePinSession = chatViewModel::togglePinSession,
                    onDeleteSession = chatViewModel::deleteSession,
                    onRequestClearHistory = chatViewModel::requestClearHistory,
                    onDismissClearHistoryDialog = chatViewModel::dismissClearHistoryDialog,
                    onConfirmClearHistory = chatViewModel::confirmClearHistory,
                    onSelectTheme = chatViewModel::setThemeMode,
                    onSelectPersona = chatViewModel::setPersona,
                    onSelectFontScale = chatViewModel::setFontScale,
                    onMessageAnimationDone = chatViewModel::markMessageAnimationDone
                )
            }
        }
    }
}
