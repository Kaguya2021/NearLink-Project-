package com.local.messenger.domain.model

enum class NetworkSessionState {
    IDLE,
    HOSTING,
    DISCOVERING,
    CONNECTING,
    CONNECTED,
    ERROR,
}

enum class AdminActionType {
    PROMOTE,
    DEMOTE,
    KICK,
}

data class NetworkSnapshot(
    val sessionState: NetworkSessionState = NetworkSessionState.IDLE,
    val roomInfo: RoomInfo? = null,
    val localIp: String = "",
    val serverPort: Int = 0,
    val hostAddress: String = "",
    val connectedPeers: List<User> = emptyList(),
    val isWifiAvailable: Boolean = true,
    val myUserId: String = "",
    val myRole: RoomRole = RoomRole.MEMBER,
    val errorMessage: String? = null,
) {
    val isRealSession: Boolean
        get() = sessionState == NetworkSessionState.HOSTING || sessionState == NetworkSessionState.CONNECTED

    val isHost: Boolean
        get() = sessionState == NetworkSessionState.HOSTING

    val endpointLabel: String
        get() = when {
            isHost && localIp.isNotBlank() && serverPort > 0 -> "$localIp:$serverPort"
            hostAddress.isNotBlank() -> hostAddress
            else -> ""
        }

    val connectedPeerCount: Int
        get() = connectedPeers.size
}

data class NetworkTextMessage(
    val messageId: String,
    val clientMsgId: String,
    val chatId: String,
    val targetPeerId: String = "",
    val isGroup: Boolean,
    val senderId: String,
    val senderName: String,
    val senderInitials: String = "",
    val senderAvatarColorIndex: Int = 0,
    val text: String,
    val timestampMs: Long,
    val timestampLabel: String,
    val replyToMessageId: String? = null,
    val replyToSenderName: String? = null,
    val replyToText: String? = null,
)

data class NetworkFileOffer(
    val transferId: String,
    val chatId: String,
    val targetPeerId: String = "",
    val isGroup: Boolean,
    val senderId: String,
    val senderName: String,
    val attachmentId: String,
    val type: AttachmentType,
    val name: String,
    val mimeType: String,
    val sizeBytes: Long,
    val width: Int? = null,
    val height: Int? = null,
    val durationMs: Long? = null,
)

sealed class NetworkEvent {
    data class RoomJoined(
        val roomInfo: RoomInfo,
        val peers: List<User>,
        val assignedRole: RoomRole,
        val myUserId: String,
    ) : NetworkEvent()

    data class JoinRejected(val reason: String) : NetworkEvent()

    data class PeerListUpdated(val peers: List<User>) : NetworkEvent()

    data class TextMessageReceived(val message: NetworkTextMessage) : NetworkEvent()

    data class MessageAckReceived(
        val chatId: String,
        val messageId: String,
        val status: MessageStatus,
        val senderId: String,
    ) : NetworkEvent()

    data class ReactionUpdated(
        val chatId: String,
        val messageId: String,
        val emoji: String,
        val userId: String,
        val added: Boolean,
    ) : NetworkEvent()

    data class MessageDeleted(
        val chatId: String,
        val messageId: String,
        val senderId: String,
    ) : NetworkEvent()

    data class FileOfferReceived(val offer: NetworkFileOffer) : NetworkEvent()

    data class FileChunkReceived(
        val transferId: String,
        val offset: Long,
        val data: ByteArray,
    ) : NetworkEvent() {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is FileChunkReceived) return false
            return transferId == other.transferId && offset == other.offset && data.contentEquals(other.data)
        }

        override fun hashCode(): Int {
            var result = transferId.hashCode()
            result = 31 * result + offset.hashCode()
            result = 31 * result + data.contentHashCode()
            return result
        }
    }

    data class FileCompleteReceived(
        val transferId: String,
        val totalBytes: Long,
    ) : NetworkEvent()

    data class FileCancelReceived(
        val transferId: String,
        val reason: String = "",
    ) : NetworkEvent()

    data class AdminActionReceived(
        val action: AdminActionType,
        val targetUserId: String,
        val byUserId: String,
    ) : NetworkEvent()

    data class SessionError(val message: String) : NetworkEvent()

    data class Disconnected(val reason: String) : NetworkEvent()
}
