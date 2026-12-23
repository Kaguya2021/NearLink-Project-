package com.local.messenger.feature.host

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.LocalBackground
import com.local.messenger.core.designsystem.components.LocalPrimaryButton
import com.local.messenger.core.designsystem.components.LocalSecondaryButton
import com.local.messenger.core.designsystem.components.LocalTopBar
import com.local.messenger.core.designsystem.components.PulsingRadarView
import com.local.messenger.core.designsystem.components.StatusPill
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.core.designsystem.theme.LocalSpacing

@Composable
fun HostScreen(
    viewModel: HostViewModel,
    onBackClick: () -> Unit,
    onOpenChatsClick: () -> Unit,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isHosting = uiState.isHosting
    val snap = uiState.snapshot

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage ?: return@LaunchedEffect
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        viewModel.consumeMessage()
    }

    val badgeLabel = when {
        isHosting -> stringResource(R.string.host_badge_active)
        !snap.isWifiAvailable -> stringResource(R.string.network_state_no_wifi)
        else -> stringResource(R.string.host_badge_waiting)
    }

    LocalBackground(
        topGlowColor = LocalColors.BlueAccent.copy(alpha = if (isHosting) 0.24f else 0.14f),
        sideGlowColor = LocalColors.CyanAccent.copy(alpha = 0.08f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = LocalSpacing.ScreenHorizontal),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            LocalTopBar(
                title = stringResource(R.string.host_title),
                backContentDescription = stringResource(R.string.back_cd),
                onBackClick = onBackClick,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                StatusPill(
                    label = badgeLabel,
                    dotColor = when {
                        isHosting -> LocalColors.CyanAccent
                        !snap.isWifiAvailable -> LocalColors.TextMuted
                        else -> LocalColors.BlueSoft
                    },
                )

                Spacer(modifier = Modifier.height(18.dp))

                PulsingRadarView(
                    isActive = isHosting || uiState.isStarting,
                    primaryColor = LocalColors.BlueSoft,
                    secondaryColor = LocalColors.CyanAccent,
                    modifier = Modifier.size(186.dp),
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Название комнаты
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(LocalRadii.Md))
                        .background(LocalColors.SurfaceCard.copy(alpha = 0.85f))
                        .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Md))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.host_room_name_label),
                        color = LocalColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(LocalRadii.Sm))
                            .background(LocalColors.SurfaceInput)
                            .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Sm))
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        BasicTextField(
                            value = uiState.roomName,
                            onValueChange = viewModel::updateRoomName,
                            enabled = !isHosting,
                            singleLine = true,
                            textStyle = TextStyle(color = LocalColors.TextPrimary, fontSize = 15.sp),
                            cursorBrush = SolidColor(LocalColors.CyanAccent),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                AnimatedContent(
                    targetState = isHosting,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "host_status_text",
                ) { active ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(LocalRadii.Lg))
                            .background(LocalColors.SurfaceCard.copy(alpha = 0.78f))
                            .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Lg))
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                    ) {
                        Text(
                            text = stringResource(
                                if (active) R.string.host_active_title else R.string.host_waiting_title,
                            ),
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (active) {
                                stringResource(R.string.host_peers_count, snap.connectedPeerCount)
                            } else {
                                stringResource(R.string.host_waiting_subtitle)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = LocalColors.TextSecondary,
                        )

                        if (active && snap.endpointLabel.isNotBlank()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(LocalRadii.Sm))
                                    .background(LocalColors.SurfaceInput)
                                    .border(1.dp, LocalColors.CyanAccent.copy(alpha = 0.35f), RoundedCornerShape(LocalRadii.Sm))
                                    .clickable {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(ClipData.newPlainText("NearLink IP", snap.endpointLabel))
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.host_ip_copied),
                                            Toast.LENGTH_SHORT,
                                        ).show()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = stringResource(R.string.host_ip_label),
                                        color = LocalColors.TextMuted,
                                        fontSize = 11.sp,
                                    )
                                    Text(
                                        text = snap.endpointLabel,
                                        color = LocalColors.CyanSoft,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.host_copy_ip),
                                    color = LocalColors.BlueSoft,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (isHosting) {
                    LocalPrimaryButton(
                        text = stringResource(R.string.host_open_chats),
                        accentStart = LocalColors.BlueDeep,
                        accentEnd = LocalColors.CyanDeep,
                        onClick = onOpenChatsClick,
                    )
                    LocalSecondaryButton(
                        text = stringResource(R.string.host_stop_action),
                        onClick = viewModel::stopRoom,
                    )
                } else {
                    LocalPrimaryButton(
                        text = stringResource(
                            if (uiState.isStarting) R.string.host_starting else R.string.host_start_action,
                        ),
                        accentStart = LocalColors.BlueDeep,
                        accentEnd = LocalColors.BlueAccent,
                        onClick = viewModel::startRoom,
                    )
                    LocalSecondaryButton(
                        text = stringResource(R.string.open_chats_preview),
                        onClick = onOpenChatsClick,
                    )
                }
            }
        }
    }
}
