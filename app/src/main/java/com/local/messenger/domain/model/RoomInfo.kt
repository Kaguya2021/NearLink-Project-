package com.local.messenger.domain.model

/**
 * Метаданные текущей локальной комнаты.
 */
data class RoomInfo(
    val id: String,
    val name: String,
    val initials: String,
    val avatarColorIndex: Int,
    val connectionStatus: String,
    val isLocalDemo: Boolean = true,
)
