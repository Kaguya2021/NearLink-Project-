package com.local.messenger.feature.chatdetail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.CopyIcon
import com.local.messenger.core.designsystem.components.DeleteIcon
import com.local.messenger.core.designsystem.components.InfoIcon
import com.local.messenger.core.designsystem.components.ReplyIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.domain.model.Message

private val ReactionOptions = listOf("👍", "❤️", "😂", "🔥", "👏", "😮")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageContextMenu(
    message: Message,
    onDismiss: () -> Unit,
    onReactionSelected: (String) -> Unit,
    onReplyClick: () -> Unit,
    onCopyClick: () -> Unit,
    onInfoClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = LocalColors.SurfaceElevated,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
        ) {
            // Превью выбранного сообщения
            Text(
                text = message.text,
                color = LocalColors.TextSecondary,
                fontSize = 13.5.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(LocalRadii.Sm))
                    .background(LocalColors.SurfaceCard)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Панель быстрых реакций
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(LocalRadii.Pill))
                    .background(LocalColors.SurfaceCard)
                    .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Pill))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                ReactionOptions.forEach { emoji ->
                    val isMine = emoji in message.myReactions
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isMine) LocalColors.BlueAccent.copy(alpha = 0.28f) else Color.Transparent)
                            .clickable { onReactionSelected(emoji) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = emoji, fontSize = 21.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            ContextActionRow(
                label = stringResource(R.string.chat_action_reply),
                tint = LocalColors.TextPrimary,
                icon = { ReplyIcon(tint = LocalColors.CyanSoft, modifier = Modifier.size(19.dp)) },
                onClick = onReplyClick,
            )
            HorizontalDivider(color = LocalColors.Divider)
            ContextActionRow(
                label = stringResource(R.string.chat_action_copy),
                tint = LocalColors.TextPrimary,
                icon = { CopyIcon(tint = LocalColors.TextSecondary, modifier = Modifier.size(19.dp)) },
                onClick = onCopyClick,
            )
            HorizontalDivider(color = LocalColors.Divider)
            ContextActionRow(
                label = stringResource(R.string.chat_action_info),
                tint = LocalColors.TextPrimary,
                icon = { InfoIcon(tint = LocalColors.TextSecondary, modifier = Modifier.size(19.dp)) },
                onClick = onInfoClick,
            )

            if (message.isFromCurrentUser) {
                HorizontalDivider(color = LocalColors.Divider)
                ContextActionRow(
                    label = stringResource(R.string.chat_action_delete),
                    tint = LocalColors.Danger,
                    icon = { DeleteIcon(tint = LocalColors.Danger, modifier = Modifier.size(19.dp)) },
                    onClick = onDeleteClick,
                )
            }
        }
    }
}

@Composable
private fun ContextActionRow(
    label: String,
    tint: Color,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
fun MessageInfoDialog(
    message: Message,
    onDismiss: () -> Unit,
) {
    val statusText = when {
        !message.isFromCurrentUser -> "Получено"
        else -> message.status.name.lowercase().replaceFirstChar { it.uppercase() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LocalColors.SurfaceElevated,
        title = {
            Text(
                text = stringResource(R.string.chat_msg_info_title),
                color = LocalColors.TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoPairRow("Отправитель", message.senderName)
                InfoPairRow("Время", "${message.dateLabel}, ${message.timestampLabel}")
                InfoPairRow("Статус", statusText)
                InfoPairRow("Источник", if (message.isDemo) "Демо-сообщение" else "Локальное состояние")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.chat_msg_info_close),
                    color = LocalColors.CyanAccent,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
    )
}

@Composable
private fun InfoPairRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, color = LocalColors.TextMuted, fontSize = 13.5.sp)
        Text(text = value, color = LocalColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
    }
}
