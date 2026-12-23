package com.local.messenger.data.network

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import com.local.messenger.domain.model.AdminActionType
import com.local.messenger.domain.model.MessageStatus
import com.local.messenger.domain.model.NetworkEvent
import com.local.messenger.domain.model.NetworkFileOffer
import com.local.messenger.domain.model.NetworkSessionState
import com.local.messenger.domain.model.NetworkSnapshot
import com.local.messenger.domain.model.NetworkTextMessage
import com.local.messenger.domain.model.RoomEndpoint
import com.local.messenger.domain.model.RoomInfo
import com.local.messenger.domain.model.RoomRole
import com.local.messenger.domain.model.User
import com.local.messenger.domain.repository.LocalNetworkGateway
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.nio.charset.StandardCharsets
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Реальный Wi-Fi / LAN транспорт на нативных API Android:
 * - обнаружение комнат: NsdManager (_localmsg._tcp.) + UDP Broadcast fallback (45888)
 * - обмен данными: TCP сокеты с длинномерным фреймингом и org.json
 * - ручное подключение по IP:порт для сетей с изоляцией multicast/broadcast
 */
class RealLocalNetworkGateway(
    private val context: Context,
) : LocalNetworkGateway {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val nsdManager: NsdManager? =
        runCatching { context.getSystemService(Context.NSD_SERVICE) as? NsdManager }.getOrNull()
    private val wifiManager: WifiManager? =
        runCatching { context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager }.getOrNull()

    private var multicastLock: WifiManager.MulticastLock? = null

    private val _sessionSnapshot = MutableStateFlow(
        NetworkSnapshot(
            localIp = LocalNetworkUtils.getLocalIpv4Address(),
            isWifiAvailable = LocalNetworkUtils.isLocalNetworkAvailable(context),
        ),
    )
    override val sessionSnapshot: StateFlow<NetworkSnapshot> = _sessionSnapshot.asStateFlow()

    private val _incomingEvents = MutableSharedFlow<NetworkEvent>(extraBufferCapacity = 256)
    override val incomingEvents: SharedFlow<NetworkEvent> = _incomingEvents.asSharedFlow()

    private val nearbyMap = ConcurrentHashMap<String, RoomEndpoint>()
    private val _nearbyRooms = MutableStateFlow<List<RoomEndpoint>>(emptyList())

    // HOST state
    private var serverSocket: ServerSocket? = null
    private var hostAcceptJob: Job? = null
    private var udpBeaconJob: Job? = null
    private var heartbeatJob: Job? = null
    private var nsdRegListener: NsdManager.RegistrationListener? = null
    private var hostedRoom: RoomInfo? = null
    private var hostProfile: User? = null
    private val clients = ConcurrentHashMap<String, ClientConn>()

    // CLIENT state
    private var clientSocket: Socket? = null
    private var clientOut: DataOutputStream? = null
    private val clientWriteMutex = Mutex()
    private var clientReadJob: Job? = null
    private var myNetworkUserId: String = ""
    private var myRole: RoomRole = RoomRole.MEMBER

    // Discovery state
    private var nsdDiscoveryListener: NsdManager.DiscoveryListener? = null
    private var udpListenJob: Job? = null
    private var staleCleanupJob: Job? = null
    private var udpListenSocket: DatagramSocket? = null
    private var isDiscovering = false

    private class ClientConn(
        val userId: String,
        val user: User,
        val socket: Socket,
        val out: DataOutputStream,
        val writeMutex: Mutex = Mutex(),
        @Volatile var lastSeenMs: Long = System.currentTimeMillis(),
        var readJob: Job? = null,
    )

    override fun observeNearbyRooms(): Flow<List<RoomEndpoint>> = _nearbyRooms.asStateFlow()

    override fun refreshLocalNetworkInfo() {
        val ip = LocalNetworkUtils.getLocalIpv4Address()
        val available = LocalNetworkUtils.isLocalNetworkAvailable(context)
        _sessionSnapshot.update { it.copy(localIp = ip, isWifiAvailable = available) }
    }

    override suspend fun hostRoom(
        roomName: String,
        myProfile: User,
        deviceName: String,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            leaveOrStop()
            val localIp = LocalNetworkUtils.getLocalIpv4Address()
            val wifiOk = LocalNetworkUtils.isLocalNetworkAvailable(context)
            if (!wifiOk && localIp.isBlank()) {
                val msg = "Wi-Fi не подключён. Включите Wi-Fi или мобильную точку доступа."
                _sessionSnapshot.update {
                    it.copy(
                        sessionState = NetworkSessionState.ERROR,
                        isWifiAvailable = false,
                        errorMessage = msg,
                    )
                }
                error(msg)
            }

            val cleanName = roomName.trim().ifBlank {
                deviceName.trim().ifBlank { "Комната ${myProfile.displayName}" }
            }
            val initials = cleanName.split(" ").filter { it.isNotBlank() }.take(2)
                .joinToString("") { it.first().uppercase() }.ifEmpty { "LC" }

            val roomId = "room_${UUID.randomUUID().toString().take(8)}"
            val room = RoomInfo(
                id = roomId,
                name = cleanName,
                initials = initials,
                avatarColorIndex = myProfile.avatarColorIndex,
                connectionStatus = "WIFI · ХОСТ",
                isLocalDemo = false,
            )

            val ss = try {
                ServerSocket(NetworkProtocol.DEFAULT_TCP_PORT).apply { reuseAddress = true }
            } catch (_: Exception) {
                ServerSocket(0).apply { reuseAddress = true }
            }
            val actualPort = ss.localPort
            serverSocket = ss
            hostedRoom = room

            val hostId = myProfile.localId.ifBlank { "host_${UUID.randomUUID().toString().take(8)}" }
            myNetworkUserId = hostId
            myRole = RoomRole.OWNER
            val ownerUser = myProfile.copy(
                id = hostId,
                isOnline = true,
                role = RoomRole.OWNER,
                roleLabel = "Владелец",
            )
            hostProfile = ownerUser

            acquireMulticastLock()
            registerNsdService(roomName = cleanName, port = actualPort)
            startUdpBeacon(roomId = roomId, roomName = cleanName, hostIp = localIp, port = actualPort)
            startHostAcceptLoop(ss, room, ownerUser)
            startHeartbeatLoop()

            val endpoint = if (localIp.isNotBlank()) "$localIp:$actualPort" else "0.0.0.0:$actualPort"
            _sessionSnapshot.value = NetworkSnapshot(
                sessionState = NetworkSessionState.HOSTING,
                roomInfo = room,
                localIp = localIp,
                serverPort = actualPort,
                hostAddress = endpoint,
                connectedPeers = listOf(ownerUser),
                isWifiAvailable = true,
                myUserId = hostId,
                myRole = RoomRole.OWNER,
                errorMessage = null,
            )
            endpoint
        }
    }

    override suspend fun startDiscovery() = withContext(Dispatchers.IO) {
        if (isDiscovering) return@withContext
        isDiscovering = true
        nearbyMap.clear()
        _nearbyRooms.value = emptyList()
        refreshLocalNetworkInfo()

        if (!_sessionSnapshot.value.isRealSession) {
            _sessionSnapshot.update {
                it.copy(
                    sessionState = NetworkSessionState.DISCOVERING,
                    errorMessage = null,
                )
            }
        }

        acquireMulticastLock()
        startNsdDiscovery()
        startUdpDiscoveryListener()
        startStaleRoomCleanup()
    }

    override suspend fun stopDiscovery() = withContext(Dispatchers.IO) {
        isDiscovering = false
        udpListenJob?.cancel()
        udpListenJob = null
        staleCleanupJob?.cancel()
        staleCleanupJob = null
        runCatching { udpListenSocket?.close() }
        udpListenSocket = null
        stopNsdDiscovery()
        if (!_sessionSnapshot.value.isRealSession) {
            releaseMulticastLock()
            if (_sessionSnapshot.value.sessionState == NetworkSessionState.DISCOVERING) {
                _sessionSnapshot.update { it.copy(sessionState = NetworkSessionState.IDLE) }
            }
        }
    }

    override suspend fun connectToRoom(
        endpoint: RoomEndpoint,
        myProfile: User,
        deviceName: String,
    ): Result<Unit> {
        if (endpoint.host.isBlank() || endpoint.port !in 1..65535) {
            return Result.failure(IllegalArgumentException("Некорректный адрес комнаты"))
        }
        return connectByIp(endpoint.host, endpoint.port, myProfile, deviceName)
    }

    override suspend fun connectByIp(
        ip: String,
        port: Int,
        myProfile: User,
        deviceName: String,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val cleanIp = ip.trim()
        if (cleanIp.isBlank() || port !in 1..65535) {
            return@withContext Result.failure(IllegalArgumentException("Укажите корректный IP и порт"))
        }

        stopDiscovery()
        closeClientSocketOnly()
        closeHostOnly()

        _sessionSnapshot.update {
            it.copy(
                sessionState = NetworkSessionState.CONNECTING,
                hostAddress = "$cleanIp:$port",
                errorMessage = null,
            )
        }

        runCatching {
            val socket = Socket()
            socket.tcpNoDelay = true
            socket.connect(InetSocketAddress(cleanIp, port), 6_000)
            val input = DataInputStream(BufferedInputStream(socket.getInputStream()))
            val output = DataOutputStream(BufferedOutputStream(socket.getOutputStream()))

            val userId = myProfile.localId.ifBlank { "peer_${UUID.randomUUID().toString().take(8)}" }
            val helloUser = myProfile.copy(
                id = userId,
                isOnline = true,
                role = RoomRole.MEMBER,
                roleLabel = "Участник",
            )

            NetworkProtocol.writeFrame(output, NetworkProtocol.helloPacket(helloUser, deviceName))

            val response = NetworkProtocol.readFrame(input)
            when (response.type) {
                NetworkProtocol.TYPE_JOIN_ACCEPTED -> {
                    val room = response.header.optJSONObject("room")?.let { NetworkProtocol.roomFromJson(it) }
                        ?: RoomInfo(
                            id = "lan_room",
                            name = "Комната NearLink",
                            initials = "LC",
                            avatarColorIndex = 1,
                            connectionStatus = "WIFI · LAN",
                            isLocalDemo = false,
                        )
                    val peers = NetworkProtocol.parsePeersArray(response.header.optJSONArray("peers"))
                    val assignedRole = runCatching {
                        RoomRole.valueOf(response.header.optString("assignedRole", RoomRole.MEMBER.name))
                    }.getOrDefault(RoomRole.MEMBER)

                    clientSocket = socket
                    clientOut = output
                    myNetworkUserId = userId
                    myRole = assignedRole

                    _sessionSnapshot.value = NetworkSnapshot(
                        sessionState = NetworkSessionState.CONNECTED,
                        roomInfo = room,
                        localIp = LocalNetworkUtils.getLocalIpv4Address(),
                        serverPort = port,
                        hostAddress = "$cleanIp:$port",
                        connectedPeers = peers,
                        isWifiAvailable = true,
                        myUserId = userId,
                        myRole = assignedRole,
                        errorMessage = null,
                    )

                    _incomingEvents.tryEmit(
                        NetworkEvent.RoomJoined(
                            roomInfo = room,
                            peers = peers,
                            assignedRole = assignedRole,
                            myUserId = userId,
                        ),
                    )
                    startClientReadLoop(socket, input)
                    startHeartbeatLoop()
                }

                NetworkProtocol.TYPE_JOIN_REJECTED -> {
                    val reason = response.header.optString("reason", "Подключение отклонено")
                    runCatching { socket.close() }
                    _sessionSnapshot.update {
                        it.copy(sessionState = NetworkSessionState.ERROR, errorMessage = reason)
                    }
                    _incomingEvents.tryEmit(NetworkEvent.JoinRejected(reason))
                    error(reason)
                }

                else -> {
                    runCatching { socket.close() }
                    val msg = "Неожиданный ответ от комнаты"
                    _sessionSnapshot.update {
                        it.copy(sessionState = NetworkSessionState.ERROR, errorMessage = msg)
                    }
                    error(msg)
                }
            }
        }.onFailure { err ->
            val msg = err.message?.takeIf { it.isNotBlank() } ?: "Не удалось подключиться к $cleanIp:$port"
            _sessionSnapshot.update {
                it.copy(
                    sessionState = NetworkSessionState.ERROR,
                    errorMessage = msg,
                )
            }
            _incomingEvents.tryEmit(NetworkEvent.SessionError(msg))
        }
    }

    override fun leaveOrStop() {
        val wasActive = _sessionSnapshot.value.isRealSession
        isDiscovering = false
        heartbeatJob?.cancel()
        heartbeatJob = null
        udpListenJob?.cancel()
        udpListenJob = null
        staleCleanupJob?.cancel()
        staleCleanupJob = null
        runCatching { udpListenSocket?.close() }
        udpListenSocket = null
        stopNsdDiscovery()
        closeHostOnly()
        closeClientSocketOnly()
        releaseMulticastLock()
        nearbyMap.clear()
        _nearbyRooms.value = emptyList()
        _sessionSnapshot.value = NetworkSnapshot(
            sessionState = NetworkSessionState.IDLE,
            localIp = LocalNetworkUtils.getLocalIpv4Address(),
            isWifiAvailable = LocalNetworkUtils.isLocalNetworkAvailable(context),
        )
        if (wasActive) {
            _incomingEvents.tryEmit(NetworkEvent.Disconnected("Отключено от локальной комнаты"))
        }
    }

    private fun closeHostOnly() {
        hostAcceptJob?.cancel()
        hostAcceptJob = null
        udpBeaconJob?.cancel()
        udpBeaconJob = null
        unregisterNsdService()
        clients.values.forEach { conn ->
            conn.readJob?.cancel()
            runCatching { conn.socket.close() }
        }
        clients.clear()
        runCatching { serverSocket?.close() }
        serverSocket = null
        hostedRoom = null
        hostProfile = null
    }

    private fun closeClientSocketOnly() {
        clientReadJob?.cancel()
        clientReadJob = null
        runCatching { clientSocket?.close() }
        clientSocket = null
        clientOut = null
    }

    private fun startHostAcceptLoop(ss: ServerSocket, room: RoomInfo, ownerUser: User) {
        hostAcceptJob?.cancel()
        hostAcceptJob = scope.launch {
            while (isActive && !ss.isClosed) {
                val socket = try {
                    ss.accept()
                } catch (_: Exception) {
                    break
                }
                socket.tcpNoDelay = true
                launch { handleIncomingClient(socket, room, ownerUser) }
            }
        }
    }

    private suspend fun handleIncomingClient(socket: Socket, room: RoomInfo, ownerUser: User) {
        val input = DataInputStream(BufferedInputStream(socket.getInputStream()))
        val output = DataOutputStream(BufferedOutputStream(socket.getOutputStream()))
        var registeredUserId: String? = null
        try {
            val hello = NetworkProtocol.readFrame(input)
            if (hello.type != NetworkProtocol.TYPE_HELLO) {
                NetworkProtocol.writeFrame(output, NetworkProtocol.joinRejectedPacket("Ожидался пакет HELLO"))
                socket.close()
                return
            }
            val version = hello.header.optInt("protocolVersion", 0)
            if (version != NetworkProtocol.PROTOCOL_VERSION) {
                NetworkProtocol.writeFrame(
                    output,
                    NetworkProtocol.joinRejectedPacket("Несовместимая версия протокола ($version)"),
                )
                socket.close()
                return
            }

            val peerId = hello.header.optString("userId").ifBlank { "peer_${UUID.randomUUID().toString().take(8)}" }
            val displayName = hello.header.optString("displayName").ifBlank {
                hello.header.optString("deviceDiscoveryName", "Участник")
            }
            val initials = hello.header.optString("initials").ifBlank {
                displayName.split(" ").filter { it.isNotBlank() }.take(2)
                    .joinToString("") { it.first().uppercase() }.ifEmpty { "У" }
            }
            val user = User(
                id = peerId,
                displayName = displayName,
                roleLabel = "Участник",
                initials = initials,
                avatarColorIndex = hello.header.optInt("avatarColorIndex", 1),
                isOnline = true,
                nickname = hello.header.optString("nickname", ""),
                localId = hello.header.optString("localId", peerId),
                role = RoomRole.MEMBER,
            )

            // Replace old connection if same userId reconnects
            clients.remove(peerId)?.let { old ->
                old.readJob?.cancel()
                runCatching { old.socket.close() }
            }

            val conn = ClientConn(userId = peerId, user = user, socket = socket, out = output)
            clients[peerId] = conn
            registeredUserId = peerId

            val allPeers = buildHostPeerList(ownerUser)
            conn.writeMutex.withLock {
                NetworkProtocol.writeFrame(
                    conn.out,
                    NetworkProtocol.joinAcceptedPacket(room, allPeers, RoomRole.MEMBER),
                )
            }
            broadcastPeersUpdate(ownerUser)

            while (scope.isActive && !socket.isClosed) {
                val frame = NetworkProtocol.readFrame(input)
                conn.lastSeenMs = System.currentTimeMillis()
                handleFrameOnHost(fromPeerId = peerId, frame = frame, ownerUser = ownerUser)
            }
        } catch (_: CancellationException) {
            // normal stop
        } catch (_: Exception) {
            // client dropped
        } finally {
            runCatching { socket.close() }
            if (registeredUserId != null) {
                clients.remove(registeredUserId)
                broadcastPeersUpdate(ownerUser)
            }
        }
    }

    private fun buildHostPeerList(ownerUser: User): List<User> {
        return listOf(ownerUser) + clients.values.map { it.user.copy(isOnline = true) }
    }

    private suspend fun broadcastPeersUpdate(ownerUser: User) {
        val peers = buildHostPeerList(ownerUser)
        _sessionSnapshot.update { it.copy(connectedPeers = peers) }
        _incomingEvents.tryEmit(NetworkEvent.PeerListUpdated(peers))
        val packet = NetworkProtocol.peerListPacket(peers)
        broadcastFrameToClients(packet, excludePeerId = null)
    }

    private suspend fun handleFrameOnHost(
        fromPeerId: String,
        frame: NetworkProtocol.Frame,
        ownerUser: User,
    ) {
        when (frame.type) {
            NetworkProtocol.TYPE_PING -> {
                sendFrameToPeer(fromPeerId, NetworkProtocol.pongPacket())
            }
            NetworkProtocol.TYPE_PONG -> Unit

            NetworkProtocol.TYPE_TEXT_MESSAGE -> {
                val msg = NetworkProtocol.textMessageFromJson(frame.header)
                _incomingEvents.tryEmit(NetworkEvent.TextMessageReceived(msg))
                relayFromHost(fromPeerId, msg.isGroup, msg.targetPeerId, frame.header, null)
            }

            NetworkProtocol.TYPE_MESSAGE_ACK -> {
                val chatId = frame.header.optString("chatId")
                val targetPeerId = frame.header.optString("targetPeerId")
                val isGroup = frame.header.optBoolean("isGroup", true)
                val messageId = frame.header.optString("messageId")
                val senderId = frame.header.optString("senderId")
                val status = runCatching {
                    MessageStatus.valueOf(frame.header.optString("status", MessageStatus.DELIVERED.name))
                }.getOrDefault(MessageStatus.DELIVERED)
                _incomingEvents.tryEmit(NetworkEvent.MessageAckReceived(chatId, messageId, status, senderId))
                relayFromHost(fromPeerId, isGroup, targetPeerId, frame.header, null)
            }

            NetworkProtocol.TYPE_REACTION_UPDATE -> {
                val chatId = frame.header.optString("chatId")
                val targetPeerId = frame.header.optString("targetPeerId")
                val isGroup = frame.header.optBoolean("isGroup", true)
                val messageId = frame.header.optString("messageId")
                val emoji = frame.header.optString("emoji")
                val userId = frame.header.optString("userId")
                val added = frame.header.optBoolean("added", true)
                _incomingEvents.tryEmit(NetworkEvent.ReactionUpdated(chatId, messageId, emoji, userId, added))
                relayFromHost(fromPeerId, isGroup, targetPeerId, frame.header, null)
            }

            NetworkProtocol.TYPE_MESSAGE_DELETE -> {
                val chatId = frame.header.optString("chatId")
                val targetPeerId = frame.header.optString("targetPeerId")
                val isGroup = frame.header.optBoolean("isGroup", true)
                val messageId = frame.header.optString("messageId")
                val senderId = frame.header.optString("senderId")
                _incomingEvents.tryEmit(NetworkEvent.MessageDeleted(chatId, messageId, senderId))
                relayFromHost(fromPeerId, isGroup, targetPeerId, frame.header, null)
            }

            NetworkProtocol.TYPE_FILE_OFFER -> {
                val offer = NetworkProtocol.fileOfferFromJson(frame.header)
                _incomingEvents.tryEmit(NetworkEvent.FileOfferReceived(offer))
                relayFromHost(fromPeerId, offer.isGroup, offer.targetPeerId, frame.header, null)
            }

            NetworkProtocol.TYPE_FILE_CHUNK -> {
                val transferId = frame.header.optString("transferId")
                val targetPeerId = frame.header.optString("targetPeerId")
                val isGroup = frame.header.optBoolean("isGroup", true)
                val offset = frame.header.optLong("offset", 0L)
                val bytes = frame.payload ?: ByteArray(0)
                if (isGroup || targetPeerId == myNetworkUserId || targetPeerId.isBlank()) {
                    _incomingEvents.tryEmit(NetworkEvent.FileChunkReceived(transferId, offset, bytes))
                }
                relayFromHost(fromPeerId, isGroup, targetPeerId, frame.header, bytes)
            }

            NetworkProtocol.TYPE_FILE_COMPLETE -> {
                val transferId = frame.header.optString("transferId")
                val targetPeerId = frame.header.optString("targetPeerId")
                val isGroup = frame.header.optBoolean("isGroup", true)
                val totalBytes = frame.header.optLong("totalBytes", 0L)
                _incomingEvents.tryEmit(NetworkEvent.FileCompleteReceived(transferId, totalBytes))
                relayFromHost(fromPeerId, isGroup, targetPeerId, frame.header, null)
            }

            NetworkProtocol.TYPE_FILE_CANCEL -> {
                val transferId = frame.header.optString("transferId")
                val targetPeerId = frame.header.optString("targetPeerId")
                val isGroup = frame.header.optBoolean("isGroup", true)
                val reason = frame.header.optString("reason", "")
                _incomingEvents.tryEmit(NetworkEvent.FileCancelReceived(transferId, reason))
                relayFromHost(fromPeerId, isGroup, targetPeerId, frame.header, null)
            }

            NetworkProtocol.TYPE_ADMIN_ACTION -> {
                // Только владелец (HOST) имеет право изменять роли / кикать
                if (fromPeerId != ownerUser.id) return
            }
        }
    }

    private suspend fun relayFromHost(
        excludePeerId: String,
        isGroup: Boolean,
        targetPeerId: String,
        header: JSONObject,
        payload: ByteArray?,
    ) {
        if (isGroup || targetPeerId.isBlank()) {
            broadcastFrameToClients(header, excludePeerId, payload)
        } else if (targetPeerId != myNetworkUserId) {
            sendFrameToPeer(targetPeerId, header, payload)
        }
    }

    private suspend fun broadcastFrameToClients(
        header: JSONObject,
        excludePeerId: String?,
        payload: ByteArray? = null,
    ) {
        clients.values.forEach { conn ->
            if (conn.userId == excludePeerId) return@forEach
            runCatching {
                conn.writeMutex.withLock {
                    NetworkProtocol.writeFrame(conn.out, header, payload)
                }
            }
        }
    }

    private suspend fun sendFrameToPeer(
        peerId: String,
        header: JSONObject,
        payload: ByteArray? = null,
    ): Boolean {
        val conn = clients[peerId] ?: return false
        return runCatching {
            conn.writeMutex.withLock {
                NetworkProtocol.writeFrame(conn.out, header, payload)
            }
            true
        }.getOrDefault(false)
    }

    private fun startClientReadLoop(socket: Socket, input: DataInputStream) {
        clientReadJob?.cancel()
        clientReadJob = scope.launch {
            try {
                while (isActive && !socket.isClosed) {
                    val frame = NetworkProtocol.readFrame(input)
                    when (frame.type) {
                        NetworkProtocol.TYPE_PING -> {
                            sendClientFrame(NetworkProtocol.pongPacket())
                        }
                        NetworkProtocol.TYPE_PONG -> Unit

                        NetworkProtocol.TYPE_PEER_LIST_UPDATE -> {
                            val peers = NetworkProtocol.parsePeersArray(frame.header.optJSONArray("peers"))
                            val myUpdatedRole = peers.firstOrNull { it.id == myNetworkUserId }?.role ?: myRole
                            myRole = myUpdatedRole
                            _sessionSnapshot.update {
                                it.copy(connectedPeers = peers, myRole = myUpdatedRole)
                            }
                            _incomingEvents.tryEmit(NetworkEvent.PeerListUpdated(peers))
                        }

                        NetworkProtocol.TYPE_TEXT_MESSAGE -> {
                            val msg = NetworkProtocol.textMessageFromJson(frame.header)
                            _incomingEvents.tryEmit(NetworkEvent.TextMessageReceived(msg))
                        }

                        NetworkProtocol.TYPE_MESSAGE_ACK -> {
                            val status = runCatching {
                                MessageStatus.valueOf(frame.header.optString("status", MessageStatus.DELIVERED.name))
                            }.getOrDefault(MessageStatus.DELIVERED)
                            _incomingEvents.tryEmit(
                                NetworkEvent.MessageAckReceived(
                                    chatId = frame.header.optString("chatId"),
                                    messageId = frame.header.optString("messageId"),
                                    status = status,
                                    senderId = frame.header.optString("senderId"),
                                ),
                            )
                        }

                        NetworkProtocol.TYPE_REACTION_UPDATE -> {
                            _incomingEvents.tryEmit(
                                NetworkEvent.ReactionUpdated(
                                    chatId = frame.header.optString("chatId"),
                                    messageId = frame.header.optString("messageId"),
                                    emoji = frame.header.optString("emoji"),
                                    userId = frame.header.optString("userId"),
                                    added = frame.header.optBoolean("added", true),
                                ),
                            )
                        }

                        NetworkProtocol.TYPE_MESSAGE_DELETE -> {
                            _incomingEvents.tryEmit(
                                NetworkEvent.MessageDeleted(
                                    chatId = frame.header.optString("chatId"),
                                    messageId = frame.header.optString("messageId"),
                                    senderId = frame.header.optString("senderId"),
                                ),
                            )
                        }

                        NetworkProtocol.TYPE_FILE_OFFER -> {
                            _incomingEvents.tryEmit(
                                NetworkEvent.FileOfferReceived(NetworkProtocol.fileOfferFromJson(frame.header)),
                            )
                        }

                        NetworkProtocol.TYPE_FILE_CHUNK -> {
                            _incomingEvents.tryEmit(
                                NetworkEvent.FileChunkReceived(
                                    transferId = frame.header.optString("transferId"),
                                    offset = frame.header.optLong("offset", 0L),
                                    data = frame.payload ?: ByteArray(0),
                                ),
                            )
                        }

                        NetworkProtocol.TYPE_FILE_COMPLETE -> {
                            _incomingEvents.tryEmit(
                                NetworkEvent.FileCompleteReceived(
                                    transferId = frame.header.optString("transferId"),
                                    totalBytes = frame.header.optLong("totalBytes", 0L),
                                ),
                            )
                        }

                        NetworkProtocol.TYPE_FILE_CANCEL -> {
                            _incomingEvents.tryEmit(
                                NetworkEvent.FileCancelReceived(
                                    transferId = frame.header.optString("transferId"),
                                    reason = frame.header.optString("reason", ""),
                                ),
                            )
                        }

                        NetworkProtocol.TYPE_ADMIN_ACTION -> {
                            val action = runCatching {
                                AdminActionType.valueOf(frame.header.optString("action"))
                            }.getOrNull() ?: continue
                            val targetId = frame.header.optString("targetUserId")
                            val byId = frame.header.optString("byUserId")
                            _incomingEvents.tryEmit(NetworkEvent.AdminActionReceived(action, targetId, byId))
                        }

                        NetworkProtocol.TYPE_JOIN_REJECTED -> {
                            val reason = frame.header.optString("reason", "Вы отключены от комнаты")
                            _incomingEvents.tryEmit(NetworkEvent.JoinRejected(reason))
                            leaveOrStop()
                            break
                        }
                    }
                }
            } catch (_: CancellationException) {
                // normal
            } catch (_: Exception) {
                if (_sessionSnapshot.value.sessionState == NetworkSessionState.CONNECTED) {
                    _sessionSnapshot.update {
                        it.copy(
                            sessionState = NetworkSessionState.ERROR,
                            errorMessage = "Соединение с комнатой потеряно",
                        )
                    }
                    _incomingEvents.tryEmit(NetworkEvent.Disconnected("Соединение с комнатой потеряно"))
                }
            }
        }
    }

    private suspend fun sendClientFrame(
        header: JSONObject,
        payload: ByteArray? = null,
        payloadLength: Int = payload?.size ?: 0,
    ): Boolean {
        val out = clientOut ?: return false
        return runCatching {
            clientWriteMutex.withLock {
                NetworkProtocol.writeFrame(out, header, payload, payloadLength)
            }
            true
        }.getOrDefault(false)
    }

    private fun startHeartbeatLoop() {
        heartbeatJob?.cancel()
        heartbeatJob = scope.launch {
            while (isActive) {
                delay(NetworkProtocol.HEARTBEAT_INTERVAL_MS)
                when (_sessionSnapshot.value.sessionState) {
                    NetworkSessionState.HOSTING -> {
                        val now = System.currentTimeMillis()
                        val staleIds = clients.values
                            .filter { now - it.lastSeenMs > NetworkProtocol.PEER_TIMEOUT_MS }
                            .map { it.userId }
                        if (staleIds.isNotEmpty()) {
                            staleIds.forEach { id ->
                                clients.remove(id)?.let {
                                    it.readJob?.cancel()
                                    runCatching { it.socket.close() }
                                }
                            }
                            hostProfile?.let { broadcastPeersUpdate(it) }
                        }
                        broadcastFrameToClients(NetworkProtocol.pingPacket(), excludePeerId = null)
                    }

                    NetworkSessionState.CONNECTED -> {
                        sendClientFrame(NetworkProtocol.pingPacket())
                    }

                    else -> Unit
                }
            }
        }
    }

    // ---- Outgoing API ----

    override suspend fun sendTextMessage(message: NetworkTextMessage): Boolean = withContext(Dispatchers.IO) {
        val header = NetworkProtocol.textMessagePacket(message)
        when (_sessionSnapshot.value.sessionState) {
            NetworkSessionState.HOSTING -> {
                if (message.isGroup || message.targetPeerId.isBlank()) {
                    broadcastFrameToClients(header, excludePeerId = null)
                    true
                } else {
                    sendFrameToPeer(message.targetPeerId, header)
                }
            }
            NetworkSessionState.CONNECTED -> sendClientFrame(header)
            else -> false
        }
    }

    override suspend fun sendMessageAck(
        chatId: String,
        targetPeerId: String,
        isGroup: Boolean,
        messageId: String,
        status: MessageStatus,
    ): Boolean = withContext(Dispatchers.IO) {
        val header = NetworkProtocol.messageAckPacket(
            chatId = chatId,
            targetPeerId = targetPeerId,
            isGroup = isGroup,
            messageId = messageId,
            status = status,
            senderId = myNetworkUserId,
        )
        routeOutgoing(isGroup, targetPeerId, header, null, 0)
    }

    override suspend fun sendReactionUpdate(
        chatId: String,
        targetPeerId: String,
        isGroup: Boolean,
        messageId: String,
        emoji: String,
        added: Boolean,
    ): Boolean = withContext(Dispatchers.IO) {
        val header = NetworkProtocol.reactionPacket(
            chatId = chatId,
            targetPeerId = targetPeerId,
            isGroup = isGroup,
            messageId = messageId,
            emoji = emoji,
            userId = myNetworkUserId,
            added = added,
        )
        routeOutgoing(isGroup, targetPeerId, header, null, 0)
    }

    override suspend fun sendMessageDelete(
        chatId: String,
        targetPeerId: String,
        isGroup: Boolean,
        messageId: String,
    ): Boolean = withContext(Dispatchers.IO) {
        val header = NetworkProtocol.deletePacket(
            chatId = chatId,
            targetPeerId = targetPeerId,
            isGroup = isGroup,
            messageId = messageId,
            senderId = myNetworkUserId,
        )
        routeOutgoing(isGroup, targetPeerId, header, null, 0)
    }

    override suspend fun sendAdminAction(
        action: AdminActionType,
        targetUserId: String,
    ): Boolean = withContext(Dispatchers.IO) {
        val owner = hostProfile ?: return@withContext false
        if (_sessionSnapshot.value.sessionState != NetworkSessionState.HOSTING) return@withContext false
        val target = clients[targetUserId] ?: return@withContext false

        when (action) {
            AdminActionType.PROMOTE -> {
                clients[targetUserId] = ClientConn(
                    userId = target.userId,
                    user = target.user.copy(role = RoomRole.ADMIN, roleLabel = "Админ"),
                    socket = target.socket,
                    out = target.out,
                    writeMutex = target.writeMutex,
                    lastSeenMs = target.lastSeenMs,
                    readJob = target.readJob,
                )
                broadcastFrameToClients(NetworkProtocol.adminActionPacket(action, targetUserId, owner.id), null)
                broadcastPeersUpdate(owner)
                true
            }

            AdminActionType.DEMOTE -> {
                clients[targetUserId] = ClientConn(
                    userId = target.userId,
                    user = target.user.copy(role = RoomRole.MEMBER, roleLabel = "Участник"),
                    socket = target.socket,
                    out = target.out,
                    writeMutex = target.writeMutex,
                    lastSeenMs = target.lastSeenMs,
                    readJob = target.readJob,
                )
                broadcastFrameToClients(NetworkProtocol.adminActionPacket(action, targetUserId, owner.id), null)
                broadcastPeersUpdate(owner)
                true
            }

            AdminActionType.KICK -> {
                runCatching {
                    target.writeMutex.withLock {
                        NetworkProtocol.writeFrame(
                            target.out,
                            NetworkProtocol.joinRejectedPacket("Вы были исключены владельцем комнаты"),
                        )
                    }
                }
                clients.remove(targetUserId)
                target.readJob?.cancel()
                runCatching { target.socket.close() }
                broadcastFrameToClients(NetworkProtocol.adminActionPacket(action, targetUserId, owner.id), null)
                broadcastPeersUpdate(owner)
                true
            }
        }
    }

    override suspend fun sendFileOffer(offer: NetworkFileOffer): Boolean = withContext(Dispatchers.IO) {
        val header = NetworkProtocol.fileOfferPacket(offer)
        routeOutgoing(offer.isGroup, offer.targetPeerId, header, null, 0)
    }

    override suspend fun sendFileChunk(
        transferId: String,
        targetPeerId: String,
        isGroup: Boolean,
        offset: Long,
        bytes: ByteArray,
        length: Int,
    ): Boolean = withContext(Dispatchers.IO) {
        val header = NetworkProtocol.fileChunkHeader(
            transferId = transferId,
            targetPeerId = targetPeerId,
            isGroup = isGroup,
            offset = offset,
            senderId = myNetworkUserId,
        )
        routeOutgoing(isGroup, targetPeerId, header, bytes, length)
    }

    override suspend fun sendFileComplete(
        transferId: String,
        targetPeerId: String,
        isGroup: Boolean,
        totalBytes: Long,
    ): Boolean = withContext(Dispatchers.IO) {
        val header = NetworkProtocol.fileCompletePacket(
            transferId = transferId,
            targetPeerId = targetPeerId,
            isGroup = isGroup,
            totalBytes = totalBytes,
            senderId = myNetworkUserId,
        )
        routeOutgoing(isGroup, targetPeerId, header, null, 0)
    }

    override suspend fun sendFileCancel(
        transferId: String,
        targetPeerId: String,
        isGroup: Boolean,
        reason: String,
    ): Boolean = withContext(Dispatchers.IO) {
        val header = NetworkProtocol.fileCancelPacket(
            transferId = transferId,
            targetPeerId = targetPeerId,
            isGroup = isGroup,
            reason = reason,
            senderId = myNetworkUserId,
        )
        routeOutgoing(isGroup, targetPeerId, header, null, 0)
    }

    private suspend fun routeOutgoing(
        isGroup: Boolean,
        targetPeerId: String,
        header: JSONObject,
        payload: ByteArray?,
        payloadLength: Int,
    ): Boolean {
        return when (_sessionSnapshot.value.sessionState) {
            NetworkSessionState.HOSTING -> {
                val slice = if (payload != null && payloadLength != payload.size) {
                    payload.copyOf(payloadLength)
                } else {
                    payload
                }
                if (isGroup || targetPeerId.isBlank()) {
                    broadcastFrameToClients(header, excludePeerId = null, payload = slice)
                    true
                } else {
                    sendFrameToPeer(targetPeerId, header, slice)
                }
            }
            NetworkSessionState.CONNECTED -> sendClientFrame(header, payload, payloadLength)
            else -> false
        }
    }

    // ---- NSD + UDP discovery ----

    private fun acquireMulticastLock() {
        runCatching {
            if (multicastLock == null) {
                multicastLock = wifiManager?.createMulticastLock("NEARLINK_MDNS_LOCK")?.apply {
                    setReferenceCounted(false)
                }
            }
            if (multicastLock?.isHeld == false) {
                multicastLock?.acquire()
            }
        }
    }

    private fun releaseMulticastLock() {
        runCatching {
            if (multicastLock?.isHeld == true) {
                multicastLock?.release()
            }
        }
    }

    private fun registerNsdService(roomName: String, port: Int) {
        val mgr = nsdManager ?: return
        runCatching {
            val safeServiceName = "LOCAL_${roomName.take(24)}".replace(Regex("[^A-Za-z0-9_ -]"), "")
            val serviceInfo = NsdServiceInfo().apply {
                serviceName = safeServiceName.ifBlank { "LOCAL_ROOM" }
                serviceType = NetworkProtocol.NSD_SERVICE_TYPE
                setPort(port)
            }
            val listener = object : NsdManager.RegistrationListener {
                override fun onServiceRegistered(info: NsdServiceInfo) = Unit
                override fun onRegistrationFailed(info: NsdServiceInfo, errorCode: Int) = Unit
                override fun onServiceUnregistered(info: NsdServiceInfo) = Unit
                override fun onUnregistrationFailed(info: NsdServiceInfo, errorCode: Int) = Unit
            }
            nsdRegListener = listener
            mgr.registerService(serviceInfo, NsdManager.PROTOCOL_DNS_SD, listener)
        }
    }

    private fun unregisterNsdService() {
        val listener = nsdRegListener ?: return
        nsdRegListener = null
        runCatching { nsdManager?.unregisterService(listener) }
    }

    private fun startNsdDiscovery() {
        val mgr = nsdManager ?: return
        stopNsdDiscovery()
        runCatching {
            val listener = object : NsdManager.DiscoveryListener {
                override fun onDiscoveryStarted(serviceType: String) = Unit
                override fun onServiceFound(serviceInfo: NsdServiceInfo) {
                    if (!serviceInfo.serviceType.contains("_localmsg")) return
                    runCatching {
                        @Suppress("DEPRECATION")
                        mgr.resolveService(
                            serviceInfo,
                            object : NsdManager.ResolveListener {
                                override fun onResolveFailed(info: NsdServiceInfo, errorCode: Int) = Unit
                                override fun onServiceResolved(info: NsdServiceInfo) {
                                    @Suppress("DEPRECATION")
                                    val hostIp = info.host?.hostAddress.orEmpty()
                                    val port = info.port
                                    if (hostIp.isBlank() || port <= 0) return
                                    val displayName = info.serviceName.removePrefix("LOCAL_").ifBlank { "Комната NearLink" }
                                    upsertDiscoveredRoom(
                                        RoomEndpoint(
                                            id = "$hostIp:$port",
                                            displayName = displayName,
                                            participantCount = 1,
                                            host = hostIp,
                                            port = port,
                                            roomId = info.serviceName,
                                            lastSeenMs = System.currentTimeMillis(),
                                        ),
                                    )
                                }
                            },
                        )
                    }
                }

                override fun onServiceLost(serviceInfo: NsdServiceInfo) = Unit
                override fun onDiscoveryStopped(serviceType: String) = Unit
                override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) = Unit
                override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) = Unit
            }
            nsdDiscoveryListener = listener
            mgr.discoverServices(NetworkProtocol.NSD_SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, listener)
        }
    }

    private fun stopNsdDiscovery() {
        val listener = nsdDiscoveryListener ?: return
        nsdDiscoveryListener = null
        runCatching { nsdManager?.stopServiceDiscovery(listener) }
    }

    private fun startUdpBeacon(roomId: String, roomName: String, hostIp: String, port: Int) {
        udpBeaconJob?.cancel()
        udpBeaconJob = scope.launch {
            var socket: DatagramSocket? = null
            try {
                socket = DatagramSocket().apply { broadcast = true }
                while (isActive) {
                    val count = 1 + clients.size
                    val ip = LocalNetworkUtils.getLocalIpv4Address().ifBlank { hostIp }
                    val payload = NetworkProtocol.udpBeaconPacket(
                        roomId = roomId,
                        roomName = roomName,
                        hostIp = ip,
                        tcpPort = port,
                        participantCount = count,
                    ).toString().toByteArray(StandardCharsets.UTF_8)

                    for (bcast in LocalNetworkUtils.getBroadcastAddresses()) {
                        runCatching {
                            val packet = DatagramPacket(payload, payload.size, bcast, NetworkProtocol.UDP_DISCOVERY_PORT)
                            socket.send(packet)
                        }
                    }
                    delay(NetworkProtocol.UDP_BEACON_INTERVAL_MS)
                }
            } catch (_: Exception) {
                // UDP optional fallback
            } finally {
                runCatching { socket?.close() }
            }
        }
    }

    private fun startUdpDiscoveryListener() {
        udpListenJob?.cancel()
        udpListenJob = scope.launch {
            var socket: DatagramSocket? = null
            try {
                socket = DatagramSocket(null).apply {
                    reuseAddress = true
                    bind(InetSocketAddress(NetworkProtocol.UDP_DISCOVERY_PORT))
                    soTimeout = 1_500
                }
                udpListenSocket = socket
                val buf = ByteArray(2048)
                val packet = DatagramPacket(buf, buf.size)
                while (isActive && isDiscovering) {
                    try {
                        socket.receive(packet)
                        val jsonStr = String(packet.data, packet.offset, packet.length, StandardCharsets.UTF_8)
                        val obj = JSONObject(jsonStr)
                        if (obj.optString("proto") != "LOCAL_MSG") continue
                        val hostIp = obj.optString("host").ifBlank { packet.address?.hostAddress.orEmpty() }
                        val port = obj.optInt("port", 0)
                        if (hostIp.isBlank() || port <= 0) continue
                        upsertDiscoveredRoom(
                            RoomEndpoint(
                                id = "$hostIp:$port",
                                displayName = obj.optString("roomName", "Комната NearLink"),
                                participantCount = obj.optInt("count", 1).coerceAtLeast(1),
                                host = hostIp,
                                port = port,
                                roomId = obj.optString("roomId", ""),
                                lastSeenMs = System.currentTimeMillis(),
                            ),
                        )
                    } catch (_: Exception) {
                        // timeout or malformed packet
                    }
                }
            } catch (_: Exception) {
                // port unavailable; NSD still active
            } finally {
                runCatching { socket?.close() }
                if (udpListenSocket === socket) udpListenSocket = null
            }
        }
    }

    private fun startStaleRoomCleanup() {
        staleCleanupJob?.cancel()
        staleCleanupJob = scope.launch {
            while (isActive && isDiscovering) {
                delay(3_000L)
                val now = System.currentTimeMillis()
                var changed = false
                val it = nearbyMap.entries.iterator()
                while (it.hasNext()) {
                    val entry = it.next()
                    if (now - entry.value.lastSeenMs > NetworkProtocol.ROOM_STALE_MS) {
                        it.remove()
                        changed = true
                    }
                }
                if (changed) {
                    _nearbyRooms.value = nearbyMap.values.sortedBy { it.displayName }
                }
            }
        }
    }

    private fun upsertDiscoveredRoom(room: RoomEndpoint) {
        val myIp = LocalNetworkUtils.getLocalIpv4Address()
        if (room.host == myIp && room.port == serverSocket?.localPort) return
        val existing = nearbyMap[room.id]
        val merged = if (existing != null) {
            existing.copy(
                displayName = room.displayName.ifBlank { existing.displayName },
                participantCount = maxOf(room.participantCount, 1),
                roomId = room.roomId.ifBlank { existing.roomId },
                lastSeenMs = room.lastSeenMs,
            )
        } else {
            room
        }
        nearbyMap[room.id] = merged
        _nearbyRooms.value = nearbyMap.values.sortedBy { it.displayName }
    }
}
