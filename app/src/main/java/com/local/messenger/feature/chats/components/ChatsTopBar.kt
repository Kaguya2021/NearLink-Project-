package com.local.messenger.feature.chats.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.ArrowBackIcon
import com.local.messenger.core.designsystem.components.CloseIcon
import com.local.messenger.core.designsystem.components.LocalLogoMark
import com.local.messenger.core.designsystem.components.MoreVerticalIcon
import com.local.messenger.core.designsystem.components.SearchIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii

@Composable
fun ChatsTopBar(
    isSearchActive: Boolean,
    searchQuery: String,
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onNewChatClick: () -> Unit,
    onMarkAllReadClick: () -> Unit,
    onResetDemoClick: () -> Unit,
    onBackToHomeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(LocalColors.SurfaceTopBar)
            .statusBarsPadding(),
    ) {
        AnimatedContent(
            targetState = isSearchActive,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { if (targetState) it / 8 else -it / 8 })
                    .togetherWith(
                        fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { if (targetState) -it / 8 else it / 8 },
                    )
            },
            label = "chats_top_bar_transition",
        ) { searching ->
            if (searching) {
                SearchBarContent(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    onClose = onCloseSearch,
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LocalLogoMark(modifier = Modifier.size(34.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                color = LocalColors.TextPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.4.sp,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(LocalColors.CyanAccent),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = stringResource(R.string.status_offline),
                                    color = LocalColors.CyanSoft.copy(alpha = 0.85f),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.6.sp,
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        TopIconButton(onClick = onOpenSearch) {
                            SearchIcon(
                                tint = LocalColors.TextPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        Box {
                            TopIconButton(onClick = { menuExpanded = true }) {
                                MoreVerticalIcon(
                                    tint = LocalColors.TextPrimary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }

                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                                modifier = Modifier
                                    .background(LocalColors.SurfaceElevated)
                                    .border(1.dp, LocalColors.HairlineBorder, RoundedCornerShape(LocalRadii.Sm)),
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = stringResource(R.string.menu_new_chat),
                                            color = LocalColors.TextPrimary,
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onNewChatClick()
                                    },
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = stringResource(R.string.menu_mark_all_read),
                                            color = LocalColors.TextPrimary,
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onMarkAllReadClick()
                                    },
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = stringResource(R.string.menu_reset_demo),
                                            color = LocalColors.TextPrimary,
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onResetDemoClick()
                                    },
                                )
                                HorizontalDivider(color = LocalColors.Divider)
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = stringResource(R.string.menu_back_home),
                                            color = LocalColors.CyanSoft,
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onBackToHomeClick()
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = LocalColors.Divider)
    }
}

@Composable
private fun SearchBarContent(
    query: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TopIconButton(onClick = onClose) {
            ArrowBackIcon(
                tint = LocalColors.TextPrimary,
                modifier = Modifier.size(20.dp),
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .height(42.dp)
                .clip(RoundedCornerShape(LocalRadii.Pill))
                .background(LocalColors.SurfaceInput)
                .border(1.dp, LocalColors.BlueAccent.copy(alpha = 0.28f), RoundedCornerShape(LocalRadii.Pill))
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(R.string.search_chats_hint),
                    color = LocalColors.TextMuted,
                    fontSize = 14.sp,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = LocalColors.TextPrimary,
                    fontSize = 14.5.sp,
                ),
                cursorBrush = SolidColor(LocalColors.CyanAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
            )
        }

        if (query.isNotEmpty()) {
            Spacer(modifier = Modifier.width(6.dp))
            TopIconButton(onClick = { onQueryChange("") }) {
                CloseIcon(
                    tint = LocalColors.TextSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun TopIconButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
