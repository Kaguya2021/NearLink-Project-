package com.local.messenger.domain.repository

import com.local.messenger.domain.model.Attachment
import com.local.messenger.domain.model.FileTransferItem
import kotlinx.coroutines.flow.StateFlow

/**
 * Контракт локальной передачи файлов.
 * В этапе 5 реализован через DemoFileTransferGateway.
 * В этапе 7 сюда подключается реальный Wi-Fi LAN транспорт.
 */
interface FileTransferGateway {
    val transfers: StateFlow<List<FileTransferItem>>

    suspend fun enqueueSend(
        chatId: String,
        recipientId: String,
        recipientName: String,
        attachment: Attachment,
    ): FileTransferItem

    fun cancelTransfer(transferId: String)
    fun retryTransfer(transferId: String)
    fun clearCompleted()
}
