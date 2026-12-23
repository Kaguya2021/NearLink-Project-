package com.local.messenger.feature.host

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.local.messenger.data.local.LocalProfileStorage
import com.local.messenger.data.local.LocalSettingsStorage
import com.local.messenger.domain.model.NetworkSessionState
import com.local.messenger.domain.model.NetworkSnapshot
import com.local.messenger.domain.repository.LocalNetworkGateway
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HostUiState(
    val roomName: String = "Комната NearLink",
    val snapshot: NetworkSnapshot = NetworkSnapshot(),
    val isStarting: Boolean = false,
    val statusMessage: String? = null,
) {
    val isHosting: Boolean
        get() = snapshot.sessionState == NetworkSessionState.HOSTING
}

class HostViewModel(
    private val networkGateway: LocalNetworkGateway,
    private val profileStorage: LocalProfileStorage,
    private val settingsStorage: LocalSettingsStorage,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HostUiState(
            roomName = buildDefaultRoomName(),
            snapshot = networkGateway.sessionSnapshot.value,
        ),
    )
    val uiState: StateFlow<HostUiState> = _uiState.asStateFlow()

    init {
        networkGateway.refreshLocalNetworkInfo()
        viewModelScope.launch {
            networkGateway.sessionSnapshot.collect { snap ->
                _uiState.update { it.copy(snapshot = snap) }
            }
        }
    }

    private fun buildDefaultRoomName(): String {
        val device = settingsStorage.loadSettings().deviceDiscoveryName.trim()
        val profileName = profileStorage.loadMyProfile().displayName.trim()
        return when {
            device.isNotBlank() -> device
            profileName.isNotBlank() && profileName != "Вы" -> "Комната $profileName"
            else -> "Комната NearLink"
        }
    }

    fun updateRoomName(name: String) {
        _uiState.update { it.copy(roomName = name.take(40)) }
    }

    fun startRoom() {
        if (_uiState.value.isStarting || _uiState.value.isHosting) return
        _uiState.update { it.copy(isStarting = true, statusMessage = null) }
        viewModelScope.launch {
            val profile = profileStorage.loadMyProfile()
            val deviceName = settingsStorage.loadSettings().deviceDiscoveryName
            val result = networkGateway.hostRoom(
                roomName = _uiState.value.roomName,
                myProfile = profile,
                deviceName = deviceName,
            )
            _uiState.update { state ->
                state.copy(
                    isStarting = false,
                    statusMessage = result.fold(
                        onSuccess = { endpoint -> "Комната запущена: $endpoint" },
                        onFailure = { err -> err.message ?: "Не удалось запустить комнату" },
                    ),
                )
            }
        }
    }

    fun stopRoom() {
        networkGateway.leaveOrStop()
        _uiState.update { it.copy(statusMessage = "Комната остановлена") }
    }

    fun consumeMessage() = _uiState.update { it.copy(statusMessage = null) }

    class Factory(
        private val networkGateway: LocalNetworkGateway,
        private val profileStorage: LocalProfileStorage,
        private val settingsStorage: LocalSettingsStorage,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HostViewModel(networkGateway, profileStorage, settingsStorage) as T
        }
    }
}
