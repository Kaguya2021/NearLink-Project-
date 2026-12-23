package com.local.messenger.domain.model

enum class TransferDirection {
    INCOMING,
    OUTGOING,
}

/**
 * Запись активной или завершённой передачи файла для вкладки TransferTab.
 */
data class FileTransferItem(
    val id: String,
    val chatId: String,
    val peerId: String,
    val peerName: String,
    val attachment: Attachment,
    val direction: TransferDirection,
    val status: TransferStatus,
    val progressPercent: Int,
    val speedLabel: String = "",
    val errorMessage: String? = null,
)
