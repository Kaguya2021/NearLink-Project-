package com.local.messenger.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.LocalSecondaryButton
import com.local.messenger.core.designsystem.components.LocalTopBar
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.data.local.LocalMediaStorage

@Composable
fun StorageSettingsScreen(
    settingsViewModel: SettingsViewModel,
    onBackClick: () -> Unit,
) {
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val usage by settingsViewModel.storageUsage.collectAsStateWithLifecycle()
    var showClearConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        settingsViewModel.refreshStorageUsage()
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
                title = stringResource(R.string.storage_title),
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(LocalRadii.Md))
                    .background(LocalColors.SurfaceCard)
                    .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Md))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StorageStatRow(
                    label = stringResource(R.string.storage_media_label),
                    value = LocalMediaStorage.formatSize(usage.mediaBytes),
                )
                HorizontalDivider(color = LocalColors.Divider)
                StorageStatRow(
                    label = stringResource(R.string.storage_cache_label),
                    value = LocalMediaStorage.formatSize(usage.cacheBytes),
                )
                HorizontalDivider(color = LocalColors.Divider)
                StorageStatRow(
                    label = stringResource(R.string.storage_files_count_label),
                    value = usage.filesCount.toString(),
                )
            }

            LocalSecondaryButton(
                text = stringResource(R.string.storage_clear_cache),
                onClick = { showClearConfirm = true },
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(LocalRadii.Md))
                    .background(LocalColors.SurfaceCard)
                    .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Md))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                SettingsSwitchRow(
                    title = stringResource(R.string.storage_compress_photos),
                    subtitle = stringResource(R.string.storage_compress_photos_sub),
                    checked = settings.compressPhotosBeforeSend,
                    onCheckedChange = settingsViewModel::setCompressPhotos,
                )
                HorizontalDivider(color = LocalColors.Divider)
                SettingsSwitchRow(
                    title = stringResource(R.string.storage_autosave_media),
                    subtitle = stringResource(R.string.storage_autosave_media_sub),
                    checked = settings.autoSaveIncomingMedia,
                    onCheckedChange = settingsViewModel::setAutoSaveIncomingMedia,
                )
            }

            SettingSectionBlock(stringResource(R.string.storage_autodownload_limit)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 10, 25, 50).forEach { mb ->
                        SelectableChip(
                            label = stringResource(R.string.storage_mb_format, mb),
                            selected = settings.autoDownloadDocsUnderMb == mb,
                            onClick = { settingsViewModel.setAutoDownloadDocsUnderMb(mb) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = LocalColors.SurfaceElevated,
            title = { Text(stringResource(R.string.storage_clear_cache_title), color = LocalColors.TextPrimary) },
            text = { Text(stringResource(R.string.storage_clear_cache_body), color = LocalColors.TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        settingsViewModel.clearThumbCache()
                        showClearConfirm = false
                    },
                ) {
                    Text(stringResource(R.string.storage_clear_cache_btn), color = LocalColors.Danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text(stringResource(R.string.cancel_action), color = LocalColors.TextSecondary)
                }
            },
        )
    }
}

@Composable
private fun StorageStatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, color = LocalColors.TextSecondary, fontSize = 14.sp)
        Text(text = value, color = LocalColors.CyanSoft, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}
