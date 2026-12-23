package com.local.messenger.domain.model

enum class RoomRole {
    OWNER,
    ADMIN,
    MEMBER,
}

/**
 * Участник локальной комнаты. Не содержит телефона, почты или облачных ID.
 */
data class User(
    val id: String,
    val displayName: String,
    val roleLabel: String,
    val initials: String,
    val avatarColorIndex: Int,
    val isOnline: Boolean,
    val nickname: String = "",
    val localId: String = "",
    val role: RoomRole = RoomRole.MEMBER,
    val avatarUri: String? = null,
)
