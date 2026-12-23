package com.local.messenger.feature.chatdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.ChevronRightIcon
import com.local.messenger.core.designsystem.components.LocalAvatar
import com.local.messenger.core.designsystem.components.LocalTopBar
import com.local.messenger.core.designsystem.components.PhotoIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.domain.model.ChatType
import com.local.messenger.feature.chats.ChatsViewModel

@Composable
fun ChatInfoScreen(
    chatId: String,
    chatsViewModel: ChatsViewModel,
    onBackClick: () -> Unit,
    onOpenSharedMedia: () -> Unit,
) {
    val state by chatsViewModel.uiState.collectAsStateWithLifecycle()
    val chat = state.chatById(chatId)
    val messagesCount = state.messagesFor(chatId).size
    val mediaCount = state.attachmentsForChat(chatId).size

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
                title = stringResource(
                    if (chat?.type == ChatType.GROUP) R.string.chat_info_group_title else R.string.chat_info_title,
                ),
                backContentDescription = stringResource(R.string.back_cd),
                onBackClick = onBackClick,
            )
        }
        HorizontalDivider(color = LocalColors.Divider)

        if (chat == null) {
            return
        }

        val isGroup = chat.type == ChatType.GROUP
        val isOnline = !isGroup && chat.participants.firstOrNull()?.isOnline == true

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "header") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    LocalAvatar(
                        initials = chat.avatarInitials,
                        colorIndex = chat.avatarColorIndex,
                        size = 76.dp,
                        isOnline = isOnline,
                        isGroup = isGroup,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = chat.title,
                        color = LocalColors.TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(
                            if (isGroup) R.string.chat_info_type_group else R.string.chat_info_type_direct,
                        ),
                        color = LocalColors.CyanSoft,
                        fontSize = 13.sp,
                    )
                }
            }

            item(key = "shared_media_entry") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(LocalRadii.Md))
                        .background(LocalColors.SurfaceCard)
                        .border(1.dp, LocalColors.BlueAccent.copy(alpha = 0.25f), RoundedCornerShape(LocalRadii.Md))
                        .clickable(onClick = onOpenSharedMedia)
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PhotoIcon(tint = LocalColors.CyanSoft, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.shared_media_title),
                            color = LocalColors.TextPrimary,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = stringResource(R.string.shared_media_count, mediaCount),
                            color = LocalColors.CyanSoft,
                            fontSize = 12.sp,
                        )
                    }
                    ChevronRightIcon(tint = LocalColors.TextSecondary, modifier = Modifier.size(16.dp))
                }
            }

            item(key = "summary_card") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(LocalRadii.Md))
                        .background(LocalColors.SurfaceCard)
                        .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Md))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.chat_info_messages_count, messagesCount),
                        color = LocalColors.TextPrimary,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    if (chat.isDemoPreview) {
                        Text(
                            text = stringResource(R.string.chat_info_demo_note),
                            color = LocalColors.TextSecondary,
                            fontSize = 13.sp,
                        )
                    }
                }
            }

            item(key = "participants_header") {
                Text(
                    text = "${stringResource(R.string.chat_info_participants).uppercase()} (${chat.participants.size})",
                    color = LocalColors.CyanSoft.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 8.dp),
                )
            }

            items(chat.participants, key = { it.id }) { user ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(LocalRadii.Md))
                        .background(LocalColors.SurfaceCard)
                        .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Md))
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LocalAvatar(
                        initials = user.initials,
                        colorIndex = user.avatarColorIndex,
                        size = 42.dp,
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
                            text = if (user.isOnline) stringResource(R.string.chat_status_online) else user.roleLabel,
                            color = if (user.isOnline) LocalColors.CyanSoft else LocalColors.TextMuted,
                            fontSize = 12.5.sp,
                        )
                    }
                }
            }
        }
    }
}
