package com.local.messenger.feature.main.tabs

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.DocumentIcon
import com.local.messenger.core.designsystem.components.LocalAvatar
import com.local.messenger.core.designsystem.components.PhotoIcon
import com.local.messenger.core.designsystem.components.PulsingRadarView
import com.local.messenger.core.designsystem.components.StatusPill
import com.local.messenger.core.designsystem.components.VideoIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.data.local.LocalMediaStorage
import com.local.messenger.domain.model.Attachment
import com.local.messenger.domain.model.AttachmentType
import com.local.messenger.domain.model.FileTransferItem
import com.local.messenger.domain.model.TransferDirection
import com.local.messenger.domain.model.TransferStatus
import com.local.messenger.feature.chats.ChatsViewModel
import com.local.messenger.feature.media.components.LocalMediaImage
import com.local.messenger.feature.media.components.documentBadgeColor
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferTab(
    chatsViewModel: ChatsViewModel,
    onOpenMediaViewer: (attachmentId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val chatsState by chatsViewModel.uiState.collectAsStateWithLifecycle()
    val transfers by chatsViewModel.transfers.collectAsStateWithLifecycle()

    val context = LocalContext.current.applicationContext
    val mediaStorage = remember(context) { LocalMediaStorage(context) }
    val scope = rememberCoroutineScope()

    val importErrMsg = stringResource(R.string.attachment_import_error)
    val openErrMsg = stringResource(R.string.attachment_open_error)
    val demoNoFileMsg = stringResource(R.string.attachment_demo_no_file)

    var filterIndex by remember { mutableIntStateOf(0) }
    var pendingAttachmentForChatPick by remember { mutableStateOf<Attachment?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val imported = mediaStorage.importUri(
                    uri = uri,
                    forcedType = AttachmentType.IMAGE,
                    senderName = chatsState.myProfile.displayName,
                )
                if (imported != null) pendingAttachmentForChatPick = imported
                else chatsViewModel.showNotice(importErrMsg)
            }
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val imported = mediaStorage.importUri(
                    uri = uri,
                    forcedType = AttachmentType.VIDEO,
                    senderName = chatsState.myProfile.displayName,
                )
                if (imported != null) pendingAttachmentForChatPick = imported
                else chatsViewModel.showNotice(importErrMsg)
            }
        }
    }

    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val imported = mediaStorage.importUri(
                    uri = uri,
                    forcedType = AttachmentType.DOCUMENT,
                    senderName = chatsState.myProfile.displayName,
                )
                if (imported != null) pendingAttachmentForChatPick = imported
                else chatsViewModel.showNotice(importErrMsg)
            }
        }
    }

    val activeCount = transfers.count {
        it.status == TransferStatus.QUEUED || it.status == TransferStatus.TRANSFERRING
    }
    val completedCount = transfers.count { it.status == TransferStatus.COMPLETED }

    val filtered = remember(transfers, filterIndex) {
        when (filterIndex) {
            1 -> transfers.filter { it.status == TransferStatus.QUEUED || it.status == TransferStatus.TRANSFERRING }
            2 -> transfers.filter { it.status == TransferStatus.COMPLETED }
            else -> transfers
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LocalColors.Background)
            .statusBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(LocalColors.SurfaceTopBar)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.transfer_tab_title),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.transfer_counters, activeCount, completedCount),
                        color = LocalColors.TextSecondary,
                        fontSize = 12.5.sp,
                    )
                }

                StatusPill(
                    label = if (activeCount > 0) "ПЕРЕДАЧА" else "ЛОКАЛЬНО",
                    dotColor = if (activeCount > 0) LocalColors.CyanAccent else LocalColors.BlueSoft,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.transfer_demo_hint),
                color = LocalColors.TextMuted,
                fontSize = 11.5.sp,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Быстрые кнопки отправки
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickSendTile(
                    label = stringResource(R.string.transfer_send_photo),
                    accent = LocalColors.BlueSoft,
                    icon = { PhotoIcon(tint = LocalColors.BlueSoft, modifier = Modifier.size(18.dp)) },
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.weight(1f),
                )
                QuickSendTile(
                    label = stringResource(R.string.transfer_send_video),
                    accent = LocalColors.CyanAccent,
                    icon = { VideoIcon(tint = LocalColors.CyanAccent, modifier = Modifier.size(18.dp)) },
                    onClick = {
                        videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                    },
                    modifier = Modifier.weight(1f),
                )
                QuickSendTile(
                    label = stringResource(R.string.transfer_send_doc),
                    accent = Color(0xFF93C5FD),
                    icon = { DocumentIcon(tint = Color(0xFF93C5FD), modifier = Modifier.size(18.dp)) },
                    onClick = { docPicker.launch(arrayOf("*/*")) },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Фильтры
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    stringResource(R.string.transfer_filter_all),
                    stringResource(R.string.transfer_filter_active),
                    stringResource(R.string.transfer_filter_completed),
                ).forEachIndexed { idx, label ->
                    val active = idx == filterIndex
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(LocalRadii.Pill))
                            .background(if (active) LocalColors.BlueAccent.copy(alpha = 0.28f) else LocalColors.SurfaceCard)
                            .border(
                                1.dp,
                                if (active) LocalColors.CyanAccent.copy(alpha = 0.55f) else LocalColors.HairlineBorder,
                                RoundedCornerShape(LocalRadii.Pill),
                            )
                            .clickable { filterIndex = idx }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = label,
                            color = if (active) LocalColors.CyanSoft else LocalColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                if (completedCount > 0) {
                    Text(
                        text = "Очистить",
                        color = LocalColors.TextMuted,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(LocalRadii.Sm))
                            .clickable { chatsViewModel.clearCompletedTransfers() }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                    )
                }
            }
        }
        HorizontalDivider(color = LocalColors.Divider)

        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PulsingRadarView(
                    isActive = false,
                    primaryColor = LocalColors.BlueSoft,
                    secondaryColor = LocalColors.CyanAccent,
                    modifier = Modifier.size(150.dp),
                )
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.transfer_empty_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.transfer_empty_subtitle),
                    color = LocalColors.TextSecondary,
                    fontSize = 13.5.sp,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(filtered, key = { it.id }) { item ->
                    TransferItemCard(
                        item = item,
                        onCancel = { chatsViewModel.cancelTransfer(item.id) },
                        onRetry = { chatsViewModel.retryTransfer(item.id) },
                        onOpen = {
                            if (item.attachment.type == AttachmentType.DOCUMENT) {
                                mediaStorage.openAttachmentExternally(item.attachment).onFailure { err ->
                                    chatsViewModel.showNotice(
                                        if (err.message == "demo_no_file") demoNoFileMsg else openErrMsg,
                                    )
                                }
                            } else {
                                onOpenMediaViewer(item.attachment.id)
                            }
                        },
                    )
                }
            }
        }
    }

    pendingAttachmentForChatPick?.let { att ->
        ModalBottomSheet(
            onDismissRequest = { pendingAttachmentForChatPick = null },
            containerColor = LocalColors.SurfaceElevated,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.transfer_pick_chat_title),
                    color = LocalColors.TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${att.name} · ${LocalMediaStorage.formatSize(att.sizeBytes)}",
                    color = LocalColors.CyanSoft,
                    fontSize = 12.5.sp,
                    modifier = Modifier.padding(bottom = 6.dp),
                )

                chatsState.chats.take(6).forEach { chat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(LocalRadii.Md))
                            .background(LocalColors.SurfaceCard)
                            .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Md))
                            .clickable {
                                chatsViewModel.sendMessage(chat.id, "", null, listOf(att))
                                pendingAttachmentForChatPick = null
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LocalAvatar(
                            initials = chat.avatarInitials,
                            colorIndex = chat.avatarColorIndex,
                            size = 38.dp,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = chat.title,
                            color = LocalColors.TextPrimary,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickSendTile(
    label: String,
    accent: Color,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(LocalRadii.Sm))
            .background(LocalColors.SurfaceCard)
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(LocalRadii.Sm))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = LocalColors.TextPrimary,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun TransferItemCard(
    item: FileTransferItem,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onOpen: () -> Unit,
) {
    val directionLabel = if (item.direction == TransferDirection.OUTGOING) {
        stringResource(R.string.transfer_direction_out)
    } else {
        stringResource(R.string.transfer_direction_in)
    }

    val (statusLabel, statusColor) = when (item.status) {
        TransferStatus.QUEUED -> stringResource(R.string.transfer_status_queued) to LocalColors.BlueSoft
        TransferStatus.TRANSFERRING -> "${stringResource(R.string.transfer_status_transferring)} ${item.progressPercent}%" to LocalColors.CyanAccent
        TransferStatus.COMPLETED -> stringResource(R.string.transfer_status_completed) to Color(0xFF34D399)
        TransferStatus.FAILED -> stringResource(R.string.transfer_status_failed) to LocalColors.Danger
        TransferStatus.CANCELLED -> stringResource(R.string.transfer_status_cancelled) to LocalColors.TextMuted
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(LocalRadii.Md))
            .background(LocalColors.SurfaceCard)
            .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Md))
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (item.attachment.type == AttachmentType.DOCUMENT) {
                val badgeColor = documentBadgeColor(item.attachment.name)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(badgeColor.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    DocumentIcon(tint = badgeColor, modifier = Modifier.size(20.dp))
                }
            } else {
                LocalMediaImage(
                    attachment = item.attachment,
                    maxDimensionPx = 220,
                    showDemoLabel = false,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp)),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.attachment.name,
                    color = LocalColors.TextPrimary,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$directionLabel · ${item.peerName}",
                    color = LocalColors.TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${LocalMediaStorage.formatSize(item.attachment.sizeBytes)} · $statusLabel",
                    color = statusColor,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }

        if (item.status == TransferStatus.TRANSFERRING || item.status == TransferStatus.QUEUED) {
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { (item.progressPercent / 100f).coerceIn(0f, 1f) },
                color = LocalColors.CyanAccent,
                trackColor = LocalColors.SurfaceInput,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(LocalRadii.Pill)),
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when (item.status) {
                TransferStatus.QUEUED, TransferStatus.TRANSFERRING -> {
                    TextButton(onClick = onCancel) {
                        Text(stringResource(R.string.transfer_action_cancel), color = LocalColors.Danger, fontSize = 12.5.sp)
                    }
                }
                TransferStatus.FAILED, TransferStatus.CANCELLED -> {
                    TextButton(onClick = onRetry) {
                        Text(stringResource(R.string.transfer_action_retry), color = LocalColors.CyanSoft, fontSize = 12.5.sp)
                    }
                }
                TransferStatus.COMPLETED -> {
                    TextButton(onClick = onOpen) {
                        Text(stringResource(R.string.transfer_action_open), color = LocalColors.CyanSoft, fontSize = 12.5.sp)
                    }
                }
            }
        }
    }
}
