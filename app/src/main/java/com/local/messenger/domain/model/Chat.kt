package com.local.messenger.domain.model

enum class ChatType {
    DIRECT,
    GROUP,
}

/**
 * Модель диалога или группового чата внутри локальной сети LOCAL.
 */
data class Chat(
    val id: String,
    val title: String,
    val type: ChatType,
    val participants: List<User>,
    val lastMessage: Message,
    val unreadCount: Int,
    val avatarInitials: String,
    val avatarColorIndex: Int,
    val isDemoPreview: Boolean = false,
)
