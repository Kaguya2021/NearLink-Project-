package com.local.messenger.data.local

import android.content.Context
import com.local.messenger.domain.model.RoomRole
import com.local.messenger.domain.model.User
import java.util.UUID

/**
 * Локальное хранилище собственного профиля через SharedPreferences.
 * Данные сохраняются на устройстве между запусками приложения без сети и регистрации.
 */
class LocalProfileStorage(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadMyProfile(): User {
        val localId = prefs.getString(KEY_LOCAL_ID, null) ?: generateLocalId().also {
            prefs.edit().putString(KEY_LOCAL_ID, it).apply()
        }
        val name = prefs.getString(KEY_DISPLAY_NAME, DEFAULT_NAME).orEmpty().ifBlank { DEFAULT_NAME }
        val nickname = prefs.getString(KEY_NICKNAME, DEFAULT_NICKNAME).orEmpty().ifBlank { DEFAULT_NICKNAME }
        val avatarUri = prefs.getString(KEY_AVATAR_URI, null)

        return User(
            id = MY_USER_ID,
            displayName = name,
            roleLabel = "Это вы · владелец",
            initials = buildInitials(name),
            avatarColorIndex = 0,
            isOnline = true,
            nickname = nickname,
            localId = localId,
            role = RoomRole.OWNER,
            avatarUri = avatarUri,
        )
    }

    fun saveMyProfile(
        displayName: String,
        nickname: String,
        avatarUri: String?,
    ): User {
        val cleanName = displayName.trim().ifBlank { DEFAULT_NAME }
        val cleanNick = normalizeNickname(nickname)
        prefs.edit()
            .putString(KEY_DISPLAY_NAME, cleanName)
            .putString(KEY_NICKNAME, cleanNick)
            .putString(KEY_AVATAR_URI, avatarUri)
            .apply()
        return loadMyProfile()
    }

    private fun generateLocalId(): String {
        val raw = UUID.randomUUID().toString().replace("-", "").uppercase()
        return "LCL-${raw.take(4)}-${raw.substring(4, 6)}"
    }

    private fun normalizeNickname(input: String): String {
        val trimmed = input.trim().replace(" ", "")
        if (trimmed.isEmpty()) return DEFAULT_NICKNAME
        return if (trimmed.startsWith("@")) trimmed else "@$trimmed"
    }

    private fun buildInitials(name: String): String {
        return name.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "ВЫ" }
    }

    companion object {
        const val MY_USER_ID = "local_me"
        private const val PREFS_NAME = "local_messenger_profile"
        private const val KEY_LOCAL_ID = "my_local_id"
        private const val KEY_DISPLAY_NAME = "my_display_name"
        private const val KEY_NICKNAME = "my_nickname"
        private const val KEY_AVATAR_URI = "my_avatar_uri"
        private const val DEFAULT_NAME = "Вы"
        private const val DEFAULT_NICKNAME = "@local_user"
    }
}
