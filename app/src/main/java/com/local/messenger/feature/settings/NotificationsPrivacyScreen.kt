package com.local.messenger.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.LocalTopBar
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii

@Composable
fun NotificationsPrivacyScreen(
    settingsViewModel: SettingsViewModel,
    onBackClick: () -> Unit,
) {
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()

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
                title = stringResource(R.string.notif_privacy_title),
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
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            SettingSectionBlock(stringResource(R.string.notif_section_title)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(LocalRadii.Md))
                        .background(LocalColors.SurfaceCard)
                        .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Md))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    SettingsSwitchRow(
                        title = stringResource(R.string.notif_enabled),
                        checked = settings.notificationsEnabled,
                        onCheckedChange = settingsViewModel::setNotificationsEnabled,
                    )
                    HorizontalDivider(color = LocalColors.Divider)
                    SettingsSwitchRow(
                        title = stringResource(R.string.notif_sound),
                        checked = settings.soundEnabled,
                        onCheckedChange = settingsViewModel::setSoundEnabled,
                    )
                    HorizontalDivider(color = LocalColors.Divider)
                    SettingsSwitchRow(
                        title = stringResource(R.string.notif_vibration),
                        checked = settings.vibrationEnabled,
                        onCheckedChange = settingsViewModel::setVibrationEnabled,
                    )
                    HorizontalDivider(color = LocalColors.Divider)
                    SettingsSwitchRow(
                        title = stringResource(R.string.notif_preview),
                        checked = settings.showMessagePreview,
                        onCheckedChange = settingsViewModel::setShowMessagePreview,
                    )
                }
            }

            SettingSectionBlock(stringResource(R.string.privacy_section_title)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(LocalRadii.Md))
                        .background(LocalColors.SurfaceCard)
                        .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Md))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    SettingsSwitchRow(
                        title = stringResource(R.string.privacy_online_status),
                        checked = settings.showOnlineStatus,
                        onCheckedChange = settingsViewModel::setShowOnlineStatus,
                    )
                    HorizontalDivider(color = LocalColors.Divider)
                    SettingsSwitchRow(
                        title = stringResource(R.string.privacy_read_receipts),
                        checked = settings.readReceiptsEnabled,
                        onCheckedChange = settingsViewModel::setReadReceiptsEnabled,
                    )
                }
            }

            Text(
                text = stringResource(R.string.notif_part7_note),
                color = LocalColors.TextMuted,
                fontSize = 12.5.sp,
            )
        }
    }
}
