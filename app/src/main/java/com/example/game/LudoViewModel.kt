package com.example.game

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectsManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class LudoViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("ludo_royal_prefs", Context.MODE_PRIVATE)
    private val soundManager = SoundEffectsManager()
    private val random = Random(System.currentTimeMillis())

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<LudoUiState> = _uiState.asStateFlow()

    private var turnJob: Job? = null
    private var bannerJob: Job? = null
    private var burstJob: Job? = null
    private var eventIdCounter = 1L

    private fun loadInitialState(): LudoUiState {
        val langName = prefs.getString("language", AppLanguage.EN.name) ?: AppLanguage.EN.name
        val language = runCatching { AppLanguage.valueOf(langName) }.getOrDefault(AppLanguage.EN)
        val rules = GameRules(
            tripleSixForfeits = prefs.getBoolean("triple_six", true),
            bonusOnCapture = prefs.getBoolean("bonus_capture", true),
            autoMoveSingleOption = prefs.getBoolean("auto_move", true),
            soundEnabled = prefs.getBoolean("sound", true),
            hapticsEnabled = prefs.getBoolean("haptics", true)
        )
        return LudoUiState(
            language = language,
            rules = rules,
            seatConfigs = LudoUiState.defaultSeatConfigs(language),
            statusMessage = LudoStrings.get(language).tapDiceToRoll
        )
    }

    private fun persistPrefs(language: AppLanguage, rules: GameRules) {
        prefs.edit()
            .putString("language", language.name)
            .putBoolean("triple_six", rules.tripleSixForfeits)
            .putBoolean("bonus_capture", rules.bonusOnCapture)
            .putBoolean("auto_move", rules.autoMoveSingleOption)
            .putBoolean("sound", rules.soundEnabled)
            .putBoolean("haptics", rules.hapticsEnabled)
            .apply()
    }

    // ---- Preferences & Navigation ----

    fun toggleLanguage() {
        _uiState.update { state ->
            val nextLang = if (state.language == AppLanguage.EN) AppLanguage.NE else AppLanguage.EN
            persistPrefs(nextLang, state.rules)
            val strings = LudoStrings.get(nextLang)
            val updatedSeats = state.seatConfigs.map { seat ->
                val wasDefault = seat.name == LudoStrings.get(state.language).playerDefaultName(seat.color, seat.type) ||
                    seat.name.isBlank()
                if (wasDefault) seat.copy(name = strings.playerDefaultName(seat.color, seat.type)) else seat
            }
            val updatedPlayers = state.players.map { player ->
                val wasDefault = player.name == LudoStrings.get(state.language).playerDefaultName(player.color, player.type)
                if (wasDefault) player.copy(name = strings.playerDefaultName(player.color, player.type)) else player
            }
            state.copy(
                language = nextLang,
                seatConfigs = updatedSeats,
                players = updatedPlayers,
                statusMessage = when (state.phase) {
                    GamePhase.IDLE_ROLL -> strings.tapDiceToRoll
                    GamePhase.ROLLING -> strings.rolling
                    GamePhase.SELECT_TOKEN -> strings.pickTokenToMove
                    GamePhase.MOVING -> strings.movingToken
                    GamePhase.GAME_OVER -> strings.winnerTitle
                }
            )
        }
    }

    fun toggleSound() = updateRules { it.copy(soundEnabled = !it.soundEnabled) }
    fun toggleHaptics() = updateRules { it.copy(hapticsEnabled = !it.hapticsEnabled) }
    fun toggleTripleSixRule() = updateRules { it.copy(tripleSixForfeits = !it.tripleSixForfeits) }
    fun toggleBonusOnCapture() = updateRules { it.copy(bonusOnCapture = !it.bonusOnCapture) }
    fun toggleAutoMove() = updateRules { it.copy(autoMoveSingleOption = !it.autoMoveSingleOption) }

    private fun updateRules(transform: (GameRules) -> GameRules) {
        _uiState.update { state ->
            val nextRules = transform(state.rules)
            persistPrefs(state.language, nextRules)
            state.copy(rules = nextRules)
        }
    }

    fun setShowRules(show: Boolean) {
        _uiState.update { it.copy(showRulesSheet = show) }
    }

    fun setShowSettings(show: Boolean) {
        _uiState.update { it.copy(showSettingsSheet = show) }
    }

    fun setShowExitConfirm(show: Boolean) {
        _uiState.update { it.copy(showExitConfirmDialog = show) }
    }

    fun openHome() {
        _uiState.update {
            it.copy(
                screen = ScreenRoute.HOME,
                showExitConfirmDialog = false,
                showWinnerDialog = false
            )
        }
    }

    fun resumeGame() {
        val state = _uiState.value
        if (!state.hasActiveGame) return
        _uiState.update { it.copy(screen = ScreenRoute.GAME) }
        maybeTriggerBotTurn()
    }

    fun openSetup(presetMode: String = "CUSTOM") {
        val lang = _uiState.value.language
        val strings = LudoStrings.get(lang)
        val presetSeats = when (presetMode) {
            "PASS_PLAY" -> listOf(
                SeatConfig(PlayerColor.RED, strings.playerDefaultName(PlayerColor.RED, PlayerType.HUMAN), PlayerType.HUMAN),
                SeatConfig(PlayerColor.GREEN, strings.playerDefaultName(PlayerColor.GREEN, PlayerType.HUMAN), PlayerType.HUMAN),
                SeatConfig(PlayerColor.YELLOW, strings.playerDefaultName(PlayerColor.YELLOW, PlayerType.HUMAN), PlayerType.HUMAN),
                SeatConfig(PlayerColor.BLUE, strings.playerDefaultName(PlayerColor.BLUE, PlayerType.HUMAN), PlayerType.HUMAN)
            )
            else -> _uiState.value.seatConfigs
        }
        _uiState.update {
            it.copy(
                screen = ScreenRoute.SETUP,
                seatConfigs = presetSeats,
                setupModeTag = presetMode
            )
        }
    }

    fun startQuickVsBots() {
        val lang = _uiState.value.language
        val strings = LudoStrings.get(lang)
        val seats = listOf(
            SeatConfig(PlayerColor.RED, if (lang == AppLanguage.EN) "You" else "तपाईं", PlayerType.HUMAN),
            SeatConfig(PlayerColor.GREEN, strings.playerDefaultName(PlayerColor.GREEN, PlayerType.BOT), PlayerType.BOT),
            SeatConfig(PlayerColor.YELLOW, strings.playerDefaultName(PlayerColor.YELLOW, PlayerType.BOT), PlayerType.BOT),
            SeatConfig(PlayerColor.BLUE, strings.playerDefaultName(PlayerColor.BLUE, PlayerType.BOT), PlayerType.BOT)
        )
        startMatchWithSeats(seats)
    }

    fun applySetupPreset(playerCount: Int) {
        val state = _uiState.value
        val strings = LudoStrings.get(state.language)
        val defaultHuman = state.setupModeTag == "PASS_PLAY"
        val secondType = if (defaultHuman) PlayerType.HUMAN else PlayerType.BOT

        val seats = when (playerCount) {
            2 -> listOf(
                SeatConfig(PlayerColor.RED, strings.playerDefaultName(PlayerColor.RED, PlayerType.HUMAN), PlayerType.HUMAN),
                SeatConfig(PlayerColor.GREEN, strings.playerDefaultName(PlayerColor.GREEN, PlayerType.OFF), PlayerType.OFF),
                SeatConfig(PlayerColor.YELLOW, strings.playerDefaultName(PlayerColor.YELLOW, secondType), secondType),
                SeatConfig(PlayerColor.BLUE, strings.playerDefaultName(PlayerColor.BLUE, PlayerType.OFF), PlayerType.OFF)
            )
            3 -> listOf(
                SeatConfig(PlayerColor.RED, strings.playerDefaultName(PlayerColor.RED, PlayerType.HUMAN), PlayerType.HUMAN),
                SeatConfig(PlayerColor.GREEN, strings.playerDefaultName(PlayerColor.GREEN, secondType), secondType),
                SeatConfig(PlayerColor.YELLOW, strings.playerDefaultName(PlayerColor.YELLOW, secondType), secondType),
                SeatConfig(PlayerColor.BLUE, strings.playerDefaultName(PlayerColor.BLUE, PlayerType.OFF), PlayerType.OFF)
            )
            else -> listOf(
                SeatConfig(PlayerColor.RED, strings.playerDefaultName(PlayerColor.RED, PlayerType.HUMAN), PlayerType.HUMAN),
                SeatConfig(PlayerColor.GREEN, strings.playerDefaultName(PlayerColor.GREEN, secondType), secondType),
                SeatConfig(PlayerColor.YELLOW, strings.playerDefaultName(PlayerColor.YELLOW, secondType), secondType),
                SeatConfig(PlayerColor.BLUE, strings.playerDefaultName(PlayerColor.BLUE, secondType), secondType)
            )
        }
        _uiState.update { it.copy(seatConfigs = seats) }
    }

    fun cycleSeatType(color: PlayerColor) {
        _uiState.update { state ->
            val strings = LudoStrings.get(state.language)
            val updated = state.seatConfigs.map { seat ->
                if (seat.color != color) return@map seat
                val nextType = when (seat.type) {
                    PlayerType.HUMAN -> PlayerType.BOT
                    PlayerType.BOT -> PlayerType.OFF
                    PlayerType.OFF -> PlayerType.HUMAN
                }
                val isPrevDefault = seat.name == strings.playerDefaultName(seat.color, seat.type) ||
                    seat.name == "You" || seat.name == "तपाईं"
                val nextName = if (isPrevDefault) {
                    strings.playerDefaultName(seat.color, nextType)
                } else {
                    seat.name
                }
                seat.copy(type = nextType, name = nextName)
            }
            // Guarantee at least 2 active seats
            if (updated.count { it.type != PlayerType.OFF } < 2) {
                state
            } else {
                state.copy(seatConfigs = updated)
            }
        }
    }

    fun setSeatName(color: PlayerColor, name: String) {
        _uiState.update { state ->
            val trimmed = name.take(14)
            state.copy(
                seatConfigs = state.seatConfigs.map { seat ->
                    if (seat.color == color) seat.copy(name = trimmed) else seat
                }
            )
        }
    }

    fun startConfiguredMatch() {
        val seats = _uiState.value.seatConfigs
        if (seats.count { it.type != PlayerType.OFF } < 2) return
        startMatchWithSeats(seats)
    }

    fun restartMatch() {
        val currentPlayers = _uiState.value.players
        if (currentPlayers.isEmpty()) return
        val seats = currentPlayers.map { SeatConfig(it.color, it.name, it.type) }
        startMatchWithSeats(seats)
    }

    private fun startMatchWithSeats(seats: List<SeatConfig>) {
        turnJob?.cancel()
        bannerJob?.cancel()
        burstJob?.cancel()

        val strings = LudoStrings.get(_uiState.value.language)
        val players = seats.map { seat ->
            val displayName = seat.name.ifBlank { strings.playerDefaultName(seat.color, seat.type) }
            LudoPlayer(color = seat.color, name = displayName, type = seat.type)
        }
        val firstActive = PlayerColor.clockwiseOrder.first { color ->
            players.any { it.color == color && it.type != PlayerType.OFF }
        }

        _uiState.update { state ->
            state.copy(
                screen = ScreenRoute.GAME,
                seatConfigs = seats,
                players = players,
                currentTurnColor = firstActive,
                phase = GamePhase.IDLE_ROLL,
                diceValue = 6,
                displayedDiceFace = 6,
                recentRolls = emptyList(),
                consecutiveSixes = 0,
                movableTokenIds = emptySet(),
                statusMessage = strings.tapDiceToRoll,
                banner = null,
                captureBurst = null,
                rankings = emptyList(),
                matchStats = MatchStats(),
                hasActiveGame = true,
                showWinnerDialog = false,
                showExitConfirmDialog = false
            )
        }
        maybeTriggerBotTurn()
    }

    fun keepPlayingAfterWin() {
        _uiState.update { state ->
            state.copy(showWinnerDialog = false)
        }
        val state = _uiState.value
        val unfinished = state.activePlayers.filter { !it.hasWon }
        if (unfinished.size <= 1) {
            return
        }
        if (state.currentPlayer?.hasWon == true) {
            advanceToNextTurn()
        } else {
            maybeTriggerBotTurn()
        }
    }

    // ---- Core Gameplay Loop ----

    fun onDiceTapped() {
        val state = _uiState.value
        if (state.screen != ScreenRoute.GAME) return
        if (state.phase != GamePhase.IDLE_ROLL) return
        val player = state.currentPlayer ?: return
        if (player.type != PlayerType.HUMAN || player.hasWon) return
        rollDiceInternal()
    }

    private fun rollDiceInternal() {
        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            val state = _uiState.value
            val currentPlayer = state.currentPlayer ?: return@launch
            val strings = LudoStrings.get(state.language)

            _uiState.update {
                it.copy(
                    phase = GamePhase.ROLLING,
                    movableTokenIds = emptySet(),
                    statusMessage = strings.rolling
                )
            }

            // Crisp animated tumble sequence
            val finalRoll = random.nextInt(1, 7)
            val rollFrames = 9
            repeat(rollFrames) { frame ->
                val fakeFace = ((finalRoll + frame * 2 + random.nextInt(1, 6)) % 6) + 1
                _uiState.update { it.copy(displayedDiceFace = fakeFace) }
                if (state.rules.soundEnabled && frame % 2 == 0) {
                    soundManager.playDiceTick()
                }
                delay(55L + frame * 12L)
            }

            val updatedRolls = (listOf(currentPlayer.color to finalRoll) + _uiState.value.recentRolls).take(5)
            val newConsecutiveSixes = if (finalRoll == 6) _uiState.value.consecutiveSixes + 1 else 0

            val updatedPlayers = _uiState.value.players.map { p ->
                if (p.color == currentPlayer.color) {
                    p.copy(
                        turnsTaken = p.turnsTaken + 1,
                        sixesRolled = p.sixesRolled + if (finalRoll == 6) 1 else 0
                    )
                } else {
                    p
                }
            }

            _uiState.update {
                it.copy(
                    players = updatedPlayers,
                    diceValue = finalRoll,
                    displayedDiceFace = finalRoll,
                    recentRolls = updatedRolls,
                    consecutiveSixes = newConsecutiveSixes,
                    matchStats = it.matchStats.copy(totalTurns = it.matchStats.totalTurns + 1)
                )
            }

            if (_uiState.value.rules.soundEnabled) {
                soundManager.playDiceLand()
            }

            // Check Triple-Six forfeit rule
            if (_uiState.value.rules.tripleSixForfeits && newConsecutiveSixes >= 3) {
                if (_uiState.value.rules.soundEnabled) soundManager.playForfeit()
                showBanner(strings.tripleSixForfeit, currentPlayer.color, isHighlight = true)
                _uiState.update { it.copy(statusMessage = strings.tripleSixForfeit, consecutiveSixes = 0) }
                delay(1100L)
                advanceToNextTurn()
                return@launch
            }

            val refreshedPlayer = _uiState.value.playerByColor(currentPlayer.color) ?: return@launch
            val movableTokens = computeMovableTokens(refreshedPlayer, finalRoll)

            if (movableTokens.isEmpty()) {
                showBanner(strings.noValidMove, currentPlayer.color, isHighlight = false)
                _uiState.update { it.copy(statusMessage = strings.noValidMove) }
                delay(780L)
                advanceToNextTurn()
                return@launch
            }

            if (finalRoll == 6 && _uiState.value.rules.soundEnabled) {
                soundManager.playSixBonus()
            }

            // If Bot, think briefly then pick the smartest token.
            if (refreshedPlayer.type == PlayerType.BOT) {
                _uiState.update {
                    it.copy(
                        phase = GamePhase.SELECT_TOKEN,
                        movableTokenIds = movableTokens.map { t -> t.id }.toSet(),
                        statusMessage = strings.botThinking
                    )
                }
                delay(520L)
                val chosen = LudoBotAi.chooseBestToken(
                    player = refreshedPlayer,
                    diceValue = finalRoll,
                    movableTokens = movableTokens,
                    allPlayers = _uiState.value.players
                )
                executeMove(chosen, finalRoll)
                return@launch
            }

            // Human auto-move if enabled and only 1 logical option (or all movable tokens share exact same spot)
            val distinctAnchors = movableTokens.map { LudoBoardGeometry.logicalCellKey(it) }.distinct()
            val shouldAutoMove = _uiState.value.rules.autoMoveSingleOption &&
                (movableTokens.size == 1 || distinctAnchors.size == 1)

            if (shouldAutoMove) {
                _uiState.update {
                    it.copy(
                        phase = GamePhase.SELECT_TOKEN,
                        movableTokenIds = movableTokens.map { t -> t.id }.toSet(),
                        statusMessage = strings.movingToken
                    )
                }
                delay(280L)
                executeMove(movableTokens.first(), finalRoll)
            } else {
                _uiState.update {
                    it.copy(
                        phase = GamePhase.SELECT_TOKEN,
                        movableTokenIds = movableTokens.map { t -> t.id }.toSet(),
                        statusMessage = strings.pickTokenToMove
                    )
                }
            }
        }
    }

    fun onTokenTapped(tokenId: String) {
        val state = _uiState.value
        if (state.phase != GamePhase.SELECT_TOKEN) return
        if (tokenId !in state.movableTokenIds) return
        val player = state.currentPlayer ?: return
        if (player.type != PlayerType.HUMAN) return
        val token = player.tokens.firstOrNull { it.id == tokenId } ?: return

        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            executeMove(token, state.diceValue)
        }
    }

    private suspend fun executeMove(token: LudoToken, diceValue: Int) {
        val stateBefore = _uiState.value
        val strings = LudoStrings.get(stateBefore.language)

        _uiState.update {
            it.copy(
                phase = GamePhase.MOVING,
                movableTokenIds = emptySet(),
                statusMessage = strings.movingToken
            )
        }

        // Step-by-step animated hopping
        if (token.isInBase) {
            updateTokenProgress(token.color, token.index, LudoToken.START_PROGRESS)
            if (_uiState.value.rules.soundEnabled) soundManager.playTokenStep()
            delay(200L)
        } else {
            val targetProgress = token.progress + diceValue
            for (step in (token.progress + 1)..targetProgress) {
                updateTokenProgress(token.color, token.index, step)
                if (_uiState.value.rules.soundEnabled) soundManager.playTokenStep()
                delay(155L)
            }
        }

        val afterMoveState = _uiState.value
        val movingPlayer = afterMoveState.playerByColor(token.color) ?: return
        val movedToken = movingPlayer.tokens.first { it.index == token.index }

        var capturedAny = false
        var reachedHome = movedToken.isFinished
        var landedOnSafeStar = false

        // Check capture on main track (never on safe cells!)
        val targetTrackIdx = movedToken.trackIndex
        if (targetTrackIdx != null) {
            if (LudoBoardGeometry.isSafeCell(targetTrackIdx)) {
                landedOnSafeStar = targetTrackIdx in LudoBoardGeometry.starTrackIndices
            } else {
                val victims = afterMoveState.players
                    .filter { it.color != token.color && it.type != PlayerType.OFF }
                    .flatMap { opp -> opp.tokens.filter { it.trackIndex == targetTrackIdx } }

                if (victims.isNotEmpty()) {
                    capturedAny = true
                    val (bx, by) = LudoBoardGeometry.tokenAnchor(movedToken.color, movedToken.index, movedToken.progress)
                    triggerCaptureBurst(bx, by, victims.first().color)

                    val victimIds = victims.map { it.id }.toSet()
                    val updatedPlayers = afterMoveState.players.map { p ->
                        if (p.color == token.color) {
                            p.copy(capturesMade = p.capturesMade + victims.size)
                        } else {
                            p.copy(
                                tokens = p.tokens.map { t ->
                                    if (t.id in victimIds) t.copy(progress = LudoToken.BASE_PROGRESS) else t
                                }
                            )
                        }
                    }
                    _uiState.update {
                        it.copy(
                            players = updatedPlayers,
                            matchStats = it.matchStats.copy(totalCaptures = it.matchStats.totalCaptures + victims.size)
                        )
                    }
                    if (_uiState.value.rules.soundEnabled) soundManager.playCapture()
                    delay(260L)
                }
            }
        }

        if (landedOnSafeStar && !capturedAny && _uiState.value.rules.soundEnabled) {
            soundManager.playSafeChime()
        }

        if (reachedHome) {
            if (_uiState.value.rules.soundEnabled) soundManager.playHomeReached()
        }

        // Check if player just finished all 4 pawns!
        val checkPlayer = _uiState.value.playerByColor(token.color) ?: return
        if (checkPlayer.hasWon && checkPlayer.finishRank == null) {
            val newRankings = _uiState.value.rankings + checkPlayer.color
            val rank = newRankings.size
            val updatedPlayers = _uiState.value.players.map { p ->
                if (p.color == checkPlayer.color) p.copy(finishRank = rank) else p
            }
            val remainingCount = updatedPlayers.count { it.type != PlayerType.OFF && !it.hasWon }
            val gameCompletelyOver = remainingCount <= 1

            val finalRankings = if (gameCompletelyOver && remainingCount == 1) {
                val lastColor = updatedPlayers.first { it.type != PlayerType.OFF && !it.hasWon }.color
                newRankings + lastColor
            } else {
                newRankings
            }

            if (_uiState.value.rules.soundEnabled) soundManager.playVictory()
            showBanner(strings.finishedRank(rank), checkPlayer.color, isHighlight = true)

            _uiState.update {
                it.copy(
                    players = updatedPlayers,
                    rankings = finalRankings,
                    phase = if (gameCompletelyOver) GamePhase.GAME_OVER else GamePhase.IDLE_ROLL,
                    showWinnerDialog = rank == 1 || gameCompletelyOver,
                    statusMessage = if (rank == 1) strings.winnerTitle else strings.finishedRank(rank),
                    consecutiveSixes = 0
                )
            }

            // If user dismissed dialog or later finishes 2nd/3rd, don't auto-advance while winner dialog is open.
            if (!_uiState.value.showWinnerDialog && !gameCompletelyOver) {
                delay(700L)
                advanceToNextTurn()
            }
            return
        }

        // Determine bonus roll!
        val getsBonusRoll = (diceValue == 6) ||
            (capturedAny && _uiState.value.rules.bonusOnCapture) ||
            reachedHome

        if (getsBonusRoll) {
            val bannerText = when {
                reachedHome -> strings.reachedHomeBonus
                capturedAny && _uiState.value.rules.bonusOnCapture -> strings.captureBonus
                else -> strings.rollAgainSix
            }
            showBanner(bannerText, token.color, isHighlight = capturedAny || reachedHome)
            _uiState.update {
                it.copy(
                    phase = GamePhase.IDLE_ROLL,
                    statusMessage = bannerText,
                    consecutiveSixes = if (diceValue == 6) it.consecutiveSixes else 0
                )
            }
            maybeTriggerBotTurn()
        } else {
            advanceToNextTurn()
        }
    }

    private fun updateTokenProgress(color: PlayerColor, tokenIndex: Int, newProgress: Int) {
        _uiState.update { state ->
            state.copy(
                players = state.players.map { p ->
                    if (p.color != color) return@map p
                    p.copy(
                        tokens = p.tokens.map { t ->
                            if (t.index == tokenIndex) t.copy(progress = newProgress) else t
                        }
                    )
                }
            )
        }
    }

    private fun advanceToNextTurn() {
        val state = _uiState.value
        val activeColors = PlayerColor.clockwiseOrder.filter { color ->
            val p = state.playerByColor(color)
            p != null && p.type != PlayerType.OFF && !p.hasWon
        }

        if (activeColors.isEmpty() || activeColors.size == 1) {
            _uiState.update {
                it.copy(
                    phase = GamePhase.GAME_OVER,
                    showWinnerDialog = true
                )
            }
            return
        }

        val currentIdx = PlayerColor.clockwiseOrder.indexOf(state.currentTurnColor)
        var nextColor = state.currentTurnColor
        for (offset in 1..4) {
            val candidate = PlayerColor.clockwiseOrder[(currentIdx + offset) % 4]
            if (candidate in activeColors) {
                nextColor = candidate
                break
            }
        }

        val strings = LudoStrings.get(state.language)
        _uiState.update {
            it.copy(
                currentTurnColor = nextColor,
                phase = GamePhase.IDLE_ROLL,
                movableTokenIds = emptySet(),
                consecutiveSixes = 0,
                statusMessage = strings.tapDiceToRoll
            )
        }
        maybeTriggerBotTurn()
    }

    private fun maybeTriggerBotTurn() {
        val state = _uiState.value
        if (state.screen != ScreenRoute.GAME) return
        if (state.showWinnerDialog) return
        if (state.phase != GamePhase.IDLE_ROLL) return
        val player = state.currentPlayer ?: return
        if (player.type != PlayerType.BOT || player.hasWon) return

        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            delay(620L)
            val fresh = _uiState.value
            if (fresh.screen == ScreenRoute.GAME &&
                fresh.phase == GamePhase.IDLE_ROLL &&
                fresh.currentTurnColor == player.color &&
                !fresh.showWinnerDialog
            ) {
                rollDiceInternal()
            }
        }
    }

    private fun showBanner(text: String, color: PlayerColor?, isHighlight: Boolean) {
        val id = eventIdCounter++
        _uiState.update {
            it.copy(banner = LudoBanner(id = id, text = text, accentColor = color, isHighlight = isHighlight))
        }
        bannerJob?.cancel()
        bannerJob = viewModelScope.launch {
            delay(1750L)
            _uiState.update { state ->
                if (state.banner?.id == id) state.copy(banner = null) else state
            }
        }
    }

    private fun triggerCaptureBurst(gridX: Float, gridY: Float, color: PlayerColor) {
        val id = eventIdCounter++
        _uiState.update {
            it.copy(captureBurst = CaptureBurst(id = id, gridX = gridX, gridY = gridY, color = color))
        }
        burstJob?.cancel()
        burstJob = viewModelScope.launch {
            delay(520L)
            _uiState.update { state ->
                if (state.captureBurst?.id == id) state.copy(captureBurst = null) else state
            }
        }
    }

    companion object {
        fun computeMovableTokens(player: LudoPlayer, diceValue: Int): List<LudoToken> {
            return player.tokens.filter { token ->
                when {
                    token.isFinished -> false
                    token.isInBase -> diceValue == 6
                    else -> token.progress + diceValue <= LudoToken.FINISH_PROGRESS
                }
            }
        }
    }
}
