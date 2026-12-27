package com.example.game

/**
 * Exact 15x15 classic Ludo board geometry.
 * Coordinates are returned in board cell units (col, row) where cell (r, c)
 * has its center at (c + 0.5f, r + 0.5f).
 */
object LudoBoardGeometry {

    const val GRID_SIZE = 15

    /**
     * 52-cell clockwise outer track.
     * Start positions: RED = 0 (6,1), GREEN = 13 (1,8), YELLOW = 26 (8,13), BLUE = 39 (13,6)
     */
    val mainTrack: List<GridCell> = listOf(
        // Red arm top row moving right (0..4)
        GridCell(6, 1), GridCell(6, 2), GridCell(6, 3), GridCell(6, 4), GridCell(6, 5),
        // Green arm left col moving up (5..10)
        GridCell(5, 6), GridCell(4, 6), GridCell(3, 6), GridCell(2, 6), GridCell(1, 6), GridCell(0, 6),
        // Top turn (11)
        GridCell(0, 7),
        // Green arm right col moving down (12..17)
        GridCell(0, 8), GridCell(1, 8), GridCell(2, 8), GridCell(3, 8), GridCell(4, 8), GridCell(5, 8),
        // Yellow arm top row moving right (18..23)
        GridCell(6, 9), GridCell(6, 10), GridCell(6, 11), GridCell(6, 12), GridCell(6, 13), GridCell(6, 14),
        // Right turn (24)
        GridCell(7, 14),
        // Yellow arm bottom row moving left (25..30)
        GridCell(8, 14), GridCell(8, 13), GridCell(8, 12), GridCell(8, 11), GridCell(8, 10), GridCell(8, 9),
        // Blue arm right col moving down (31..36)
        GridCell(9, 8), GridCell(10, 8), GridCell(11, 8), GridCell(12, 8), GridCell(13, 8), GridCell(14, 8),
        // Bottom turn (37)
        GridCell(14, 7),
        // Blue arm left col moving up (38..43)
        GridCell(14, 6), GridCell(13, 6), GridCell(12, 6), GridCell(11, 6), GridCell(10, 6), GridCell(9, 6),
        // Red arm bottom row moving left (44..49)
        GridCell(8, 5), GridCell(8, 4), GridCell(8, 3), GridCell(8, 2), GridCell(8, 1), GridCell(8, 0),
        // Left turn (50) & corner up (51)
        GridCell(7, 0), GridCell(6, 0)
    )

    /** Track indices featuring golden safe stars (plus the 4 colored start cells). */
    val starTrackIndices: Set<Int> = setOf(8, 21, 34, 47)
    val startTrackIndices: Set<Int> = setOf(0, 13, 26, 39)
    val safeTrackIndices: Set<Int> = starTrackIndices + startTrackIndices

    fun startColorForTrackIndex(index: Int): PlayerColor? = when (index) {
        0 -> PlayerColor.RED
        13 -> PlayerColor.GREEN
        26 -> PlayerColor.YELLOW
        39 -> PlayerColor.BLUE
        else -> null
    }

    fun isSafeCell(trackIndex: Int): Boolean = trackIndex in safeTrackIndices

    fun homeLaneCell(color: PlayerColor, progress: Int): GridCell {
        val laneOffset = (progress - LudoToken.HOME_LANE_START).coerceIn(0, 4) // 0..4
        return when (color) {
            PlayerColor.RED -> GridCell(7, 1 + laneOffset)
            PlayerColor.GREEN -> GridCell(1 + laneOffset, 7)
            PlayerColor.YELLOW -> GridCell(7, 13 - laneOffset)
            PlayerColor.BLUE -> GridCell(13 - laneOffset, 7)
        }
    }

    /** Normalized (x, y) centers for the 4 tokens resting inside each 6x6 yard. */
    fun baseSlotCenter(color: PlayerColor, tokenIndex: Int): Pair<Float, Float> {
        val (originRow, originCol) = when (color) {
            PlayerColor.RED -> 0f to 0f
            PlayerColor.GREEN -> 0f to 9f
            PlayerColor.YELLOW -> 9f to 9f
            PlayerColor.BLUE -> 9f to 0f
        }
        val localX = if (tokenIndex % 2 == 0) 2.15f else 3.85f
        val localY = if (tokenIndex < 2) 2.15f else 3.85f
        return (originCol + localX) to (originRow + localY)
    }

    /** Normalized (x, y) centers for finished tokens clustered inside each color's home triangle. */
    fun homeTriangleSlot(color: PlayerColor, tokenIndex: Int): Pair<Float, Float> {
        val spread = 0.28f
        val dx = when (tokenIndex) {
            0 -> -spread
            1 -> spread
            2 -> -spread
            else -> spread
        }
        val dy = when (tokenIndex) {
            0 -> -spread
            1 -> -spread
            2 -> spread
            else -> spread
        }
        val (cx, cy) = when (color) {
            PlayerColor.RED -> 6.52f to 7.5f
            PlayerColor.GREEN -> 7.5f to 6.52f
            PlayerColor.YELLOW -> 8.48f to 7.5f
            PlayerColor.BLUE -> 7.5f to 8.48f
        }
        return when (color) {
            PlayerColor.RED -> (cx + dx * 0.55f) to (cy + dy * 1.15f)
            PlayerColor.GREEN -> (cx + dx * 1.15f) to (cy + dy * 0.55f)
            PlayerColor.YELLOW -> (cx + dx * 0.55f) to (cy + dy * 1.15f)
            PlayerColor.BLUE -> (cx + dx * 1.15f) to (cy + dy * 0.55f)
        }
    }

    /** Returns the normalized board center (x, y) for any token progress state. */
    fun tokenAnchor(color: PlayerColor, tokenIndex: Int, progress: Int): Pair<Float, Float> {
        return when {
            progress == LudoToken.BASE_PROGRESS -> baseSlotCenter(color, tokenIndex)
            progress in 0..50 -> {
                val trackIndex = (color.startTrackIndex + progress) % LudoToken.TRACK_LENGTH
                val cell = mainTrack[trackIndex]
                (cell.col + 0.5f) to (cell.row + 0.5f)
            }
            progress in LudoToken.HOME_LANE_START..55 -> {
                val cell = homeLaneCell(color, progress)
                (cell.col + 0.5f) to (cell.row + 0.5f)
            }
            else -> homeTriangleSlot(color, tokenIndex)
        }
    }

    /** Logical cell key so overlapping tokens on the same square can be grouped and fanned cleanly. */
    fun logicalCellKey(token: LudoToken): String = when {
        token.isInBase -> "BASE_${token.color.name}_${token.index}"
        token.isFinished -> "HOME_${token.color.name}_${token.index}"
        token.isOnMainTrack -> "TRACK_${token.trackIndex}"
        else -> "LANE_${token.color.name}_${token.progress}"
    }

    data class GridCell(val row: Int, val col: Int)
}
