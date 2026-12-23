package com.local.messenger.feature.settings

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.LocalPrimaryButton
import com.local.messenger.core.designsystem.components.LocalSecondaryButton
import com.local.messenger.core.designsystem.components.LocalTopBar
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.domain.model.NetworkSessionState
import com.local.messenger.domain.model.NetworkSnapshot

@Composable
fun NetworkSettingsScreen(
    settingsViewModel: SettingsViewModel,
    networkSnapshot: NetworkSnapshot,
    profileDisplayName: String,
    onBackClick: () -> Unit,
    onReturnHomeClick: () -> Unit,
    onDisconnectClick: () -> Unit = {},
) {
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    var nameDraft by remember(settings.deviceDiscoveryName) { mutableStateOf(settings.deviceDiscoveryName) }

    val statusText = when {
        networkSnapshot.sessionState == NetworkSessionState.HOSTING ->
            stringResource(R.string.network_state_hosting)
        networkSnapshot.sessionState == NetworkSessionState.CONNECTED ->
            stringResource(R.string.network_state_connected)
        !networkSnapshot.isWifiAvailable ->
            stringResource(R.string.network_state_no_wifi)
        else ->
            stringResource(R.string.network_state_demo)
    }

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
                title = stringResource(R.string.network_title),
                backContentDescription = stringResource(R.string.back_cd),
                onBackClick = onBackClick,
            )
        }
        HorizontalDivider(color = LocalColors.Divider)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(LocalRadii.Md))
                    .background(LocalColors.SurfaceCard)
                    .border(1.dp, LocalColors.BlueAccent.copy(alpha = 0.25f), RoundedCornerShape(LocalRadii.Md))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = statusText,
                    color = LocalColors.CyanSoft,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                NetworkInfoRow(
                    label = stringResource(R.string.network_local_ip_label),
                    value = networkSnapshot.localIp.ifBlank { "—" },
                )
                if (networkSnapshot.endpointLabel.isNotBlank()) {
                    NetworkInfoRow(
                        label = stringResource(R.string.network_endpoint_label),
                        value = networkSnapshot.endpointLabel,
                    )
                }
                NetworkInfoRow(
                    label = stringResource(R.string.network_peers_label),
                    value = networkSnapshot.connectedPeerCount.toString(),
                )
                Text(
                    text = stringResource(R.string.network_status_body_part7),
                    color = LocalColors.TextMuted,
                    fontSize = 12.5.sp,
                )
            }

            SettingSectionBlock(stringResource(R.string.network_device_name)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(LocalRadii.Sm))
                        .background(LocalColors.SurfaceInput)
                        .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Sm))
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (nameDraft.isEmpty()) {
                        Text(
                            text = profileDisplayName.ifBlank { stringResource(R.string.network_device_name_hint) },
                            color = LocalColors.TextMuted,
                            fontSize = 14.5.sp,
                        )
                    }
                    BasicTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        singleLine = true,
                        textStyle = TextStyle(color = LocalColors.TextPrimary, fontSize = 15.sp),
                        cursorBrush = SolidColor(LocalColors.CyanAccent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Text(
                    text = stringResource(R.string.network_device_name_hint),
                    color = LocalColors.TextMuted,
                    fontSize = 12.sp,
                )
            }

            LocalPrimaryButton(
                text = stringResource(R.string.network_save_name),
                accentStart = LocalColors.BlueDeep,
                accentEnd = LocalColors.CyanDeep,
                onClick = { settingsViewModel.setDeviceDiscoveryName(nameDraft) },
            )

            if (networkSnapshot.isRealSession) {
                LocalSecondaryButton(
                    text = stringResource(R.string.network_disconnect_action),
                    onClick = onDisconnectClick,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            LocalSecondaryButton(
                text = stringResource(R.string.network_go_connect),
                onClick = onReturnHomeClick,
            )
        }
    }
}

@Composable
private fun NetworkInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, color = LocalColors.TextSecondary, fontSize = 13.sp)
        Text(text = value, color = LocalColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
