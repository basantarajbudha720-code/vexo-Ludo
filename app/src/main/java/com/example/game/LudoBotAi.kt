package com.example.game

/**
 * Smart rule-based Ludo AI that evaluates legal moves tactically.
 */
object LudoBotAi {

    fun chooseBestToken(
        player: LudoPlayer,
        diceValue: Int,
        movableTokens: List<LudoToken>,
        allPlayers: List<LudoPlayer>
    ): LudoToken {
        if (movableTokens.size == 1) return movableTokens.first()

        val opponents = allPlayers.filter {
            it.color != player.color && it.type != PlayerType.OFF
        }
        val opponentTrackPositions = opponents.flatMap { opp ->
            opp.tokens.mapNotNull { it.trackIndex }
        }

        return movableTokens.maxByOrNull { token ->
            scoreMove(player, token, diceValue, opponents, opponentTrackPositions)
        } ?: movableTokens.first()
    }

    private fun scoreMove(
        player: LudoPlayer,
        token: LudoToken,
        diceValue: Int,
        opponents: List<LudoPlayer>,
        opponentTrackPositions: List<Int>
    ): Double {
        val currentProgress = token.progress
        val targetProgress = if (token.isInBase) LudoToken.START_PROGRESS else currentProgress + diceValue

        var score = 0.0

        // 1. Finishing a pawn into HOME is top priority.
        if (targetProgress == LudoToken.FINISH_PROGRESS) {
            score += 140.0
        }

        // 2. Exiting base with a 6 unlocks more tactical flexibility.
        if (token.isInBase) {
            score += when (player.activeOnBoardCount) {
                0 -> 95.0
                1 -> 70.0
                2 -> 50.0
                else -> 32.0
            }
            val startIdx = player.color.startTrackIndex
            if (opponentTrackPositions.any { it == startIdx }) {
                score += 12.0 // Safe start spot, contests space
            }
            return score
        }

        // 3. Evaluate target on main outer loop.
        if (targetProgress in 0..50) {
            val targetTrack = (player.color.startTrackIndex + targetProgress) % LudoToken.TRACK_LENGTH
            val isTargetSafe = LudoBoardGeometry.isSafeCell(targetTrack)

            // Capture bonus!
            if (!isTargetSafe) {
                val capturable = opponents.sumOf { opp ->
                    opp.tokens.count { it.trackIndex == targetTrack }
                }
                if (capturable > 0) {
                    score += 110.0 + (capturable * 15.0)
                }
            } else {
                score += 42.0 // Landing on safe star/start
            }

            // Reward leaving a tile currently threatened by an opponent within 1..6 steps behind.
            val currentTrack = token.trackIndex
            if (currentTrack != null && !LudoBoardGeometry.isSafeCell(currentTrack)) {
                val inDangerNow = opponentTrackPositions.any { oppIdx ->
                    val dist = (currentTrack - oppIdx + LudoToken.TRACK_LENGTH) % LudoToken.TRACK_LENGTH
                    dist in 1..6
                }
                if (inDangerNow) score += 46.0
            }

            // Penalize walking into danger behind an opponent (unless landing on a safe square).
            if (!isTargetSafe) {
                val threatsAhead = opponentTrackPositions.count { oppIdx ->
                    val dist = (targetTrack - oppIdx + LudoToken.TRACK_LENGTH) % LudoToken.TRACK_LENGTH
                    dist in 1..6
                }
                score -= threatsAhead * 26.0
            }

            // Slight bonus for getting within striking range of an opponent ahead.
            val huntingBonus = opponentTrackPositions.count { oppIdx ->
                val dist = (oppIdx - targetTrack + LudoToken.TRACK_LENGTH) % LudoToken.TRACK_LENGTH
                dist in 1..6 && !LudoBoardGeometry.isSafeCell(oppIdx)
            }
            score += huntingBonus * 8.0
        }

        // 4. Entering the safe home lane is super valuable.
        if (currentProgress <= 50 && targetProgress >= LudoToken.HOME_LANE_START) {
            score += 65.0
        }

        // 5. General preference for advancing further tokens toward home.
        score += targetProgress * 0.55

        // Tiny deterministic tie-breaker based on token index so AI isn't weirdly random.
        score += (4 - token.index) * 0.1
        return score
    }
}
