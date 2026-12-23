package com.local.messenger.domain.model

enum class MessageStatus {
    SENDING,
    SENT,
    DELIVERED,
    READ,
}

/**
 * Модель локального сообщения для списка чатов, окна переписки и вложений.
 */
data class Message(
    val id: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val timestampLabel: String,
    val isFromCurrentUser: Boolean = false,
    val dateLabel: String = "Сегодня",
    val status: MessageStatus = MessageStatus.SENT,
    val replyToMessageId: String? = null,
    val replyToSenderName: String? = null,
    val replyToText: String? = null,
    val reactions: Map<String, Int> = emptyMap(),
    val myReactions: Set<String> = emptySet(),
    val senderInitials: String = "",
    val senderAvatarColorIndex: Int = 0,
    val isDemo: Boolean = false,
    val attachments: List<Attachment> = emptyList(),
)
