package com.local.messenger.feature.chats

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.SearchIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.feature.chats.components.ChatListItem
import com.local.messenger.feature.chats.components.ChatsTopBar

@Composable
fun ChatsScreen(
    uiState: ChatsUiState,
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onChatClick: (String) -> Unit,
    onNewChatClick: () -> Unit,
    onMarkAllReadClick: () -> Unit,
    onResetDemoClick: () -> Unit,
    onBackToHomeClick: () -> Unit,
    compactList: Boolean = false,
    modifier: Modifier = Modifier,
) {
    // Системная кнопка «Назад» сначала закрывает поиск, если он открыт
    BackHandler(enabled = uiState.isSearchActive) {
        onCloseSearch()
    }

    val chats = uiState.filteredChats

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LocalColors.Background),
    ) {
        ChatsTopBar(
            isSearchActive = uiState.isSearchActive,
            searchQuery = uiState.searchQuery,
            onOpenSearch = onOpenSearch,
            onCloseSearch = onCloseSearch,
            onSearchQueryChange = onSearchQueryChange,
            onNewChatClick = onNewChatClick,
            onMarkAllReadClick = onMarkAllReadClick,
            onResetDemoClick = onResetDemoClick,
            onBackToHomeClick = onBackToHomeClick,
        )

        AnimatedVisibility(
            visible = chats.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.weight(1f),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 96.dp),
            ) {
                item(key = "demo_notice_header") {
                    DemoPreviewBanner()
                }

                itemsIndexed(
                    items = chats,
                    key = { _, chat -> chat.id },
                ) { index, chat ->
                    ChatListItem(
                        chat = chat,
                        showDivider = index < chats.lastIndex,
                        compact = compactList,
                        onClick = { onChatClick(chat.id) },
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = chats.isEmpty(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.weight(1f),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(LocalColors.SurfaceCard)
                            .border(1.dp, LocalColors.HairlineBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        SearchIcon(
                            tint = LocalColors.CyanSoft.copy(alpha = 0.85f),
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.chats_empty_search_title),
                        color = LocalColors.TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.chats_empty_search_subtitle),
                        color = LocalColors.TextSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun DemoPreviewBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(LocalRadii.Sm))
            .background(LocalColors.DemoBannerBg)
            .border(1.dp, LocalColors.DemoBannerBorder, RoundedCornerShape(LocalRadii.Sm))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(LocalColors.CyanAccent),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.demo_preview_badge),
            color = LocalColors.CyanSoft.copy(alpha = 0.9f),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}
