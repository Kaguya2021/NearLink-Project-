package com.local.messenger.feature.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.messenger.core.designsystem.components.PlusIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.feature.chats.ChatsScreen
import com.local.messenger.feature.chats.ChatsViewModel
import com.local.messenger.feature.main.components.LocalBottomBar
import com.local.messenger.feature.main.tabs.RoomPeersTab
import com.local.messenger.feature.main.tabs.SettingsTab
import com.local.messenger.feature.main.tabs.TransferTab
import com.local.messenger.feature.settings.SettingsViewModel

@Composable
fun MainMessengerScreen(
    chatsViewModel: ChatsViewModel,
    settingsViewModel: SettingsViewModel,
    onOpenChat: (String) -> Unit,
    onOpenNewChat: () -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onOpenMyProfile: () -> Unit,
    onOpenMediaViewerFromTransfer: (attachmentId: String) -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenStorage: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenNetwork: () -> Unit,
    onOpenAbout: () -> Unit,
    onBackToHome: () -> Unit,
) {
    val uiState by chatsViewModel.uiState.collectAsStateWithLifecycle()
    val appSettings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val settingsNotice by settingsViewModel.notice.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableStateOf(MainTab.CHATS) }
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = selectedTab != MainTab.CHATS) {
        selectedTab = MainTab.CHATS
    }

    LaunchedEffect(uiState.statusNotice) {
        val notice = uiState.statusNotice
        if (notice != null) {
            snackbarHostState.showSnackbar(notice)
            chatsViewModel.consumeNotice()
        }
    }

    LaunchedEffect(settingsNotice) {
        val notice = settingsNotice
        if (notice != null) {
            snackbarHostState.showSnackbar(notice)
            settingsViewModel.consumeNotice()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = LocalColors.Background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = LocalColors.SurfaceElevated,
                    contentColor = LocalColors.TextPrimary,
                    shape = RoundedCornerShape(LocalRadii.Sm),
                )
            }
        },
        bottomBar = {
            LocalBottomBar(
                selectedTab = selectedTab,
                unreadChatsCount = uiState.totalUnreadCount,
                onTabSelected = { selectedTab = it },
            )
        },
        floatingActionButton = {
            if (selectedTab == MainTab.CHATS) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .shadow(10.dp, RoundedCornerShape(18.dp), ambientColor = LocalColors.BlueGlow, spotColor = LocalColors.BlueAccent)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(LocalColors.BlueDeep, LocalColors.BlueAccent, LocalColors.CyanDeep),
                            ),
                        )
                        .clickable(onClick = onOpenNewChat),
                    contentAlignment = Alignment.Center,
                ) {
                    PlusIcon(tint = LocalColors.TextPrimary, modifier = Modifier.size(24.dp))
                }
            }
        },
    ) { innerPadding ->
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(160)) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            label = "main_tab_transition",
        ) { tab ->
            when (tab) {
                MainTab.CHATS -> ChatsScreen(
                    uiState = uiState,
                    compactList = appSettings.compactChatList,
                    onOpenSearch = chatsViewModel::openSearch,
                    onCloseSearch = chatsViewModel::closeSearch,
                    onSearchQueryChange = chatsViewModel::updateSearchQuery,
                    onChatClick = { chatId ->
                        chatsViewModel.markChatAsRead(chatId)
                        onOpenChat(chatId)
                    },
                    onNewChatClick = onOpenNewChat,
                    onMarkAllReadClick = chatsViewModel::markAllAsRead,
                    onResetDemoClick = chatsViewModel::resetDemoData,
                    onBackToHomeClick = onBackToHome,
                )
                MainTab.PEERS -> RoomPeersTab(
                    members = uiState.allRoomMembers,
                    myUserId = uiState.myProfile.id,
                    canManage = uiState.isRoomOwner,
                    connectionStatus = uiState.currentRoom.connectionStatus,
                    onUserClick = { user -> onOpenUserProfile(user.id) },
                    onPromoteAdmin = { user -> chatsViewModel.promoteToAdmin(user.id) },
                    onDemoteAdmin = { user -> chatsViewModel.demoteFromAdmin(user.id) },
                    onRemoveMember = { user -> chatsViewModel.removeMemberFromRoom(user.id) },
                )
                MainTab.TRANSFER -> TransferTab(
                    chatsViewModel = chatsViewModel,
                    onOpenMediaViewer = onOpenMediaViewerFromTransfer,
                )
                MainTab.SETTINGS -> SettingsTab(
                    myProfile = uiState.myProfile,
                    onOpenMyProfile = onOpenMyProfile,
                    onOpenAppearance = onOpenAppearance,
                    onOpenStorage = onOpenStorage,
                    onOpenNotifications = onOpenNotifications,
                    onOpenNetwork = onOpenNetwork,
                    onOpenAbout = onOpenAbout,
                    onResetSettings = settingsViewModel::resetToDefaults,
                )
            }
        }
    }
}
