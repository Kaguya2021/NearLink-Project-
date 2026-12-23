package com.local.messenger.feature.chatdetail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.ArrowBackIcon
import com.local.messenger.core.designsystem.components.InfoIcon
import com.local.messenger.core.designsystem.components.LocalAvatar
import com.local.messenger.core.designsystem.components.MoreVerticalIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.domain.model.Chat
import com.local.messenger.domain.model.ChatType

@Composable
fun ChatTopBar(
    chat: Chat,
    onBackClick: () -> Unit,
    onInfoClick: () -> Unit,
    onScrollToBottomClick: () -> Unit,
    onClearHistoryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val isGroup = chat.type == ChatType.GROUP
    val isOnline = !isGroup && chat.participants.firstOrNull()?.isOnline == true

    val statusText = when {
        isGroup -> stringResource(R.string.chat_members_count, chat.participants.size)
        isOnline -> stringResource(R.string.chat_status_online)
        else -> stringResource(R.string.chat_status_offline)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(LocalColors.SurfaceTopBar)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconTouchTarget(onClick = onBackClick) {
                ArrowBackIcon(tint = LocalColors.TextPrimary, modifier = Modifier.size(20.dp))
            }

            Spacer(modifier = Modifier.width(4.dp))

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(LocalRadii.Sm))
                    .clickable(onClick = onInfoClick)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LocalAvatar(
                    initials = chat.avatarInitials,
                    colorIndex = chat.avatarColorIndex,
                    size = 40.dp,
                    isOnline = isOnline,
                    isGroup = isGroup,
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chat.title,
                        color = LocalColors.TextPrimary,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = statusText,
                        color = if (isOnline) LocalColors.CyanSoft else LocalColors.TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                    )
                }
            }

            IconTouchTarget(onClick = onInfoClick) {
                InfoIcon(tint = LocalColors.TextSecondary, modifier = Modifier.size(20.dp))
            }

            Box {
                IconTouchTarget(onClick = { menuExpanded = true }) {
                    MoreVerticalIcon(tint = LocalColors.TextPrimary, modifier = Modifier.size(20.dp))
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier
                        .background(LocalColors.SurfaceElevated)
                        .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Sm)),
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.chat_menu_info), color = LocalColors.TextPrimary) },
                        onClick = {
                            menuExpanded = false
                            onInfoClick()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.chat_menu_scroll_bottom), color = LocalColors.TextPrimary) },
                        onClick = {
                            menuExpanded = false
                            onScrollToBottomClick()
                        },
                    )
                    HorizontalDivider(color = LocalColors.Divider)
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.chat_menu_clear), color = LocalColors.Danger) },
                        onClick = {
                            menuExpanded = false
                            onClearHistoryClick()
                        },
                    )
                }
            }
        }
        HorizontalDivider(color = LocalColors.Divider)
    }
}

@Composable
private fun IconTouchTarget(
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
