package com.example.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.ui.theme.CardArcticFrost
import com.example.ui.theme.CardArcticFrostPrism
import com.example.ui.theme.CardCarbonWeave
import com.example.ui.theme.CardCarbonWeavePattern
import com.example.ui.theme.CardChampagneSilk
import com.example.ui.theme.CardChampagneSilkText
import com.example.ui.theme.CardChampagneSilkWeave
import com.example.ui.theme.CardCobaltBlueprint
import com.example.ui.theme.CardCobaltBlueprintArc
import com.example.ui.theme.CardCobaltBlueprintGrid
import com.example.ui.theme.CardCrimsonGrid
import com.example.ui.theme.CardCrimsonGridPattern
import com.example.ui.theme.CardCyberYellow
import com.example.ui.theme.CardCyberYellowPattern
import com.example.ui.theme.CardDarkSlate
import com.example.ui.theme.CardDeepTeal
import com.example.ui.theme.CardDeepTealChevron
import com.example.ui.theme.CardDotMint
import com.example.ui.theme.CardDotMintPattern
import com.example.ui.theme.CardElectricIndigo
import com.example.ui.theme.CardElectricIndigoLattice
import com.example.ui.theme.CardEmerald
import com.example.ui.theme.CardEmeraldNoir
import com.example.ui.theme.CardEmeraldNoirCrest
import com.example.ui.theme.CardEmeraldNoirText
import com.example.ui.theme.CardEspressoCream
import com.example.ui.theme.CardEspressoCreamBand
import com.example.ui.theme.CardGoldMetal
import com.example.ui.theme.CardGoldMetalPattern
import com.example.ui.theme.CardGraphiteMono
import com.example.ui.theme.CardGraphiteMonoGrid
import com.example.ui.theme.CardHatchedBg
import com.example.ui.theme.CardHatchedLine
import com.example.ui.theme.CardIvoryPearl
import com.example.ui.theme.CardIvoryPearlText
import com.example.ui.theme.CardIvoryPearlWave
import com.example.ui.theme.CardLavenderHaze
import com.example.ui.theme.CardLavenderHazeDot
import com.example.ui.theme.CardLimePop
import com.example.ui.theme.CardLimePopAccent
import com.example.ui.theme.CardMatchaStripe
import com.example.ui.theme.CardMatchaStripeBand
import com.example.ui.theme.CardMidnightNeon
import com.example.ui.theme.CardMidnightNeonBlue
import com.example.ui.theme.CardMidnightNeonOrange
import com.example.ui.theme.CardMidnightVelvet
import com.example.ui.theme.CardMidnightVelvetLattice
import com.example.ui.theme.CardMidnightVelvetText
import com.example.ui.theme.CardObsidianGold
import com.example.ui.theme.CardObsidianGoldCorner
import com.example.ui.theme.CardObsidianGoldFrame
import com.example.ui.theme.CardObsidianGoldText
import com.example.ui.theme.CardOrange
import com.example.ui.theme.CardPeachSherbet
import com.example.ui.theme.CardPeachSherbetRays
import com.example.ui.theme.CardPlatinumSlate
import com.example.ui.theme.CardPlatinumSlateGrooves
import com.example.ui.theme.CardPlatinumSlateText
import com.example.ui.theme.CardPlumNoir
import com.example.ui.theme.CardPlumNoirDot
import com.example.ui.theme.CardRoseQuartz
import com.example.ui.theme.CardRoseQuartzPattern
import com.example.ui.theme.CardRoyalBurgundy
import com.example.ui.theme.CardRoyalBurgundyPinstripe
import com.example.ui.theme.CardSageOlive
import com.example.ui.theme.CardSageOliveTriangle
import com.example.ui.theme.CardSkyBlue
import com.example.ui.theme.CardSteelBlue
import com.example.ui.theme.CardSteelBlueArc
import com.example.ui.theme.CardSunsetCoral
import com.example.ui.theme.CardSunsetCoralSplit
import com.example.ui.theme.CardTerracottaClay
import com.example.ui.theme.CardTerracottaClayArc
import com.example.ui.theme.CardTitaniumSilver
import com.example.ui.theme.CardTitaniumSilverLine
import com.example.ui.theme.CardViolet

enum class CardPattern(val displayName: String) {
    NONE("Solid"),
    DIAGONAL("Diagonal"),
    DOTS("Dot Matrix"),
    GRID("Grid"),
    CROSSHATCH("Carbon Weave"),
    WAVES("Waves"),
    BLUEPRINT("Blueprint"),
    VERTICAL_BANDS("Vertical Bands"),
    BRUSHED("Brushed Metal"),
    ARCS("Concentric Arcs"),
    HALFTONE("Halftone"),
    DUAL_EDGE("Dual Edge"),
    GRAPH_GRID("Graph Grid"),
    DUOTONE_SPLIT("Duotone Split"),
    CHEVRON("Chevron Waves"),
    CORNER_TRIANGLES("Corner Triangles"),
    DIAMOND("Diamond Lattice"),
    PRISM_FACETS("Prism Facets"),
    UPPER_BAND("Upper Band"),
    CORNER_CHECKER("Checker Accent"),
    PINSTRIPE("Pinstripe"),
    RADAR_ARCS("Radar Arcs"),
    SUNBURST_RAYS("Sunburst Rays"),
    LUXURY_FRAME("Gilded Frame"),
    SILK_CONTOURS("Silk Contours"),
    FINE_LATTICE("Fine Lattice"),
    LINEN_WEAVE("Linen Weave"),
    CREST_SASH("Sovereign Crest"),
    VERTICAL_GROOVES("Milled Grooves")
}

enum class CardColorTheme(
    val title: String,
    val primaryColor: Color,
    val textColor: Color,
    val pattern: CardPattern = CardPattern.NONE,
    val patternColor: Color = Color.Transparent,
    val secondaryPatternColor: Color = Color.Transparent,
    val hexCode: String
) {
    BLUE(
        title = "Sky Blue",
        primaryColor = CardSkyBlue,
        textColor = Color(0xFF111111),
        hexCode = "#91C8FC"
    ),
    ORANGE(
        title = "Vibrant Orange",
        primaryColor = CardOrange,
        textColor = Color.White,
        hexCode = "#FF5A2B"
    ),
    DARK_SLATE(
        title = "Dark Slate",
        primaryColor = CardDarkSlate,
        textColor = Color.White,
        hexCode = "#23272D"
    ),
    PATTERNED(
        title = "Patterned Slate",
        primaryColor = CardHatchedBg,
        textColor = Color(0xFF111111),
        pattern = CardPattern.DIAGONAL,
        patternColor = CardHatchedLine.copy(alpha = 0.5f),
        hexCode = "#EAEAE6"
    ),
    EMERALD(
        title = "Forest Emerald",
        primaryColor = CardEmerald,
        textColor = Color.White,
        hexCode = "#385E48"
    ),
    VIOLET(
        title = "Deep Violet",
        primaryColor = CardViolet,
        textColor = Color.White,
        hexCode = "#5E48C8"
    ),
    GOLD_METAL(
        title = "Brushed Gold",
        primaryColor = CardGoldMetal,
        textColor = Color(0xFF111111),
        pattern = CardPattern.DIAGONAL,
        patternColor = CardGoldMetalPattern,
        hexCode = "#F2C94C"
    ),
    DOT_MINT(
        title = "Dot Matrix Mint",
        primaryColor = CardDotMint,
        textColor = Color(0xFF111111),
        pattern = CardPattern.DOTS,
        patternColor = CardDotMintPattern,
        hexCode = "#A8E6CF"
    ),
    CRIMSON_GRID(
        title = "Crimson Grid",
        primaryColor = CardCrimsonGrid,
        textColor = Color.White,
        pattern = CardPattern.GRID,
        patternColor = CardCrimsonGridPattern,
        hexCode = "#E63946"
    ),
    CYBER_YELLOW(
        title = "Cyber Yellow",
        primaryColor = CardCyberYellow,
        textColor = Color(0xFF111111),
        pattern = CardPattern.DIAGONAL,
        patternColor = CardCyberYellowPattern,
        hexCode = "#FFD166"
    ),
    CARBON_WEAVE(
        title = "Carbon Obsidian",
        primaryColor = CardCarbonWeave,
        textColor = Color(0xFFF4F4F2),
        pattern = CardPattern.CROSSHATCH,
        patternColor = CardCarbonWeavePattern,
        hexCode = "#16181D"
    ),
    ROSE_QUARTZ(
        title = "Blush Coral",
        primaryColor = CardRoseQuartz,
        textColor = Color(0xFF111111),
        pattern = CardPattern.WAVES,
        patternColor = CardRoseQuartzPattern,
        hexCode = "#FFB5C2"
    ),
    COBALT_BLUEPRINT(
        title = "Cobalt Blueprint",
        primaryColor = CardCobaltBlueprint,
        textColor = Color.White,
        pattern = CardPattern.BLUEPRINT,
        patternColor = CardCobaltBlueprintGrid,
        secondaryPatternColor = CardCobaltBlueprintArc,
        hexCode = "#1D4ED8"
    ),
    MATCHA_STRIPE(
        title = "Matcha Cream",
        primaryColor = CardMatchaStripe,
        textColor = Color(0xFF111111),
        pattern = CardPattern.VERTICAL_BANDS,
        patternColor = CardMatchaStripeBand,
        hexCode = "#D9ED92"
    ),
    TITANIUM_SILVER(
        title = "Brushed Titanium",
        primaryColor = CardTitaniumSilver,
        textColor = Color(0xFF111111),
        pattern = CardPattern.BRUSHED,
        patternColor = CardTitaniumSilverLine,
        hexCode = "#D4D7DD"
    ),
    TERRACOTTA_CLAY(
        title = "Terracotta Clay",
        primaryColor = CardTerracottaClay,
        textColor = Color(0xFF111111),
        pattern = CardPattern.ARCS,
        patternColor = CardTerracottaClayArc,
        hexCode = "#E07A5F"
    ),
    LAVENDER_HAZE(
        title = "Lavender Haze",
        primaryColor = CardLavenderHaze,
        textColor = Color(0xFF111111),
        pattern = CardPattern.HALFTONE,
        patternColor = CardLavenderHazeDot,
        hexCode = "#D8BBFF"
    ),
    MIDNIGHT_NEON(
        title = "Midnight Neon",
        primaryColor = CardMidnightNeon,
        textColor = Color(0xFFF4F4F2),
        pattern = CardPattern.DUAL_EDGE,
        patternColor = CardMidnightNeonOrange,
        secondaryPatternColor = CardMidnightNeonBlue,
        hexCode = "#0E1015"
    ),
    GRAPHITE_MONO(
        title = "Monochrome Grid",
        primaryColor = CardGraphiteMono,
        textColor = Color(0xFF111111),
        pattern = CardPattern.GRAPH_GRID,
        patternColor = CardGraphiteMonoGrid,
        hexCode = "#F8F9FA"
    ),
    SUNSET_CORAL(
        title = "Sunset Duotone",
        primaryColor = CardSunsetCoral,
        textColor = Color(0xFF111111),
        pattern = CardPattern.DUOTONE_SPLIT,
        patternColor = CardSunsetCoralSplit,
        hexCode = "#FF6B4A"
    ),
    DEEP_TEAL(
        title = "Oceanic Teal",
        primaryColor = CardDeepTeal,
        textColor = Color.White,
        pattern = CardPattern.CHEVRON,
        patternColor = CardDeepTealChevron,
        hexCode = "#0F4C5C"
    ),
    SAGE_OLIVE(
        title = "Sage Olive",
        primaryColor = CardSageOlive,
        textColor = Color(0xFF111111),
        pattern = CardPattern.CORNER_TRIANGLES,
        patternColor = CardSageOliveTriangle,
        hexCode = "#A3B18A"
    ),
    PLUM_NOIR(
        title = "Velvet Plum",
        primaryColor = CardPlumNoir,
        textColor = Color(0xFFF4F4F2),
        pattern = CardPattern.HALFTONE,
        patternColor = CardPlumNoirDot,
        hexCode = "#3C1642"
    ),
    ELECTRIC_INDIGO(
        title = "Electric Indigo",
        primaryColor = CardElectricIndigo,
        textColor = Color.White,
        pattern = CardPattern.DIAMOND,
        patternColor = CardElectricIndigoLattice,
        hexCode = "#4338CA"
    ),
    ARCTIC_FROST(
        title = "Arctic Frost",
        primaryColor = CardArcticFrost,
        textColor = Color(0xFF111111),
        pattern = CardPattern.PRISM_FACETS,
        patternColor = CardArcticFrostPrism,
        hexCode = "#E0F2FE"
    ),
    ESPRESSO_CREAM(
        title = "Espresso Roast",
        primaryColor = CardEspressoCream,
        textColor = Color(0xFFF5F5F3),
        pattern = CardPattern.UPPER_BAND,
        patternColor = CardEspressoCreamBand,
        hexCode = "#3E2723"
    ),
    LIME_POP(
        title = "Acid Lime",
        primaryColor = CardLimePop,
        textColor = Color(0xFF111111),
        pattern = CardPattern.CORNER_CHECKER,
        patternColor = CardLimePopAccent,
        hexCode = "#D9F99D"
    ),
    ROYAL_BURGUNDY(
        title = "Royal Burgundy",
        primaryColor = CardRoyalBurgundy,
        textColor = Color.White,
        pattern = CardPattern.PINSTRIPE,
        patternColor = CardRoyalBurgundyPinstripe,
        hexCode = "#6B1D2F"
    ),
    STEEL_BLUE(
        title = "Nordic Steel",
        primaryColor = CardSteelBlue,
        textColor = Color.White,
        pattern = CardPattern.RADAR_ARCS,
        patternColor = CardSteelBlueArc,
        hexCode = "#64748B"
    ),
    PEACH_SHERBET(
        title = "Peach Sherbet",
        primaryColor = CardPeachSherbet,
        textColor = Color(0xFF111111),
        pattern = CardPattern.SUNBURST_RAYS,
        patternColor = CardPeachSherbetRays,
        hexCode = "#FED7AA"
    ),
    OBSIDIAN_GOLD(
        title = "Obsidian Gold",
        primaryColor = CardObsidianGold,
        textColor = CardObsidianGoldText,
        pattern = CardPattern.LUXURY_FRAME,
        patternColor = CardObsidianGoldFrame,
        secondaryPatternColor = CardObsidianGoldCorner,
        hexCode = "#121316"
    ),
    IVORY_PEARL(
        title = "Ivory Pearl",
        primaryColor = CardIvoryPearl,
        textColor = CardIvoryPearlText,
        pattern = CardPattern.SILK_CONTOURS,
        patternColor = CardIvoryPearlWave,
        hexCode = "#F9F6EE"
    ),
    MIDNIGHT_VELVET(
        title = "Midnight Velvet",
        primaryColor = CardMidnightVelvet,
        textColor = CardMidnightVelvetText,
        pattern = CardPattern.FINE_LATTICE,
        patternColor = CardMidnightVelvetLattice,
        hexCode = "#0F172A"
    ),
    CHAMPAGNE_SILK(
        title = "Champagne Silk",
        primaryColor = CardChampagneSilk,
        textColor = CardChampagneSilkText,
        pattern = CardPattern.LINEN_WEAVE,
        patternColor = CardChampagneSilkWeave,
        hexCode = "#E8DCC8"
    ),
    EMERALD_NOIR(
        title = "Emerald Noir",
        primaryColor = CardEmeraldNoir,
        textColor = CardEmeraldNoirText,
        pattern = CardPattern.CREST_SASH,
        patternColor = CardEmeraldNoirCrest,
        hexCode = "#0D2B22"
    ),
    PLATINUM_SLATE(
        title = "Platinum Slate",
        primaryColor = CardPlatinumSlate,
        textColor = CardPlatinumSlateText,
        pattern = CardPattern.VERTICAL_GROOVES,
        patternColor = CardPlatinumSlateGrooves,
        hexCode = "#2E323B"
    );

    val isPatterned: Boolean
        get() = pattern != CardPattern.NONE

    val isDarkCard: Boolean
        get() = textColor.luminance() > 0.5f

    companion object {
        fun fromNameOrNull(value: String?): CardColorTheme? {
            val normalized = value?.trim()?.takeIf { it.isNotEmpty() } ?: return null
            return entries.firstOrNull { it.name.equals(normalized, ignoreCase = true) }
                ?: entries.firstOrNull { it.title.equals(normalized, ignoreCase = true) }
                ?: entries.firstOrNull { it.hexCode.equals(normalized, ignoreCase = true) }
        }

        fun fromName(name: String?): CardColorTheme {
            return fromNameOrNull(name) ?: BLUE
        }

        fun resolveFromBackup(
            themeId: String? = null,
            title: String? = null,
            hexCode: String? = null
        ): CardColorTheme {
            return fromNameOrNull(themeId)
                ?: fromNameOrNull(title)
                ?: fromNameOrNull(hexCode)
                ?: BLUE
        }
    }
}
