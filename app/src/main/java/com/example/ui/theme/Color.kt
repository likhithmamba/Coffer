package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.data.AccentTone

// Quiet Swiss Luxury — Light (Alabaster Ivory + Obsidian Hero + Champagne Gold)
val PaperLight = Color(0xFFF6F4EF)
val Paper2Light = Color(0xFFFFFFFF)
val Paper3Light = Color(0xFFECE8DF)
val Paper4Light = Color(0xFFDFD9CD)

val InkLight = Color(0xFF11100E)
val Ink2Light = Color(0xFF312E29)
val Ink3Light = Color(0xFF655F56)
val Ink4Light = Color(0xFF948C80)
val Ink5Light = Color(0xFFC4BEB3)

val AccentLight = Color(0xFFA63B2B)
val Accent2Light = Color(0xFFC85947)
val AccentSoftLight = Color(0xFFF5E5E1)

val SageLight = Color(0xFF2B6449)
val SageSoftLight = Color(0xFFE1EFE8)

val AmberLight = Color(0xFF9A7B40)
val AmberSoftLight = Color(0xFFF3ECDD)

val PlumLight = Color(0xFF5A496B)
val PlumSoftLight = Color(0xFFECE7F1)

val LineLight = Color(0x1411100E)   // 8% hairline ink
val Line2Light = Color(0x2411100E)  // 14% crisp hairline

// Quiet Swiss Luxury — Dark (Deep Obsidian + Sculpted Graphite + Luminous Champagne)
val PaperDark = Color(0xFF0E0D0C)
val Paper2Dark = Color(0xFF171614)
val Paper3Dark = Color(0xFF211F1C)
val Paper4Dark = Color(0xFF2D2A26)

val InkDark = Color(0xFFF4F1EA)
val Ink2Dark = Color(0xFFD4CEC2)
val Ink3Dark = Color(0xFF9B9488)
val Ink4Dark = Color(0xFF6D675D)
val Ink5Dark = Color(0xFF4A453E)

val AccentDark = Color(0xFFDF6D5A)
val Accent2Dark = Color(0xFFEC8E7E)
val AccentSoftDark = Color(0xFF351F1B)

val SageDark = Color(0xFF63B18A)
val SageSoftDark = Color(0xFF192921)

val AmberDark = Color(0xFFD4B16A)
val AmberSoftDark = Color(0xFF2D2618)

val PlumDark = Color(0xFFA590BA)
val PlumSoftDark = Color(0xFF26212C)

val LineDark = Color(0x16F4F1EA)   // ~9% hairline cream
val Line2Dark = Color(0x29F4F1EA)  // ~16% crisp hairline

// Monolithic Vault Hero tokens (shared luxury obsidian anchor)
val HeroObsidianLight = Color(0xFF141311)
val HeroObsidianDark = Color(0xFF181613)
val HeroIvoryText = Color(0xFFF6F2E9)
val HeroMutedText = Color(0xFFA8A092)
val HeroChampagne = Color(0xFFD4B16A)
val HeroHairline = Color(0x2EF6F2E9)

// Frosted Swiss Obsidian & Champagne Glass tokens
val PaperLightBottom = Color(0xFFEBE6DC)
val GlassFillLight = Color(0xBAFFFFFF)          // ~73% frosted porcelain glass
val GlassFillStrongLight = Color(0xDBFFFFFF)    // ~86% elevated glass
val GlassSheenTopLight = Color(0x66FFFFFF)      // top frost catch-light
val GlassBorderHiLight = Color(0xE6FFFFFF)      // top-left crisp specular rim
val GlassBorderEdgeLight = Color(0x369A7B40)    // bottom-right champagne tint rim
val OrbGoldLight = Color(0x33D4B16A)
val OrbEmeraldLight = Color(0x202B6449)
val OrbWarmLight = Color(0x22C88A6B)
val DockSurfaceLight = Color(0xCCFCFBF8)        // floating ivory crystal dock
val DockActivePillLight = Color(0x2E9A7B40)     // brushed champagne pill

val PaperDarkBottom = Color(0xFF070606)
val GlassFillDark = Color(0xB3191714)           // ~70% smoked obsidian glass
val GlassFillStrongDark = Color(0xD41D1B17)     // ~83% elevated smoked glass
val GlassSheenTopDark = Color(0x1CF6F2E9)       // delicate cream top sheen
val GlassBorderHiDark = Color(0x42F6F2E9)       // crisp specular top-left rim
val GlassBorderEdgeDark = Color(0x2CD4B16A)     // brushed champagne bottom-right rim
val OrbGoldDark = Color(0x38D4B16A)
val OrbEmeraldDark = Color(0x282B6449)
val OrbWarmDark = Color(0x20C85947)
val DockSurfaceDark = Color(0xC9161412)         // floating smoked obsidian dock
val DockActivePillDark = Color(0x2ED4B16A)      // luminous champagne pill

@Immutable
data class LedgerPalette(
    val isDark: Boolean,
    val paper: Color,
    val paperBottom: Color,
    val paper2: Color,
    val paper3: Color,
    val paper4: Color,
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val ink4: Color,
    val ink5: Color,
    val accent: Color,
    val accent2: Color,
    val accentSoft: Color,
    val sage: Color,
    val sageSoft: Color,
    val amber: Color,
    val amberSoft: Color,
    val plum: Color,
    val plumSoft: Color,
    val line: Color,
    val line2: Color,
    val heroSurface: Color,
    val heroOnSurface: Color,
    val heroMuted: Color,
    val heroGold: Color,
    val heroLine: Color,
    val glassFill: Color,
    val glassFillStrong: Color,
    val glassSheenTop: Color,
    val glassBorderHighlight: Color,
    val glassBorderEdge: Color,
    val orbGold: Color,
    val orbEmerald: Color,
    val orbWarm: Color,
    val dockSurface: Color,
    val dockActivePill: Color,
    val scrimColor: Color
) {
    fun toneColor(tone: AccentTone): Color = when (tone) {
        AccentTone.TERRACOTTA -> accent
        AccentTone.SAGE -> sage
        AccentTone.AMBER -> amber
        AccentTone.PLUM -> plum
        AccentTone.INK -> ink2
    }

    fun toneSoftColor(tone: AccentTone): Color = when (tone) {
        AccentTone.TERRACOTTA -> accentSoft
        AccentTone.SAGE -> sageSoft
        AccentTone.AMBER -> amberSoft
        AccentTone.PLUM -> plumSoft
        AccentTone.INK -> paper3
    }

    val chartColors: List<Color>
        get() = listOf(amber, sage, accent, plum, ink3, accent2, ink4)
}

val LightLedgerPalette = LedgerPalette(
    isDark = false,
    paper = PaperLight,
    paperBottom = PaperLightBottom,
    paper2 = Paper2Light,
    paper3 = Paper3Light,
    paper4 = Paper4Light,
    ink = InkLight,
    ink2 = Ink2Light,
    ink3 = Ink3Light,
    ink4 = Ink4Light,
    ink5 = Ink5Light,
    accent = AccentLight,
    accent2 = Accent2Light,
    accentSoft = AccentSoftLight,
    sage = SageLight,
    sageSoft = SageSoftLight,
    amber = AmberLight,
    amberSoft = AmberSoftLight,
    plum = PlumLight,
    plumSoft = PlumSoftLight,
    line = LineLight,
    line2 = Line2Light,
    heroSurface = HeroObsidianLight,
    heroOnSurface = HeroIvoryText,
    heroMuted = HeroMutedText,
    heroGold = HeroChampagne,
    heroLine = HeroHairline,
    glassFill = GlassFillLight,
    glassFillStrong = GlassFillStrongLight,
    glassSheenTop = GlassSheenTopLight,
    glassBorderHighlight = GlassBorderHiLight,
    glassBorderEdge = GlassBorderEdgeLight,
    orbGold = OrbGoldLight,
    orbEmerald = OrbEmeraldLight,
    orbWarm = OrbWarmLight,
    dockSurface = DockSurfaceLight,
    dockActivePill = DockActivePillLight,
    scrimColor = PaperLight
)

val DarkLedgerPalette = LedgerPalette(
    isDark = true,
    paper = PaperDark,
    paperBottom = PaperDarkBottom,
    paper2 = Paper2Dark,
    paper3 = Paper3Dark,
    paper4 = Paper4Dark,
    ink = InkDark,
    ink2 = Ink2Dark,
    ink3 = Ink3Dark,
    ink4 = Ink4Dark,
    ink5 = Ink5Dark,
    accent = AccentDark,
    accent2 = Accent2Dark,
    accentSoft = AccentSoftDark,
    sage = SageDark,
    sageSoft = SageSoftDark,
    amber = AmberDark,
    amberSoft = AmberSoftDark,
    plum = PlumDark,
    plumSoft = PlumSoftDark,
    line = LineDark,
    line2 = Line2Dark,
    heroSurface = HeroObsidianDark,
    heroOnSurface = HeroIvoryText,
    heroMuted = HeroMutedText,
    heroGold = HeroChampagne,
    heroLine = HeroHairline,
    glassFill = GlassFillDark,
    glassFillStrong = GlassFillStrongDark,
    glassSheenTop = GlassSheenTopDark,
    glassBorderHighlight = GlassBorderHiDark,
    glassBorderEdge = GlassBorderEdgeDark,
    orbGold = OrbGoldDark,
    orbEmerald = OrbEmeraldDark,
    orbWarm = OrbWarmDark,
    dockSurface = DockSurfaceDark,
    dockActivePill = DockActivePillDark,
    scrimColor = PaperDark
)
