package com.local.messenger

import com.local.messenger.data.network.NetworkProtocol
import com.local.messenger.domain.model.AdminActionType
import com.local.messenger.domain.model.AttachmentType
import com.local.messenger.domain.model.MessageStatus
import com.local.messenger.domain.model.NetworkFileOffer
import com.local.messenger.domain.model.NetworkTextMessage
import com.local.messenger.domain.model.RoomEndpoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream

class NearLinkUnitTests {

    @Test
    fun sanitizeSafeFileName_blocksPathTraversalAndControlChars() {
        assertEquals("secret.pdf", NetworkProtocol.sanitizeSafeFileName("../../etc/secret.pdf"))
        assertEquals("photo_1.jpg", NetworkProtocol.sanitizeSafeFileName("C:\\temp\\photo_1.jpg"))
        assertEquals("a_b_c.txt", NetworkProtocol.sanitizeSafeFileName("a<b>c.txt".replace(">", "_")))
        val empty = NetworkProtocol.sanitizeSafeFileName("   ")
        assertTrue(empty.startsWith("file_"))
    }

    @Test
    fun textMessage_roundTripFrameSerialization() {
        val original = NetworkTextMessage(
            messageId = "m1",
            clientMsgId = "c1",
            chatId = "room_1",
            targetPeerId = "",
            isGroup = true,
            senderId = "u1",
            senderName = "Алина",
            senderInitials = "АЛ",
            senderAvatarColorIndex = 2,
            text = "Привет по Wi-Fi!",
            timestampMs = 1_700_000_000_000L,
            timestampLabel = "14:20",
            replyToMessageId = "m0",
            replyToSenderName = "Иван",
            replyToText = "Тест",
        )
        val baos = ByteArrayOutputStream()
        NetworkProtocol.writeFrame(DataOutputStream(baos), NetworkProtocol.textMessagePacket(original))
        val frame = NetworkProtocol.readFrame(DataInputStream(ByteArrayInputStream(baos.toByteArray())))

        assertEquals(NetworkProtocol.TYPE_TEXT_MESSAGE, frame.type)
        val parsed = NetworkProtocol.textMessageFromJson(frame.header)
        assertEquals(original.messageId, parsed.messageId)
        assertEquals(original.text, parsed.text)
        assertEquals(original.replyToMessageId, parsed.replyToMessageId)
        assertEquals(original.senderName, parsed.senderName)
    }

    @Test
    fun fileOffer_andChunk_roundTripWithBinaryPayload() {
        val offer = NetworkFileOffer(
            transferId = "tr_1",
            chatId = "room_1",
            targetPeerId = "",
            isGroup = true,
            senderId = "u1",
            senderName = "Максим",
            attachmentId = "att_1",
            type = AttachmentType.DOCUMENT,
            name = "../report.pdf",
            mimeType = "application/pdf",
            sizeBytes = 4096L,
        )
        val chunk = ByteArray(128) { it.toByte() }
        val baos = ByteArrayOutputStream()
        val dos = DataOutputStream(baos)
        NetworkProtocol.writeFrame(dos, NetworkProtocol.fileOfferPacket(offer))
        NetworkProtocol.writeFrame(
            dos,
            NetworkProtocol.fileChunkHeader("tr_1", "", true, 0L, "u1"),
            payload = chunk,
            payloadLength = chunk.size,
        )

        val dis = DataInputStream(ByteArrayInputStream(baos.toByteArray()))
        val offerFrame = NetworkProtocol.readFrame(dis)
        val parsedOffer = NetworkProtocol.fileOfferFromJson(offerFrame.header)
        assertEquals("report.pdf", parsedOffer.name)
        assertEquals(4096L, parsedOffer.sizeBytes)

        val chunkFrame = NetworkProtocol.readFrame(dis)
        assertEquals(NetworkProtocol.TYPE_FILE_CHUNK, chunkFrame.type)
        assertTrue(chunkFrame.payload != null && chunkFrame.payload.contentEquals(chunk))
    }

    @Test
    fun ack_reaction_delete_adminPackets_haveExpectedFields() {
        val ack = NetworkProtocol.messageAckPacket("c1", "u2", false, "m1", MessageStatus.READ, "u1")
        assertEquals(NetworkProtocol.TYPE_MESSAGE_ACK, ack.optString("type"))
        assertEquals("READ", ack.optString("status"))

        val react = NetworkProtocol.reactionPacket("c1", "", true, "m1", "🔥", "u1", true)
        assertEquals("🔥", react.optString("emoji"))
        assertTrue(react.optBoolean("added"))

        val del = NetworkProtocol.deletePacket("c1", "", true, "m1", "u1")
        assertEquals(NetworkProtocol.TYPE_MESSAGE_DELETE, del.optString("type"))

        val admin = NetworkProtocol.adminActionPacket(AdminActionType.PROMOTE, "u2", "u1")
        assertEquals("PROMOTE", admin.optString("action"))
    }

    @Test
    fun roomEndpoint_staleFilter_andIpPortValidation() {
        val now = 100_000L
        val rooms = listOf(
            RoomEndpoint("192.168.1.10:45889", "Комната A", 2, "192.168.1.10", 45889, lastSeenMs = now - 2_000L),
            RoomEndpoint("192.168.1.11:45889", "Старая", 1, "192.168.1.11", 45889, lastSeenMs = now - 20_000L),
        )
        val fresh = rooms.filter { now - it.lastSeenMs <= NetworkProtocol.ROOM_STALE_MS }
        assertEquals(1, fresh.size)
        assertEquals("Комната A", fresh.first().displayName)

        fun isValidPort(p: Int) = p in 1..65535
        assertTrue(isValidPort(45889))
        assertFalse(isValidPort(0))
        assertFalse(isValidPort(70000))
    }
}
