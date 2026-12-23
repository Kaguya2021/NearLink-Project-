package com.local.messenger.feature.newchat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.CheckIcon
import com.local.messenger.core.designsystem.components.GroupBadgeIcon
import com.local.messenger.core.designsystem.components.LocalAvatar
import com.local.messenger.core.designsystem.components.LocalPrimaryButton
import com.local.messenger.core.designsystem.components.LocalTopBar
import com.local.messenger.core.designsystem.components.SearchIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.domain.model.User
import com.local.messenger.feature.chats.ChatsViewModel

@Composable
fun NewChatScreen(
    chatsViewModel: ChatsViewModel,
    onBackClick: () -> Unit,
    onOpenChat: (String) -> Unit,
) {
    val uiState by chatsViewModel.uiState.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var isGroupMode by remember { mutableStateOf(false) }
    var groupName by remember { mutableStateOf("") }
    val selectedIds = remember { mutableStateListOf<String>() }

    val filteredUsers = remember(uiState.availableUsers, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) uiState.availableUsers
        else uiState.availableUsers.filter { it.displayName.contains(q, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LocalColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LocalColors.SurfaceTopBar)
                .padding(horizontal = 16.dp),
        ) {
            LocalTopBar(
                title = stringResource(if (isGroupMode) R.string.new_group_mode else R.string.new_chat_title),
                backContentDescription = stringResource(R.string.back_cd),
                onBackClick = {
                    if (isGroupMode) {
                        isGroupMode = false
                        selectedIds.clear()
                        groupName = ""
                    } else {
                        onBackClick()
                    }
                },
            )
        }
        HorizontalDivider(color = LocalColors.Divider)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .height(44.dp)
                .clip(RoundedCornerShape(LocalRadii.Pill))
                .background(LocalColors.SurfaceInput)
                .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Pill))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SearchIcon(tint = LocalColors.TextMuted, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = stringResource(R.string.new_chat_search_hint),
                        color = LocalColors.TextMuted,
                        fontSize = 14.sp,
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = TextStyle(color = LocalColors.TextPrimary, fontSize = 14.5.sp),
                    cursorBrush = SolidColor(LocalColors.CyanAccent),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        if (!isGroupMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(LocalRadii.Md))
                    .background(LocalColors.SurfaceCard)
                    .border(1.dp, LocalColors.BlueAccent.copy(alpha = 0.25f), RoundedCornerShape(LocalRadii.Md))
                    .clickable { isGroupMode = true }
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(LocalColors.BlueAccent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    GroupBadgeIcon(tint = LocalColors.CyanAccent, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.new_group_mode),
                    color = LocalColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        AnimatedVisibility(visible = isGroupMode) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(RoundedCornerShape(LocalRadii.Sm))
                        .background(LocalColors.SurfaceInput)
                        .border(1.dp, LocalColors.CyanAccent.copy(alpha = 0.35f), RoundedCornerShape(LocalRadii.Sm))
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (groupName.isEmpty()) {
                        Text(
                            text = stringResource(R.string.group_name_hint),
                            color = LocalColors.TextMuted,
                            fontSize = 14.sp,
                        )
                    }
                    BasicTextField(
                        value = groupName,
                        onValueChange = { groupName = it },
                        singleLine = true,
                        textStyle = TextStyle(color = LocalColors.TextPrimary, fontSize = 14.5.sp),
                        cursorBrush = SolidColor(LocalColors.CyanAccent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.new_chat_selected_count, selectedIds.size),
                    color = LocalColors.CyanSoft,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(filteredUsers, key = { it.id }) { user ->
                val isSelected = selectedIds.contains(user.id)
                UserPickerRow(
                    user = user,
                    showCheckbox = isGroupMode,
                    isSelected = isSelected,
                    onClick = {
                        if (isGroupMode) {
                            if (isSelected) selectedIds.remove(user.id) else selectedIds.add(user.id)
                        } else {
                            val chatId = chatsViewModel.openOrCreateDirectChat(user)
                            onOpenChat(chatId)
                        }
                    },
                )
            }
        }

        AnimatedVisibility(visible = isGroupMode && selectedIds.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LocalColors.SurfaceBottomBar)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                LocalPrimaryButton(
                    text = stringResource(R.string.create_group_action),
                    accentStart = LocalColors.BlueDeep,
                    accentEnd = LocalColors.CyanDeep,
                    onClick = {
                        val chosen = uiState.availableUsers.filter { selectedIds.contains(it.id) }
                        val chatId = chatsViewModel.createGroupChat(groupName, chosen)
                        if (chatId != null) {
                            onOpenChat(chatId)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun UserPickerRow(
    user: User,
    showCheckbox: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(LocalRadii.Md))
            .background(if (isSelected) LocalColors.SurfaceItemPressed else LocalColors.SurfaceCard)
            .border(
                width = 1.dp,
                color = if (isSelected) LocalColors.CyanAccent.copy(alpha = 0.45f) else LocalColors.HairlineBorder,
                shape = RoundedCornerShape(LocalRadii.Md),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LocalAvatar(
            initials = user.initials,
            colorIndex = user.avatarColorIndex,
            size = 44.dp,
            isOnline = user.isOnline,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = user.displayName,
                color = LocalColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = user.roleLabel,
                color = if (user.isOnline) LocalColors.CyanSoft else LocalColors.TextMuted,
                fontSize = 12.5.sp,
            )
        }
        if (showCheckbox) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) LocalColors.BlueAccent else LocalColors.SurfaceInput)
                    .border(
                        width = 1.5.dp,
                        color = if (isSelected) LocalColors.CyanAccent else LocalColors.TextMuted,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    CheckIcon(tint = LocalColors.TextPrimary, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}
