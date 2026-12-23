package com.local.messenger.feature.people

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.local.messenger.data.network.NetworkProtocol
import com.local.messenger.domain.model.RoomEndpoint

@Composable
fun PeopleScreen(
    viewModel: PeopleViewModel,
    onBackClick: () -> Unit,
    onOpenChatsClick: () -> Unit,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isScanning = uiState.status == PeopleSearchStatus.SCANNING

    LaunchedEffect(uiState.errorMessage) {
        val err = uiState.errorMessage ?: return@LaunchedEffect
        Toast.makeText(context, err, Toast.LENGTH_LONG).show()
        viewModel.consumeError()
    }

    if (uiState.showIpDialog) {
        ManualIpConnectDialog(
            onDismiss = viewModel::closeIpDialog,
            onConnect = { ip, port -> viewModel.connectByIp(ip, port, onOpenChatsClick) },
        )
    }

    LocalBackground(
        topGlowColor = LocalColors.CyanAccent.copy(alpha = if (isScanning) 0.18f else 0.10f),
        sideGlowColor = LocalColors.BlueAccent.copy(alpha = 0.10f),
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
                title = stringResource(R.string.people_title),
                backContentDescription = stringResource(R.string.back_cd),
                onBackClick = onBackClick,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                StatusPill(
                    label = when {
                        uiState.rooms.isNotEmpty() -> stringResource(R.string.people_found_badge, uiState.rooms.size)
                        isScanning -> "ПОИСК В СЕТИ"
                        else -> "НЕ НАЙДЕНО"
                    },
                    dotColor = when {
                        uiState.rooms.isNotEmpty() || isScanning -> LocalColors.CyanAccent
                        else -> LocalColors.TextMuted
                    },
                )

                Spacer(modifier = Modifier.height(18.dp))

                if (uiState.rooms.isEmpty()) {
                    PulsingRadarView(
                        isActive = isScanning,
                        primaryColor = LocalColors.CyanAccent,
                        secondaryColor = LocalColors.BlueSoft,
                        modifier = Modifier.size(180.dp),
                    )
                    Spacer(modifier = Modifier.height(18.dp))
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
                                if (isScanning) R.string.people_scanning_title else R.string.people_empty_title,
                            ),
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(
                                if (isScanning) R.string.people_scanning_subtitle else R.string.people_empty_subtitle,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        uiState.rooms.forEach { room ->
                            DiscoveredRoomCard(
                                room = room,
                                isConnecting = uiState.connectingRoomId == room.id,
                                onConnectClick = { viewModel.connectToRoom(room, onOpenChatsClick) },
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LocalPrimaryButton(
                    text = stringResource(R.string.people_connect_by_ip),
                    accentStart = LocalColors.CyanDeep,
                    accentEnd = LocalColors.BlueAccent,
                    onClick = viewModel::openIpDialog,
                )
                if (isScanning) {
                    LocalSecondaryButton(
                        text = stringResource(R.string.people_stop_action),
                        onClick = viewModel::stopSearch,
                    )
                } else {
                    LocalSecondaryButton(
                        text = stringResource(R.string.people_retry_action),
                        onClick = viewModel::startSearch,
                    )
                }
                LocalSecondaryButton(
                    text = stringResource(R.string.people_open_demo),
                    onClick = onOpenChatsClick,
                )
            }
        }
    }
}

@Composable
private fun DiscoveredRoomCard(
    room: RoomEndpoint,
    isConnecting: Boolean,
    onConnectClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(LocalRadii.Md))
            .background(LocalColors.SurfaceCard)
            .border(1.dp, LocalColors.CyanAccent.copy(alpha = 0.25f), RoundedCornerShape(LocalRadii.Md))
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = room.displayName,
                color = LocalColors.TextPrimary,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "${room.host}:${room.port} · ${stringResource(R.string.host_peers_count, room.participantCount)}",
                color = LocalColors.TextSecondary,
                fontSize = 12.5.sp,
            )
        }
        Spacer(modifier = Modifier.size(10.dp))
        if (isConnecting) {
            CircularProgressIndicator(
                color = LocalColors.CyanAccent,
                strokeWidth = 2.dp,
                modifier = Modifier.size(26.dp),
            )
        } else {
            TextButton(onClick = onConnectClick) {
                Text(
                    text = stringResource(R.string.people_connect_action),
                    color = LocalColors.CyanSoft,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun ManualIpConnectDialog(
    onDismiss: () -> Unit,
    onConnect: (ip: String, port: String) -> Unit,
) {
    var ip by remember { mutableStateOf("192.168.") }
    var port by remember { mutableStateOf(NetworkProtocol.DEFAULT_TCP_PORT.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LocalColors.SurfaceElevated,
        title = {
            Text(
                text = stringResource(R.string.people_connect_by_ip),
                color = LocalColors.TextPrimary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.people_ip_dialog_hint),
                    color = LocalColors.TextSecondary,
                    fontSize = 13.sp,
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
                        value = ip,
                        onValueChange = { ip = it },
                        singleLine = true,
                        textStyle = TextStyle(color = LocalColors.TextPrimary, fontSize = 15.sp),
                        cursorBrush = SolidColor(LocalColors.CyanAccent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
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
                        value = port,
                        onValueChange = { port = it.filter { ch -> ch.isDigit() } },
                        singleLine = true,
                        textStyle = TextStyle(color = LocalColors.TextPrimary, fontSize = 15.sp),
                        cursorBrush = SolidColor(LocalColors.CyanAccent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConnect(ip, port) }) {
                Text(
                    text = stringResource(R.string.people_connect_action),
                    color = LocalColors.CyanSoft,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.cancel_action),
                    color = LocalColors.TextSecondary,
                )
            }
        },
    )
}
