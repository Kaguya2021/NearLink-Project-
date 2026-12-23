package com.local.messenger.data.local

import android.content.Context
import com.local.messenger.domain.model.AccentColorOption
import com.local.messenger.domain.model.AppSettings
import com.local.messenger.domain.model.BubbleCornerStyle
import com.local.messenger.domain.model.ChatWallpaperOption
import com.local.messenger.domain.model.MessageFontScale
import com.local.messenger.domain.model.ThemeMode

/**
 * Персистентное локальное хранилище настроек через SharedPreferences.
 */
class LocalSettingsStorage(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): AppSettings {
        val theme = prefs.getString(KEY_THEME, null)
            ?.let { raw -> runCatching { ThemeMode.valueOf(raw) }.getOrNull() }
            ?: ThemeMode.DARK

        val accent = prefs.getString(KEY_ACCENT, null)
            ?.let { raw -> runCatching { AccentColorOption.valueOf(raw) }.getOrNull() }
            ?: AccentColorOption.BLUE_CYAN

        val wallpaper = prefs.getString(KEY_WALLPAPER, null)
            ?.let { raw -> runCatching { ChatWallpaperOption.valueOf(raw) }.getOrNull() }
            ?: ChatWallpaperOption.DEFAULT_GRADIENT

        val fontScale = prefs.getString(KEY_FONT_SCALE, null)
            ?.let { raw -> runCatching { MessageFontScale.valueOf(raw) }.getOrNull() }
            ?: MessageFontScale.NORMAL

        val corners = prefs.getString(KEY_CORNERS, null)
            ?.let { raw -> runCatching { BubbleCornerStyle.valueOf(raw) }.getOrNull() }
            ?: BubbleCornerStyle.CLASSIC

        return AppSettings(
            themeMode = theme,
            accentColor = accent,
            chatWallpaper = wallpaper,
            messageFontScale = fontScale,
            bubbleCornerStyle = corners,
            sendOnEnter = prefs.getBoolean(KEY_SEND_ON_ENTER, false),
            compactChatList = prefs.getBoolean(KEY_COMPACT_CHAT_LIST, false),
            autoSaveIncomingMedia = prefs.getBoolean(KEY_AUTO_SAVE_MEDIA, false),
            autoDownloadDocsUnderMb = prefs.getInt(KEY_AUTO_DL_DOCS_MB, 10),
            compressPhotosBeforeSend = prefs.getBoolean(KEY_COMPRESS_PHOTOS, true),
            notificationsEnabled = prefs.getBoolean(KEY_NOTIF_ENABLED, true),
            soundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true),
            vibrationEnabled = prefs.getBoolean(KEY_VIBRATION_ENABLED, true),
            showMessagePreview = prefs.getBoolean(KEY_SHOW_PREVIEW, true),
            deviceDiscoveryName = prefs.getString(KEY_DISCOVERY_NAME, "").orEmpty(),
            showOnlineStatus = prefs.getBoolean(KEY_SHOW_ONLINE, true),
            readReceiptsEnabled = prefs.getBoolean(KEY_READ_RECEIPTS, true),
        )
    }

    fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putString(KEY_THEME, settings.themeMode.name)
            .putString(KEY_ACCENT, settings.accentColor.name)
            .putString(KEY_WALLPAPER, settings.chatWallpaper.name)
            .putString(KEY_FONT_SCALE, settings.messageFontScale.name)
            .putString(KEY_CORNERS, settings.bubbleCornerStyle.name)
            .putBoolean(KEY_SEND_ON_ENTER, settings.sendOnEnter)
            .putBoolean(KEY_COMPACT_CHAT_LIST, settings.compactChatList)
            .putBoolean(KEY_AUTO_SAVE_MEDIA, settings.autoSaveIncomingMedia)
            .putInt(KEY_AUTO_DL_DOCS_MB, settings.autoDownloadDocsUnderMb)
            .putBoolean(KEY_COMPRESS_PHOTOS, settings.compressPhotosBeforeSend)
            .putBoolean(KEY_NOTIF_ENABLED, settings.notificationsEnabled)
            .putBoolean(KEY_SOUND_ENABLED, settings.soundEnabled)
            .putBoolean(KEY_VIBRATION_ENABLED, settings.vibrationEnabled)
            .putBoolean(KEY_SHOW_PREVIEW, settings.showMessagePreview)
            .putString(KEY_DISCOVERY_NAME, settings.deviceDiscoveryName.trim())
            .putBoolean(KEY_SHOW_ONLINE, settings.showOnlineStatus)
            .putBoolean(KEY_READ_RECEIPTS, settings.readReceiptsEnabled)
            .apply()
    }

    fun resetSettings(): AppSettings {
        val defaults = AppSettings()
        prefs.edit().clear().apply()
        saveSettings(defaults)
        return defaults
    }

    companion object {
        private const val PREFS_NAME = "local_messenger_settings"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_ACCENT = "accent_color"
        private const val KEY_WALLPAPER = "chat_wallpaper"
        private const val KEY_FONT_SCALE = "message_font_scale"
        private const val KEY_CORNERS = "bubble_corner_style"
        private const val KEY_SEND_ON_ENTER = "send_on_enter"
        private const val KEY_COMPACT_CHAT_LIST = "compact_chat_list"
        private const val KEY_AUTO_SAVE_MEDIA = "auto_save_incoming_media"
        private const val KEY_AUTO_DL_DOCS_MB = "auto_dl_docs_mb"
        private const val KEY_COMPRESS_PHOTOS = "compress_photos_before_send"
        private const val KEY_NOTIF_ENABLED = "notifications_enabled"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_VIBRATION_ENABLED = "vibration_enabled"
        private const val KEY_SHOW_PREVIEW = "show_message_preview"
        private const val KEY_DISCOVERY_NAME = "device_discovery_name"
        private const val KEY_SHOW_ONLINE = "show_online_status"
        private const val KEY_READ_RECEIPTS = "read_receipts_enabled"
    }
}
