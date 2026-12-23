package com.local.messenger.feature.people

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.local.messenger.data.local.LocalProfileStorage
import com.local.messenger.data.local.LocalSettingsStorage
import com.local.messenger.domain.model.NetworkSessionState
import com.local.messenger.domain.model.RoomEndpoint
import com.local.messenger.domain.repository.LocalNetworkGateway
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PeopleSearchStatus {
    SCANNING,
    FOUND,
    EMPTY,
}

data class PeopleUiState(
    val status: PeopleSearchStatus = PeopleSearchStatus.SCANNING,
    val rooms: List<RoomEndpoint> = emptyList(),
    val connectingRoomId: String? = null,
    val isConnected: Boolean = false,
    val errorMessage: String? = null,
    val showIpDialog: Boolean = false,
)

class PeopleViewModel(
    private val networkGateway: LocalNetworkGateway,
    private val profileStorage: LocalProfileStorage,
    private val settingsStorage: LocalSettingsStorage,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PeopleUiState())
    val uiState: StateFlow<PeopleUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            networkGateway.observeNearbyRooms().collect { foundRooms ->
                _uiState.update { state ->
                    state.copy(
                        rooms = foundRooms,
                        status = when {
                            foundRooms.isNotEmpty() -> PeopleSearchStatus.FOUND
                            state.status == PeopleSearchStatus.SCANNING -> PeopleSearchStatus.SCANNING
                            else -> PeopleSearchStatus.EMPTY
                        },
                    )
                }
            }
        }
        viewModelScope.launch {
            networkGateway.sessionSnapshot.collect { snap ->
                _uiState.update { state ->
                    state.copy(
                        isConnected = snap.sessionState == NetworkSessionState.CONNECTED,
                    )
                }
            }
        }
        startSearch()
    }

    fun startSearch() {
        _uiState.update { it.copy(status = PeopleSearchStatus.SCANNING, errorMessage = null) }
        viewModelScope.launch {
            networkGateway.startDiscovery()
        }
    }

    fun stopSearch() {
        viewModelScope.launch {
            networkGateway.stopDiscovery()
            _uiState.update {
                it.copy(
                    status = if (it.rooms.isNotEmpty()) PeopleSearchStatus.FOUND else PeopleSearchStatus.EMPTY,
                )
            }
        }
    }

    fun openIpDialog() = _uiState.update { it.copy(showIpDialog = true, errorMessage = null) }
    fun closeIpDialog() = _uiState.update { it.copy(showIpDialog = false) }

    fun connectToRoom(endpoint: RoomEndpoint, onConnected: () -> Unit) {
        if (_uiState.value.connectingRoomId != null) return
        _uiState.update { it.copy(connectingRoomId = endpoint.id, errorMessage = null) }
        viewModelScope.launch {
            val profile = profileStorage.loadMyProfile()
            val deviceName = settingsStorage.loadSettings().deviceDiscoveryName
            val result = networkGateway.connectToRoom(endpoint, profile, deviceName)
            _uiState.update { state ->
                state.copy(
                    connectingRoomId = null,
                    errorMessage = result.exceptionOrNull()?.message,
                )
            }
            if (result.isSuccess) {
                onConnected()
            }
        }
    }

    fun connectByIp(ip: String, portStr: String, onConnected: () -> Unit) {
        val port = portStr.trim().toIntOrNull()
        if (ip.trim().isBlank() || port == null || port !in 1..65535) {
            _uiState.update { it.copy(errorMessage = "Укажите корректный IP-адрес и порт (1–65535)") }
            return
        }
        _uiState.update { it.copy(showIpDialog = false, connectingRoomId = "manual", errorMessage = null) }
        viewModelScope.launch {
            val profile = profileStorage.loadMyProfile()
            val deviceName = settingsStorage.loadSettings().deviceDiscoveryName
            val result = networkGateway.connectByIp(ip.trim(), port, profile, deviceName)
            _uiState.update { state ->
                state.copy(
                    connectingRoomId = null,
                    errorMessage = result.exceptionOrNull()?.message,
                )
            }
            if (result.isSuccess) {
                onConnected()
            }
        }
    }

    fun consumeError() = _uiState.update { it.copy(errorMessage = null) }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch {
            networkGateway.stopDiscovery()
        }
    }

    class Factory(
        private val networkGateway: LocalNetworkGateway,
        private val profileStorage: LocalProfileStorage,
        private val settingsStorage: LocalSettingsStorage,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PeopleViewModel(networkGateway, profileStorage, settingsStorage) as T
        }
    }
}
