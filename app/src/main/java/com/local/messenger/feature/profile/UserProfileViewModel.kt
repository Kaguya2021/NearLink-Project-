package com.local.messenger.feature.profile

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MyProfileEditorState(
    val displayName: String = "",
    val nickname: String = "",
    val avatarUri: String? = null,
    val initialized: Boolean = false,
)

class UserProfileViewModel : ViewModel() {
    private val _editorState = MutableStateFlow(MyProfileEditorState())
    val editorState: StateFlow<MyProfileEditorState> = _editorState.asStateFlow()

    fun initIfNeeded(name: String, nickname: String, avatarUri: String?) {
        if (!_editorState.value.initialized) {
            _editorState.value = MyProfileEditorState(
                displayName = name,
                nickname = nickname,
                avatarUri = avatarUri,
                initialized = true,
            )
        }
    }

    fun onNameChange(value: String) = _editorState.update { it.copy(displayName = value) }
    fun onNicknameChange(value: String) = _editorState.update { it.copy(nickname = value) }
    fun onAvatarSelected(uri: String?) = _editorState.update { it.copy(avatarUri = uri) }
    fun onRemoveAvatar() = _editorState.update { it.copy(avatarUri = null) }
}
