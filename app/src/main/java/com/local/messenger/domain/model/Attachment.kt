package com.local.messenger.domain.model

enum class AttachmentType {
    IMAGE,
    VIDEO,
    DOCUMENT,
}

enum class TransferStatus {
    QUEUED,
    TRANSFERRING,
    COMPLETED,
    FAILED,
    CANCELLED,
}

/**
 * Модель локального вложения (фото, видео или документ).
 */
data class Attachment(
    val id: String,
    val type: AttachmentType,
    val name: String,
    val uriString: String,
    val mimeType: String,
    val sizeBytes: Long,
    val width: Int? = null,
    val height: Int? = null,
    val durationMs: Long? = null,
    val thumbnailUri: String? = null,
    val transferStatus: TransferStatus = TransferStatus.COMPLETED,
    val progressPercent: Int = 100,
    val isIncoming: Boolean = false,
    val senderId: String = "",
    val senderName: String = "",
    val chatId: String = "",
    val createdAtLabel: String = "",
    val isDemo: Boolean = false,
)
