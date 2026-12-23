package com.local.messenger.data.network

import com.local.messenger.domain.model.AdminActionType
import com.local.messenger.domain.model.AttachmentType
import com.local.messenger.domain.model.MessageStatus
import com.local.messenger.domain.model.NetworkFileOffer
import com.local.messenger.domain.model.NetworkTextMessage
import com.local.messenger.domain.model.RoomInfo
import com.local.messenger.domain.model.RoomRole
import com.local.messenger.domain.model.User
import org.json.JSONArray
import org.json.JSONObject
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.nio.charset.StandardCharsets

/**
 * Протокол обмена сообщениями и файлами по локальной Wi-Fi сети (TCP + длиной фреймов).
 * Использует встроенный org.json (нулевой риск поломки сборки).
 */
object NetworkProtocol {
    const val PROTOCOL_VERSION = 1
    const val NSD_SERVICE_TYPE = "_localmsg._tcp."
    const val UDP_DISCOVERY_PORT = 45888
    const val DEFAULT_TCP_PORT = 45889
    const val FILE_CHUNK_SIZE = 64 * 1024
    const val MAX_HEADER_BYTES = 512 * 1024
    const val MAX_PAYLOAD_BYTES = 128 * 1024
    const val HEARTBEAT_INTERVAL_MS = 8_000L
    const val PEER_TIMEOUT_MS = 25_000L
    const val UDP_BEACON_INTERVAL_MS = 2_500L
    const val ROOM_STALE_MS = 10_000L

    // Типы пакетов
    const val TYPE_HELLO = "HELLO"
    const val TYPE_JOIN_ACCEPTED = "JOIN_ACCEPTED"
    const val TYPE_JOIN_REJECTED = "JOIN_REJECTED"
    const val TYPE_PEER_LIST_UPDATE = "PEER_LIST_UPDATE"
    const val TYPE_TEXT_MESSAGE = "TEXT_MESSAGE"
    const val TYPE_MESSAGE_ACK = "MESSAGE_ACK"
    const val TYPE_REACTION_UPDATE = "REACTION_UPDATE"
    const val TYPE_MESSAGE_DELETE = "MESSAGE_DELETE"
    const val TYPE_FILE_OFFER = "FILE_OFFER"
    const val TYPE_FILE_CHUNK = "FILE_CHUNK"
    const val TYPE_FILE_COMPLETE = "FILE_COMPLETE"
    const val TYPE_FILE_CANCEL = "FILE_CANCEL"
    const val TYPE_ADMIN_ACTION = "ADMIN_ACTION"
    const val TYPE_PING = "PING"
    const val TYPE_PONG = "PONG"

    data class Frame(
        val header: JSONObject,
        val payload: ByteArray? = null,
    ) {
        val type: String
            get() = header.optString("type", "")
    }

    @Throws(IOException::class)
    fun writeFrame(
        out: DataOutputStream,
        header: JSONObject,
        payload: ByteArray? = null,
        payloadLength: Int = payload?.size ?: 0,
    ) {
        val headerBytes = header.toString().toByteArray(StandardCharsets.UTF_8)
        if (headerBytes.size > MAX_HEADER_BYTES) {
            throw IOException("Заголовок пакета превышает лимит: ${headerBytes.size}")
        }
        val actualPayloadLen = if (payload != null) payloadLength.coerceIn(0, payload.size) else 0
        if (actualPayloadLen > MAX_PAYLOAD_BYTES) {
            throw IOException("Размер чанка превышает лимит: $actualPayloadLen")
        }
        out.writeInt(headerBytes.size)
        out.write(headerBytes)
        out.writeInt(actualPayloadLen)
        if (payload != null && actualPayloadLen > 0) {
            out.write(payload, 0, actualPayloadLen)
        }
        out.flush()
    }

    @Throws(IOException::class)
    fun readFrame(input: DataInputStream): Frame {
        val headerLen = input.readInt()
        if (headerLen <= 0 || headerLen > MAX_HEADER_BYTES) {
            throw IOException("Некорректная длина заголовка: $headerLen")
        }
        val headerBytes = ByteArray(headerLen)
        input.readFully(headerBytes)
        val headerJson = try {
            JSONObject(String(headerBytes, StandardCharsets.UTF_8))
        } catch (e: Exception) {
            throw IOException("Некорректный JSON заголовок", e)
        }

        val payloadLen = input.readInt()
        if (payloadLen < 0 || payloadLen > MAX_PAYLOAD_BYTES) {
            throw IOException("Некорректная длина данных: $payloadLen")
        }
        val payload = if (payloadLen > 0) {
            ByteArray(payloadLen).also { input.readFully(it) }
        } else {
            null
        }
        return Frame(headerJson, payload)
    }

    fun sanitizeSafeFileName(raw: String): String {
        val cleaned = buildString(raw.length) {
            for (ch in raw.substringAfterLast('/').substringAfterLast('\\')) {
                if (ch.code < 0x20 || ch in "<>:\"|?*") append('_') else append(ch)
            }
        }.replace("..", "_").trim()
        return cleaned.ifBlank { "file_${System.currentTimeMillis()}" }.take(120)
    }

    fun userToJson(user: User): JSONObject = JSONObject().apply {
        put("id", user.id)
        put("displayName", user.displayName)
        put("roleLabel", user.roleLabel)
        put("initials", user.initials)
        put("avatarColorIndex", user.avatarColorIndex)
        put("isOnline", user.isOnline)
        put("nickname", user.nickname)
        put("localId", user.localId)
        put("role", user.role.name)
    }

    fun userFromJson(obj: JSONObject): User = User(
        id = obj.optString("id"),
        displayName = obj.optString("displayName", "Участник"),
        roleLabel = obj.optString("roleLabel", "Участник"),
        initials = obj.optString("initials", "У"),
        avatarColorIndex = obj.optInt("avatarColorIndex", 0),
        isOnline = obj.optBoolean("isOnline", true),
        nickname = obj.optString("nickname", ""),
        localId = obj.optString("localId", ""),
        role = runCatching { RoomRole.valueOf(obj.optString("role", RoomRole.MEMBER.name)) }
            .getOrDefault(RoomRole.MEMBER),
        avatarUri = null,
    )

    fun roomToJson(room: RoomInfo): JSONObject = JSONObject().apply {
        put("id", room.id)
        put("name", room.name)
        put("initials", room.initials)
        put("avatarColorIndex", room.avatarColorIndex)
        put("connectionStatus", room.connectionStatus)
        put("isLocalDemo", false)
    }

    fun roomFromJson(obj: JSONObject): RoomInfo = RoomInfo(
        id = obj.optString("id", "lan_room"),
        name = obj.optString("name", "Комната NearLink"),
        initials = obj.optString("initials", "LC"),
        avatarColorIndex = obj.optInt("avatarColorIndex", 1),
        connectionStatus = obj.optString("connectionStatus", "WIFI · LAN"),
        isLocalDemo = false,
    )

    fun helloPacket(user: User, deviceDiscoveryName: String): JSONObject = JSONObject().apply {
        put("type", TYPE_HELLO)
        put("protocolVersion", PROTOCOL_VERSION)
        put("userId", user.id)
        put("displayName", user.displayName)
        put("nickname", user.nickname)
        put("initials", user.initials)
        put("localId", user.localId)
        put("avatarColorIndex", user.avatarColorIndex)
        put("deviceDiscoveryName", deviceDiscoveryName)
    }

    fun joinAcceptedPacket(room: RoomInfo, peers: List<User>, assignedRole: RoomRole): JSONObject =
        JSONObject().apply {
            put("type", TYPE_JOIN_ACCEPTED)
            put("protocolVersion", PROTOCOL_VERSION)
            put("room", roomToJson(room))
            put("assignedRole", assignedRole.name)
            put("peers", JSONArray().apply { peers.forEach { put(userToJson(it)) } })
        }

    fun joinRejectedPacket(reason: String): JSONObject = JSONObject().apply {
        put("type", TYPE_JOIN_REJECTED)
        put("reason", reason)
    }

    fun peerListPacket(peers: List<User>): JSONObject = JSONObject().apply {
        put("type", TYPE_PEER_LIST_UPDATE)
        put("peers", JSONArray().apply { peers.forEach { put(userToJson(it)) } })
    }

    fun parsePeersArray(arr: JSONArray?): List<User> {
        if (arr == null) return emptyList()
        val list = ArrayList<User>(arr.length())
        for (i in 0 until arr.length()) {
            arr.optJSONObject(i)?.let { list.add(userFromJson(it)) }
        }
        return list
    }

    fun textMessagePacket(msg: NetworkTextMessage): JSONObject = JSONObject().apply {
        put("type", TYPE_TEXT_MESSAGE)
        put("messageId", msg.messageId)
        put("clientMsgId", msg.clientMsgId)
        put("chatId", msg.chatId)
        put("targetPeerId", msg.targetPeerId)
        put("isGroup", msg.isGroup)
        put("senderId", msg.senderId)
        put("senderName", msg.senderName)
        put("senderInitials", msg.senderInitials)
        put("senderAvatarColorIndex", msg.senderAvatarColorIndex)
        put("text", msg.text)
        put("timestamp", msg.timestampMs)
        put("timestampLabel", msg.timestampLabel)
        if (!msg.replyToMessageId.isNullOrBlank()) put("replyToMessageId", msg.replyToMessageId)
        if (!msg.replyToSenderName.isNullOrBlank()) put("replyToSenderName", msg.replyToSenderName)
        if (!msg.replyToText.isNullOrBlank()) put("replyToText", msg.replyToText)
    }

    fun textMessageFromJson(obj: JSONObject): NetworkTextMessage = NetworkTextMessage(
        messageId = obj.optString("messageId"),
        clientMsgId = obj.optString("clientMsgId"),
        chatId = obj.optString("chatId"),
        targetPeerId = obj.optString("targetPeerId", ""),
        isGroup = obj.optBoolean("isGroup", true),
        senderId = obj.optString("senderId"),
        senderName = obj.optString("senderName", "Участник"),
        senderInitials = obj.optString("senderInitials", ""),
        senderAvatarColorIndex = obj.optInt("senderAvatarColorIndex", 0),
        text = obj.optString("text", ""),
        timestampMs = obj.optLong("timestamp", System.currentTimeMillis()),
        timestampLabel = obj.optString("timestampLabel", ""),
        replyToMessageId = obj.optString("replyToMessageId").takeIf { it.isNotBlank() },
        replyToSenderName = obj.optString("replyToSenderName").takeIf { it.isNotBlank() },
        replyToText = obj.optString("replyToText").takeIf { it.isNotBlank() },
    )

    fun messageAckPacket(
        chatId: String,
        targetPeerId: String,
        isGroup: Boolean,
        messageId: String,
        status: MessageStatus,
        senderId: String,
    ): JSONObject = JSONObject().apply {
        put("type", TYPE_MESSAGE_ACK)
        put("chatId", chatId)
        put("targetPeerId", targetPeerId)
        put("isGroup", isGroup)
        put("messageId", messageId)
        put("status", status.name)
        put("senderId", senderId)
    }

    fun reactionPacket(
        chatId: String,
        targetPeerId: String,
        isGroup: Boolean,
        messageId: String,
        emoji: String,
        userId: String,
        added: Boolean,
    ): JSONObject = JSONObject().apply {
        put("type", TYPE_REACTION_UPDATE)
        put("chatId", chatId)
        put("targetPeerId", targetPeerId)
        put("isGroup", isGroup)
        put("messageId", messageId)
        put("emoji", emoji)
        put("userId", userId)
        put("added", added)
    }

    fun deletePacket(
        chatId: String,
        targetPeerId: String,
        isGroup: Boolean,
        messageId: String,
        senderId: String,
    ): JSONObject = JSONObject().apply {
        put("type", TYPE_MESSAGE_DELETE)
        put("chatId", chatId)
        put("targetPeerId", targetPeerId)
        put("isGroup", isGroup)
        put("messageId", messageId)
        put("senderId", senderId)
    }

    fun fileOfferPacket(offer: NetworkFileOffer): JSONObject = JSONObject().apply {
        put("type", TYPE_FILE_OFFER)
        put("transferId", offer.transferId)
        put("chatId", offer.chatId)
        put("targetPeerId", offer.targetPeerId)
        put("isGroup", offer.isGroup)
        put("senderId", offer.senderId)
        put("senderName", offer.senderName)
        put("attachmentId", offer.attachmentId)
        put("attachmentType", offer.type.name)
        put("name", sanitizeSafeFileName(offer.name))
        put("mimeType", offer.mimeType)
        put("sizeBytes", offer.sizeBytes)
        offer.width?.let { put("width", it) }
        offer.height?.let { put("height", it) }
        offer.durationMs?.let { put("durationMs", it) }
    }

    fun fileOfferFromJson(obj: JSONObject): NetworkFileOffer = NetworkFileOffer(
        transferId = obj.optString("transferId"),
        chatId = obj.optString("chatId"),
        targetPeerId = obj.optString("targetPeerId", ""),
        isGroup = obj.optBoolean("isGroup", true),
        senderId = obj.optString("senderId"),
        senderName = obj.optString("senderName", "Участник"),
        attachmentId = obj.optString("attachmentId"),
        type = runCatching { AttachmentType.valueOf(obj.optString("attachmentType", AttachmentType.DOCUMENT.name)) }
            .getOrDefault(AttachmentType.DOCUMENT),
        name = sanitizeSafeFileName(obj.optString("name", "file")),
        mimeType = obj.optString("mimeType", "application/octet-stream"),
        sizeBytes = obj.optLong("sizeBytes", 0L).coerceAtLeast(0L),
        width = if (obj.has("width")) obj.optInt("width") else null,
        height = if (obj.has("height")) obj.optInt("height") else null,
        durationMs = if (obj.has("durationMs")) obj.optLong("durationMs") else null,
    )

    fun fileChunkHeader(
        transferId: String,
        targetPeerId: String,
        isGroup: Boolean,
        offset: Long,
        senderId: String,
    ): JSONObject = JSONObject().apply {
        put("type", TYPE_FILE_CHUNK)
        put("transferId", transferId)
        put("targetPeerId", targetPeerId)
        put("isGroup", isGroup)
        put("offset", offset)
        put("senderId", senderId)
    }

    fun fileCompletePacket(
        transferId: String,
        targetPeerId: String,
        isGroup: Boolean,
        totalBytes: Long,
        senderId: String,
    ): JSONObject = JSONObject().apply {
        put("type", TYPE_FILE_COMPLETE)
        put("transferId", transferId)
        put("targetPeerId", targetPeerId)
        put("isGroup", isGroup)
        put("totalBytes", totalBytes)
        put("senderId", senderId)
    }

    fun fileCancelPacket(
        transferId: String,
        targetPeerId: String,
        isGroup: Boolean,
        reason: String,
        senderId: String,
    ): JSONObject = JSONObject().apply {
        put("type", TYPE_FILE_CANCEL)
        put("transferId", transferId)
        put("targetPeerId", targetPeerId)
        put("isGroup", isGroup)
        put("reason", reason)
        put("senderId", senderId)
    }

    fun adminActionPacket(
        action: AdminActionType,
        targetUserId: String,
        byUserId: String,
    ): JSONObject = JSONObject().apply {
        put("type", TYPE_ADMIN_ACTION)
        put("action", action.name)
        put("targetUserId", targetUserId)
        put("byUserId", byUserId)
    }

    fun pingPacket(): JSONObject = JSONObject().apply {
        put("type", TYPE_PING)
        put("ts", System.currentTimeMillis())
    }

    fun pongPacket(): JSONObject = JSONObject().apply {
        put("type", TYPE_PONG)
        put("ts", System.currentTimeMillis())
    }

    fun udpBeaconPacket(
        roomId: String,
        roomName: String,
        hostIp: String,
        tcpPort: Int,
        participantCount: Int,
    ): JSONObject = JSONObject().apply {
        put("proto", "LOCAL_MSG")
        put("v", PROTOCOL_VERSION)
        put("roomId", roomId)
        put("roomName", roomName)
        put("host", hostIp)
        put("port", tcpPort)
        put("count", participantCount)
    }
}
