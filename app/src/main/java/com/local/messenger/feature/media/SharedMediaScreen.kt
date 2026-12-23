package com.local.messenger.feature.media

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.DocumentIcon
import com.local.messenger.core.designsystem.components.LocalTopBar
import com.local.messenger.core.designsystem.components.PlayIcon
import com.local.messenger.core.designsystem.components.SearchIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.data.local.LocalMediaStorage
import com.local.messenger.domain.model.AttachmentType
import com.local.messenger.feature.chats.ChatsViewModel
import com.local.messenger.feature.media.components.LocalMediaImage
import com.local.messenger.feature.media.components.documentBadgeColor
import com.local.messenger.feature.media.components.documentExtensionLabel
import kotlinx.coroutines.launch

@Composable
fun SharedMediaScreen(
    scopeType: String,
    scopeId: String,
    chatsViewModel: ChatsViewModel,
    onBackClick: () -> Unit,
    onOpenMediaViewer: (attachmentId: String) -> Unit,
) {
    val chatsState by chatsViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current.applicationContext
    val mediaStorage = remember(context) { LocalMediaStorage(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val openErrorText = stringResource(R.string.attachment_open_error)
    val demoNoFileText = stringResource(R.string.attachment_demo_no_file)

    val allAttachments = remember(chatsState, scopeType, scopeId) {
        when (scopeType) {
            "chat" -> chatsState.attachmentsForChat(scopeId)
            "user" -> chatsState.attachmentsForUser(scopeId)
            else -> chatsState.allAttachments()
        }
    }

    val photos = remember(allAttachments) { allAttachments.filter { it.type == AttachmentType.IMAGE } }
    val videos = remember(allAttachments) { allAttachments.filter { it.type == AttachmentType.VIDEO } }
    val docs = remember(allAttachments) { allAttachments.filter { it.type == AttachmentType.DOCUMENT } }

    var selectedTab by remember { mutableIntStateOf(0) }
    var docQuery by remember { mutableStateOf("") }

    val tabLabels = listOf(
        "${stringResource(R.string.shared_media_tab_photos)} (${photos.size})",
        "${stringResource(R.string.shared_media_tab_videos)} (${videos.size})",
        "${stringResource(R.string.shared_media_tab_docs)} (${docs.size})",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LocalColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LocalColors.SurfaceTopBar)
                    .padding(horizontal = 16.dp),
            ) {
                LocalTopBar(
                    title = stringResource(R.string.shared_media_title),
                    backContentDescription = stringResource(R.string.back_cd),
                    onBackClick = onBackClick,
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    tabLabels.forEachIndexed { index, label ->
                        val active = index == selectedTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(LocalRadii.Pill))
                                .background(
                                    if (active) LocalColors.BlueAccent.copy(alpha = 0.28f) else LocalColors.SurfaceCard,
                                )
                                .border(
                                    1.dp,
                                    if (active) LocalColors.CyanAccent.copy(alpha = 0.55f) else LocalColors.HairlineBorder,
                                    RoundedCornerShape(LocalRadii.Pill),
                                )
                                .clickable { selectedTab = index }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                color = if (active) LocalColors.CyanSoft else LocalColors.TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = LocalColors.Divider)

            when (selectedTab) {
                0 -> {
                    if (photos.isEmpty()) {
                        MediaEmptyState(stringResource(R.string.shared_media_empty_photos))
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(photos, key = { it.id }) { att ->
                                LocalMediaImage(
                                    attachment = att,
                                    maxDimensionPx = 360,
                                    showDemoLabel = false,
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onOpenMediaViewer(att.id) },
                                )
                            }
                        }
                    }
                }

                1 -> {
                    if (videos.isEmpty()) {
                        MediaEmptyState(stringResource(R.string.shared_media_empty_videos))
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(videos, key = { it.id }) { att ->
                                Box(
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onOpenMediaViewer(att.id) },
                                ) {
                                    LocalMediaImage(
                                        attachment = att,
                                        maxDimensionPx = 360,
                                        showDemoLabel = false,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .align(Alignment.Center)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.56f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        PlayIcon(tint = Color.White, modifier = Modifier.size(13.dp))
                                    }
                                    Text(
                                        text = LocalMediaStorage.formatDuration(att.durationMs),
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(5.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color.Black.copy(alpha = 0.60f))
                                            .padding(horizontal = 5.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    val filteredDocs = remember(docs, docQuery) {
                        val q = docQuery.trim()
                        if (q.isEmpty()) docs else docs.filter { it.name.contains(q, ignoreCase = true) }
                    }
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .height(42.dp)
                                .clip(RoundedCornerShape(LocalRadii.Pill))
                                .background(LocalColors.SurfaceInput)
                                .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Pill))
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SearchIcon(tint = LocalColors.TextMuted, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (docQuery.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.shared_media_search_docs),
                                        color = LocalColors.TextMuted,
                                        fontSize = 13.5.sp,
                                    )
                                }
                                BasicTextField(
                                    value = docQuery,
                                    onValueChange = { docQuery = it },
                                    singleLine = true,
                                    textStyle = TextStyle(color = LocalColors.TextPrimary, fontSize = 14.sp),
                                    cursorBrush = SolidColor(LocalColors.CyanAccent),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }

                        if (filteredDocs.isEmpty()) {
                            MediaEmptyState(stringResource(R.string.shared_media_empty_docs))
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(filteredDocs, key = { it.id }) { doc ->
                                    val badgeColor = documentBadgeColor(doc.name)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(LocalRadii.Md))
                                            .background(LocalColors.SurfaceCard)
                                            .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Md))
                                            .clickable {
                                                mediaStorage.openAttachmentExternally(doc).onFailure { err ->
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar(
                                                            if (err.message == "demo_no_file") demoNoFileText else openErrorText,
                                                        )
                                                    }
                                                }
                                            }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(badgeColor.copy(alpha = 0.18f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                DocumentIcon(tint = badgeColor, modifier = Modifier.size(18.dp))
                                                Text(
                                                    text = documentExtensionLabel(doc.name),
                                                    color = badgeColor,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = doc.name,
                                                color = LocalColors.TextPrimary,
                                                fontSize = 14.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "${LocalMediaStorage.formatSize(doc.sizeBytes)} · ${doc.createdAtLabel}",
                                                color = LocalColors.TextSecondary,
                                                fontSize = 12.sp,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp),
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = LocalColors.SurfaceElevated,
                contentColor = LocalColors.TextPrimary,
                shape = RoundedCornerShape(LocalRadii.Sm),
            )
        }
    }
}

@Composable
private fun MediaEmptyState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = message, color = LocalColors.TextMuted, fontSize = 14.5.sp)
    }
}
