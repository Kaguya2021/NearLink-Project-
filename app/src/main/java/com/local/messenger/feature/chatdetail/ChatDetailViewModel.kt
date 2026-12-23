package com.local.messenger.feature.chatdetail

import androidx.lifecycle.ViewModel
import com.local.messenger.domain.model.Attachment
import com.local.messenger.domain.model.Message
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ChatDetailUiState(
    val inputText: String = "",
    val pendingAttachments: List<Attachment> = emptyList(),
    val replyingTo: Message? = null,
    val contextMenuMessage: Message? = null,
    val infoMessage: Message? = null,
    val showEmojiPanel: Boolean = false,
    val showAttachSheet: Boolean = false,
)

class ChatDetailViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ChatDetailUiState())
    val uiState: StateFlow<ChatDetailUiState> = _uiState.asStateFlow()

    fun onInputChange(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun appendEmoji(emoji: String) {
        _uiState.update { it.copy(inputText = it.inputText + emoji) }
    }

    fun toggleEmojiPanel() {
        _uiState.update { it.copy(showEmojiPanel = !it.showEmojiPanel) }
    }

    fun hideEmojiPanel() {
        _uiState.update { it.copy(showEmojiPanel = false) }
    }

    fun openAttachSheet() {
        _uiState.update { it.copy(showAttachSheet = true, showEmojiPanel = false) }
    }

    fun dismissAttachSheet() {
        _uiState.update { it.copy(showAttachSheet = false) }
    }

    fun addPendingAttachments(items: List<Attachment>) {
        if (items.isEmpty()) return
        _uiState.update { it.copy(pendingAttachments = it.pendingAttachments + items) }
    }

    fun removePendingAttachment(attachmentId: String) {
        _uiState.update { state ->
            state.copy(pendingAttachments = state.pendingAttachments.filterNot { it.id == attachmentId })
        }
    }

    fun startReply(message: Message) {
        _uiState.update { it.copy(replyingTo = message, contextMenuMessage = null) }
    }

    fun cancelReply() {
        _uiState.update { it.copy(replyingTo = null) }
    }

    fun openContextMenu(message: Message) {
        _uiState.update { it.copy(contextMenuMessage = message) }
    }

    fun dismissContextMenu() {
        _uiState.update { it.copy(contextMenuMessage = null) }
    }

    fun openMessageInfo(message: Message) {
        _uiState.update { it.copy(infoMessage = message, contextMenuMessage = null) }
    }

    fun dismissMessageInfo() {
        _uiState.update { it.copy(infoMessage = null) }
    }

    fun consumeDraftForSend(): Triple<String, Message?, List<Attachment>> {
        val snapshot = _uiState.value
        _uiState.update {
            it.copy(
                inputText = "",
                replyingTo = null,
                pendingAttachments = emptyList(),
            )
        }
        return Triple(snapshot.inputText, snapshot.replyingTo, snapshot.pendingAttachments)
    }
}
