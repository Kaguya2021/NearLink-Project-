package com.local.messenger.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.local.messenger.R
import com.local.messenger.core.designsystem.components.ActionModeCardButton
import com.local.messenger.core.designsystem.components.BroadcastIcon
import com.local.messenger.core.designsystem.components.LocalBackground
import com.local.messenger.core.designsystem.components.LocalBrandHeader
import com.local.messenger.core.designsystem.components.PeersIcon
import com.local.messenger.core.designsystem.components.WirelessMeshIllustration
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalSpacing
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    onHostClick: () -> Unit,
    onPeopleClick: () -> Unit,
) {
    var showHeader by remember { mutableStateOf(false) }
    var showCenter by remember { mutableStateOf(false) }
    var showActions by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        showHeader = true
        delay(90)
        showCenter = true
        delay(120)
        showActions = true
    }

    LocalBackground {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            val isCompactHeight = maxHeight < 700.dp
            val illustrationSize = if (isCompactHeight) 200.dp else 260.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = LocalSpacing.ScreenHorizontal),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Верхний блок: логотип LOCAL и подпись OFFLINE MESSENGER
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = if (isCompactHeight) 20.dp else 32.dp),
                ) {
                    AnimatedVisibility(
                        visible = showHeader,
                        enter = fadeIn(tween(420)) + slideInVertically(
                            animationSpec = tween(420, easing = FastOutSlowInEasing),
                            initialOffsetY = { -it / 2 },
                        ),
                    ) {
                        LocalBrandHeader()
                    }
                }

                // Центральный блок: абстрактная иллюстрация и заголовок
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = if (isCompactHeight) 16.dp else 24.dp),
                ) {
                    AnimatedVisibility(
                        visible = showCenter,
                        enter = fadeIn(tween(520)) + slideInVertically(
                            animationSpec = tween(520, easing = FastOutSlowInEasing),
                            initialOffsetY = { it / 10 },
                        ),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            WirelessMeshIllustration(
                                modifier = Modifier.size(illustrationSize),
                            )

                            Spacer(modifier = Modifier.height(if (isCompactHeight) 16.dp else 28.dp))

                            Text(
                                text = stringResource(R.string.home_headline),
                                style = MaterialTheme.typography.displaySmall,
                                textAlign = TextAlign.Center,
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = stringResource(R.string.home_subtitle),
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp),
                            )
                        }
                    }
                }

                // Нижний блок: две крупные кнопки HOST и PEOPLE
                AnimatedVisibility(
                    visible = showActions,
                    enter = fadeIn(tween(480)) + slideInVertically(
                        animationSpec = tween(480, easing = FastOutSlowInEasing),
                        initialOffsetY = { it / 4 },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = if (isCompactHeight) 20.dp else 32.dp),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        ActionModeCardButton(
                            title = stringResource(R.string.action_host_title),
                            subtitle = stringResource(R.string.action_host_subtitle),
                            accentColor = LocalColors.BlueSoft,
                            borderColor = LocalColors.HostBorder,
                            gradientColors = listOf(
                                LocalColors.HostGradientStart,
                                LocalColors.HostGradientMid,
                                LocalColors.HostGradientEnd,
                            ),
                            icon = {
                                BroadcastIcon(
                                    tint = LocalColors.BlueSoft,
                                    modifier = Modifier.size(26.dp),
                                )
                            },
                            onClick = onHostClick,
                        )

                        ActionModeCardButton(
                            title = stringResource(R.string.action_people_title),
                            subtitle = stringResource(R.string.action_people_subtitle),
                            accentColor = LocalColors.CyanAccent,
                            borderColor = LocalColors.PeopleBorder,
                            gradientColors = listOf(
                                LocalColors.PeopleGradientStart,
                                LocalColors.PeopleGradientMid,
                                LocalColors.PeopleGradientEnd,
                            ),
                            icon = {
                                PeersIcon(
                                    tint = LocalColors.CyanAccent,
                                    modifier = Modifier.size(26.dp),
                                )
                            },
                            onClick = onPeopleClick,
                        )
                    }
                }
            }
        }
    }
}
