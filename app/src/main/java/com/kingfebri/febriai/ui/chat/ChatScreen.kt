package com.kingfebri.febriai.ui.chat

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kingfebri.febriai.R
import com.kingfebri.febriai.data.local.AttachmentProcessor
import com.kingfebri.febriai.data.model.ChatAttachment
import com.kingfebri.febriai.data.model.ChatMessage
import com.kingfebri.febriai.data.model.ChatSession
import com.kingfebri.febriai.data.model.FontScaleOption
import com.kingfebri.febriai.data.model.ResponsePersona
import com.kingfebri.febriai.data.model.Sender
import com.kingfebri.febriai.data.model.ThemeMode
import com.kingfebri.febriai.ui.theme.FebriTheme
import com.kingfebri.febriai.ui.theme.swatchForTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    uiState: ChatUiState,
    onInputChanged: (String) -> Unit,
    onSendClick: () -> Unit,
    onAttachmentSelected: (Uri) -> Unit,
    onRemoveAttachment: () -> Unit,
    onDismissAttachmentError: () -> Unit,
    onQuickPromptClick: (String) -> Unit,
    onRetryClick: () -> Unit,
    onNewChatClick: () -> Unit,
    onSelectSession: (String) -> Unit,
    onTogglePinSession: (String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onRequestClearHistory: () -> Unit,
    onDismissClearHistoryDialog: () -> Unit,
    onConfirmClearHistory: () -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectPersona: (ResponsePersona) -> Unit,
    onSelectFontScale: (FontScaleOption) -> Unit,
    onMessageAnimationDone: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalHapticFeedback.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val extras = FebriTheme.extras

    var showThemeDialog by remember { mutableStateOf(false) }
    var showPersonaDialog by remember { mutableStateOf(false) }

    // State input suara (Speech-to-Text)
    var isListening by remember { mutableStateOf(false) }
    var partialTranscript by remember { mutableStateOf("") }
    var voiceError by remember { mutableStateOf<String?>(null) }
    var showOpenAppSettings by remember { mutableStateOf(false) }

    // State baca keras (Text-to-Speech)
    var speakingMessageId by remember { mutableStateOf<String?>(null) }

    val currentInputText by rememberUpdatedState(uiState.inputText)
    val currentOnInputChanged by rememberUpdatedState(onInputChanged)

    val speechController = remember(context.applicationContext) {
        SpeechToTextController(
            context = context.applicationContext,
            languageTag = SpeechToTextController.DEFAULT_LANGUAGE_TAG,
            onListeningChanged = { listening ->
                isListening = listening
                if (!listening) {
                    partialTranscript = ""
                }
            },
            onPartialResult = { partial ->
                partialTranscript = partial
            },
            onFinalResult = { transcript ->
                val merged = SpeechToTextController.appendTranscript(
                    currentText = currentInputText,
                    transcript = transcript
                )
                currentOnInputChanged(merged)
                voiceError = null
                showOpenAppSettings = false
                partialTranscript = ""
            },
            onError = { message ->
                voiceError = message
                partialTranscript = ""
                if (!message.contains("permanen", ignoreCase = true)) {
                    showOpenAppSettings = false
                }
            }
        )
    }

    val ttsController = remember(context.applicationContext) {
        TextToSpeechController(
            context = context.applicationContext,
            onSpeakingMessageChanged = { id ->
                speakingMessageId = id
            },
            onError = { message ->
                voiceError = message
                showOpenAppSettings = false
            }
        )
    }

    DisposableEffect(speechController, ttsController) {
        onDispose {
            speechController.destroy()
            ttsController.shutdown()
        }
    }

    DisposableEffect(lifecycleOwner, speechController, ttsController) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                if (isListening) speechController.cancel(notifyCancelled = false)
                ttsController.stop()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    fun lightHaptic() {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun startVoiceRecognition() {
        ttsController.stop()
        voiceError = null
        showOpenAppSettings = false
        speechController.startListening()
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceRecognition()
        } else {
            val activity = context.findActivity()
            val canRequestAgain = activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    Manifest.permission.RECORD_AUDIO
                )
            if (canRequestAgain) {
                voiceError = "Izin mikrofon ditolak. Izinkan mikrofon untuk memakai input suara."
                showOpenAppSettings = false
            } else {
                voiceError = "Izin mikrofon ditolak permanen. Buka Pengaturan aplikasi untuk mengaktifkannya."
                showOpenAppSettings = true
            }
        }
    }

    val onMicClick: () -> Unit = {
        lightHaptic()
        if (isListening) {
            speechController.stopAndFinish()
        } else {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                startVoiceRecognition()
            } else {
                audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    val shareReply: (String) -> Unit = { text ->
        lightHaptic()
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        try {
            context.startActivity(Intent.createChooser(sendIntent, "Bagikan balasan KING FEBRI"))
        } catch (_: Exception) {
            voiceError = "Tidak ada aplikasi untuk membagikan teks."
            showOpenAppSettings = false
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onAttachmentSelected(uri)
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onAttachmentSelected(uri)
    }

    val openImagePicker: () -> Unit = {
        imagePickerLauncher.launch(arrayOf("image/*"))
    }

    val openDocumentPicker: () -> Unit = {
        documentPickerLauncher.launch(
            arrayOf(
                "application/pdf",
                "text/*",
                "application/json",
                "application/xml"
            )
        )
    }

    LaunchedEffect(uiState.messages.size, uiState.isLoading, uiState.activeSessionId) {
        val totalItems = uiState.messages.size + if (uiState.isLoading) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ChatHistoryDrawer(
                sessions = uiState.sessions,
                activeSessionId = uiState.activeSessionId,
                themeMode = uiState.themeMode,
                persona = uiState.persona,
                fontScaleOption = uiState.fontScaleOption,
                onNewChatClick = {
                    lightHaptic()
                    if (isListening) speechController.cancel(notifyCancelled = false)
                    ttsController.stop()
                    onNewChatClick()
                    scope.launch { drawerState.close() }
                },
                onSelectSession = { sessionId ->
                    lightHaptic()
                    if (isListening) speechController.cancel(notifyCancelled = false)
                    ttsController.stop()
                    onSelectSession(sessionId)
                    scope.launch { drawerState.close() }
                },
                onTogglePinSession = { sessionId ->
                    lightHaptic()
                    onTogglePinSession(sessionId)
                },
                onDeleteSession = { sessionId ->
                    lightHaptic()
                    onDeleteSession(sessionId)
                },
                onOpenThemeSettings = {
                    lightHaptic()
                    showThemeDialog = true
                },
                onOpenPersonaSettings = {
                    lightHaptic()
                    showPersonaDialog = true
                },
                onSelectFontScale = { scale ->
                    lightHaptic()
                    onSelectFontScale(scale)
                },
                onClearHistoryClick = {
                    scope.launch { drawerState.close() }
                    onRequestClearHistory()
                }
            )
        }
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Buka menu dan riwayat obrolan",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BrandLogoImage(
                                size = 26.dp,
                                cornerRadius = 7.dp
                            )
                            Text(
                                text = "KING FEBRI",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = if (extras.useMonospaceBrand) FontFamily.Monospace else FontFamily.SansSerif
                                ),
                                fontWeight = FontWeight.Bold,
                                color = if (extras.is3D) extras.accent else MaterialTheme.colorScheme.onBackground
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                lightHaptic()
                                if (isListening) speechController.cancel(notifyCancelled = false)
                                ttsController.stop()
                                onNewChatClick()
                            },
                            enabled = !uiState.isLoading
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddComment,
                                contentDescription = "Obrolan baru",
                                tint = if (!uiState.isLoading) {
                                    if (extras.isNeon) extras.accent else MaterialTheme.colorScheme.onBackground
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                }
                            )
                        }
                    }
                )
            },
            bottomBar = {
                ChatComposerBar(
                    inputText = uiState.inputText,
                    pendingAttachment = uiState.pendingAttachment,
                    isProcessingAttachment = uiState.isProcessingAttachment,
                    attachmentError = uiState.attachmentError,
                    canSend = uiState.canSend,
                    isLoading = uiState.isLoading,
                    isListening = isListening,
                    partialTranscript = partialTranscript,
                    voiceError = voiceError,
                    showOpenAppSettings = showOpenAppSettings,
                    onInputChanged = { newValue ->
                        if (voiceError != null && newValue != uiState.inputText) {
                            voiceError = null
                            showOpenAppSettings = false
                        }
                        onInputChanged(newValue)
                    },
                    onSendClick = {
                        lightHaptic()
                        if (isListening) speechController.cancel(notifyCancelled = false)
                        ttsController.stop()
                        onSendClick()
                    },
                    onMicClick = onMicClick,
                    onCancelVoiceClick = {
                        lightHaptic()
                        speechController.cancel(notifyCancelled = true)
                    },
                    onDismissVoiceError = {
                        voiceError = null
                        showOpenAppSettings = false
                    },
                    onOpenAppSettingsClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        try {
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            voiceError = "Tidak dapat membuka Pengaturan aplikasi secara otomatis."
                        }
                    },
                    onPickImageClick = openImagePicker,
                    onPickDocumentClick = openDocumentPicker,
                    onRemoveAttachment = onRemoveAttachment,
                    onDismissAttachmentError = onDismissAttachmentError
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Latar grid perspektif 3D khusus tema 3D (Cyberpunk 3D, Matrix 3D, Synthwave 3D, OLED 3D, Crimson 3D)
                if (extras.is3D) {
                    PerspectiveGridBackdrop(
                        extras = extras,
                        modifier = Modifier.alpha(if (uiState.messages.isEmpty()) 0.95f else 0.25f)
                    )
                }

                if (uiState.messages.isEmpty() && !uiState.isLoading) {
                    EmptyHomeState(
                        activeSessionId = uiState.activeSessionId,
                        persona = uiState.persona,
                        onSummarizeFileClick = {
                            lightHaptic()
                            if (uiState.inputText.isBlank()) {
                                onInputChanged("Tolong rangkum isi file ini dalam poin-poin utama yang mudah dipahami.")
                            }
                            openDocumentPicker()
                        },
                        onExplainPhotoClick = {
                            lightHaptic()
                            if (uiState.inputText.isBlank()) {
                                onInputChanged("Tolong jelaskan isi foto ini secara jelas dan ringkas.")
                            }
                            openImagePicker()
                        },
                        onHelpCodingClick = {
                            lightHaptic()
                            onQuickPromptClick(
                                "Tolong bantu saya menyelesaikan masalah koding. Tanyakan bahasa pemrograman dan kebutuhan kode yang sedang saya kerjakan."
                            )
                        }
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        items(
                            items = uiState.messages,
                            key = { it.id }
                        ) { message ->
                            if (message.sender == Sender.USER) {
                                UserMessageBubble(message = message)
                            } else {
                                AssistantMessageCard(
                                    message = message,
                                    isSpeaking = speakingMessageId == message.id,
                                    shouldAnimate = uiState.animatingMessageId == message.id,
                                    showRetry = message.isError &&
                                        uiState.messages.lastOrNull()?.id == message.id &&
                                        (uiState.lastFailedPrompt != null || uiState.lastFailedAttachment != null) &&
                                        !uiState.isLoading,
                                    onRetryClick = {
                                        lightHaptic()
                                        onRetryClick()
                                    },
                                    onToggleSpeakClick = {
                                        lightHaptic()
                                        ttsController.toggleSpeak(message.id, message.text)
                                    },
                                    onShareClick = {
                                        shareReply(message.text)
                                    },
                                    onCopyHaptic = ::lightHaptic,
                                    onAnimationFinished = {
                                        onMessageAnimationDone(message.id)
                                    }
                                )
                            }
                        }

                        if (uiState.isLoading) {
                            item(key = "thinking_indicator") {
                                AssistantThinkingIndicator()
                            }
                        }

                        item(key = "bottom_spacer") {
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }

    if (showThemeDialog) {
        ThemeSettingsDialog(
            currentTheme = uiState.themeMode,
            onSelectTheme = { mode ->
                lightHaptic()
                onSelectTheme(mode)
            },
            onDismiss = { showThemeDialog = false }
        )
    }

    if (showPersonaDialog) {
        PersonaSettingsDialog(
            currentPersona = uiState.persona,
            onSelectPersona = { persona ->
                lightHaptic()
                onSelectPersona(persona)
            },
            onDismiss = { showPersonaDialog = false }
        )
    }

    if (uiState.showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = onDismissClearHistoryDialog,
            title = {
                Text(
                    text = "Hapus semua riwayat?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Seluruh riwayat percakapan KING FEBRI yang tersimpan di perangkat ini akan dihapus permanen.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmClearHistory) {
                    Text(
                        text = "Hapus semua",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissClearHistoryDialog) {
                    Text(text = "Batal")
                }
            }
        )
    }
}

@Composable
private fun ChatHistoryDrawer(
    sessions: List<ChatSession>,
    activeSessionId: String?,
    themeMode: ThemeMode,
    persona: ResponsePersona,
    fontScaleOption: FontScaleOption,
    onNewChatClick: () -> Unit,
    onSelectSession: (String) -> Unit,
    onTogglePinSession: (String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onOpenThemeSettings: () -> Unit,
    onOpenPersonaSettings: () -> Unit,
    onSelectFontScale: (FontScaleOption) -> Unit,
    onClearHistoryClick: () -> Unit
) {
    val extras = FebriTheme.extras
    val activeSwatch = swatchForTheme(themeMode)
    var searchQuery by remember { mutableStateOf("") }

    val filteredSessions = remember(sessions, searchQuery) {
        val clean = searchQuery.trim()
        if (clean.isEmpty()) {
            sessions
        } else {
            sessions.filter { session ->
                session.title.contains(clean, ignoreCase = true) ||
                    session.messages.any { it.text.contains(clean, ignoreCase = true) }
            }
        }
    }

    ModalDrawerSheet(
        modifier = Modifier
            .width(308.dp)
            .fillMaxHeight(),
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        drawerContentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BrandLogoImage(
                    size = 32.dp,
                    cornerRadius = 9.dp
                )
                Text(
                    text = "KING FEBRI",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = if (extras.useMonospaceBrand) FontFamily.Monospace else FontFamily.SansSerif
                    ),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                onClick = onNewChatClick,
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = if (extras.isNeon) {
                    BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(
                            listOf(
                                extras.gradientStart.copy(alpha = 0.7f),
                                extras.accent.copy(alpha = 0.7f)
                            )
                        )
                    )
                } else {
                    null
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddComment,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = if (extras.isNeon) extras.accent else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Obrolan baru",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (sessions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Cari obrolan...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(
                                    if (extras.isNeon) extras.accent else MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Bersihkan pencarian",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Riwayat",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (filteredSessions.isEmpty()) {
                    item(key = "empty_history") {
                        Text(
                            text = if (searchQuery.isNotBlank()) {
                                "Tidak ada obrolan yang cocok."
                            } else {
                                "Belum ada riwayat obrolan."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                        )
                    }
                } else {
                    items(
                        items = filteredSessions,
                        key = { it.id }
                    ) { session ->
                        val isSelected = session.id == activeSessionId
                        Surface(
                            onClick = { onSelectSession(session.id) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = if (isSelected && extras.isNeon) {
                                BorderStroke(1.dp, extras.accent.copy(alpha = 0.45f))
                            } else {
                                null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (session.isPinned) {
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = "Disematkan",
                                        tint = if (extras.isNeon) extras.accent else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .padding(end = 2.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = session.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected || session.isPinned) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onTogglePinSession(session.id) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = if (session.isPinned) "Lepas sematan" else "Sematkan obrolan",
                                        tint = if (session.isPinned) {
                                            if (extras.isNeon) extras.accent else MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                        },
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteSession(session.id) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Hapus obrolan",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Text(
                text = "Pengaturan",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )

            // Tema Tampilan
            Surface(
                onClick = onOpenThemeSettings,
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = if (extras.isNeon) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tema tampilan",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = themeMode.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    ThemeSwatchDot(
                        background = activeSwatch.background,
                        start = activeSwatch.start,
                        end = activeSwatch.end,
                        size = 19.dp
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Mode Persona / Gaya Bicara
            Surface(
                onClick = onOpenPersonaSettings,
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = null,
                        tint = if (extras.isNeon) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Gaya bicara AI",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = persona.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Ukuran Teks (Kecil / Normal / Besar)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TextFields,
                        contentDescription = null,
                        tint = if (extras.isNeon) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FontScaleOption.entries.forEach { option ->
                            val selected = option == fontScaleOption
                            Surface(
                                onClick = { onSelectFontScale(option) },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) {
                                    if (extras.isNeon) extras.accent else MaterialTheme.colorScheme.primary
                                } else {
                                    Color.Transparent
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (sessions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    onClick = onClearHistoryClick,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = "Hapus semua riwayat",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeSettingsDialog(
    currentTheme: ThemeMode,
    onSelectTheme: (ThemeMode) -> Unit,
    onDismiss: () -> Unit
) {
    val extras = FebriTheme.extras
    val themeModes = ThemeMode.entries
    val listState = rememberLazyListState()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Pilih Tema Tampilan",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "${themeModes.size} tema tersedia (termasuk 5 tema 3D) • tersimpan otomatis",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = themeModes,
                    key = { it.name }
                ) { mode ->
                    val isSelected = mode == currentTheme
                    val swatch = swatchForTheme(mode)
                    Surface(
                        onClick = { onSelectTheme(mode) },
                        shape = cardShapeForTheme(is3D = mode.is3D, radius = 14.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.surfaceVariant
                        } else {
                            Color.Transparent
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.35.dp else 1.dp,
                            color = if (isSelected) {
                                if (mode.isNeon) swatch.end else MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ThemeSwatchDot(
                                background = swatch.background,
                                start = swatch.start,
                                end = swatch.end,
                                size = 28.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (mode.is3D) {
                                        Text(
                                            text = "3D",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            color = swatch.end
                                        )
                                    }
                                }
                                Text(
                                    text = mode.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Tema aktif",
                                    tint = if (extras.isNeon) extras.accent else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Selesai",
                    fontWeight = FontWeight.SemiBold,
                    color = if (extras.isNeon) extras.accent else MaterialTheme.colorScheme.primary
                )
            }
        }
    )
}

@Composable
private fun PersonaSettingsDialog(
    currentPersona: ResponsePersona,
    onSelectPersona: (ResponsePersona) -> Unit,
    onDismiss: () -> Unit
) {
    val extras = FebriTheme.extras

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        title = {
            Text(
                text = "Gaya Bicara KING FEBRI",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ResponsePersona.entries.forEach { persona ->
                    val isSelected = persona == currentPersona
                    Surface(
                        onClick = { onSelectPersona(persona) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent,
                        border = BorderStroke(
                            width = if (isSelected) 1.25.dp else 1.dp,
                            color = if (isSelected) {
                                if (extras.isNeon) extras.accent else MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = persona.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = persona.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Persona aktif",
                                    tint = if (extras.isNeon) extras.accent else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Selesai",
                    fontWeight = FontWeight.SemiBold,
                    color = if (extras.isNeon) extras.accent else MaterialTheme.colorScheme.primary
                )
            }
        }
    )
}

@Composable
private fun ThemeSwatchDot(
    background: Color,
    start: Color,
    end: Color,
    size: Dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(listOf(start, end)),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.42f)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(start, end)))
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmptyHomeState(
    activeSessionId: String?,
    persona: ResponsePersona,
    onSummarizeFileClick: () -> Unit,
    onExplainPhotoClick: () -> Unit,
    onHelpCodingClick: () -> Unit
) {
    val extras = FebriTheme.extras
    var greeting by remember(activeSessionId) {
        mutableStateOf(GreetingProvider.pickGreeting())
    }

    LaunchedEffect(activeSessionId) {
        while (true) {
            delay(15_000L)
            greeting = GreetingProvider.nextGreeting(greeting)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Glow tipis + efek kedalaman/tilt 3D ringan pada tema 3D
            FloatingLogoFrame(
                extras = extras,
                size = 100.dp,
                cornerRadius = 26.dp
            ) {
                BrandLogoImage(
                    size = 100.dp,
                    cornerRadius = 26.dp,
                    contentDescription = "Ikon KING FEBRI AI",
                    highlightBorder = extras.isNeon
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "KING FEBRI",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = if (extras.useMonospaceBrand) FontFamily.Monospace else FontFamily.SansSerif
                ),
                fontWeight = FontWeight.Bold,
                letterSpacing = if (extras.useMonospaceBrand) 1.5.sp else (-0.5).sp,
                color = if (extras.is3D) extras.accent else MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Mode ${persona.label}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                fontFamily = if (extras.useMonospaceBrand) FontFamily.Monospace else FontFamily.SansSerif
            )

            Spacer(modifier = Modifier.height(10.dp))

            AnimatedContent(
                targetState = greeting.text,
                transitionSpec = {
                    fadeIn(animationSpec = tween(420)) togetherWith
                        fadeOut(animationSpec = tween(280))
                },
                label = "dynamic_greeting"
            ) { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        lineHeight = 24.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 310.dp)
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeQuickChip(
                    icon = Icons.Rounded.Description,
                    label = "Rangkum file",
                    onClick = onSummarizeFileClick
                )
                HomeQuickChip(
                    icon = Icons.Rounded.Image,
                    label = "Jelaskan foto",
                    onClick = onExplainPhotoClick
                )
                HomeQuickChip(
                    icon = Icons.Rounded.Code,
                    label = "Bantu koding",
                    onClick = onHelpCodingClick
                )
            }
        }
    }
}

@Composable
private fun HomeQuickChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val extras = FebriTheme.extras
    Surface(
        onClick = onClick,
        shape = cardShapeForTheme(is3D = extras.is3D, radius = 20.dp),
        color = extras.aiCardSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (extras.isNeon) {
                extras.accent.copy(alpha = if (extras.is3D) 0.55f else 0.35f)
            } else {
                extras.aiCardBorder
            }
        ),
        modifier = Modifier.depth3DHighlight(extras)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (extras.isNeon) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun UserMessageBubble(message: ChatMessage) {
    val extras = FebriTheme.extras
    val attachment = message.attachment
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd
    ) {
        Surface(
            shape = cardShapeForTheme(is3D = extras.is3D, radius = 20.dp),
            color = extras.userBubbleSurface,
            border = BorderStroke(1.dp, extras.userBubbleBorder),
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .widthIn(max = 304.dp)
                .depth3DHighlight(extras)
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = if (attachment?.isImage == true && message.text.isBlank()) 8.dp else 15.dp,
                    vertical = if (attachment?.isImage == true && message.text.isBlank()) 8.dp else 12.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (attachment != null) {
                    SentAttachmentView(attachment = attachment)
                }
                if (message.text.isNotBlank()) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 1.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SentAttachmentView(attachment: ChatAttachment) {
    var previewBitmap by remember(attachment.id, attachment.localPath) {
        mutableStateOf<android.graphics.Bitmap?>(null)
    }

    LaunchedEffect(attachment.id, attachment.localPath) {
        if (attachment.isImage) {
            previewBitmap = withContext(Dispatchers.IO) {
                AttachmentProcessor.loadBitmapFromAttachment(attachment)
            }
        }
    }

    if (attachment.isImage && previewBitmap != null) {
        Image(
            bitmap = previewBitmap!!.asImageBitmap(),
            contentDescription = attachment.displayName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .widthIn(max = 240.dp)
                .height(170.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(
                    width = 0.75.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(14.dp)
                )
        )
    } else {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = attachmentIconFor(attachment),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.widthIn(max = 190.dp)) {
                    Text(
                        text = attachment.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = AttachmentProcessor.formatFileSize(attachment.sizeBytes),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun attachmentIconFor(attachment: ChatAttachment) = when {
    attachment.isImage -> Icons.Rounded.Image
    attachment.mimeType.equals("application/pdf", ignoreCase = true) ||
        attachment.displayName.endsWith(".pdf", ignoreCase = true) -> Icons.Rounded.PictureAsPdf
    else -> Icons.Rounded.Description
}

@Composable
private fun AssistantMessageCard(
    message: ChatMessage,
    isSpeaking: Boolean,
    shouldAnimate: Boolean,
    showRetry: Boolean,
    onRetryClick: () -> Unit,
    onToggleSpeakClick: () -> Unit,
    onShareClick: () -> Unit,
    onCopyHaptic: () -> Unit,
    onAnimationFinished: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    val extras = FebriTheme.extras
    var copied by remember { mutableStateOf(false) }

    // Efek muncul bertahap (typewriter ringan) khusus balasan baru
    var revealedText by remember(message.id, shouldAnimate) {
        mutableStateOf(if (shouldAnimate && !message.isError) "" else message.text)
    }
    var skipAnimation by remember(message.id) { mutableStateOf(false) }

    LaunchedEffect(message.id, shouldAnimate, skipAnimation) {
        if (!shouldAnimate || message.isError || skipAnimation) {
            revealedText = message.text
            if (shouldAnimate) onAnimationFinished()
            return@LaunchedEffect
        }
        val full = message.text
        val total = full.length
        // Adaptive step agar jawaban panjang tetap selesai cepat (~1.2–2 detik)
        val step = (total / 48).coerceAtLeast(3)
        var cursor = 0
        while (cursor < total && !skipAnimation) {
            cursor = (cursor + step).coerceAtMost(total)
            revealedText = full.substring(0, cursor)
            delay(20L)
        }
        revealedText = full
        onAnimationFinished()
    }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    val cardColor = if (message.isError) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        extras.aiCardSurface
    }
    val cardBorderColor = if (message.isError) {
        MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
    } else {
        extras.aiCardBorder
    }

    Surface(
        shape = cardShapeForTheme(is3D = extras.is3D, radius = 20.dp),
        color = cardColor,
        border = BorderStroke(1.dp, cardBorderColor),
        modifier = Modifier
            .fillMaxWidth()
            .depth3DHighlight(extras)
            .clickable(
                enabled = shouldAnimate && revealedText.length < message.text.length,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                skipAnimation = true
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (message.isError) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        BrandLogoImage(
                            size = 26.dp,
                            cornerRadius = 7.dp
                        )
                    }

                    Text(
                        text = "KING FEBRI",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = if (extras.useMonospaceBrand) FontFamily.Monospace else FontFamily.SansSerif
                        ),
                        fontWeight = FontWeight.SemiBold,
                        color = if (message.isError) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else if (extras.isNeon) {
                            extras.accent
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }

                if (!message.isError) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (copied) {
                            Text(
                                text = "Disalin",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (extras.isNeon) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(end = 2.dp)
                            )
                        }
                        IconButton(
                            onClick = onToggleSpeakClick,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                contentDescription = if (isSpeaking) "Hentikan baca keras" else "Bacakan balasan",
                                tint = if (isSpeaking) {
                                    extras.accent
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(
                            onClick = onShareClick,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Bagikan balasan",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                onCopyHaptic()
                                clipboardManager.setText(AnnotatedString(message.text))
                                copied = true
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                contentDescription = if (copied) "Disalin" else "Salin balasan",
                                tint = if (copied && extras.isNeon) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            if (message.isError) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                AnimatedVisibility(
                    visible = showRetry,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    TextButton(
                        onClick = onRetryClick,
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Coba lagi",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                FormattedMessageText(
                    rawText = revealedText,
                    textColor = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun AssistantThinkingIndicator() {
    val extras = FebriTheme.extras
    val transition = rememberInfiniteTransition(label = "thinking")
    val pulse by transition.animateFloat(
        initialValue = 0.28f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Surface(
        shape = cardShapeForTheme(is3D = extras.is3D, radius = 20.dp),
        color = extras.aiCardSurface,
        border = BorderStroke(1.dp, extras.aiCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .depth3DHighlight(extras)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BrandLogoImage(
                size = 26.dp,
                cornerRadius = 7.dp
            )

            Box(
                modifier = Modifier
                    .size(9.dp)
                    .alpha(pulse)
                    .clip(CircleShape)
                    .background(if (extras.isNeon) extras.accent else MaterialTheme.colorScheme.onBackground)
            )
            Text(
                text = "KING FEBRI sedang berpikir...",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = if (extras.useMonospaceBrand) FontFamily.Monospace else FontFamily.SansSerif
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BrandLogoImage(
    size: Dp,
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    highlightBorder: Boolean = false
) {
    val extras = FebriTheme.extras
    val shape = RoundedCornerShape(cornerRadius)
    val borderModifier = if (highlightBorder) {
        Modifier.border(
            width = 1.35.dp,
            brush = Brush.linearGradient(listOf(extras.gradientStart, extras.accent)),
            shape = shape
        )
    } else {
        Modifier.border(
            width = 0.75.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
            shape = shape
        )
    }
    Image(
        painter = painterResource(id = R.drawable.febri_ai_logo),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(shape)
            .then(borderModifier)
    )
}

@Composable
private fun ChatComposerBar(
    inputText: String,
    pendingAttachment: ChatAttachment?,
    isProcessingAttachment: Boolean,
    attachmentError: String?,
    canSend: Boolean,
    isLoading: Boolean,
    isListening: Boolean,
    partialTranscript: String,
    voiceError: String?,
    showOpenAppSettings: Boolean,
    onInputChanged: (String) -> Unit,
    onSendClick: () -> Unit,
    onMicClick: () -> Unit,
    onCancelVoiceClick: () -> Unit,
    onDismissVoiceError: () -> Unit,
    onOpenAppSettingsClick: () -> Unit,
    onPickImageClick: () -> Unit,
    onPickDocumentClick: () -> Unit,
    onRemoveAttachment: () -> Unit,
    onDismissAttachmentError: () -> Unit
) {
    val extras = FebriTheme.extras
    var showAttachMenu by remember { mutableStateOf(false) }

    val hasContentToSend = inputText.isNotBlank() || pendingAttachment != null
    val showSendButton = hasContentToSend || isLoading

    val listeningTransition = rememberInfiniteTransition(label = "listening")
    val micPulse by listeningTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic_pulse"
    )

    val capsuleShape = RoundedCornerShape(28.dp)
    val capsuleBorderBrush = Brush.horizontalGradient(
        colors = if (isListening) {
            listOf(extras.accent, extras.gradientStart)
        } else {
            listOf(extras.composerBorderStart, extras.composerBorderEnd)
        }
    )

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AnimatedVisibility(visible = voiceError != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(
                            start = 12.dp,
                            end = 6.dp,
                            top = 8.dp,
                            bottom = if (showOpenAppSettings) 4.dp else 8.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = voiceError.orEmpty(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onDismissVoiceError,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Tutup pesan suara",
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        if (showOpenAppSettings) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = onOpenAppSettingsClick,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "Buka Pengaturan",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = isListening) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = extras.aiCardSurface,
                    border = BorderStroke(1.dp, extras.accent.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .alpha(micPulse)
                                .clip(CircleShape)
                                .background(extras.accent)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Mendengarkan...",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = extras.accent
                            )
                            if (partialTranscript.isNotBlank()) {
                                Text(
                                    text = partialTranscript,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        TextButton(
                            onClick = onCancelVoiceClick,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Batal",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = attachmentError != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = attachmentError.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onDismissAttachmentError,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Tutup pesan error",
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = isProcessingAttachment) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = if (extras.isNeon) extras.accent else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Menyiapkan lampiran...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            AnimatedVisibility(visible = pendingAttachment != null) {
                if (pendingAttachment != null) {
                    PendingAttachmentPreview(
                        attachment = pendingAttachment,
                        onRemoveClick = onRemoveAttachment
                    )
                }
            }

            Surface(
                shape = capsuleShape,
                color = extras.composerSurface,
                border = BorderStroke(
                    width = if (extras.isNeon || isListening) 1.25.dp else 1.dp,
                    brush = capsuleBorderBrush
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(capsuleShape)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box {
                            IconButton(
                                onClick = { showAttachMenu = true },
                                enabled = !isLoading && !isProcessingAttachment,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AttachFile,
                                    contentDescription = "Lampirkan foto atau file",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(21.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = showAttachMenu,
                                onDismissRequest = { showAttachMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Foto / Gambar") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Image,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        showAttachMenu = false
                                        onPickImageClick()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("File / Dokumen (PDF, teks)") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Description,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        showAttachMenu = false
                                        onPickDocumentClick()
                                    }
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (inputText.isEmpty()) {
                                Text(
                                    text = when {
                                        isListening -> "Bicara sekarang..."
                                        pendingAttachment != null -> "Tambahkan pesan (opsional)..."
                                        else -> "Tanya KING FEBRI..."
                                    },
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            BasicTextField(
                                value = inputText,
                                onValueChange = onInputChanged,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(
                                    if (extras.isNeon) extras.accent else MaterialTheme.colorScheme.onSurface
                                ),
                                maxLines = 5,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (showSendButton) {
                            FilledIconButton(
                                onClick = onSendClick,
                                enabled = canSend,
                                modifier = Modifier.size(40.dp),
                                shape = CircleShape,
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    disabledContainerColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f),
                                    disabledContentColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                if (isLoading) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(MaterialTheme.colorScheme.surface)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowUpward,
                                        contentDescription = "Kirim pesan",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        } else {
                            FilledIconButton(
                                onClick = onMicClick,
                                enabled = !isProcessingAttachment,
                                modifier = Modifier.size(40.dp),
                                shape = CircleShape,
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = if (isListening) {
                                        extras.accent
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    contentColor = if (isListening) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else if (extras.isNeon) {
                                        extras.accent
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            ) {
                                Icon(
                                    imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                    contentDescription = if (isListening) "Hentikan rekaman suara" else "Input suara",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Aksen garis neon tipis di bagian bawah kapsul (tanpa blur)
                    if (extras.isNeon || isListening) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp)
                                .height(2.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            extras.composerBorderStart.copy(alpha = 0.85f),
                                            extras.composerBorderEnd.copy(alpha = 0.95f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PendingAttachmentPreview(
    attachment: ChatAttachment,
    onRemoveClick: () -> Unit
) {
    var previewBitmap by remember(attachment.id, attachment.localPath) {
        mutableStateOf<android.graphics.Bitmap?>(null)
    }

    LaunchedEffect(attachment.id, attachment.localPath) {
        if (attachment.isImage) {
            previewBitmap = withContext(Dispatchers.IO) {
                AttachmentProcessor.loadBitmapFromAttachment(attachment)
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (attachment.isImage && previewBitmap != null) {
                Image(
                    bitmap = previewBitmap!!.asImageBitmap(),
                    contentDescription = attachment.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(
                            width = 0.75.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(10.dp)
                        )
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = attachmentIconFor(attachment),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = attachment.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = AttachmentProcessor.formatFileSize(attachment.sizeBytes) +
                        if (attachment.isImage) " • Terkompresi" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = onRemoveClick,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Hapus lampiran",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
