package com.local.messenger.core.designsystem.components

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
import com.local.messenger.core.designsystem.theme.LocalColors

/**
 * Единый атмосферный фон приложения LOCAL с мягким градиентным свечением.
 */
@Composable
fun LocalBackground(
    modifier: Modifier = Modifier,
    topGlowColor: Color = LocalColors.BlueAccent.copy(alpha = 0.16f),
    sideGlowColor: Color = LocalColors.CyanAccent.copy(alpha = 0.10f),
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LocalColors.Background),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Верхнее синее свечение
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(topGlowColor, Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.18f),
                    radius = size.width * 0.95f,
                ),
                center = Offset(size.width * 0.5f, size.height * 0.18f),
                radius = size.width * 0.95f,
            )

            // Нижнее голубое свечение
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(sideGlowColor, Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.78f),
                    radius = size.width * 0.78f,
                ),
                center = Offset(size.width * 0.85f, size.height * 0.78f),
                radius = size.width * 0.78f,
            )

            // Деликатная виньетка к краям
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        LocalColors.BackgroundDeep.copy(alpha = 0.25f),
                        Color.Transparent,
                        LocalColors.BackgroundDeep.copy(alpha = 0.55f),
                    ),
                ),
            )
        }

        content()
    }
}
