package com.local.messenger.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.local.messenger.data.local.LocalMediaStorage
import com.local.messenger.data.local.LocalSettingsStorage
import com.local.messenger.data.local.StorageUsage
import com.local.messenger.domain.model.AccentColorOption
import com.local.messenger.domain.model.AppSettings
import com.local.messenger.domain.model.BubbleCornerStyle
import com.local.messenger.domain.model.ChatWallpaperOption
import com.local.messenger.domain.model.MessageFontScale
import com.local.messenger.domain.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsStorage: LocalSettingsStorage,
    private val mediaStorage: LocalMediaStorage,
) : ViewModel() {

    private val _settings = MutableStateFlow(settingsStorage.loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _storageUsage = MutableStateFlow(StorageUsage())
    val storageUsage: StateFlow<StorageUsage> = _storageUsage.asStateFlow()

    private val _notice = MutableStateFlow<String?>(null)
    val notice: StateFlow<String?> = _notice.asStateFlow()

    init {
        refreshStorageUsage()
    }

    private fun persist(transform: (AppSettings) -> AppSettings) {
        _settings.update { current ->
            val updated = transform(current)
            settingsStorage.saveSettings(updated)
            updated
        }
    }

    fun setThemeMode(mode: ThemeMode) = persist { it.copy(themeMode = mode) }
    fun setAccentColor(option: AccentColorOption) = persist { it.copy(accentColor = option) }
    fun setChatWallpaper(option: ChatWallpaperOption) = persist { it.copy(chatWallpaper = option) }
    fun setMessageFontScale(scale: MessageFontScale) = persist { it.copy(messageFontScale = scale) }
    fun setBubbleCornerStyle(style: BubbleCornerStyle) = persist { it.copy(bubbleCornerStyle = style) }
    fun setSendOnEnter(enabled: Boolean) = persist { it.copy(sendOnEnter = enabled) }
    fun setCompactChatList(enabled: Boolean) = persist { it.copy(compactChatList = enabled) }
    fun setCompressPhotos(enabled: Boolean) = persist { it.copy(compressPhotosBeforeSend = enabled) }
    fun setAutoSaveIncomingMedia(enabled: Boolean) = persist { it.copy(autoSaveIncomingMedia = enabled) }
    fun setAutoDownloadDocsUnderMb(mb: Int) = persist { it.copy(autoDownloadDocsUnderMb = mb) }
    fun setNotificationsEnabled(enabled: Boolean) = persist { it.copy(notificationsEnabled = enabled) }
    fun setSoundEnabled(enabled: Boolean) = persist { it.copy(soundEnabled = enabled) }
    fun setVibrationEnabled(enabled: Boolean) = persist { it.copy(vibrationEnabled = enabled) }
    fun setShowMessagePreview(enabled: Boolean) = persist { it.copy(showMessagePreview = enabled) }
    fun setShowOnlineStatus(enabled: Boolean) = persist { it.copy(showOnlineStatus = enabled) }
    fun setReadReceiptsEnabled(enabled: Boolean) = persist { it.copy(readReceiptsEnabled = enabled) }

    fun setDeviceDiscoveryName(name: String) {
        persist { it.copy(deviceDiscoveryName = name.trim()) }
        _notice.value = "Имя устройства сохранено"
    }

    fun refreshStorageUsage() {
        viewModelScope.launch {
            _storageUsage.value = mediaStorage.getStorageUsage()
        }
    }

    fun clearThumbCache() {
        viewModelScope.launch {
            val freed = mediaStorage.clearThumbCache()
            _storageUsage.value = mediaStorage.getStorageUsage()
            _notice.value = "Кэш очищен: ${LocalMediaStorage.formatSize(freed)}"
        }
    }

    fun resetToDefaults() {
        _settings.value = settingsStorage.resetSettings()
        _notice.value = "Настройки сброшены по умолчанию"
    }

    fun consumeNotice() {
        _notice.value = null
    }

    class Factory(
        private val settingsStorage: LocalSettingsStorage,
        private val mediaStorage: LocalMediaStorage,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(settingsStorage, mediaStorage) as T
        }
    }
}
