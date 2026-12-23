package com.local.messenger.feature.settings

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.CheckIcon
import com.local.messenger.core.designsystem.components.LocalTopBar
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.core.designsystem.theme.accentPaletteFor
import com.local.messenger.domain.model.AccentColorOption
import com.local.messenger.domain.model.BubbleCornerStyle
import com.local.messenger.domain.model.ChatWallpaperOption
import com.local.messenger.domain.model.Message
import com.local.messenger.domain.model.MessageFontScale
import com.local.messenger.domain.model.MessageStatus
import com.local.messenger.domain.model.ThemeMode
import com.local.messenger.feature.chatdetail.components.ChatWallpaperBackground
import com.local.messenger.feature.chatdetail.components.MessageBubble

@Composable
fun AppearanceSettingsScreen(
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
                title = stringResource(R.string.appearance_title),
                backContentDescription = stringResource(R.string.back_cd),
                onBackClick = onBackClick,
            )
        }
        HorizontalDivider(color = LocalColors.Divider)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Живое превью сообщений
            ChatWallpaperBackground(
                wallpaper = settings.chatWallpaper,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .clip(RoundedCornerShape(LocalRadii.Md))
                    .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Md)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 10.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    MessageBubble(
                        message = Message(
                            id = "prev_in",
                            senderId = "other",
                            senderName = "Алина",
                            text = stringResource(R.string.appearance_preview_in),
                            timestampLabel = "12:30",
                            isFromCurrentUser = false,
                        ),
                        isGroupChat = false,
                        showSenderInfo = false,
                        isSelected = false,
                        onLongPress = {},
                        onReactionClick = {},
                        onAttachmentClick = {},
                        fontScale = settings.messageFontScale,
                        cornerStyle = settings.bubbleCornerStyle,
                    )
                    MessageBubble(
                        message = Message(
                            id = "prev_out",
                            senderId = "me",
                            senderName = "Вы",
                            text = stringResource(R.string.appearance_preview_out),
                            timestampLabel = "12:31",
                            isFromCurrentUser = true,
                            status = MessageStatus.READ,
                        ),
                        isGroupChat = false,
                        showSenderInfo = false,
                        isSelected = false,
                        onLongPress = {},
                        onReactionClick = {},
                        onAttachmentClick = {},
                        fontScale = settings.messageFontScale,
                        cornerStyle = settings.bubbleCornerStyle,
                    )
                }
            }

            // Тема
            SettingSectionBlock(stringResource(R.string.appearance_theme_label)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        ThemeMode.DARK to R.string.theme_dark,
                        ThemeMode.MIDNIGHT to R.string.theme_midnight,
                        ThemeMode.LIGHT to R.string.theme_light,
                    ).forEach { (mode, labelRes) ->
                        SelectableChip(
                            label = stringResource(labelRes),
                            selected = settings.themeMode == mode,
                            onClick = { settingsViewModel.setThemeMode(mode) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Акцентный цвет
            SettingSectionBlock(stringResource(R.string.appearance_accent_label)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    AccentColorOption.entries.forEach { option ->
                        val palette = accentPaletteFor(option)
                        val selected = settings.accentColor == option
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(palette.primary, palette.secondary)))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) LocalColors.TextPrimary else Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape,
                                )
                                .clickable { settingsViewModel.setAccentColor(option) },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                CheckIcon(tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }

            // Фон переписки
            SettingSectionBlock(stringResource(R.string.appearance_wallpaper_label)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val items = listOf(
                        ChatWallpaperOption.DEFAULT_GRADIENT to R.string.wallpaper_default,
                        ChatWallpaperOption.DEEP_GRID to R.string.wallpaper_grid,
                        ChatWallpaperOption.AURORA_BLUE to R.string.wallpaper_aurora,
                        ChatWallpaperOption.SUBTLE_DOTS to R.string.wallpaper_dots,
                        ChatWallpaperOption.SOLID_DARK to R.string.wallpaper_solid,
                    )
                    items.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { (wp, labelRes) ->
                                SelectableChip(
                                    label = stringResource(labelRes),
                                    selected = settings.chatWallpaper == wp,
                                    onClick = { settingsViewModel.setChatWallpaper(wp) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                }
            }

            // Размер шрифта
            SettingSectionBlock(stringResource(R.string.appearance_font_label)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val scales = listOf(
                        MessageFontScale.COMPACT to R.string.font_compact,
                        MessageFontScale.NORMAL to R.string.font_normal,
                        MessageFontScale.LARGE to R.string.font_large,
                        MessageFontScale.XLARGE to R.string.font_xlarge,
                    )
                    scales.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { (sc, labelRes) ->
                                SelectableChip(
                                    label = stringResource(labelRes),
                                    selected = settings.messageFontScale == sc,
                                    onClick = { settingsViewModel.setMessageFontScale(sc) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            // Форма пузырьков
            SettingSectionBlock(stringResource(R.string.appearance_corners_label)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        BubbleCornerStyle.CLASSIC to R.string.corners_classic,
                        BubbleCornerStyle.ROUNDED to R.string.corners_rounded,
                        BubbleCornerStyle.SHARP to R.string.corners_sharp,
                    ).forEach { (style, labelRes) ->
                        SelectableChip(
                            label = stringResource(labelRes),
                            selected = settings.bubbleCornerStyle == style,
                            onClick = { settingsViewModel.setBubbleCornerStyle(style) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Переключатели поведения чата
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(LocalRadii.Md))
                    .background(LocalColors.SurfaceCard)
                    .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Md))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                SettingsSwitchRow(
                    title = stringResource(R.string.appearance_compact_list),
                    subtitle = stringResource(R.string.appearance_compact_list_sub),
                    checked = settings.compactChatList,
                    onCheckedChange = settingsViewModel::setCompactChatList,
                )
                HorizontalDivider(color = LocalColors.Divider)
                SettingsSwitchRow(
                    title = stringResource(R.string.appearance_send_on_enter),
                    subtitle = stringResource(R.string.appearance_send_on_enter_sub),
                    checked = settings.sendOnEnter,
                    onCheckedChange = settingsViewModel::setSendOnEnter,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
internal fun SettingSectionBlock(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title.uppercase(),
            color = LocalColors.CyanSoft,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.4.sp,
            modifier = Modifier.padding(start = 4.dp),
        )
        content()
    }
}

@Composable
internal fun SelectableChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(LocalRadii.Sm))
            .background(if (selected) LocalColors.BlueAccent.copy(alpha = 0.24f) else LocalColors.SurfaceCard)
            .border(
                width = 1.dp,
                color = if (selected) LocalColors.CyanAccent else LocalColors.HairlineBorder,
                shape = RoundedCornerShape(LocalRadii.Sm),
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) LocalColors.TextPrimary else LocalColors.TextSecondary,
            fontSize = 12.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
internal fun SettingsSwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                color = LocalColors.TextPrimary,
                fontSize = 14.5.sp,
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
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = LocalColors.BlueAccent,
                uncheckedThumbColor = LocalColors.TextMuted,
                uncheckedTrackColor = LocalColors.SurfaceInput,
            ),
        )
    }
}
