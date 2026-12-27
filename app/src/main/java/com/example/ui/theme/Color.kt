package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.game.PlayerColor

// Royal Walnut & Ivory Tabletop Palette
val EspressoDark = Color(0xFF1A110C)
val WalnutSurface = Color(0xFF281A13)
val WalnutElevated = Color(0xFF36241B)
val WalnutBorder = Color(0xFF523828)

val RoyalGold = Color(0xFFE6B55C)
val RoyalGoldBright = Color(0xFFFFD885)
val RoyalGoldDeep = Color(0xFFAC7D28)

val IvoryBoard = Color(0xFFFCF5E6)
val IvoryCell = Color(0xFFFFFBF2)
val IvoryCellBorder = Color(0xFFDCCBB0)
val IvoryText = Color(0xFFFAF2E4)
val MutedSand = Color(0xFFCBB9A1)

// Jewel-toned Ludo Player Colors
val LudoRed = Color(0xFFD9383A)
val LudoRedDeep = Color(0xFF91191B)
val LudoRedLight = Color(0xFFFF7577)
val LudoRedSoft = Color(0xFFFBE3E3)

val LudoGreen = Color(0xFF1E9E56)
val LudoGreenDeep = Color(0xFF106435)
val LudoGreenLight = Color(0xFF57D48C)
val LudoGreenSoft = Color(0xFFE1F5E9)

val LudoYellow = Color(0xFFE8A817)
val LudoYellowDeep = Color(0xFF9E6B04)
val LudoYellowLight = Color(0xFFFFD563)
val LudoYellowSoft = Color(0xFFFDF2D3)

val LudoBlue = Color(0xFF236CE0)
val LudoBlueDeep = Color(0xFF123F8E)
val LudoBlueLight = Color(0xFF66A0FF)
val LudoBlueSoft = Color(0xFFE0ECFD)

data class PlayerPalette(
    val primary: Color,
    val deep: Color,
    val light: Color,
    val soft: Color,
    val onPrimary: Color
)

fun PlayerColor.palette(): PlayerPalette = when (this) {
    PlayerColor.RED -> PlayerPalette(LudoRed, LudoRedDeep, LudoRedLight, LudoRedSoft, Color.White)
    PlayerColor.GREEN -> PlayerPalette(LudoGreen, LudoGreenDeep, LudoGreenLight, LudoGreenSoft, Color.White)
    PlayerColor.YELLOW -> PlayerPalette(LudoYellow, LudoYellowDeep, LudoYellowLight, LudoYellowSoft, Color(0xFF2B1C00))
    PlayerColor.BLUE -> PlayerPalette(LudoBlue, LudoBlueDeep, LudoBlueLight, LudoBlueSoft, Color.White)
}
