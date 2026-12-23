package com.local.messenger.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.local.messenger.domain.model.AccentColorOption
import com.local.messenger.domain.model.ThemeMode

@Composable
fun LocalTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentColor: AccentColorOption = AccentColorOption.BLUE_CYAN,
    content: @Composable () -> Unit,
) {
    LocalColors.apply(themeMode = themeMode, accentOption = accentColor)

    val colorScheme = if (themeMode == ThemeMode.LIGHT) {
        lightColorScheme(
            primary = LocalColors.BlueAccent,
            onPrimary = Color.White,
            secondary = LocalColors.CyanAccent,
            onSecondary = Color.White,
            background = LocalColors.Background,
            onBackground = LocalColors.TextPrimary,
            surface = LocalColors.SurfaceElevated,
            onSurface = LocalColors.TextPrimary,
            surfaceVariant = LocalColors.SurfaceCard,
            onSurfaceVariant = LocalColors.TextSecondary,
            outline = LocalColors.HairlineBorder,
        )
    } else {
        darkColorScheme(
            primary = LocalColors.BlueAccent,
            onPrimary = LocalColors.TextPrimary,
            secondary = LocalColors.CyanAccent,
            onSecondary = LocalColors.BackgroundDeep,
            background = LocalColors.Background,
            onBackground = LocalColors.TextPrimary,
            surface = LocalColors.SurfaceElevated,
            onSurface = LocalColors.TextPrimary,
            surfaceVariant = LocalColors.SurfaceCard,
            onSurfaceVariant = LocalColors.TextSecondary,
            outline = LocalColors.HairlineBorder,
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LocalTypography,
        content = content,
    )
}
