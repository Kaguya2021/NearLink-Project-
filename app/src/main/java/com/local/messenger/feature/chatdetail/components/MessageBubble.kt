package com.local.messenger.feature.chatdetail.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.messenger.core.designsystem.components.CheckDoubleIcon
import com.local.messenger.core.designsystem.components.CheckSingleIcon
import com.local.messenger.core.designsystem.components.DocumentIcon
import com.local.messenger.core.designsystem.components.LocalAvatar
import com.local.messenger.core.designsystem.components.PlayIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.data.local.LocalMediaStorage
import com.local.messenger.domain.model.Attachment
import com.local.messenger.domain.model.AttachmentType
import com.local.messenger.domain.model.BubbleCornerStyle
import com.local.messenger.domain.model.MessageFontScale
import com.local.messenger.domain.model.Message
import com.local.messenger.domain.model.MessageStatus
import com.local.messenger.domain.model.TransferStatus
import com.local.messenger.feature.media.components.LocalMediaImage
import com.local.messenger.feature.media.components.documentBadgeColor
import com.local.messenger.feature.media.components.documentExtensionLabel

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun MessageBubble(
    message: Message,
    isGroupChat: Boolean,
    showSenderInfo: Boolean,
    isSelected: Boolean,
    onLongPress: () -> Unit,
    onReactionClick: (String) -> Unit,
    onAttachmentClick: (Attachment) -> Unit,
    fontScale: MessageFontScale = MessageFontScale.NORMAL,
    cornerStyle: BubbleCornerStyle = BubbleCornerStyle.CLASSIC,
    modifier: Modifier = Modifier,
) {
    val isOutgoing = message.isFromCurrentUser
    val bigCorner = when (cornerStyle) {
        BubbleCornerStyle.CLASSIC -> 18.dp
        BubbleCornerStyle.ROUNDED -> 24.dp
        BubbleCornerStyle.SHARP -> 8.dp
    }
    val tailCorner = when (cornerStyle) {
        BubbleCornerStyle.CLASSIC -> 6.dp
        BubbleCornerStyle.ROUNDED -> 10.dp
        BubbleCornerStyle.SHARP -> 3.dp
    }
    val bubbleShape = if (isOutgoing) {
        RoundedCornerShape(topStart = bigCorner, topEnd = bigCorner, bottomStart = bigCorner, bottomEnd = tailCorner)
    } else {
        RoundedCornerShape(topStart = bigCorner, topEnd = bigCorner, bottomStart = tailCorner, bottomEnd = bigCorner)
    }

    val senderNameColor = LocalColors.SenderNameColors[
        message.senderAvatarColorIndex.mod(LocalColors.SenderNameColors.size)
    ]

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(if (isSelected) LocalColors.BlueAccent.copy(alpha = 0.14f) else Color.Transparent)
            .padding(horizontal = 12.dp, vertical = 3.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isOutgoing) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Bottom,
        ) {
            if (!isOutgoing && isGroupChat) {
                if (showSenderInfo) {
                    LocalAvatar(
                        initials = message.senderInitials.ifEmpty { message.senderName.take(2) },
                        colorIndex = message.senderAvatarColorIndex,
                        size = 32.dp,
                    )
                } else {
                    Spacer(modifier = Modifier.width(32.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column(
                horizontalAlignment = if (isOutgoing) Alignment.End else Alignment.Start,
                modifier = Modifier.widthIn(max = 296.dp),
            ) {
                val bubbleModifier = if (isOutgoing) {
                    Modifier
                        .clip(bubbleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    LocalColors.OutgoingGradientStart,
                                    LocalColors.OutgoingGradientEnd,
                                ),
                            ),
                        )
                } else {
                    Modifier
                        .clip(bubbleShape)
                        .background(LocalColors.IncomingBubble)
                        .border(1.dp, LocalColors.IncomingBubbleBorder, bubbleShape)
                }

                Column(
                    modifier = bubbleModifier
                        .combinedClickable(
                            onClick = {},
                            onLongClick = onLongPress,
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    if (!isOutgoing && isGroupChat && showSenderInfo) {
                        Text(
                            text = message.senderName,
                            color = senderNameColor,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 3.dp),
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                    }

                    if (message.replyToText != null) {
                        Row(
                            modifier = Modifier
                                .padding(bottom = 6.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = if (isOutgoing) 0.18f else 0.24f))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(2.5.dp)
                                    .height(26.dp)
                                    .clip(RoundedCornerShape(LocalRadii.Pill))
                                    .background(
                                        if (isOutgoing) LocalColors.ReplyStripeOutgoing else LocalColors.ReplyStripeIncoming,
                                    ),
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Column {
                                Text(
                                    text = message.replyToSenderName.orEmpty(),
                                    color = if (isOutgoing) LocalColors.CyanSoft else LocalColors.BlueSoft,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = message.replyToText,
                                    color = LocalColors.TextPrimary.copy(alpha = 0.78f),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    if (message.attachments.isNotEmpty()) {
                        BubbleAttachmentsContent(
                            attachments = message.attachments,
                            isOutgoing = isOutgoing,
                            onAttachmentClick = onAttachmentClick,
                        )
                        if (message.text.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }

                    if (message.text.isNotBlank()) {
                        Text(
                            text = message.text,
                            color = LocalColors.TextPrimary,
                            fontSize = (14.8f * fontScale.scale).sp,
                            lineHeight = (20f * fontScale.scale).sp,
                            modifier = Modifier.padding(horizontal = 3.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(horizontal = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = message.timestampLabel,
                            color = if (isOutgoing) LocalColors.TextOnOutgoingMeta.copy(alpha = 0.85f) else LocalColors.TextMuted,
                            fontSize = 11.sp,
                        )
                        if (isOutgoing) {
                            Spacer(modifier = Modifier.width(4.dp))
                            when (message.status) {
                                MessageStatus.READ -> CheckDoubleIcon(
                                    tint = LocalColors.CyanSoft,
                                    modifier = Modifier.size(14.dp),
                                )
                                MessageStatus.DELIVERED -> CheckDoubleIcon(
                                    tint = LocalColors.TextOnOutgoingMeta.copy(alpha = 0.78f),
                                    modifier = Modifier.size(14.dp),
                                )
                                MessageStatus.SENT, MessageStatus.SENDING -> CheckSingleIcon(
                                    tint = LocalColors.TextOnOutgoingMeta.copy(alpha = 0.78f),
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                        }
                    }
                }

                if (message.reactions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        message.reactions.forEach { (emoji, count) ->
                            val isMine = emoji in message.myReactions
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(LocalRadii.Pill))
                                    .background(
                                        if (isMine) LocalColors.BlueAccent.copy(alpha = 0.30f) else LocalColors.SurfaceCard,
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isMine) LocalColors.CyanAccent.copy(alpha = 0.55f) else LocalColors.HairlineBorder,
                                        shape = RoundedCornerShape(LocalRadii.Pill),
                                    )
                                    .clickable { onReactionClick(emoji) }
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(text = emoji, fontSize = 12.5.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = count.toString(),
                                    color = if (isMine) LocalColors.CyanSoft else LocalColors.TextSecondary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BubbleAttachmentsContent(
    attachments: List<Attachment>,
    isOutgoing: Boolean,
    onAttachmentClick: (Attachment) -> Unit,
) {
    val images = attachments.filter { it.type == AttachmentType.IMAGE }
    val videos = attachments.filter { it.type == AttachmentType.VIDEO }
    val docs = attachments.filter { it.type == AttachmentType.DOCUMENT }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (images.size >= 2) {
            val rows = images.chunked(2)
            rows.forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    pair.forEach { att ->
                        MediaTilePreview(
                            attachment = att,
                            onClick = { onAttachmentClick(att) },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                        )
                    }
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        } else {
            images.forEach { att ->
                MediaTilePreview(
                    attachment = att,
                    onClick = { onAttachmentClick(att) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp),
                )
            }
        }

        videos.forEach { att ->
            MediaTilePreview(
                attachment = att,
                onClick = { onAttachmentClick(att) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp),
            )
        }

        docs.forEach { att ->
            DocumentAttachmentCard(
                attachment = att,
                isOutgoing = isOutgoing,
                onClick = { onAttachmentClick(att) },
            )
        }
    }
}

@Composable
private fun MediaTilePreview(
    attachment: Attachment,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isTransferring = attachment.transferStatus == TransferStatus.TRANSFERRING ||
        attachment.transferStatus == TransferStatus.QUEUED

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        LocalMediaImage(
            attachment = attachment,
            maxDimensionPx = 640,
            modifier = Modifier.matchParentSize(),
        )

        if (attachment.type == AttachmentType.VIDEO && !isTransferring) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.56f))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                PlayIcon(tint = Color.White, modifier = Modifier.size(18.dp))
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(LocalRadii.Pill))
                    .background(Color.Black.copy(alpha = 0.60f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${LocalMediaStorage.formatDuration(attachment.durationMs)} · ${LocalMediaStorage.formatSize(attachment.sizeBytes)}",
                    color = Color.White,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }

        if (isTransferring) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = 0.48f)),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        progress = { (attachment.progressPercent / 100f).coerceIn(0f, 1f) },
                        color = LocalColors.CyanAccent,
                        trackColor = Color.White.copy(alpha = 0.25f),
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(34.dp),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${attachment.progressPercent}%",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun DocumentAttachmentCard(
    attachment: Attachment,
    isOutgoing: Boolean,
    onClick: () -> Unit,
) {
    val badgeColor = documentBadgeColor(attachment.name)
    val ext = documentExtensionLabel(attachment.name)
    val isTransferring = attachment.transferStatus == TransferStatus.TRANSFERRING ||
        attachment.transferStatus == TransferStatus.QUEUED

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = if (isOutgoing) 0.20f else 0.28f))
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(badgeColor.copy(alpha = 0.20f)),
            contentAlignment = Alignment.Center,
        ) {
            if (isTransferring) {
                CircularProgressIndicator(
                    progress = { (attachment.progressPercent / 100f).coerceIn(0f, 1f) },
                    color = LocalColors.CyanAccent,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(22.dp),
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    DocumentIcon(tint = badgeColor, modifier = Modifier.size(18.dp))
                    Text(
                        text = ext,
                        color = badgeColor,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = attachment.name,
                color = LocalColors.TextPrimary,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            val statusSub = when {
                isTransferring -> "${attachment.progressPercent}% · ${LocalMediaStorage.formatSize(attachment.sizeBytes)}"
                attachment.transferStatus == TransferStatus.CANCELLED -> "Отменено · ${LocalMediaStorage.formatSize(attachment.sizeBytes)}"
                attachment.transferStatus == TransferStatus.FAILED -> "Ошибка · ${LocalMediaStorage.formatSize(attachment.sizeBytes)}"
                else -> LocalMediaStorage.formatSize(attachment.sizeBytes)
            }
            Text(
                text = statusSub,
                color = if (isOutgoing) LocalColors.TextOnOutgoingMeta.copy(alpha = 0.85f) else LocalColors.TextSecondary,
                fontSize = 11.5.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun DateDividerPill(
    label: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = LocalColors.TextSecondary,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .clip(RoundedCornerShape(LocalRadii.Pill))
                .background(LocalColors.DatePillBg)
                .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Pill))
                .padding(horizontal = 12.dp, vertical = 4.dp),
        )
    }
}
