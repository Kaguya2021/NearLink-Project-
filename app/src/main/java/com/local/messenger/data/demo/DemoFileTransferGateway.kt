package com.local.messenger.data.demo

import com.local.messenger.domain.model.Attachment
import com.local.messenger.domain.model.AttachmentType
import com.local.messenger.domain.model.FileTransferItem
import com.local.messenger.domain.model.TransferDirection
import com.local.messenger.domain.model.TransferStatus
import com.local.messenger.domain.repository.FileTransferGateway
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Демо-реализация локальной передачи файлов с симуляцией прогресса (0% → 100%).
 * Не использует сокеты или интернет — реальный Wi-Fi транспорт подключается в Part 7.
 */
class DemoFileTransferGateway : FileTransferGateway {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val jobs = mutableMapOf<String, Job>()

    private val _transfers = MutableStateFlow(buildInitialDemoTransfers())
    override val transfers: StateFlow<List<FileTransferItem>> = _transfers.asStateFlow()

    override suspend fun enqueueSend(
        chatId: String,
        recipientId: String,
        recipientName: String,
        attachment: Attachment,
    ): FileTransferItem {
        val transferId = "tr_${UUID.randomUUID()}"
        val item = FileTransferItem(
            id = transferId,
            chatId = chatId,
            peerId = recipientId,
            peerName = recipientName,
            attachment = attachment.copy(
                transferStatus = TransferStatus.QUEUED,
                progressPercent = 0,
                chatId = chatId,
            ),
            direction = TransferDirection.OUTGOING,
            status = TransferStatus.QUEUED,
            progressPercent = 0,
            speedLabel = "Локальная очередь",
        )
        _transfers.update { listOf(item) + it }
        startSimulation(transferId)
        return item
    }

    override fun cancelTransfer(transferId: String) {
        jobs.remove(transferId)?.cancel()
        _transfers.update { list ->
            list.map { item ->
                if (item.id == transferId &&
                    (item.status == TransferStatus.QUEUED || item.status == TransferStatus.TRANSFERRING)
                ) {
                    item.copy(
                        status = TransferStatus.CANCELLED,
                        speedLabel = "",
                        attachment = item.attachment.copy(transferStatus = TransferStatus.CANCELLED),
                    )
                } else {
                    item
                }
            }
        }
    }

    override fun retryTransfer(transferId: String) {
        val target = _transfers.value.firstOrNull { it.id == transferId } ?: return
        if (target.status != TransferStatus.FAILED && target.status != TransferStatus.CANCELLED) return
        _transfers.update { list ->
            list.map { item ->
                if (item.id == transferId) {
                    item.copy(
                        status = TransferStatus.QUEUED,
                        progressPercent = 0,
                        speedLabel = "Повтор…",
                        errorMessage = null,
                        attachment = item.attachment.copy(
                            transferStatus = TransferStatus.QUEUED,
                            progressPercent = 0,
                        ),
                    )
                } else {
                    item
                }
            }
        }
        startSimulation(transferId)
    }

    override fun clearCompleted() {
        _transfers.update { list ->
            list.filterNot { it.status == TransferStatus.COMPLETED }
        }
    }

    private fun startSimulation(transferId: String) {
        jobs[transferId]?.cancel()
        jobs[transferId] = scope.launch {
            delay(220L)
            for (step in listOf(18, 37, 56, 74, 91, 100)) {
                val isDone = step >= 100
                _transfers.update { list ->
                    list.map { item ->
                        if (item.id != transferId) {
                            item
                        } else {
                            val newStatus = if (isDone) TransferStatus.COMPLETED else TransferStatus.TRANSFERRING
                            val speed = if (isDone) "Локально (демо)" else "14.2 МБ/с · демо"
                            item.copy(
                                status = newStatus,
                                progressPercent = step,
                                speedLabel = speed,
                                attachment = item.attachment.copy(
                                    transferStatus = newStatus,
                                    progressPercent = step,
                                ),
                            )
                        }
                    }
                }
                if (!isDone) delay(360L)
            }
            jobs.remove(transferId)
        }
    }

    private fun buildInitialDemoTransfers(): List<FileTransferItem> {
        return listOf(
            FileTransferItem(
                id = "demo_tr_1",
                chatId = "demo_chat_1",
                peerId = "demo_user_1",
                peerName = "Алина Смирнова",
                attachment = Attachment(
                    id = "demo_att_doc_1",
                    type = AttachmentType.DOCUMENT,
                    name = "Маршрут_выезда.pdf",
                    uriString = "",
                    mimeType = "application/pdf",
                    sizeBytes = 1_840_220L,
                    transferStatus = TransferStatus.COMPLETED,
                    progressPercent = 100,
                    isIncoming = true,
                    senderId = "demo_user_1",
                    senderName = "Алина",
                    chatId = "demo_chat_1",
                    createdAtLabel = "12:40",
                    isDemo = true,
                ),
                direction = TransferDirection.INCOMING,
                status = TransferStatus.COMPLETED,
                progressPercent = 100,
                speedLabel = "Демо-файл",
            ),
            FileTransferItem(
                id = "demo_tr_2",
                chatId = "demo_chat_4",
                peerId = "demo_user_4",
                peerName = "Марина Ким",
                attachment = Attachment(
                    id = "demo_att_doc_2",
                    type = AttachmentType.DOCUMENT,
                    name = "Конспект_лабораторная_304.docx",
                    uriString = "",
                    mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    sizeBytes = 428_510L,
                    transferStatus = TransferStatus.COMPLETED,
                    progressPercent = 100,
                    isIncoming = true,
                    senderId = "demo_user_4",
                    senderName = "Марина",
                    chatId = "demo_chat_4",
                    createdAtLabel = "10:15",
                    isDemo = true,
                ),
                direction = TransferDirection.INCOMING,
                status = TransferStatus.COMPLETED,
                progressPercent = 100,
                speedLabel = "Демо-файл",
            ),
        )
    }
}
