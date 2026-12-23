package com.local.messenger.feature.main.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.messenger.core.designsystem.components.ChatTabIcon
import com.local.messenger.core.designsystem.components.PeopleTabIcon
import com.local.messenger.core.designsystem.components.SettingsTabIcon
import com.local.messenger.core.designsystem.components.TransferTabIcon
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalRadii
import com.local.messenger.feature.main.MainTab

@Composable
fun LocalBottomBar(
    selectedTab: MainTab,
    unreadChatsCount: Int,
    onTabSelected: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(LocalColors.SurfaceBottomBar)
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(color = LocalColors.Divider)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MainTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) LocalColors.CyanAccent else LocalColors.TextMuted,
                    label = "tab_color_${tab.name}",
                )
                val indicatorWidth by animateDpAsState(
                    targetValue = if (isSelected) 36.dp else 0.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "tab_indicator_${tab.name}",
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onTabSelected(tab) },
                        )
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        Box(
                            modifier = Modifier
                                .height(30.dp)
                                .width(52.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .width(indicatorWidth)
                                        .height(30.dp)
                                        .clip(RoundedCornerShape(LocalRadii.Pill))
                                        .background(LocalColors.BlueAccent.copy(alpha = 0.22f)),
                                )
                            }
                            when (tab) {
                                MainTab.CHATS -> ChatTabIcon(
                                    tint = contentColor,
                                    filled = isSelected,
                                    modifier = Modifier.size(21.dp),
                                )
                                MainTab.PEERS -> PeopleTabIcon(
                                    tint = contentColor,
                                    modifier = Modifier.size(22.dp),
                                )
                                MainTab.TRANSFER -> TransferTabIcon(
                                    tint = contentColor,
                                    modifier = Modifier.size(21.dp),
                                )
                                MainTab.SETTINGS -> SettingsTabIcon(
                                    tint = contentColor,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }

                        if (tab == MainTab.CHATS && unreadChatsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .offset(x = (-2).dp, y = (-2).dp)
                                    .clip(RoundedCornerShape(LocalRadii.Pill))
                                    .background(LocalColors.UnreadBadgeBg)
                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (unreadChatsCount > 99) "99+" else unreadChatsCount.toString(),
                                    color = LocalColors.TextPrimary,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = stringResource(tab.labelRes),
                        color = contentColor,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
