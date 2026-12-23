package com.local.messenger.data.network

import com.local.messenger.data.demo.DemoFileTransferGateway
import com.local.messenger.data.local.LocalMediaStorage
import com.local.messenger.data.local.LocalSettingsStorage
import com.local.messenger.domain.model.Attachment
import com.local.messenger.domain.model.AttachmentType
import com.local.messenger.domain.model.FileTransferItem
import com.local.messenger.domain.model.NetworkEvent
import com.local.messenger.domain.model.NetworkFileOffer
import com.local.messenger.domain.model.TransferDirection
import com.local.messenger.domain.model.TransferStatus
import com.local.messenger.domain.repository.FileTransferGateway
import com.local.messenger.domain.repository.LocalNetworkGateway
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

data class IncomingFileMessage(
    val chatId: String,
    val senderId: String,
    val senderName: String,
    val attachment: Attachment,
)

/**
 * Реальная передача фото, видео и документов чанками по 64 КБ поверх LocalNetworkGateway.
 * В оффлайн/демо-режиме (без активной Wi-Fi сессии) делегирует отправку в DemoFileTransferGateway.
 */
class RealFileTransferGateway(
    private val networkGateway: LocalNetworkGateway,
    private val mediaStorage: LocalMediaStorage,
    private val settingsStorage: LocalSettingsStorage,
    private val demoFallback: DemoFileTransferGateway = DemoFileTransferGateway(),
) : FileTransferGateway {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _transfers = MutableStateFlow<List<FileTransferItem>>(emptyList())
    override val transfers: StateFlow<List<FileTransferItem>> = _transfers.asStateFlow()

    private val _incomingMessages = MutableSharedFlow<IncomingFileMessage>(extraBufferCapacity = 64)
    val incomingMessages: SharedFlow<IncomingFileMessage> = _incomingMessages.asSharedFlow()

    private val activeSendJobs = ConcurrentHashMap<String, Job>()
    private val incomingSessions = ConcurrentHashMap<String, IncomingSession>()

    private class IncomingSession(
        val offer: NetworkFileOffer,
        val targetFile: File,
        val output: FileOutputStream,
        var receivedBytes: Long = 0L,
        val startMs: Long = System.currentTimeMillis(),
        var lastUiUpdateMs: Long = 0L,
    )

    init {
        scope.launch {
            demoFallback.transfers.collect { demoList ->
                if (!networkGateway.sessionSnapshot.value.isRealSession) {
                    _transfers.value = demoList
                }
            }
        }
        scope.launch {
            networkGateway.incomingEvents.collect { event ->
                when (event) {
                    is NetworkEvent.FileOfferReceived -> handleFileOffer(event.offer)
                    is NetworkEvent.FileChunkReceived -> handleFileChunk(event.transferId, event.data)
                    is NetworkEvent.FileCompleteReceived -> handleFileComplete(event.transferId)
                    is NetworkEvent.FileCancelReceived -> handleFileCancel(event.transferId, event.reason)
                    is NetworkEvent.Disconnected -> {
                        if (!networkGateway.sessionSnapshot.value.isRealSession) {
                            _transfers.value = demoFallback.transfers.value
                        }
                    }
                    is NetworkEvent.RoomJoined -> {
                        _transfers.value = emptyList()
                    }
                    else -> Unit
                }
            }
        }
    }

    override suspend fun enqueueSend(
        chatId: String,
        recipientId: String,
        recipientName: String,
        attachment: Attachment,
    ): FileTransferItem {
        val snap = networkGateway.sessionSnapshot.value
        if (!snap.isRealSession) {
            return demoFallback.enqueueSend(chatId, recipientId, recipientName, attachment)
        }

        val transferId = "tr_${UUID.randomUUID()}"
        val isGroup = recipientId.startsWith("room_") || chatId == snap.roomInfo?.id || chatId.startsWith("group_")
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
            speedLabel = "Подготовка…",
        )
        _transfers.update { listOf(item) + it }
        startRealSend(item, isGroup = isGroup, myUserId = snap.myUserId)
        return item
    }

    private fun startRealSend(item: FileTransferItem, isGroup: Boolean, myUserId: String) {
        activeSendJobs[item.id]?.cancel()
        activeSendJobs[item.id] = scope.launch {
            val file = mediaStorage.resolveLocalFileByUri(item.attachment.uriString)
            if (file == null || !file.exists()) {
                updateTransfer(item.id, TransferStatus.FAILED, 0, "", "Файл не найден на устройстве")
                return@launch
            }

            val totalBytes = file.length().coerceAtLeast(1L)
            val offer = NetworkFileOffer(
                transferId = item.id,
                chatId = item.chatId,
                targetPeerId = if (isGroup) "" else item.peerId,
                isGroup = isGroup,
                senderId = myUserId.ifBlank { item.attachment.senderId },
                senderName = item.attachment.senderName.ifBlank { "Вы" },
                attachmentId = item.attachment.id,
                type = item.attachment.type,
                name = item.attachment.name,
                mimeType = item.attachment.mimeType,
                sizeBytes = file.length(),
                width = item.attachment.width,
                height = item.attachment.height,
                durationMs = item.attachment.durationMs,
            )

            val offerSent = networkGateway.sendFileOffer(offer)
            if (!offerSent) {
                updateTransfer(item.id, TransferStatus.FAILED, 0, "", "Нет соединения с комнатой")
                return@launch
            }

            updateTransfer(item.id, TransferStatus.TRANSFERRING, 1, "Отправка…", null)
            val startMs = System.currentTimeMillis()
            val buffer = ByteArray(NetworkProtocol.FILE_CHUNK_SIZE)
            var sentBytes = 0L
            var lastUiMs = 0L

            try {
                FileInputStream(file).use { input ->
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        val ok = networkGateway.sendFileChunk(
                            transferId = item.id,
                            targetPeerId = offer.targetPeerId,
                            isGroup = isGroup,
                            offset = sentBytes,
                            bytes = buffer,
                            length = read,
                        )
                        if (!ok) {
                            updateTransfer(item.id, TransferStatus.FAILED, calcPercent(sentBytes, totalBytes), "", "Обрыв соединения")
                            return@launch
                        }
                        sentBytes += read
                        val now = System.currentTimeMillis()
                        if (now - lastUiMs >= 120L || sentBytes >= totalBytes) {
                            lastUiMs = now
                            updateTransfer(
                                id = item.id,
                                status = TransferStatus.TRANSFERRING,
                                progress = calcPercent(sentBytes, totalBytes),
                                speed = formatSpeed(sentBytes, now - startMs),
                                error = null,
                            )
                        }
                    }
                }
                networkGateway.sendFileComplete(item.id, offer.targetPeerId, isGroup, sentBytes)
                updateTransfer(item.id, TransferStatus.COMPLETED, 100, "Отправлено по Wi-Fi", null)
            } catch (_: CancellationException) {
                networkGateway.sendFileCancel(item.id, offer.targetPeerId, isGroup, "Отменено отправителем")
                updateTransfer(item.id, TransferStatus.CANCELLED, calcPercent(sentBytes, totalBytes), "", null)
            } catch (e: Exception) {
                updateTransfer(item.id, TransferStatus.FAILED, calcPercent(sentBytes, totalBytes), "", e.message ?: "Ошибка отправки")
            } finally {
                activeSendJobs.remove(item.id)
            }
        }
    }

    override fun cancelTransfer(transferId: String) {
        if (!networkGateway.sessionSnapshot.value.isRealSession) {
            demoFallback.cancelTransfer(transferId)
            return
        }
        activeSendJobs.remove(transferId)?.cancel()
        incomingSessions.remove(transferId)?.let { session ->
            runCatching { session.output.close() }
            runCatching { session.targetFile.delete() }
        }
        updateTransfer(transferId, TransferStatus.CANCELLED, 0, "", null)
    }

    override fun retryTransfer(transferId: String) {
        val snap = networkGateway.sessionSnapshot.value
        if (!snap.isRealSession) {
            demoFallback.retryTransfer(transferId)
            return
        }
        val target = _transfers.value.firstOrNull { it.id == transferId } ?: return
        if (target.direction != TransferDirection.OUTGOING) return
        if (target.status != TransferStatus.FAILED && target.status != TransferStatus.CANCELLED) return
        val isGroup = target.peerId.startsWith("room_") || target.chatId == snap.roomInfo?.id
        startRealSend(target, isGroup = isGroup, myUserId = snap.myUserId)
    }

    override fun clearCompleted() {
        if (!networkGateway.sessionSnapshot.value.isRealSession) {
            demoFallback.clearCompleted()
            return
        }
        _transfers.update { list -> list.filterNot { it.status == TransferStatus.COMPLETED } }
    }

    private fun handleFileOffer(offer: NetworkFileOffer) {
        val settings = settingsStorage.loadSettings()
        val maxDocBytes = settings.autoDownloadDocsUnderMb * 1024L * 1024L
        if (offer.type == AttachmentType.DOCUMENT && settings.autoDownloadDocsUnderMb > 0 && offer.sizeBytes > maxDocBytes) {
            val pendingItem = FileTransferItem(
                id = offer.transferId,
                chatId = offer.chatId,
                peerId = offer.senderId,
                peerName = offer.senderName,
                attachment = Attachment(
                    id = offer.attachmentId,
                    type = offer.type,
                    name = offer.name,
                    uriString = "",
                    mimeType = offer.mimeType,
                    sizeBytes = offer.sizeBytes,
                    transferStatus = TransferStatus.CANCELLED,
                    progressPercent = 0,
                    isIncoming = true,
                    senderId = offer.senderId,
                    senderName = offer.senderName,
                    chatId = offer.chatId,
                    isDemo = false,
                ),
                direction = TransferDirection.INCOMING,
                status = TransferStatus.CANCELLED,
                progressPercent = 0,
                errorMessage = "Превышен лимит автозагрузки (${settings.autoDownloadDocsUnderMb} МБ)",
            )
            _transfers.update { listOf(pendingItem) + it }
            return
        }

        val targetFile = mediaStorage.createIncomingTempFile(offer.name)
        val output = runCatching { FileOutputStream(targetFile) }.getOrNull() ?: return
        incomingSessions[offer.transferId] = IncomingSession(
            offer = offer,
            targetFile = targetFile,
            output = output,
        )

        val item = FileTransferItem(
            id = offer.transferId,
            chatId = offer.chatId,
            peerId = offer.senderId,
            peerName = offer.senderName,
            attachment = Attachment(
                id = offer.attachmentId,
                type = offer.type,
                name = offer.name,
                uriString = "",
                mimeType = offer.mimeType,
                sizeBytes = offer.sizeBytes,
                width = offer.width,
                height = offer.height,
                durationMs = offer.durationMs,
                transferStatus = TransferStatus.TRANSFERRING,
                progressPercent = 0,
                isIncoming = true,
                senderId = offer.senderId,
                senderName = offer.senderName,
                chatId = offer.chatId,
                isDemo = false,
            ),
            direction = TransferDirection.INCOMING,
            status = TransferStatus.TRANSFERRING,
            progressPercent = 0,
            speedLabel = "Приём…",
        )
        _transfers.update { listOf(item) + it }
    }

    private fun handleFileChunk(transferId: String, data: ByteArray) {
        val session = incomingSessions[transferId] ?: return
        if (data.isEmpty()) return
        runCatching {
            session.output.write(data)
            session.receivedBytes += data.size
        }.onFailure {
            handleFileCancel(transferId, "Ошибка записи файла")
            return
        }
        val now = System.currentTimeMillis()
        if (now - session.lastUiUpdateMs >= 120L) {
            session.lastUiUpdateMs = now
            val total = session.offer.sizeBytes.coerceAtLeast(1L)
            updateTransfer(
                id = transferId,
                status = TransferStatus.TRANSFERRING,
                progress = calcPercent(session.receivedBytes, total),
                speed = formatSpeed(session.receivedBytes, now - session.startMs),
                error = null,
            )
        }
    }

    private suspend fun handleFileComplete(transferId: String) {
        val session = incomingSessions.remove(transferId) ?: return
        runCatching {
            session.output.flush()
            session.output.close()
        }
        val attachment = mediaStorage.finalizeIncomingFile(
            file = session.targetFile,
            attachmentId = session.offer.attachmentId,
            type = session.offer.type,
            originalName = session.offer.name,
            mimeType = session.offer.mimeType,
            width = session.offer.width,
            height = session.offer.height,
            durationMs = session.offer.durationMs,
            senderId = session.offer.senderId,
            senderName = session.offer.senderName,
            chatId = session.offer.chatId,
        )

        val settings = settingsStorage.loadSettings()
        if (settings.autoSaveIncomingMedia &&
            (attachment.type == AttachmentType.IMAGE || attachment.type == AttachmentType.VIDEO)
        ) {
            runCatching { mediaStorage.exportMediaToGallery(attachment) }
        }

        _transfers.update { list ->
            list.map {
                if (it.id == transferId) {
                    it.copy(
                        attachment = attachment,
                        status = TransferStatus.COMPLETED,
                        progressPercent = 100,
                        speedLabel = "Получено по Wi-Fi",
                        errorMessage = null,
                    )
                } else {
                    it
                }
            }
        }

        val resolvedChatId = if (session.offer.isGroup) {
            session.offer.chatId
        } else {
            "lan_direct_${session.offer.senderId}"
        }

        _incomingMessages.tryEmit(
            IncomingFileMessage(
                chatId = resolvedChatId,
                senderId = session.offer.senderId,
                senderName = session.offer.senderName,
                attachment = attachment,
            ),
        )
    }

    private fun handleFileCancel(transferId: String, reason: String) {
        incomingSessions.remove(transferId)?.let { session ->
            runCatching { session.output.close() }
            runCatching { session.targetFile.delete() }
        }
        updateTransfer(transferId, TransferStatus.CANCELLED, 0, "", reason.ifBlank { null })
    }

    private fun updateTransfer(
        id: String,
        status: TransferStatus,
        progress: Int,
        speed: String,
        error: String?,
    ) {
        _transfers.update { list ->
            list.map { item ->
                if (item.id != id) item
                else item.copy(
                    status = status,
                    progressPercent = progress.coerceIn(0, 100),
                    speedLabel = speed,
                    errorMessage = error,
                    attachment = item.attachment.copy(
                        transferStatus = status,
                        progressPercent = progress.coerceIn(0, 100),
                    ),
                )
            }
        }
    }

    private fun calcPercent(done: Long, total: Long): Int {
        if (total <= 0L) return 0
        return ((done * 100L) / total).toInt().coerceIn(0, 99)
    }

    private fun formatSpeed(bytes: Long, elapsedMs: Long): String {
        val sec = (elapsedMs / 1000.0).coerceAtLeast(0.1)
        val bps = bytes / sec
        return if (bps >= 1024 * 1024) {
            String.format(Locale.getDefault(), "%.1f МБ/с", bps / (1024.0 * 1024.0))
        } else {
            String.format(Locale.getDefault(), "%.0f КБ/с", (bps / 1024.0).coerceAtLeast(1.0))
        }
    }
}
