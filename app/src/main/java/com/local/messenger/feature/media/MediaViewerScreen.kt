package com.local.messenger.feature.media

import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.CloseIcon
import com.local.messenger.core.designsystem.components.DownloadIcon
import com.local.messenger.core.designsystem.components.PauseIcon
import com.local.messenger.core.designsystem.components.PlayIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.data.local.LocalMediaStorage
import com.local.messenger.domain.model.Attachment
import com.local.messenger.domain.model.AttachmentType
import com.local.messenger.feature.chats.ChatsViewModel
import com.local.messenger.feature.media.components.LocalMediaImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MediaViewerScreen(
    scopeType: String,
    scopeId: String,
    initialAttachmentId: String,
    chatsViewModel: ChatsViewModel,
    onBackClick: () -> Unit,
) {
    val chatsState by chatsViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current.applicationContext
    val mediaStorage = remember(context) { LocalMediaStorage(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val savedMsg = stringResource(R.string.attachment_saved_success)
    val saveErrMsg = stringResource(R.string.attachment_save_error)
    val demoNoFileMsg = stringResource(R.string.attachment_demo_no_file)

    val allMedia = remember(chatsState, scopeType, scopeId) {
        val raw = when (scopeType) {
            "chat" -> chatsState.attachmentsForChat(scopeId)
            "user" -> chatsState.attachmentsForUser(scopeId)
            else -> chatsState.allAttachments()
        }
        raw.filter { it.type == AttachmentType.IMAGE || it.type == AttachmentType.VIDEO }
    }

    val initialIndex = remember(allMedia, initialAttachmentId) {
        allMedia.indexOfFirst { it.id == initialAttachmentId }.coerceAtLeast(0)
    }

    if (allMedia.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = stringResource(R.string.profile_media_empty), color = LocalColors.TextSecondary)
        }
        return
    }

    val pagerState = rememberPagerState(initialPage = initialIndex) { allMedia.size }
    val currentItem = allMedia[pagerState.currentPage]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF04070E)),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            val attachment = allMedia[page]
            if (attachment.type == AttachmentType.IMAGE) {
                ZoomableImagePage(attachment = attachment)
            } else {
                VideoPlayerPage(attachment = attachment)
            }
        }

        // Верхняя панель
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.58f))
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .clickable(onClick = onBackClick),
                contentAlignment = Alignment.Center,
            ) {
                CloseIcon(tint = Color.White, modifier = Modifier.size(18.dp))
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = currentItem.senderName.ifBlank { currentItem.name },
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${currentItem.createdAtLabel} · ${LocalMediaStorage.formatSize(currentItem.sizeBytes)}",
                    color = LocalColors.TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .clickable {
                        scope.launch {
                            val result = mediaStorage.exportMediaToGallery(currentItem)
                            val text = result.fold(
                                onSuccess = { savedMsg },
                                onFailure = { err ->
                                    if (err.message == "demo_no_file") demoNoFileMsg else saveErrMsg
                                },
                            )
                            snackbarHostState.showSnackbar(text)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                DownloadIcon(tint = LocalColors.CyanAccent, modifier = Modifier.size(19.dp))
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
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
private fun ZoomableImagePage(attachment: Attachment) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        if (scale > 1.05f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = 2.4f
                        }
                    },
                )
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val newScale = (scale * zoom).coerceIn(1f, 4f)
                    scale = newScale
                    offset = if (newScale > 1f) offset + pan else Offset.Zero
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        LocalMediaImage(
            attachment = attachment,
            maxDimensionPx = 1600,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y,
                ),
        )
    }
}

@Composable
private fun VideoPlayerPage(attachment: Attachment) {
    if (attachment.isDemo || attachment.uriString.isBlank()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LocalMediaImage(
                    attachment = attachment,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp)),
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.media_viewer_video_error),
                    color = LocalColors.TextSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
        return
    }

    var isPlaying by remember { mutableStateOf(false) }
    var hasError by remember { mutableStateOf(false) }
    var durationMs by remember { mutableIntStateOf(1) }
    var positionMs by remember { mutableIntStateOf(0) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

    LaunchedEffect(isPlaying, videoViewRef) {
        while (isPlaying && videoViewRef != null) {
            val view = videoViewRef
            if (view != null) {
                positionMs = runCatching { view.currentPosition }.getOrDefault(0)
            }
            delay(250L)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { videoViewRef?.stopPlayback() }
        }
    }

    if (hasError) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.media_viewer_video_error),
                color = LocalColors.TextSecondary,
                textAlign = TextAlign.Center,
            )
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    videoViewRef = this
                    setVideoURI(Uri.parse(attachment.uriString))
                    setOnPreparedListener { mp ->
                        durationMs = mp.duration.coerceAtLeast(1)
                        start()
                        isPlaying = true
                    }
                    setOnCompletionListener {
                        isPlaying = false
                        positionMs = durationMs
                    }
                    setOnErrorListener { _, _, _ ->
                        hasError = true
                        true
                    }
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.62f))
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(LocalColors.BlueAccent.copy(alpha = 0.35f))
                    .border(1.dp, LocalColors.CyanAccent.copy(alpha = 0.55f), CircleShape)
                    .clickable {
                        val view = videoViewRef ?: return@clickable
                        if (isPlaying) {
                            view.pause()
                            isPlaying = false
                        } else {
                            view.start()
                            isPlaying = true
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (isPlaying) PauseIcon(tint = Color.White, modifier = Modifier.size(16.dp))
                else PlayIcon(tint = Color.White, modifier = Modifier.size(18.dp))
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = LocalMediaStorage.formatDuration(positionMs.toLong()),
                color = Color.White,
                fontSize = 12.sp,
            )

            Slider(
                value = positionMs.toFloat().coerceIn(0f, durationMs.toFloat()),
                onValueChange = { newValue ->
                    positionMs = newValue.toInt()
                    videoViewRef?.seekTo(positionMs)
                },
                valueRange = 0f..durationMs.toFloat().coerceAtLeast(1f),
                colors = SliderDefaults.colors(
                    thumbColor = LocalColors.CyanAccent,
                    activeTrackColor = LocalColors.CyanAccent,
                    inactiveTrackColor = Color.White.copy(alpha = 0.25f),
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
            )

            Text(
                text = LocalMediaStorage.formatDuration(durationMs.toLong()),
                color = LocalColors.TextSecondary,
                fontSize = 12.sp,
            )
        }
    }
}
