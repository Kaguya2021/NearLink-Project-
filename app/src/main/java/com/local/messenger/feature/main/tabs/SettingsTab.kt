package com.local.messenger.feature.main.tabs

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.BellIcon
import com.local.messenger.core.designsystem.components.ChevronRightIcon
import com.local.messenger.core.designsystem.components.InfoIcon
import com.local.messenger.core.designsystem.components.LocalAvatar
import com.local.messenger.core.designsystem.components.PaletteIcon
import com.local.messenger.core.designsystem.components.ResetIcon
import com.local.messenger.core.designsystem.components.StorageIcon
import com.local.messenger.core.designsystem.components.WifiNodeIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.domain.model.User

@Composable
fun SettingsTab(
    myProfile: User,
    onOpenMyProfile: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenStorage: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenNetwork: () -> Unit,
    onOpenAbout: () -> Unit,
    onResetSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showResetConfirm by remember { mutableStateOf(false) }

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
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_tab_title),
                style = MaterialTheme.typography.headlineSmall,
                color = LocalColors.TextPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.settings_tab_subtitle),
                color = LocalColors.TextSecondary,
                fontSize = 13.sp,
            )
        }
        HorizontalDivider(color = LocalColors.Divider)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Профиль
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(LocalRadii.Md))
                    .background(LocalColors.SurfaceCard)
                    .border(1.dp, LocalColors.BlueAccent.copy(alpha = 0.25f), RoundedCornerShape(LocalRadii.Md))
                    .clickable(onClick = onOpenMyProfile)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LocalAvatar(
                    initials = myProfile.initials,
                    colorIndex = myProfile.avatarColorIndex,
                    size = 52.dp,
                    isOnline = true,
                    avatarUri = myProfile.avatarUri,
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = myProfile.displayName,
                        color = LocalColors.TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "${myProfile.nickname} · ${myProfile.localId}",
                        color = LocalColors.CyanSoft,
                        fontSize = 12.5.sp,
                    )
                }
                ChevronRightIcon(tint = LocalColors.TextSecondary, modifier = Modifier.size(16.dp))
            }

            // Основные разделы
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(LocalRadii.Md))
                    .background(LocalColors.SurfaceCard)
                    .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Md)),
            ) {
                SettingsNavRow(
                    title = stringResource(R.string.settings_group_appearance),
                    subtitle = stringResource(R.string.settings_group_appearance_sub),
                    accent = LocalColors.BlueSoft,
                    icon = { PaletteIcon(tint = LocalColors.BlueSoft, modifier = Modifier.size(20.dp)) },
                    onClick = onOpenAppearance,
                )
                HorizontalDivider(color = LocalColors.Divider, modifier = Modifier.padding(start = 60.dp))
                SettingsNavRow(
                    title = stringResource(R.string.settings_group_storage),
                    subtitle = stringResource(R.string.settings_group_storage_sub),
                    accent = LocalColors.CyanAccent,
                    icon = { StorageIcon(tint = LocalColors.CyanAccent, modifier = Modifier.size(20.dp)) },
                    onClick = onOpenStorage,
                )
                HorizontalDivider(color = LocalColors.Divider, modifier = Modifier.padding(start = 60.dp))
                SettingsNavRow(
                    title = stringResource(R.string.settings_group_notifications),
                    subtitle = stringResource(R.string.settings_group_notifications_sub),
                    accent = LocalColors.BlueSoft,
                    icon = { BellIcon(tint = LocalColors.BlueSoft, modifier = Modifier.size(20.dp)) },
                    onClick = onOpenNotifications,
                )
                HorizontalDivider(color = LocalColors.Divider, modifier = Modifier.padding(start = 60.dp))
                SettingsNavRow(
                    title = stringResource(R.string.settings_group_network),
                    subtitle = stringResource(R.string.settings_group_network_sub),
                    accent = LocalColors.CyanSoft,
                    icon = { WifiNodeIcon(tint = LocalColors.CyanSoft, modifier = Modifier.size(20.dp)) },
                    onClick = onOpenNetwork,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(LocalRadii.Md))
                    .background(LocalColors.SurfaceCard)
                    .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Md)),
            ) {
                SettingsNavRow(
                    title = stringResource(R.string.settings_group_about),
                    subtitle = stringResource(R.string.settings_group_about_sub),
                    accent = LocalColors.TextSecondary,
                    icon = { InfoIcon(tint = LocalColors.TextSecondary, modifier = Modifier.size(20.dp)) },
                    onClick = onOpenAbout,
                )
                HorizontalDivider(color = LocalColors.Divider, modifier = Modifier.padding(start = 60.dp))
                SettingsNavRow(
                    title = stringResource(R.string.settings_reset_all),
                    subtitle = null,
                    accent = LocalColors.Danger,
                    titleColor = LocalColors.Danger,
                    icon = { ResetIcon(tint = LocalColors.Danger, modifier = Modifier.size(19.dp)) },
                    onClick = { showResetConfirm = true },
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = LocalColors.SurfaceElevated,
            title = { Text(stringResource(R.string.settings_reset_confirm_title), color = LocalColors.TextPrimary) },
            text = { Text(stringResource(R.string.settings_reset_confirm_body), color = LocalColors.TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetSettings()
                        showResetConfirm = false
                    },
                ) {
                    Text(stringResource(R.string.settings_reset_confirm_btn), color = LocalColors.Danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(stringResource(R.string.cancel_action), color = LocalColors.TextSecondary)
                }
            },
        )
    }
}

@Composable
private fun SettingsNavRow(
    title: String,
    subtitle: String?,
    accent: Color,
    titleColor: Color = LocalColors.TextPrimary,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = titleColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = LocalColors.TextSecondary,
                    fontSize = 12.sp,
                )
            }
        }
        ChevronRightIcon(tint = LocalColors.TextMuted, modifier = Modifier.size(15.dp))
    }
}
