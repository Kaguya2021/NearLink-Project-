package com.local.messenger.feature.chats.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.messenger.core.designsystem.components.GroupBadgeIcon
import com.local.messenger.core.designsystem.components.LocalAvatar
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.domain.model.Chat
import com.local.messenger.domain.model.ChatType

@Composable
fun ChatListItem(
    chat: Chat,
    showDivider: Boolean,
    onClick: () -> Unit,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val isGroup = chat.type == ChatType.GROUP
    val isDirectOnline = !isGroup && chat.participants.firstOrNull()?.isOnline == true

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = if (compact) 8.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LocalAvatar(
                initials = chat.avatarInitials,
                colorIndex = chat.avatarColorIndex,
                size = if (compact) 42.dp else 52.dp,
                isOnline = isDirectOnline,
                isGroup = isGroup,
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                    ) {
                        if (isGroup) {
                            GroupBadgeIcon(
                                tint = LocalColors.CyanSoft.copy(alpha = 0.85f),
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                        }
                        Text(
                            text = chat.title,
                            color = LocalColors.TextPrimary,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Text(
                        text = chat.lastMessage.timestampLabel,
                        color = if (chat.unreadCount > 0) LocalColors.CyanSoft else LocalColors.TextMuted,
                        fontSize = 12.sp,
                        fontWeight = if (chat.unreadCount > 0) FontWeight.Medium else FontWeight.Normal,
                    )
                }

                Spacer(modifier = Modifier.height(5.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    val previewText = buildAnnotatedString {
                        if (isGroup && !chat.lastMessage.isFromCurrentUser) {
                            withStyle(
                                SpanStyle(
                                    color = LocalColors.BlueSoft,
                                    fontWeight = FontWeight.Medium,
                                ),
                            ) {
                                append("${chat.lastMessage.senderName}: ")
                            }
                        } else if (chat.lastMessage.isFromCurrentUser) {
                            withStyle(
                                SpanStyle(
                                    color = LocalColors.CyanSoft.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.Medium,
                                ),
                            ) {
                                append("Вы: ")
                            }
                        }
                        append(chat.lastMessage.text)
                    }

                    Text(
                        text = previewText,
                        color = if (chat.unreadCount > 0) {
                            LocalColors.TextPrimary.copy(alpha = 0.82f)
                        } else {
                            LocalColors.TextSecondary
                        },
                        fontSize = 13.8.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                    )

                    if (chat.unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .widthIn(min = 22.dp)
                                .height(22.dp)
                                .clip(RoundedCornerShape(LocalRadii.Pill))
                                .background(LocalColors.UnreadBadgeBg)
                                .padding(horizontal = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (chat.unreadCount > 99) "99+" else chat.unreadCount.toString(),
                                color = LocalColors.TextPrimary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        if (showDivider) {
            HorizontalDivider(
                color = LocalColors.Divider,
                modifier = Modifier.padding(start = if (compact) 72.dp else 82.dp, end = 16.dp),
            )
        }
    }
}
