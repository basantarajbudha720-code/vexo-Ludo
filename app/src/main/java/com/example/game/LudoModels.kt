package com.example.game

import androidx.compose.runtime.Immutable

enum class PlayerColor(
    val startTrackIndex: Int,
    val displayOrder: Int,
    val englishName: String,
    val nepaliName: String
) {
    RED(startTrackIndex = 0, displayOrder = 0, englishName = "Red", nepaliName = "लाल"),
    GREEN(startTrackIndex = 13, displayOrder = 1, englishName = "Green", nepaliName = "हरियो"),
    YELLOW(startTrackIndex = 26, displayOrder = 2, englishName = "Yellow", nepaliName = "पहेँलो"),
    BLUE(startTrackIndex = 39, displayOrder = 3, englishName = "Blue", nepaliName = "निलो");

    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.EN -> englishName
        AppLanguage.NE -> nepaliName
    }

    companion object {
        val clockwiseOrder: List<PlayerColor> = listOf(RED, GREEN, YELLOW, BLUE)
    }
}

enum class PlayerType {
    HUMAN,
    BOT,
    OFF
}

enum class AppLanguage {
    EN,
    NE
}

enum class ScreenRoute {
    HOME,
    SETUP,
    GAME
}

enum class GamePhase {
    IDLE_ROLL,
    ROLLING,
    SELECT_TOKEN,
    MOVING,
    GAME_OVER
}

@Immutable
data class LudoToken(
    val id: String,
    val color: PlayerColor,
    val index: Int,
    /**
     * -1 = Inside home yard (base)
     * 0..50 = On main 52-cell outer loop
     * 51..55 = On player's colored home stretch
     * 56 = Reached center HOME triangle
     */
    val progress: Int = -1
) {
    val isInBase: Boolean get() = progress == -1
    val isFinished: Boolean get() = progress == FINISH_PROGRESS
    val isOnMainTrack: Boolean get() = progress in 0..50
    val isInHomeLane: Boolean get() = progress in 51..55

    val trackIndex: Int?
        get() = if (isOnMainTrack) (color.startTrackIndex + progress) % TRACK_LENGTH else null

    companion object {
        const val BASE_PROGRESS = -1
        const val START_PROGRESS = 0
        const val HOME_LANE_START = 51
        const val FINISH_PROGRESS = 56
        const val TRACK_LENGTH = 52
    }
}

@Immutable
data class LudoPlayer(
    val color: PlayerColor,
    val name: String,
    val type: PlayerType,
    val tokens: List<LudoToken> = List(4) { idx ->
        LudoToken(id = "${color.name}_$idx", color = color, index = idx)
    },
    val finishRank: Int? = null,
    val capturesMade: Int = 0,
    val sixesRolled: Int = 0,
    val turnsTaken: Int = 0
) {
    val finishedCount: Int get() = tokens.count { it.isFinished }
    val inBaseCount: Int get() = tokens.count { it.isInBase }
    val activeOnBoardCount: Int get() = tokens.count { !it.isInBase && !it.isFinished }
    val hasWon: Boolean get() = finishedCount == 4
}

@Immutable
data class GameRules(
    val tripleSixForfeits: Boolean = true,
    val bonusOnCapture: Boolean = true,
    val autoMoveSingleOption: Boolean = true,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true
)

@Immutable
data class SeatConfig(
    val color: PlayerColor,
    val name: String,
    val type: PlayerType
)

@Immutable
data class CaptureBurst(
    val id: Long,
    val gridX: Float,
    val gridY: Float,
    val color: PlayerColor
)

@Immutable
data class LudoBanner(
    val id: Long,
    val text: String,
    val accentColor: PlayerColor? = null,
    val isHighlight: Boolean = false
)

@Immutable
data class MatchStats(
    val totalTurns: Int = 0,
    val totalCaptures: Int = 0
)

@Immutable
data class LudoUiState(
    val screen: ScreenRoute = ScreenRoute.HOME,
    val language: AppLanguage = AppLanguage.EN,
    val rules: GameRules = GameRules(),
    val seatConfigs: List<SeatConfig> = defaultSeatConfigs(AppLanguage.EN),
    val players: List<LudoPlayer> = emptyList(),
    val currentTurnColor: PlayerColor = PlayerColor.RED,
    val phase: GamePhase = GamePhase.IDLE_ROLL,
    val diceValue: Int = 6,
    val displayedDiceFace: Int = 6,
    val recentRolls: List<Pair<PlayerColor, Int>> = emptyList(),
    val consecutiveSixes: Int = 0,
    val movableTokenIds: Set<String> = emptySet(),
    val statusMessage: String = "",
    val banner: LudoBanner? = null,
    val captureBurst: CaptureBurst? = null,
    val rankings: List<PlayerColor> = emptyList(),
    val matchStats: MatchStats = MatchStats(),
    val hasActiveGame: Boolean = false,
    val showRulesSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showWinnerDialog: Boolean = false,
    val showExitConfirmDialog: Boolean = false,
    val setupModeTag: String = "CUSTOM"
) {
    val activePlayers: List<LudoPlayer>
        get() = players.filter { it.type != PlayerType.OFF }

    val currentPlayer: LudoPlayer?
        get() = players.firstOrNull { it.color == currentTurnColor }

    fun playerByColor(color: PlayerColor): LudoPlayer? =
        players.firstOrNull { it.color == color }

    val activeSeatCount: Int
        get() = seatConfigs.count { it.type != PlayerType.OFF }

    companion object {
        fun defaultSeatConfigs(language: AppLanguage): List<SeatConfig> = listOf(
            SeatConfig(PlayerColor.RED, LudoStrings.get(language).playerDefaultName(PlayerColor.RED, PlayerType.HUMAN), PlayerType.HUMAN),
            SeatConfig(PlayerColor.GREEN, LudoStrings.get(language).playerDefaultName(PlayerColor.GREEN, PlayerType.BOT), PlayerType.BOT),
            SeatConfig(PlayerColor.YELLOW, LudoStrings.get(language).playerDefaultName(PlayerColor.YELLOW, PlayerType.BOT), PlayerType.BOT),
            SeatConfig(PlayerColor.BLUE, LudoStrings.get(language).playerDefaultName(PlayerColor.BLUE, PlayerType.BOT), PlayerType.BOT)
        )
    }
}
