package com.local.messenger.domain.model

enum class ThemeMode {
    DARK,
    MIDNIGHT,
    LIGHT,
}

enum class AccentColorOption {
    BLUE_CYAN,
    INDIGO_VIOLET,
    EMERALD_TEAL,
    AMBER_GOLD,
    ROSE_CORAL,
}

enum class ChatWallpaperOption {
    DEFAULT_GRADIENT,
    DEEP_GRID,
    AURORA_BLUE,
    SUBTLE_DOTS,
    SOLID_DARK,
}

enum class MessageFontScale(val scale: Float) {
    COMPACT(0.9f),
    NORMAL(1.0f),
    LARGE(1.15f),
    XLARGE(1.3f),
}

enum class BubbleCornerStyle {
    CLASSIC,
    ROUNDED,
    SHARP,
}

/**
 * Локальные настройки и персонализация приложения LOCAL.
 * Сохраняются на устройстве через SharedPreferences без облачных сервисов.
 */
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentColor: AccentColorOption = AccentColorOption.BLUE_CYAN,
    val chatWallpaper: ChatWallpaperOption = ChatWallpaperOption.DEFAULT_GRADIENT,
    val messageFontScale: MessageFontScale = MessageFontScale.NORMAL,
    val bubbleCornerStyle: BubbleCornerStyle = BubbleCornerStyle.CLASSIC,
    val sendOnEnter: Boolean = false,
    val compactChatList: Boolean = false,
    val autoSaveIncomingMedia: Boolean = false,
    val autoDownloadDocsUnderMb: Int = 10,
    val compressPhotosBeforeSend: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val showMessagePreview: Boolean = true,
    val deviceDiscoveryName: String = "",
    val showOnlineStatus: Boolean = true,
    val readReceiptsEnabled: Boolean = true,
)
