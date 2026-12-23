package com.local.messenger.domain.repository

import com.local.messenger.domain.model.AdminActionType
import com.local.messenger.domain.model.MessageStatus
import com.local.messenger.domain.model.NetworkEvent
import com.local.messenger.domain.model.NetworkFileOffer
import com.local.messenger.domain.model.NetworkSnapshot
import com.local.messenger.domain.model.NetworkTextMessage
import com.local.messenger.domain.model.RoomEndpoint
import com.local.messenger.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Контракт локальной Wi-Fi / LAN сети (без интернета и внешних серверов).
 */
interface LocalNetworkGateway {
    val sessionSnapshot: StateFlow<NetworkSnapshot>
    val incomingEvents: SharedFlow<NetworkEvent>

    fun observeNearbyRooms(): Flow<List<RoomEndpoint>>
    suspend fun startDiscovery()
    suspend fun stopDiscovery()

    suspend fun hostRoom(
        roomName: String,
        myProfile: User,
        deviceName: String,
    ): Result<String>

    suspend fun connectToRoom(
        endpoint: RoomEndpoint,
        myProfile: User,
        deviceName: String,
    ): Result<Unit>

    suspend fun connectByIp(
        ip: String,
        port: Int,
        myProfile: User,
        deviceName: String,
    ): Result<Unit>

    fun leaveOrStop()

    suspend fun sendTextMessage(message: NetworkTextMessage): Boolean
    suspend fun sendMessageAck(chatId: String, targetPeerId: String, isGroup: Boolean, messageId: String, status: MessageStatus): Boolean
    suspend fun sendReactionUpdate(chatId: String, targetPeerId: String, isGroup: Boolean, messageId: String, emoji: String, added: Boolean): Boolean
    suspend fun sendMessageDelete(chatId: String, targetPeerId: String, isGroup: Boolean, messageId: String): Boolean
    suspend fun sendAdminAction(action: AdminActionType, targetUserId: String): Boolean

    suspend fun sendFileOffer(offer: NetworkFileOffer): Boolean
    suspend fun sendFileChunk(transferId: String, targetPeerId: String, isGroup: Boolean, offset: Long, bytes: ByteArray, length: Int): Boolean
    suspend fun sendFileComplete(transferId: String, targetPeerId: String, isGroup: Boolean, totalBytes: Long): Boolean
    suspend fun sendFileCancel(transferId: String, targetPeerId: String, isGroup: Boolean, reason: String = ""): Boolean

    fun refreshLocalNetworkInfo()
}
