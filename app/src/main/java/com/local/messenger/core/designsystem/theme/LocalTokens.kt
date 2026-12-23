package com.local.messenger.core.designsystem.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.local.messenger.domain.model.AccentColorOption
import com.local.messenger.domain.model.ThemeMode

data class AccentPalette(
    val primary: Color,
    val primaryDeep: Color,
    val primarySoft: Color,
    val secondary: Color,
    val secondaryDeep: Color,
    val secondarySoft: Color,
    val outgoingStart: Color,
    val outgoingEnd: Color,
)

fun accentPaletteFor(option: AccentColorOption): AccentPalette = when (option) {
    AccentColorOption.BLUE_CYAN -> AccentPalette(
        primary = Color(0xFF3B82F6),
        primaryDeep = Color(0xFF1D4ED8),
        primarySoft = Color(0xFF60A5FA),
        secondary = Color(0xFF22D3EE),
        secondaryDeep = Color(0xFF0891B2),
        secondarySoft = Color(0xFF67E8F9),
        outgoingStart = Color(0xFF1D4ED8),
        outgoingEnd = Color(0xFF0E7490),
    )
    AccentColorOption.INDIGO_VIOLET -> AccentPalette(
        primary = Color(0xFF6366F1),
        primaryDeep = Color(0xFF4338CA),
        primarySoft = Color(0xFF818CF8),
        secondary = Color(0xFFA78BFA),
        secondaryDeep = Color(0xFF6D28D9),
        secondarySoft = Color(0xFFC4B5FD),
        outgoingStart = Color(0xFF4338CA),
        outgoingEnd = Color(0xFF6D28D9),
    )
    AccentColorOption.EMERALD_TEAL -> AccentPalette(
        primary = Color(0xFF10B981),
        primaryDeep = Color(0xFF047857),
        primarySoft = Color(0xFF34D399),
        secondary = Color(0xFF2DD4BF),
        secondaryDeep = Color(0xFF0F766E),
        secondarySoft = Color(0xFF5EEAD4),
        outgoingStart = Color(0xFF047857),
        outgoingEnd = Color(0xFF0F766E),
    )
    AccentColorOption.AMBER_GOLD -> AccentPalette(
        primary = Color(0xFFF59E0B),
        primaryDeep = Color(0xFFB45309),
        primarySoft = Color(0xFFFBBF24),
        secondary = Color(0xFFFB923C),
        secondaryDeep = Color(0xFFC2410C),
        secondarySoft = Color(0xFFFDBA74),
        outgoingStart = Color(0xFFB45309),
        outgoingEnd = Color(0xFFC2410C),
    )
    AccentColorOption.ROSE_CORAL -> AccentPalette(
        primary = Color(0xFFF43F5E),
        primaryDeep = Color(0xFFBE123C),
        primarySoft = Color(0xFFFB7185),
        secondary = Color(0xFFFB923C),
        secondaryDeep = Color(0xFFBE185D),
        secondarySoft = Color(0xFFFDA4AF),
        outgoingStart = Color(0xFFBE123C),
        outgoingEnd = Color(0xFF9D174D),
    )
}

/**
 * Реактивные цветовые токены LOCAL.
 * Изменение темы или акцентного цвета мгновенно обновляет весь интерфейс.
 */
object LocalColors {
    var Background by mutableStateOf(Color(0xFF080D18))
    var BackgroundDeep by mutableStateOf(Color(0xFF050811))
    var SurfaceElevated by mutableStateOf(Color(0xFF0F172A))
    var SurfaceCard by mutableStateOf(Color(0xFF10192D))
    var SurfaceItem by mutableStateOf(Color(0xFF0D1526))
    var SurfaceItemPressed by mutableStateOf(Color(0xFF142038))
    var SurfaceTopBar by mutableStateOf(Color(0xFF0B1221))
    var SurfaceBottomBar by mutableStateOf(Color(0xFF0B1221))
    var SurfaceInput by mutableStateOf(Color(0xFF111C33))
    var SurfaceGlass by mutableStateOf(Color(0x1FFFFFFF))

    var IncomingBubble by mutableStateOf(Color(0xFF121C30))
    var IncomingBubbleBorder by mutableStateOf(Color(0x1A94A3B8))
    var OutgoingGradientStart by mutableStateOf(Color(0xFF1D4ED8))
    var OutgoingGradientEnd by mutableStateOf(Color(0xFF0E7490))
    var ReplyStripeOutgoing by mutableStateOf(Color(0xFF67E8F9))
    var ReplyStripeIncoming by mutableStateOf(Color(0xFF3B82F6))
    var DatePillBg by mutableStateOf(Color(0xCC0F182B))

    var TextPrimary by mutableStateOf(Color(0xFFF1F5F9))
    var TextSecondary by mutableStateOf(Color(0xFF94A3B8))
    var TextMuted by mutableStateOf(Color(0xFF64748B))
    var TextOnOutgoingMeta by mutableStateOf(Color(0xFFD6E6FF))

    var BlueAccent by mutableStateOf(Color(0xFF3B82F6))
    var BlueDeep by mutableStateOf(Color(0xFF1D4ED8))
    var BlueSoft by mutableStateOf(Color(0xFF60A5FA))
    var BlueGlow by mutableStateOf(Color(0x3D3B82F6))

    var CyanAccent by mutableStateOf(Color(0xFF22D3EE))
    var CyanDeep by mutableStateOf(Color(0xFF0891B2))
    var CyanSoft by mutableStateOf(Color(0xFF67E8F9))
    var CyanGlow by mutableStateOf(Color(0x3322D3EE))

    var Danger by mutableStateOf(Color(0xFFF87171))

    var HostGradientStart by mutableStateOf(Color(0xFF142A5E))
    var HostGradientMid by mutableStateOf(Color(0xFF17367A))
    var HostGradientEnd by mutableStateOf(Color(0xFF122347))
    var HostBorder by mutableStateOf(Color(0x663B82F6))

    var PeopleGradientStart by mutableStateOf(Color(0xFF0C2B40))
    var PeopleGradientMid by mutableStateOf(Color(0xFF0D3D56))
    var PeopleGradientEnd by mutableStateOf(Color(0xFF0A2033))
    var PeopleBorder by mutableStateOf(Color(0x5C22D3EE))

    var HairlineBorder by mutableStateOf(Color(0x1A94A3B8))
    var Divider by mutableStateOf(Color(0x1494A3B8))
    var StatusReady by mutableStateOf(Color(0xFF38BDF8))
    var StatusActive by mutableStateOf(Color(0xFF22D3EE))
    var OnlineDot by mutableStateOf(Color(0xFF22D3EE))
    var UnreadBadgeBg by mutableStateOf(Color(0xFF2563EB))
    var DemoBannerBg by mutableStateOf(Color(0xFF0E1B33))
    var DemoBannerBorder by mutableStateOf(Color(0x3322D3EE))

    val AvatarPalettes = listOf(
        Color(0xFF1D4ED8) to Color(0xFF0EA5E9),
        Color(0xFF0E7490) to Color(0xFF22D3EE),
        Color(0xFF3730A3) to Color(0xFF3B82F6),
        Color(0xFF0F766E) to Color(0xFF38BDF8),
        Color(0xFF1E40AF) to Color(0xFF60A5FA),
        Color(0xFF155E75) to Color(0xFF67E8F9),
    )

    val SenderNameColors = listOf(
        Color(0xFF67E8F9),
        Color(0xFF60A5FA),
        Color(0xFF38BDF8),
        Color(0xFFA5B4FC),
        Color(0xFF5EEAD4),
        Color(0xFF93C5FD),
    )

    fun apply(themeMode: ThemeMode, accentOption: AccentColorOption) {
        val accent = accentPaletteFor(accentOption)

        BlueAccent = accent.primary
        BlueDeep = accent.primaryDeep
        BlueSoft = accent.primarySoft
        BlueGlow = accent.primary.copy(alpha = 0.24f)

        CyanAccent = accent.secondary
        CyanDeep = accent.secondaryDeep
        CyanSoft = accent.secondarySoft
        CyanGlow = accent.secondary.copy(alpha = 0.20f)

        OutgoingGradientStart = accent.outgoingStart
        OutgoingGradientEnd = accent.outgoingEnd
        ReplyStripeOutgoing = accent.secondarySoft
        ReplyStripeIncoming = accent.primary
        UnreadBadgeBg = accent.primaryDeep
        OnlineDot = accent.secondary
        StatusReady = accent.primarySoft
        StatusActive = accent.secondary

        when (themeMode) {
            ThemeMode.DARK -> {
                Background = Color(0xFF080D18)
                BackgroundDeep = Color(0xFF050811)
                SurfaceElevated = Color(0xFF0F172A)
                SurfaceCard = Color(0xFF10192D)
                SurfaceItem = Color(0xFF0D1526)
                SurfaceItemPressed = Color(0xFF142038)
                SurfaceTopBar = Color(0xFF0B1221)
                SurfaceBottomBar = Color(0xFF0B1221)
                SurfaceInput = Color(0xFF111C33)
                IncomingBubble = Color(0xFF121C30)
                IncomingBubbleBorder = Color(0x1A94A3B8)
                DatePillBg = Color(0xCC0F182B)
                TextPrimary = Color(0xFFF1F5F9)
                TextSecondary = Color(0xFF94A3B8)
                TextMuted = Color(0xFF64748B)
                HairlineBorder = Color(0x1A94A3B8)
                Divider = Color(0x1494A3B8)
                DemoBannerBg = Color(0xFF0E1B33)
                DemoBannerBorder = accent.secondary.copy(alpha = 0.22f)
                HostGradientStart = Color(0xFF142A5E)
                HostGradientMid = Color(0xFF17367A)
                HostGradientEnd = Color(0xFF122347)
                HostBorder = accent.primary.copy(alpha = 0.42f)
                PeopleGradientStart = Color(0xFF0C2B40)
                PeopleGradientMid = Color(0xFF0D3D56)
                PeopleGradientEnd = Color(0xFF0A2033)
                PeopleBorder = accent.secondary.copy(alpha = 0.36f)
            }

            ThemeMode.MIDNIGHT -> {
                Background = Color(0xFF000000)
                BackgroundDeep = Color(0xFF000000)
                SurfaceElevated = Color(0xFF0B0E14)
                SurfaceCard = Color(0xFF0A0D13)
                SurfaceItem = Color(0xFF06080D)
                SurfaceItemPressed = Color(0xFF121826)
                SurfaceTopBar = Color(0xFF05070B)
                SurfaceBottomBar = Color(0xFF05070B)
                SurfaceInput = Color(0xFF0E131D)
                IncomingBubble = Color(0xFF0F141F)
                IncomingBubbleBorder = Color(0x2294A3B8)
                DatePillBg = Color(0xE00B0F17)
                TextPrimary = Color(0xFFF8FAFC)
                TextSecondary = Color(0xFF94A3B8)
                TextMuted = Color(0xFF64748B)
                HairlineBorder = Color(0x2294A3B8)
                Divider = Color(0x1A94A3B8)
                DemoBannerBg = Color(0xFF090F1A)
                DemoBannerBorder = accent.secondary.copy(alpha = 0.25f)
                HostGradientStart = Color(0xFF0E1A3B)
                HostGradientMid = Color(0xFF10224E)
                HostGradientEnd = Color(0xFF0A1228)
                HostBorder = accent.primary.copy(alpha = 0.45f)
                PeopleGradientStart = Color(0xFF071B29)
                PeopleGradientMid = Color(0xFF082436)
                PeopleGradientEnd = Color(0xFF05131E)
                PeopleBorder = accent.secondary.copy(alpha = 0.40f)
            }

            ThemeMode.LIGHT -> {
                // High-contrast dark accent text on light surfaces
                CyanSoft = accent.secondaryDeep
                BlueSoft = accent.primaryDeep
                Background = Color(0xFFF1F5F9)
                BackgroundDeep = Color(0xFFE2E8F0)
                SurfaceElevated = Color(0xFFFFFFFF)
                SurfaceCard = Color(0xFFFFFFFF)
                SurfaceItem = Color(0xFFF8FAFC)
                SurfaceItemPressed = Color(0xFFE2E8F0)
                SurfaceTopBar = Color(0xFFFFFFFF)
                SurfaceBottomBar = Color(0xFFFFFFFF)
                SurfaceInput = Color(0xFFE2E8F0)
                IncomingBubble = Color(0xFFFFFFFF)
                IncomingBubbleBorder = Color(0x1F0F172A)
                DatePillBg = Color(0xE6E2E8F0)
                TextPrimary = Color(0xFF0F172A)
                TextSecondary = Color(0xFF475569)
                TextMuted = Color(0xFF64748B)
                HairlineBorder = Color(0x1F0F172A)
                Divider = Color(0x140F172A)
                DemoBannerBg = Color(0xFFE0F2FE)
                DemoBannerBorder = accent.primary.copy(alpha = 0.30f)
                HostGradientStart = Color(0xFFDBEAFE)
                HostGradientMid = Color(0xFFE0E7FF)
                HostGradientEnd = Color(0xFFEFF6FF)
                HostBorder = accent.primary.copy(alpha = 0.35f)
                PeopleGradientStart = Color(0xFFCFFAFE)
                PeopleGradientMid = Color(0xFFE0F2FE)
                PeopleGradientEnd = Color(0xFFF0F9FF)
                PeopleBorder = accent.secondary.copy(alpha = 0.35f)
            }
        }
    }
}

object LocalSpacing {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Base = 16.dp
    val Lg = 20.dp
    val Xl = 24.dp
    val Xxl = 32.dp
    val ScreenHorizontal = 24.dp
    val ListHorizontal = 16.dp
}

object LocalRadii {
    val Pill = 999.dp
    val Sm = 12.dp
    val Md = 18.dp
    val Lg = 24.dp
    val Xl = 28.dp
}
