package com.local.messenger.feature.chats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.local.messenger.data.demo.DemoChatRepository
import com.local.messenger.data.demo.DemoFileTransferGateway
import com.local.messenger.data.local.LocalMediaStorage
import com.local.messenger.data.local.LocalProfileStorage
import com.local.messenger.data.local.LocalSettingsStorage
import com.local.messenger.data.network.IncomingFileMessage
import com.local.messenger.data.network.LocalNotificationHelper
import com.local.messenger.data.network.RealFileTransferGateway
import com.local.messenger.domain.model.AdminActionType
import com.local.messenger.domain.model.Attachment
import com.local.messenger.domain.model.Chat
import com.local.messenger.domain.model.ChatType
import com.local.messenger.domain.model.FileTransferItem
import com.local.messenger.domain.model.Message
import com.local.messenger.domain.model.MessageStatus
import com.local.messenger.domain.model.NetworkEvent
import com.local.messenger.domain.model.NetworkSnapshot
import com.local.messenger.domain.model.NetworkTextMessage
import com.local.messenger.domain.model.RoomInfo
import com.local.messenger.domain.model.RoomRole
import com.local.messenger.domain.model.User
import com.local.messenger.domain.repository.ChatRepository
import com.local.messenger.domain.repository.FileTransferGateway
import com.local.messenger.domain.repository.LocalNetworkGateway
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class ChatsUiState(
    val chats: List<Chat> = emptyList(),
    val messagesByChatId: Map<String, List<Message>> = emptyMap(),
    val availableUsers: List<User> = emptyList(),
    val myProfile: User = User(
        id = LocalProfileStorage.MY_USER_ID,
        displayName = "Вы",
        roleLabel = "Владелец",
        initials = "ВЫ",
        avatarColorIndex = 0,
        isOnline = true,
        nickname = "@local_user",
        localId = "LCL-0000-00",
        role = RoomRole.OWNER,
    ),
    val currentRoom: RoomInfo = RoomInfo(
        id = "local_room_demo",
        name = "Комната NearLink",
        initials = "LC",
        avatarColorIndex = 1,
        connectionStatus = "OFFLINE · ДЕМО",
        isLocalDemo = true,
    ),
    val networkSnapshot: NetworkSnapshot = NetworkSnapshot(),
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val statusNotice: String? = null,
) {
    val filteredChats: List<Chat>
        get() {
            val q = searchQuery.trim()
            if (q.isEmpty()) return chats
            return chats.filter { chat ->
                chat.title.contains(q, ignoreCase = true) ||
                    chat.lastMessage.text.contains(q, ignoreCase = true) ||
                    chat.participants.any { it.displayName.contains(q, ignoreCase = true) } ||
                    chat.lastMessage.attachments.any { it.name.contains(q, ignoreCase = true) }
            }
        }

    val allRoomMembers: List<User>
        get() = listOf(myProfile) + availableUsers

    val totalUnreadCount: Int
        get() = chats.sumOf { it.unreadCount }

    val isRoomOwner: Boolean
        get() = myProfile.role == RoomRole.OWNER

    val isRealSession: Boolean
        get() = networkSnapshot.isRealSession

    fun chatById(chatId: String): Chat? = chats.firstOrNull { it.id == chatId }
    fun userById(userId: String): User? = allRoomMembers.firstOrNull { it.id == userId }
    fun messagesFor(chatId: String): List<Message> = messagesByChatId[chatId].orEmpty()

    fun attachmentsForChat(chatId: String): List<Attachment> {
        return messagesByChatId[chatId].orEmpty().flatMap { it.attachments }
    }

    fun attachmentsForUser(userId: String): List<Attachment> {
        return messagesByChatId.values
            .flatten()
            .flatMap { it.attachments }
            .filter { it.senderId == userId }
    }

    fun allAttachments(): List<Attachment> {
        return messagesByChatId.values.flatten().flatMap { it.attachments }
    }
}

class ChatsViewModel(
    private val repository: ChatRepository = DemoChatRepository(),
    private val profileStorage: LocalProfileStorage? = null,
    private val fileTransferGateway: FileTransferGateway = DemoFileTransferGateway(),
    private val networkGateway: LocalNetworkGateway? = null,
    private val settingsStorage: LocalSettingsStorage? = null,
    private val notificationHelper: LocalNotificationHelper? = null,
) : ViewModel() {

    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private var activeChatId: String? = null
    private var lastSessionWasReal = false

    private val _uiState = MutableStateFlow(
        ChatsUiState(
            chats = repository.getInitialChats(),
            messagesByChatId = repository.getInitialMessages(),
            availableUsers = repository.getAvailableUsers(),
            myProfile = profileStorage?.loadMyProfile() ?: ChatsUiState().myProfile,
        ),
    )
    val uiState: StateFlow<ChatsUiState> = _uiState.asStateFlow()

    val transfers: StateFlow<List<FileTransferItem>> = fileTransferGateway.transfers

    init {
        viewModelScope.launch {
            fileTransferGateway.transfers.collect { transferList ->
                syncTransferProgressIntoMessages(transferList)
            }
        }
        if (fileTransferGateway is RealFileTransferGateway) {
            viewModelScope.launch {
                fileTransferGateway.incomingMessages.collect { incoming ->
                    handleIncomingFileMessage(incoming)
                }
            }
        }
        networkGateway?.let { gw ->
            viewModelScope.launch {
                gw.sessionSnapshot.collect { snap ->
                    onNetworkSnapshotChanged(snap)
                }
            }
            viewModelScope.launch {
                gw.incomingEvents.collect { event ->
                    handleNetworkEvent(event)
                }
            }
        }
    }

    fun setActiveChat(chatId: String?) {
        activeChatId = chatId
        if (chatId != null) {
            markChatAsRead(chatId)
        }
    }

    private fun onNetworkSnapshotChanged(snap: NetworkSnapshot) {
        if (snap.isRealSession && !lastSessionWasReal) {
            lastSessionWasReal = true
            val room = snap.roomInfo ?: RoomInfo(
                id = "lan_room",
                name = "Комната NearLink",
                initials = "LC",
                avatarColorIndex = 1,
                connectionStatus = if (snap.isHost) "WIFI · ХОСТ" else "WIFI · LAN",
                isLocalDemo = false,
            )
            val others = snap.connectedPeers.filterNot { it.id == snap.myUserId }
            val myUpdated = _uiState.value.myProfile.copy(role = snap.myRole)
            val roomChat = Chat(
                id = room.id,
                title = room.name,
                type = ChatType.GROUP,
                participants = others,
                lastMessage = Message(
                    id = "sys_${room.id}",
                    senderId = "system",
                    senderName = "NearLink",
                    text = if (snap.isHost) "Комната создана · ${snap.endpointLabel}" else "Подключено к комнате",
                    timestampLabel = timeFormat.format(Date()),
                ),
                unreadCount = 0,
                avatarInitials = room.initials,
                avatarColorIndex = room.avatarColorIndex,
                isDemoPreview = false,
            )
            _uiState.update {
                it.copy(
                    networkSnapshot = snap,
                    currentRoom = room,
                    myProfile = myUpdated,
                    availableUsers = others,
                    chats = listOf(roomChat),
                    messagesByChatId = mapOf(room.id to emptyList()),
                    statusNotice = if (snap.isHost) "Локальная комната активна" else "Подключено к ${room.name}",
                )
            }
        } else if (!snap.isRealSession && lastSessionWasReal) {
            lastSessionWasReal = false
            _uiState.update { state ->
                state.copy(
                    networkSnapshot = snap,
                    currentRoom = RoomInfo(
                        id = "local_room_demo",
                        name = "Комната NearLink",
                        initials = "LC",
                        avatarColorIndex = 1,
                        connectionStatus = "OFFLINE · ДЕМО",
                        isLocalDemo = true,
                    ),
                    chats = repository.getInitialChats(),
                    messagesByChatId = repository.getInitialMessages(),
                    availableUsers = repository.getAvailableUsers(),
                    myProfile = profileStorage?.loadMyProfile() ?: state.myProfile,
                )
            }
        } else if (snap.isRealSession) {
            val others = snap.connectedPeers.filterNot { it.id == snap.myUserId }
            val roomId = snap.roomInfo?.id
            _uiState.update { state ->
                state.copy(
                    networkSnapshot = snap,
                    myProfile = state.myProfile.copy(role = snap.myRole),
                    availableUsers = others,
                    chats = state.chats.map { chat ->
                        if (roomId != null && chat.id == roomId) {
                            chat.copy(participants = others)
                        } else {
                            chat
                        }
                    },
                )
            }
        } else {
            _uiState.update { it.copy(networkSnapshot = snap) }
        }
    }

    private fun handleNetworkEvent(event: NetworkEvent) {
        val snap = networkGateway?.sessionSnapshot?.value ?: return
        when (event) {
            is NetworkEvent.TextMessageReceived -> {
                val netMsg = event.message
                if (netMsg.senderId == snap.myUserId) return
                val targetChatId = if (netMsg.isGroup) {
                    snap.roomInfo?.id ?: netMsg.chatId
                } else {
                    "lan_direct_${netMsg.senderId}"
                }
                ensureChatExists(
                    chatId = targetChatId,
                    isGroup = netMsg.isGroup,
                    peerId = netMsg.senderId,
                    peerName = netMsg.senderName,
                    peerInitials = netMsg.senderInitials,
                    avatarColorIndex = netMsg.senderAvatarColorIndex,
                )

                val msg = Message(
                    id = netMsg.messageId,
                    senderId = netMsg.senderId,
                    senderName = netMsg.senderName,
                    text = netMsg.text,
                    timestampLabel = netMsg.timestampLabel.ifBlank { timeFormat.format(Date(netMsg.timestampMs)) },
                    isFromCurrentUser = false,
                    dateLabel = "Сегодня",
                    status = MessageStatus.DELIVERED,
                    replyToMessageId = netMsg.replyToMessageId,
                    replyToSenderName = netMsg.replyToSenderName,
                    replyToText = netMsg.replyToText,
                    senderInitials = netMsg.senderInitials,
                    senderAvatarColorIndex = netMsg.senderAvatarColorIndex,
                    isDemo = false,
                )

                val isChatOpen = activeChatId == targetChatId
                appendIncomingMessage(targetChatId, msg, incrementUnread = !isChatOpen)

                // Отправка ACK DELIVERED / READ (с учётом readReceiptsEnabled)
                val settings = settingsStorage?.loadSettings()
                val ackStatus = if (isChatOpen && settings?.readReceiptsEnabled != false) {
                    MessageStatus.READ
                } else {
                    MessageStatus.DELIVERED
                }
                viewModelScope.launch {
                    networkGateway?.sendMessageAck(
                        chatId = targetChatId,
                        targetPeerId = if (netMsg.isGroup) "" else netMsg.senderId,
                        isGroup = netMsg.isGroup,
                        messageId = netMsg.messageId,
                        status = ackStatus,
                    )
                }

                if (!isChatOpen && settings != null) {
                    notificationHelper?.showIncomingMessage(
                        chatId = targetChatId,
                        senderName = netMsg.senderName,
                        messageText = netMsg.text,
                        settings = settings,
                    )
                }
            }

            is NetworkEvent.MessageAckReceived -> {
                _uiState.update { state ->
                    val list = state.messagesByChatId[event.chatId] ?: return@update state
                    val updated = list.map { msg ->
                        if (msg.id == event.messageId && msg.isFromCurrentUser) {
                            val shouldUpgrade = event.status.ordinal > msg.status.ordinal
                            if (shouldUpgrade) msg.copy(status = event.status) else msg
                        } else {
                            msg
                        }
                    }
                    state.copy(messagesByChatId = state.messagesByChatId + (event.chatId to updated))
                }
            }

            is NetworkEvent.ReactionUpdated -> {
                if (event.userId == snap.myUserId) return
                _uiState.update { state ->
                    val list = state.messagesByChatId[event.chatId] ?: return@update state
                    val updated = list.map { msg ->
                        if (msg.id != event.messageId) msg
                        else {
                            val map = msg.reactions.toMutableMap()
                            val current = map[event.emoji] ?: 0
                            if (event.added) map[event.emoji] = current + 1
                            else if (current <= 1) map.remove(event.emoji)
                            else map[event.emoji] = current - 1
                            msg.copy(reactions = map)
                        }
                    }
                    state.copy(messagesByChatId = state.messagesByChatId + (event.chatId to updated))
                }
            }

            is NetworkEvent.MessageDeleted -> {
                _uiState.update { state ->
                    val list = state.messagesByChatId[event.chatId] ?: return@update state
                    val updated = list.filterNot { it.id == event.messageId }
                    val updatedChats = state.chats.map { chat ->
                        if (chat.id != event.chatId) chat
                        else chat.copy(
                            lastMessage = updated.lastOrNull() ?: Message(
                                id = "empty_${event.chatId}",
                                senderId = "system",
                                senderName = "NearLink",
                                text = "История сообщений пуста",
                                timestampLabel = "",
                            ),
                        )
                    }
                    state.copy(chats = updatedChats, messagesByChatId = state.messagesByChatId + (event.chatId to updated))
                }
            }

            is NetworkEvent.JoinRejected -> {
                _uiState.update { it.copy(statusNotice = event.reason) }
            }

            is NetworkEvent.Disconnected -> {
                _uiState.update { it.copy(statusNotice = event.reason) }
            }

            is NetworkEvent.SessionError -> {
                _uiState.update { it.copy(statusNotice = event.message) }
            }

            else -> Unit
        }
    }

    private fun handleIncomingFileMessage(incoming: IncomingFileMessage) {
        val snap = networkGateway?.sessionSnapshot?.value
        val targetChatId = if (incoming.chatId == snap?.roomInfo?.id) {
            incoming.chatId
        } else {
            ensureChatExists(
                chatId = incoming.chatId,
                isGroup = false,
                peerId = incoming.senderId,
                peerName = incoming.senderName,
                peerInitials = incoming.senderName.take(2).uppercase(),
                avatarColorIndex = 2,
            )
            incoming.chatId
        }
        val msg = Message(
            id = "file_msg_${incoming.attachment.id}",
            senderId = incoming.senderId,
            senderName = incoming.senderName,
            text = "",
            timestampLabel = incoming.attachment.createdAtLabel.ifBlank { timeFormat.format(Date()) },
            isFromCurrentUser = false,
            dateLabel = "Сегодня",
            status = MessageStatus.DELIVERED,
            attachments = listOf(incoming.attachment),
            isDemo = false,
        )
        val isChatOpen = activeChatId == targetChatId
        appendIncomingMessage(targetChatId, msg, incrementUnread = !isChatOpen)
        val settings = settingsStorage?.loadSettings()
        if (!isChatOpen && settings != null) {
            notificationHelper?.showIncomingMessage(
                chatId = targetChatId,
                senderName = incoming.senderName,
                messageText = LocalMediaStorage.shortPreviewLabel(incoming.attachment),
                settings = settings,
            )
        }
    }

    private fun ensureChatExists(
        chatId: String,
        isGroup: Boolean,
        peerId: String,
        peerName: String,
        peerInitials: String,
        avatarColorIndex: Int,
    ) {
        if (_uiState.value.chats.any { it.id == chatId }) return
        val existingUser = _uiState.value.availableUsers.firstOrNull { it.id == peerId }
        val user = existingUser ?: User(
            id = peerId,
            displayName = peerName,
            roleLabel = "Участник",
            initials = peerInitials.ifBlank { peerName.take(2).uppercase() },
            avatarColorIndex = avatarColorIndex,
            isOnline = true,
            localId = peerId,
        )
        val chat = Chat(
            id = chatId,
            title = if (isGroup) _uiState.value.currentRoom.name else user.displayName,
            type = if (isGroup) ChatType.GROUP else ChatType.DIRECT,
            participants = listOf(user),
            lastMessage = Message("empty_$chatId", "system", "NearLink", "Новый чат", "Сейчас"),
            unreadCount = 0,
            avatarInitials = user.initials,
            avatarColorIndex = user.avatarColorIndex,
            isDemoPreview = false,
        )
        _uiState.update { state ->
            state.copy(
                chats = listOf(chat) + state.chats,
                messagesByChatId = state.messagesByChatId + (chatId to emptyList()),
            )
        }
    }

    private fun appendIncomingMessage(chatId: String, msg: Message, incrementUnread: Boolean) {
        val preview = if (msg.text.isNotBlank()) msg else msg.copy(
            text = msg.attachments.firstOrNull()?.let { LocalMediaStorage.shortPreviewLabel(it) } ?: "Вложение",
        )
        _uiState.update { state ->
            val currentList = state.messagesByChatId[chatId].orEmpty()
            if (currentList.any { it.id == msg.id }) return@update state
            val updatedList = currentList + msg
            val targetChat = state.chats.firstOrNull { it.id == chatId }
            val updatedChats = if (targetChat != null) {
                val updated = targetChat.copy(
                    lastMessage = preview,
                    unreadCount = if (incrementUnread) targetChat.unreadCount + 1 else 0,
                )
                listOf(updated) + state.chats.filterNot { it.id == chatId }
            } else {
                state.chats
            }
            state.copy(chats = updatedChats, messagesByChatId = state.messagesByChatId + (chatId to updatedList))
        }
    }

    private fun syncTransferProgressIntoMessages(transferList: List<FileTransferItem>) {
        if (transferList.isEmpty()) return
        val byAttachmentId = transferList.associateBy { it.attachment.id }
        _uiState.update { state ->
            var changed = false
            val updatedMap = state.messagesByChatId.mapValues { (_, messages) ->
                messages.map { msg ->
                    if (msg.attachments.isEmpty()) {
                        msg
                    } else {
                        val updatedAtts = msg.attachments.map { att ->
                            val tr = byAttachmentId[att.id]
                            if (tr != null &&
                                (att.transferStatus != tr.status || att.progressPercent != tr.progressPercent)
                            ) {
                                changed = true
                                att.copy(
                                    transferStatus = tr.status,
                                    progressPercent = tr.progressPercent,
                                )
                            } else {
                                att
                            }
                        }
                        msg.copy(attachments = updatedAtts)
                    }
                }
            }
            if (changed) state.copy(messagesByChatId = updatedMap) else state
        }
    }

    fun openSearch() = _uiState.update { it.copy(isSearchActive = true) }
    fun closeSearch() = _uiState.update { it.copy(isSearchActive = false, searchQuery = "") }
    fun updateSearchQuery(query: String) = _uiState.update { it.copy(searchQuery = query) }

    fun markChatAsRead(chatId: String) {
        _uiState.update { state ->
            state.copy(
                chats = state.chats.map { if (it.id == chatId) it.copy(unreadCount = 0) else it },
            )
        }
    }

    fun markAllAsRead() {
        _uiState.update { state ->
            state.copy(
                chats = state.chats.map { it.copy(unreadCount = 0) },
                statusNotice = "Все чаты отмечены прочитанными",
            )
        }
    }

    fun resetDemoData() {
        if (_uiState.value.isRealSession) return
        _uiState.update { state ->
            state.copy(
                chats = repository.getInitialChats(),
                messagesByChatId = repository.getInitialMessages(),
                availableUsers = repository.getAvailableUsers(),
                statusNotice = "Демо-данные обновлены",
            )
        }
    }

    fun updateMyProfile(displayName: String, nickname: String, avatarUri: String?) {
        val saved = profileStorage?.saveMyProfile(displayName, nickname, avatarUri) ?: run {
            val current = _uiState.value.myProfile
            val cleanName = displayName.trim().ifBlank { "Вы" }
            val cleanNick = nickname.trim().let {
                if (it.isEmpty()) "@local_user" else if (it.startsWith("@")) it else "@$it"
            }
            val initials = cleanName.split(" ").filter { it.isNotBlank() }.take(2)
                .joinToString("") { it.first().uppercase() }.ifEmpty { "ВЫ" }
            current.copy(displayName = cleanName, nickname = cleanNick, initials = initials, avatarUri = avatarUri)
        }
        _uiState.update {
            it.copy(
                myProfile = saved,
                statusNotice = "Профиль сохранён на устройстве",
            )
        }
    }

    fun promoteToAdmin(userId: String) {
        if (!_uiState.value.isRoomOwner) return
        val gw = networkGateway
        if (_uiState.value.isRealSession && gw != null) {
            viewModelScope.launch {
                val ok = gw.sendAdminAction(AdminActionType.PROMOTE, userId)
                _uiState.update {
                    it.copy(statusNotice = if (ok) "Права администратора назначены" else "Не удалось изменить роль")
                }
            }
            return
        }
        _uiState.update { state ->
            val updated = state.availableUsers.map { user ->
                if (user.id == userId) user.copy(role = RoomRole.ADMIN) else user
            }
            state.copy(availableUsers = updated, statusNotice = "Права администратора назначены (демо)")
        }
    }

    fun demoteFromAdmin(userId: String) {
        if (!_uiState.value.isRoomOwner) return
        val gw = networkGateway
        if (_uiState.value.isRealSession && gw != null) {
            viewModelScope.launch {
                val ok = gw.sendAdminAction(AdminActionType.DEMOTE, userId)
                _uiState.update {
                    it.copy(statusNotice = if (ok) "Права администратора сняты" else "Не удалось изменить роль")
                }
            }
            return
        }
        _uiState.update { state ->
            val updated = state.availableUsers.map { user ->
                if (user.id == userId) user.copy(role = RoomRole.MEMBER) else user
            }
            state.copy(availableUsers = updated, statusNotice = "Права администратора сняты (демо)")
        }
    }

    fun removeMemberFromRoom(userId: String) {
        if (!_uiState.value.isRoomOwner) return
        val gw = networkGateway
        if (_uiState.value.isRealSession && gw != null) {
            viewModelScope.launch {
                val target = _uiState.value.availableUsers.firstOrNull { it.id == userId }
                val ok = gw.sendAdminAction(AdminActionType.KICK, userId)
                _uiState.update {
                    it.copy(
                        statusNotice = if (ok) {
                            "Участник «${target?.displayName.orEmpty()}» исключён"
                        } else {
                            "Не удалось исключить участника"
                        },
                    )
                }
            }
            return
        }
        _uiState.update { state ->
            val target = state.availableUsers.firstOrNull { it.id == userId } ?: return@update state
            state.copy(
                availableUsers = state.availableUsers.filterNot { it.id == userId },
                chats = state.chats.map { chat ->
                    chat.copy(participants = chat.participants.filterNot { it.id == userId })
                },
                statusNotice = "Участник «${target.displayName}» удалён (демо)",
            )
        }
    }

    fun sendMessage(
        chatId: String,
        text: String,
        replyTo: Message? = null,
        attachments: List<Attachment> = emptyList(),
    ) {
        val cleanText = text.trim()
        if (cleanText.isEmpty() && attachments.isEmpty()) return

        val snap = networkGateway?.sessionSnapshot?.value
        val isReal = snap?.isRealSession == true
        val nowMs = System.currentTimeMillis()
        val nowLabel = timeFormat.format(Date(nowMs))
        val msgId = "local_msg_${UUID.randomUUID()}"
        val mySenderId = if (isReal) snap?.myUserId?.ifBlank { "me" } ?: "me" else "me"

        val normalizedAttachments = attachments.map {
            it.copy(
                chatId = chatId,
                senderId = mySenderId,
                senderName = _uiState.value.myProfile.displayName,
                createdAtLabel = nowLabel,
            )
        }

        val replyPreview = replyTo?.let { r ->
            r.text.ifBlank {
                r.attachments.firstOrNull()?.let { LocalMediaStorage.shortPreviewLabel(it) }.orEmpty()
            }
        }

        val newMessage = Message(
            id = msgId,
            senderId = mySenderId,
            senderName = "Вы",
            text = cleanText,
            timestampLabel = nowLabel,
            isFromCurrentUser = true,
            dateLabel = "Сегодня",
            status = if (isReal) MessageStatus.SENDING else MessageStatus.SENT,
            replyToMessageId = replyTo?.id,
            replyToSenderName = replyTo?.senderName,
            replyToText = replyPreview,
            isDemo = false,
            attachments = normalizedAttachments,
        )

        val previewMessage = if (cleanText.isNotBlank()) {
            newMessage
        } else {
            val attLabel = normalizedAttachments.firstOrNull()?.let {
                LocalMediaStorage.shortPreviewLabel(it)
            } ?: "Вложение"
            newMessage.copy(text = attLabel)
        }

        var recipientId = chatId
        var recipientName = "Чат"
        var isGroupChat = true
        _uiState.update { state ->
            val updatedMessages = state.messagesByChatId[chatId].orEmpty() + newMessage
            val updatedMap = state.messagesByChatId + (chatId to updatedMessages)
            val targetChat = state.chats.firstOrNull { it.id == chatId }
            if (targetChat != null) {
                isGroupChat = targetChat.type == ChatType.GROUP
                recipientId = if (isGroupChat) targetChat.id else targetChat.participants.firstOrNull()?.id ?: targetChat.id
                recipientName = targetChat.title
            }
            val updatedChats = if (targetChat != null) {
                listOf(targetChat.copy(lastMessage = previewMessage, unreadCount = 0)) +
                    state.chats.filterNot { it.id == chatId }
            } else {
                state.chats
            }
            state.copy(chats = updatedChats, messagesByChatId = updatedMap)
        }

        val gw = networkGateway
        if (isReal && gw != null && cleanText.isNotBlank()) {
            viewModelScope.launch {
                val me = _uiState.value.myProfile
                val sent = gw.sendTextMessage(
                    NetworkTextMessage(
                        messageId = msgId,
                        clientMsgId = msgId,
                        chatId = chatId,
                        targetPeerId = if (isGroupChat) "" else recipientId,
                        isGroup = isGroupChat,
                        senderId = mySenderId,
                        senderName = me.displayName,
                        senderInitials = me.initials,
                        senderAvatarColorIndex = me.avatarColorIndex,
                        text = cleanText,
                        timestampMs = nowMs,
                        timestampLabel = nowLabel,
                        replyToMessageId = replyTo?.id,
                        replyToSenderName = replyTo?.senderName,
                        replyToText = replyPreview,
                    ),
                )
                if (sent) {
                    _uiState.update { state ->
                        val list = state.messagesByChatId[chatId] ?: return@update state
                        val updated = list.map {
                            if (it.id == msgId && it.status == MessageStatus.SENDING) it.copy(status = MessageStatus.SENT)
                            else it
                        }
                        state.copy(messagesByChatId = state.messagesByChatId + (chatId to updated))
                    }
                }
            }
        }

        if (normalizedAttachments.isNotEmpty()) {
            viewModelScope.launch {
                normalizedAttachments.forEach { att ->
                    fileTransferGateway.enqueueSend(
                        chatId = chatId,
                        recipientId = recipientId,
                        recipientName = recipientName,
                        attachment = att,
                    )
                }
            }
        }
    }

    fun cancelTransfer(transferId: String) = fileTransferGateway.cancelTransfer(transferId)
    fun retryTransfer(transferId: String) = fileTransferGateway.retryTransfer(transferId)
    fun clearCompletedTransfers() = fileTransferGateway.clearCompleted()

    fun showNotice(message: String) {
        _uiState.update { it.copy(statusNotice = message) }
    }

    fun toggleReaction(chatId: String, messageId: String, reaction: String) {
        var addedFlag = true
        _uiState.update { state ->
            val list = state.messagesByChatId[chatId] ?: return@update state
            val updatedList = list.map { msg ->
                if (msg.id != messageId) msg
                else {
                    val alreadySelected = reaction in msg.myReactions
                    addedFlag = !alreadySelected
                    val currentCount = msg.reactions[reaction] ?: 0
                    val newReactions = msg.reactions.toMutableMap()
                    val newMine = msg.myReactions.toMutableSet()
                    if (alreadySelected) {
                        newMine.remove(reaction)
                        if (currentCount <= 1) newReactions.remove(reaction)
                        else newReactions[reaction] = currentCount - 1
                    } else {
                        newMine.add(reaction)
                        newReactions[reaction] = currentCount + 1
                    }
                    msg.copy(reactions = newReactions, myReactions = newMine)
                }
            }
            state.copy(messagesByChatId = state.messagesByChatId + (chatId to updatedList))
        }

        val gw = networkGateway
        if (_uiState.value.isRealSession && gw != null) {
            val chat = _uiState.value.chatById(chatId)
            val isGroup = chat?.type == ChatType.GROUP
            val peerId = if (isGroup) "" else chat?.participants?.firstOrNull()?.id.orEmpty()
            viewModelScope.launch {
                gw.sendReactionUpdate(chatId, peerId, isGroup, messageId, reaction, addedFlag)
            }
        }
    }

    fun deleteOwnMessage(chatId: String, messageId: String) {
        val targetChat = _uiState.value.chatById(chatId)
        _uiState.update { state ->
            val list = state.messagesByChatId[chatId] ?: return@update state
            val target = list.firstOrNull { it.id == messageId } ?: return@update state
            if (!target.isFromCurrentUser) return@update state

            val updatedList = list.filterNot { it.id == messageId }
            val updatedMap = state.messagesByChatId + (chatId to updatedList)
            val updatedChats = state.chats.map { chat ->
                if (chat.id != chatId) chat
                else {
                    val newLast = updatedList.lastOrNull() ?: Message(
                        id = "empty_$chatId",
                        senderId = "system",
                        senderName = "NearLink",
                        text = "История сообщений пуста",
                        timestampLabel = "",
                    )
                    chat.copy(lastMessage = newLast)
                }
            }
            state.copy(chats = updatedChats, messagesByChatId = updatedMap)
        }
        val gw = networkGateway
        if (_uiState.value.isRealSession && gw != null) {
            val isGroup = targetChat?.type == ChatType.GROUP
            val peerId = if (isGroup) "" else targetChat?.participants?.firstOrNull()?.id.orEmpty()
            viewModelScope.launch {
                gw.sendMessageDelete(chatId, peerId, isGroup, messageId)
            }
        }
    }

    fun clearChatHistory(chatId: String) {
        _uiState.update { state ->
            val updatedMap = state.messagesByChatId + (chatId to emptyList())
            val updatedChats = state.chats.map { chat ->
                if (chat.id == chatId) {
                    chat.copy(
                        unreadCount = 0,
                        lastMessage = Message("empty_$chatId", "system", "NearLink", "История сообщений пуста", ""),
                    )
                } else chat
            }
            state.copy(chats = updatedChats, messagesByChatId = updatedMap)
        }
    }

    fun openOrCreateDirectChat(user: User): String {
        val current = _uiState.value
        val existing = current.chats.firstOrNull {
            it.type == ChatType.DIRECT && it.participants.any { p -> p.id == user.id }
        }
        if (existing != null) {
            markChatAsRead(existing.id)
            return existing.id
        }

        val newId = if (current.isRealSession) "lan_direct_${user.id}" else "local_direct_${UUID.randomUUID()}"
        val created = Chat(
            id = newId,
            title = user.displayName,
            type = ChatType.DIRECT,
            participants = listOf(user),
            lastMessage = Message("empty_$newId", "system", "NearLink", "Новый локальный чат создан", "Сейчас"),
            unreadCount = 0,
            avatarInitials = user.initials,
            avatarColorIndex = user.avatarColorIndex,
            isDemoPreview = false,
        )
        _uiState.update { state ->
            state.copy(
                chats = listOf(created) + state.chats,
                messagesByChatId = state.messagesByChatId + (newId to emptyList()),
            )
        }
        return newId
    }

    fun createGroupChat(title: String, members: List<User>): String? {
        if (members.isEmpty()) return null
        val cleanTitle = title.trim().ifEmpty {
            members.take(2).joinToString(", ") { it.displayName.substringBefore(" ") }
        }
        val initials = cleanTitle.split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercase() }.ifEmpty { "ГР" }

        val newId = "local_group_${UUID.randomUUID()}"
        val created = Chat(
            id = newId,
            title = cleanTitle,
            type = ChatType.GROUP,
            participants = members,
            lastMessage = Message("empty_$newId", "system", "NearLink", "Группа создана · участников: ${members.size}", "Сейчас"),
            unreadCount = 0,
            avatarInitials = initials,
            avatarColorIndex = (_uiState.value.chats.size + 1) % 6,
            isDemoPreview = false,
        )
        _uiState.update { state ->
            state.copy(
                chats = listOf(created) + state.chats,
                messagesByChatId = state.messagesByChatId + (newId to emptyList()),
            )
        }
        return newId
    }

    fun consumeNotice() = _uiState.update { it.copy(statusNotice = null) }

    class Factory(
        private val profileStorage: LocalProfileStorage,
        private val fileTransferGateway: FileTransferGateway = DemoFileTransferGateway(),
        private val networkGateway: LocalNetworkGateway? = null,
        private val settingsStorage: LocalSettingsStorage? = null,
        private val notificationHelper: LocalNotificationHelper? = null,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ChatsViewModel(
                profileStorage = profileStorage,
                fileTransferGateway = fileTransferGateway,
                networkGateway = networkGateway,
                settingsStorage = settingsStorage,
                notificationHelper = notificationHelper,
            ) as T
        }
    }
}
