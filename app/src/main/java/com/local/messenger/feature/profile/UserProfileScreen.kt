package com.local.messenger.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.LocalAvatar
import com.local.messenger.core.designsystem.components.LocalPrimaryButton
import com.local.messenger.core.designsystem.components.LocalSecondaryButton
import com.local.messenger.core.designsystem.components.LocalTopBar
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.domain.model.RoomRole
import com.local.messenger.feature.chats.ChatsViewModel

@Composable
fun UserProfileScreen(
    userId: String,
    chatsViewModel: ChatsViewModel,
    onBackClick: () -> Unit,
    onMessageClick: (String) -> Unit,
    onOpenSharedMedia: () -> Unit,
) {
    val state by chatsViewModel.uiState.collectAsStateWithLifecycle()
    val user = state.userById(userId)
    var showRemoveConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LocalColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(LocalColors.SurfaceTopBar)
                .padding(horizontal = 16.dp),
        ) {
            LocalTopBar(
                title = stringResource(R.string.profile_title),
                backContentDescription = stringResource(R.string.back_cd),
                onBackClick = onBackClick,
            )
        }
        HorizontalDivider(color = LocalColors.Divider)

        if (user == null) {
            return
        }

        val isMe = user.id == state.myProfile.id
        val canManage = state.isRoomOwner && !isMe && user.role != RoomRole.OWNER

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LocalAvatar(
                initials = user.initials,
                colorIndex = user.avatarColorIndex,
                size = 92.dp,
                isOnline = user.isOnline,
                avatarUri = user.avatarUri,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = user.displayName,
                color = LocalColors.TextPrimary,
                fontSize = 21.sp,
                fontWeight = FontWeight.SemiBold,
            )

            if (user.nickname.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = user.nickname,
                    color = LocalColors.CyanSoft,
                    fontSize = 14.sp,
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(LocalRadii.Md))
                    .background(LocalColors.SurfaceCard)
                    .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Md))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ProfileInfoRow(stringResource(R.string.profile_local_id), user.localId.ifBlank { "—" })
                HorizontalDivider(color = LocalColors.Divider)
                ProfileInfoRow(
                    stringResource(R.string.profile_connection_status),
                    if (user.isOnline) stringResource(R.string.chat_status_online) else stringResource(R.string.chat_status_offline),
                )
                HorizontalDivider(color = LocalColors.Divider)
                ProfileInfoRow(stringResource(R.string.profile_room_info), state.currentRoom.name)
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (!isMe) {
                LocalPrimaryButton(
                    text = stringResource(R.string.profile_write_action),
                    accentStart = LocalColors.BlueDeep,
                    accentEnd = LocalColors.CyanDeep,
                    onClick = {
                        val chatId = chatsViewModel.openOrCreateDirectChat(user)
                        onMessageClick(chatId)
                    },
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            LocalSecondaryButton(
                text = stringResource(R.string.profile_media_action),
                onClick = onOpenSharedMedia,
            )

            if (canManage) {
                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = stringResource(R.string.room_management_title).uppercase(),
                    color = LocalColors.CyanSoft.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(start = 4.dp, bottom = 10.dp),
                )

                LocalSecondaryButton(
                    text = stringResource(
                        if (user.role == RoomRole.ADMIN) R.string.member_action_remove_admin
                        else R.string.member_action_make_admin,
                    ),
                    onClick = {
                        if (user.role == RoomRole.ADMIN) chatsViewModel.demoteFromAdmin(user.id)
                        else chatsViewModel.promoteToAdmin(user.id)
                    },
                )
                Spacer(modifier = Modifier.height(10.dp))
                TextButton(onClick = { showRemoveConfirm = true }) {
                    Text(
                        text = stringResource(R.string.member_action_remove),
                        color = LocalColors.Danger,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }

    if (showRemoveConfirm && user != null) {
        AlertDialog(
            onDismissRequest = { showRemoveConfirm = false },
            containerColor = LocalColors.SurfaceElevated,
            title = { Text(stringResource(R.string.member_remove_confirm_title), color = LocalColors.TextPrimary) },
            text = { Text(stringResource(R.string.member_remove_confirm_body, user.displayName), color = LocalColors.TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        chatsViewModel.removeMemberFromRoom(user.id)
                        showRemoveConfirm = false
                        onBackClick()
                    },
                ) {
                    Text(stringResource(R.string.confirm_action), color = LocalColors.Danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveConfirm = false }) {
                    Text(stringResource(R.string.cancel_action), color = LocalColors.TextSecondary)
                }
            },
        )
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, color = LocalColors.TextMuted, fontSize = 13.5.sp)
        Text(text = value, color = LocalColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
    }
}
