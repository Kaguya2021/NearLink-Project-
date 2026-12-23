package com.local.messenger.domain.model

/**
 * Модель доступной локальной комнаты (NSD / UDP discovery или ручное подключение по IP:порт).
 */
data class RoomEndpoint(
    val id: String,
    val displayName: String,
    val participantCount: Int,
    val host: String = "",
    val port: Int = 0,
    val isDirectIp: Boolean = false,
    val roomId: String = "",
    val lastSeenMs: Long = 0L,
)
