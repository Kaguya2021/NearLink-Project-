package com.local.messenger.feature.chatdetail

import android.content.ActivityNotFoundException
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.ArrowDownIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.data.local.LocalMediaStorage
import com.local.messenger.domain.model.Attachment
import com.local.messenger.domain.model.AttachmentType
import com.local.messenger.domain.model.ChatType
import com.local.messenger.feature.chatdetail.components.AttachmentPickerSheet
import com.local.messenger.feature.chatdetail.components.ChatTopBar
import com.local.messenger.feature.chatdetail.components.ChatWallpaperBackground
import com.local.messenger.feature.settings.SettingsViewModel
import com.local.messenger.feature.chatdetail.components.DateDividerPill
import com.local.messenger.feature.chatdetail.components.MessageBubble
import com.local.messenger.feature.chatdetail.components.MessageContextMenu
import com.local.messenger.feature.chatdetail.components.MessageInfoDialog
import com.local.messenger.feature.chatdetail.components.MessageInputBar
import com.local.messenger.feature.chatdetail.components.PendingAttachmentsBar
import com.local.messenger.feature.chatdetail.components.ReplyPreviewBar
import com.local.messenger.feature.chats.ChatsViewModel
import kotlinx.coroutines.launch

@Composable
fun ChatDetailScreen(
    chatId: String,
    chatsViewModel: ChatsViewModel,
    onBackClick: () -> Unit,
    onInfoClick: () -> Unit,
    onOpenMediaViewer: (attachmentId: String) -> Unit,
    settingsViewModel: SettingsViewModel,
    detailViewModel: ChatDetailViewModel = viewModel(),
) {
    val chatsState by chatsViewModel.uiState.collectAsStateWithLifecycle()
    val detailState by detailViewModel.uiState.collectAsStateWithLifecycle()
    val appSettings by settingsViewModel.settings.collectAsStateWithLifecycle()

    val context = LocalContext.current.applicationContext
    val mediaStorage = remember(context) { LocalMediaStorage(context) }

    val chat = chatsState.chatById(chatId)
    val messages = chatsState.messagesFor(chatId)

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboard = LocalClipboardManager.current

    val copiedText = stringResource(R.string.chat_copied_notice)
    val deletedText = stringResource(R.string.chat_deleted_notice)
    val importErrorText = stringResource(R.string.attachment_import_error)
    val openErrorText = stringResource(R.string.attachment_open_error)
    val demoNoFileText = stringResource(R.string.attachment_demo_no_file)

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 6),
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val imported = uris.mapNotNull { uri ->
                    mediaStorage.importUri(
                        uri = uri,
                        forcedType = AttachmentType.IMAGE,
                        chatId = chatId,
                        senderName = chatsState.myProfile.displayName,
                        compressPhotos = appSettings.compressPhotosBeforeSend,
                    )
                }
                if (imported.isNotEmpty()) {
                    detailViewModel.addPendingAttachments(imported)
                } else {
                    snackbarHostState.showSnackbar(importErrorText)
                }
            }
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val imported = mediaStorage.importUri(
                    uri = uri,
                    forcedType = AttachmentType.VIDEO,
                    chatId = chatId,
                    senderName = chatsState.myProfile.displayName,
                )
                if (imported != null) {
                    detailViewModel.addPendingAttachments(listOf(imported))
                } else {
                    snackbarHostState.showSnackbar(importErrorText)
                }
            }
        }
    }

    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val imported = uris.mapNotNull { uri ->
                    mediaStorage.importUri(
                        uri = uri,
                        forcedType = AttachmentType.DOCUMENT,
                        chatId = chatId,
                        senderName = chatsState.myProfile.displayName,
                        compressPhotos = appSettings.compressPhotosBeforeSend,
                    )
                }
                if (imported.isNotEmpty()) {
                    detailViewModel.addPendingAttachments(imported)
                } else {
                    snackbarHostState.showSnackbar(importErrorText)
                }
            }
        }
    }

    BackHandler(enabled = detailState.showEmojiPanel) {
        detailViewModel.hideEmojiPanel()
    }

    LaunchedEffect(chatId) {
        chatsViewModel.markChatAsRead(chatId)
        if (messages.isNotEmpty()) {
            listState.scrollToItem(messages.lastIndex)
        }
    }

    val isAtBottom by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = listState.layoutInfo.totalItemsCount
            total == 0 || lastVisible >= total - 2
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty() && isAtBottom) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    if (chat == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalColors.Background),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "Чат не найден", color = LocalColors.TextSecondary)
        }
        return
    }

    val isGroup = chat.type == ChatType.GROUP

    val handleAttachmentClick: (Attachment) -> Unit = { att ->
        if (att.type == AttachmentType.DOCUMENT) {
            val result = mediaStorage.openAttachmentExternally(att)
            result.onFailure { err ->
                scope.launch {
                    val msg = when {
                        err.message == "demo_no_file" -> demoNoFileText
                        err is ActivityNotFoundException -> openErrorText
                        else -> openErrorText
                    }
                    snackbarHostState.showSnackbar(msg)
                }
            }
        } else {
            onOpenMediaViewer(att.id)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LocalColors.Background)
            .navigationBarsPadding()
            .imePadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ChatTopBar(
                chat = chat,
                onBackClick = onBackClick,
                onInfoClick = onInfoClick,
                onScrollToBottomClick = {
                    if (messages.isNotEmpty()) {
                        scope.launch { listState.animateScrollToItem(messages.lastIndex) }
                    }
                },
                onClearHistoryClick = { chatsViewModel.clearChatHistory(chatId) },
            )

            ChatWallpaperBackground(
                wallpaper = appSettings.chatWallpaper,
                modifier = Modifier.weight(1f),
            ) {
                if (messages.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.chat_empty_messages),
                            color = LocalColors.TextMuted,
                            fontSize = 14.5.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 12.dp),
                    ) {
                        itemsIndexed(
                            items = messages,
                            key = { _, msg -> msg.id },
                        ) { index, message ->
                            val previous = messages.getOrNull(index - 1)
                            val showDateDivider = previous == null || previous.dateLabel != message.dateLabel
                            val showSenderInfo = previous == null ||
                                previous.senderId != message.senderId ||
                                showDateDivider

                            if (showDateDivider) {
                                DateDividerPill(label = message.dateLabel)
                            }

                            MessageBubble(
                                message = message,
                                isGroupChat = isGroup,
                                showSenderInfo = showSenderInfo,
                                isSelected = detailState.contextMenuMessage?.id == message.id,
                                onLongPress = { detailViewModel.openContextMenu(message) },
                                onReactionClick = { emoji ->
                                    chatsViewModel.toggleReaction(chatId, message.id, emoji)
                                },
                                onAttachmentClick = handleAttachmentClick,
                                fontScale = appSettings.messageFontScale,
                                cornerStyle = appSettings.bubbleCornerStyle,
                            )
                        }
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = messages.isNotEmpty() && !isAtBottom,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 14.dp, bottom = 12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(LocalColors.SurfaceElevated)
                            .border(1.dp, LocalColors.HairlineBorder, CircleShape)
                            .clickable {
                                scope.launch { listState.animateScrollToItem(messages.lastIndex) }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        ArrowDownIcon(
                            tint = LocalColors.CyanAccent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            AnimatedVisibility(visible = detailState.replyingTo != null) {
                detailState.replyingTo?.let { reply ->
                    ReplyPreviewBar(
                        replyTo = reply,
                        onCancelClick = detailViewModel::cancelReply,
                    )
                }
            }

            AnimatedVisibility(visible = detailState.pendingAttachments.isNotEmpty()) {
                PendingAttachmentsBar(
                    attachments = detailState.pendingAttachments,
                    onRemove = detailViewModel::removePendingAttachment,
                )
            }

            MessageInputBar(
                text = detailState.inputText,
                hasPendingAttachments = detailState.pendingAttachments.isNotEmpty(),
                sendOnEnter = appSettings.sendOnEnter,
                showEmojiPanel = detailState.showEmojiPanel,
                onTextChange = detailViewModel::onInputChange,
                onSendClick = {
                    val (draft, reply, atts) = detailViewModel.consumeDraftForSend()
                    chatsViewModel.sendMessage(chatId, draft, reply, atts)
                    scope.launch {
                        val updatedSize = chatsViewModel.uiState.value.messagesFor(chatId).size
                        if (updatedSize > 0) {
                            listState.animateScrollToItem(updatedSize - 1)
                        }
                    }
                },
                onAttachClick = detailViewModel::openAttachSheet,
                onToggleEmojiClick = detailViewModel::toggleEmojiPanel,
                onEmojiSelected = detailViewModel::appendEmoji,
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 76.dp, start = 16.dp, end = 16.dp),
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = LocalColors.SurfaceElevated,
                contentColor = LocalColors.TextPrimary,
                shape = RoundedCornerShape(LocalRadii.Sm),
            )
        }
    }

    if (detailState.showAttachSheet) {
        AttachmentPickerSheet(
            onDismiss = detailViewModel::dismissAttachSheet,
            onPickPhoto = {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onPickVideo = {
                videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
            },
            onPickDocument = {
                documentPicker.launch(arrayOf("*/*"))
            },
        )
    }

    detailState.contextMenuMessage?.let { target ->
        MessageContextMenu(
            message = target,
            onDismiss = detailViewModel::dismissContextMenu,
            onReactionSelected = { emoji ->
                chatsViewModel.toggleReaction(chatId, target.id, emoji)
                detailViewModel.dismissContextMenu()
            },
            onReplyClick = { detailViewModel.startReply(target) },
            onCopyClick = {
                val textToCopy = target.text.ifBlank {
                    target.attachments.joinToString("\n") { it.name }
                }
                clipboard.setText(AnnotatedString(textToCopy))
                detailViewModel.dismissContextMenu()
                scope.launch { snackbarHostState.showSnackbar(copiedText) }
            },
            onInfoClick = { detailViewModel.openMessageInfo(target) },
            onDeleteClick = {
                chatsViewModel.deleteOwnMessage(chatId, target.id)
                detailViewModel.dismissContextMenu()
                scope.launch { snackbarHostState.showSnackbar(deletedText) }
            },
        )
    }

    detailState.infoMessage?.let { target ->
        MessageInfoDialog(
            message = target,
            onDismiss = detailViewModel::dismissMessageInfo,
        )
    }
}
