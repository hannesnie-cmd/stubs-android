package com.hannes.stubs.phone.ui.theme

import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.hannes.stubs.phone.R
import com.hannes.stubs.phone.core.V3Tokens

object StubsColors {
    val Bg = Color(V3Tokens.ColourHex.BG)
    val HeroBg = Color(V3Tokens.ColourHex.HERO_BG)
    val Panel = Color(V3Tokens.ColourHex.PANEL)
    val CardFrom = Color(V3Tokens.ColourHex.CARD_FROM)
    val CardTo = Color(V3Tokens.ColourHex.CARD_TO)
    val Paper = Color(V3Tokens.ColourHex.PAPER)
    val Muted = Color(V3Tokens.ColourHex.MUTED)
    val NavInactive = Color(V3Tokens.ColourHex.NAV_INACTIVE)
    val TabInactive = Color(V3Tokens.ColourHex.TAB_INACTIVE)
    val EyebrowLeague = Color(V3Tokens.ColourHex.EYEBROW_LEAGUE)
    val Hairline = Color(V3Tokens.ColourHex.HAIRLINE)
    val CardBorder = Color(V3Tokens.ColourHex.CARD_BORDER)
    val Divider = Color(V3Tokens.ColourHex.DIVIDER)
    val TopbarLine = Color(V3Tokens.ColourHex.TOPBAR_LINE)
    val Red = Color(V3Tokens.ColourHex.RED)

    // Android-native Smoked Obsidian tokens (replaces iOS Liquid Glass)
    val SmokedFill = Color(0xF0141414)      // #141414 at 94% alpha
    val SmokedFillLight = Color(0xEB1A1A1A) // #1A1A1A at 92% alpha
    val SpecularTop = Paper.copy(alpha = 0.22f)
    val SpecularBottom = Paper.copy(alpha = 0.05f)
    val GreenWin = Color(0xFF2ECC71)
    val AmberDraw = Color(0xFFF39C12)
}

object StubsFonts {
    val ArchivoBlack = FontFamily(
        Font(R.font.archivo_black, FontWeight.Normal),
        Font(R.font.archivo_black, FontWeight.Bold),
    )

    val Barlow = FontFamily(
        Font(R.font.barlow_regular, FontWeight.Normal),
        Font(R.font.barlow_semibold, FontWeight.SemiBold),
        Font(R.font.barlow_bold, FontWeight.Bold),
    )

    val BarlowCondensed = FontFamily(
        Font(R.font.barlow_condensed_bold, FontWeight.Bold),
        Font(R.font.barlow_condensed_black, FontWeight.Black),
    )

    val BarlowSemiCondensed = FontFamily(
        Font(R.font.barlow_semi_condensed_semibold, FontWeight.SemiBold),
        Font(R.font.barlow_semi_condensed_bold, FontWeight.Bold),
    )
}

private val StubsDarkScheme = darkColorScheme(
    primary = StubsColors.Red,
    onPrimary = StubsColors.Paper,
    secondary = StubsColors.Paper,
    onSecondary = StubsColors.Bg,
    background = StubsColors.Bg,
    onBackground = StubsColors.Paper,
    surface = StubsColors.Panel,
    onSurface = StubsColors.Paper,
    surfaceVariant = StubsColors.CardFrom,
    onSurfaceVariant = StubsColors.Muted,
    outline = StubsColors.Hairline,
)

@OptIn(ExperimentalMaterial3Api::class)
private val WarmPaperRipple = RippleConfiguration(
    color = StubsColors.Paper,
    rippleAlpha = RippleAlpha(
        draggedAlpha = 0.12f,
        focusedAlpha = 0.14f,
        hoveredAlpha = 0.08f,
        pressedAlpha = 0.16f,
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StubsTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = StubsDarkScheme) {
        CompositionLocalProvider(
            LocalRippleConfiguration provides WarmPaperRipple,
            content = content,
        )
    }
}
