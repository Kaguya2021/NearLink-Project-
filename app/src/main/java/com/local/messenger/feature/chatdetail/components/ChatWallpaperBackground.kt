package com.local.messenger.feature.chatdetail.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.domain.model.ChatWallpaperOption

@Composable
fun ChatWallpaperBackground(
    wallpaper: ChatWallpaperOption,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LocalColors.Background),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (wallpaper) {
                ChatWallpaperOption.DEFAULT_GRADIENT -> {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                LocalColors.BlueAccent.copy(alpha = 0.09f),
                                Color.Transparent,
                                LocalColors.CyanAccent.copy(alpha = 0.07f),
                            ),
                        ),
                    )
                }

                ChatWallpaperOption.DEEP_GRID -> {
                    val step = 28.dp.toPx()
                    val lineColor = LocalColors.TextMuted.copy(alpha = 0.11f)
                    var x = 0f
                    while (x <= size.width) {
                        drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                        x += step
                    }
                    var y = 0f
                    while (y <= size.height) {
                        drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                        y += step
                    }
                }

                ChatWallpaperOption.AURORA_BLUE -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(LocalColors.BlueAccent.copy(alpha = 0.18f), Color.Transparent),
                            center = Offset(size.width * 0.2f, size.height * 0.25f),
                            radius = size.width * 0.85f,
                        ),
                        center = Offset(size.width * 0.2f, size.height * 0.25f),
                        radius = size.width * 0.85f,
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(LocalColors.CyanAccent.copy(alpha = 0.15f), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.72f),
                            radius = size.width * 0.75f,
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.72f),
                        radius = size.width * 0.75f,
                    )
                }

                ChatWallpaperOption.SUBTLE_DOTS -> {
                    val step = 22.dp.toPx()
                    val dotColor = LocalColors.TextMuted.copy(alpha = 0.18f)
                    var y = step / 2f
                    while (y < size.height) {
                        var x = step / 2f
                        while (x < size.width) {
                            drawCircle(dotColor, radius = 1.6f, center = Offset(x, y))
                            x += step
                        }
                        y += step
                    }
                }

                ChatWallpaperOption.SOLID_DARK -> Unit
            }
        }
        content()
    }
}
