package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.game.CaptureBurst
import com.example.game.LudoBoardGeometry
import com.example.game.LudoPlayer
import com.example.game.LudoToken
import com.example.game.PlayerColor
import com.example.game.PlayerType
import com.example.ui.theme.EspressoDark
import com.example.ui.theme.IvoryBoard
import com.example.ui.theme.IvoryCell
import com.example.ui.theme.IvoryCellBorder
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.RoyalGoldDeep
import com.example.ui.theme.palette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private data class PositionedToken(
    val token: LudoToken,
    val gridX: Float,
    val gridY: Float,
    val scale: Float,
    val isMovable: Boolean,
    val isCurrentTurn: Boolean
)

@Composable
fun LudoBoardCanvas(
    players: List<LudoPlayer>,
    currentTurnColor: PlayerColor,
    movableTokenIds: Set<String>,
    captureBurst: CaptureBurst?,
    boardContentDescription: String,
    onTokenTap: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "board_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "movable_pulse"
    )

    val burstProgress = remember { Animatable(0f) }
    LaunchedEffect(captureBurst?.id) {
        if (captureBurst != null) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(1f, animationSpec = tween(480, easing = FastOutSlowInEasing))
        }
    }

    val positionedTokens = remember(players, currentTurnColor, movableTokenIds) {
        buildPositionedTokens(players, currentTurnColor, movableTokenIds)
    }

    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .fillMaxSize()
            .padding(2.dp)
            .testTag("ludo_board")
            .semantics { contentDescription = boardContentDescription }
            .pointerInput(positionedTokens, movableTokenIds) {
                detectTapGestures { tapOffset ->
                    if (movableTokenIds.isEmpty()) return@detectTapGestures
                    val boardSize = minOf(size.width, size.height).toFloat()
                    val framePad = boardSize * 0.022f
                    val inner = boardSize - framePad * 2f
                    val cell = inner / LudoBoardGeometry.GRID_SIZE

                    // Pick nearest movable token within generous touch radius
                    var bestToken: String? = null
                    var bestDist = cell * 1.15f
                    for (pt in positionedTokens) {
                        if (!pt.isMovable) continue
                        val cx = framePad + pt.gridX * cell
                        val cy = framePad + pt.gridY * cell
                        val d = hypot(tapOffset.x - cx, tapOffset.y - cy)
                        if (d < bestDist) {
                            bestDist = d
                            bestToken = pt.token.id
                        }
                    }
                    bestToken?.let(onTokenTap)
                }
            }
    ) {
        val boardSize = minOf(size.width, size.height)
        val framePad = boardSize * 0.022f
        val inner = boardSize - framePad * 2f
        val cell = inner / LudoBoardGeometry.GRID_SIZE

        // 1. Rich wooden & antique gold outer frame
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.45f),
            topLeft = Offset(0f, boardSize * 0.012f),
            size = Size(boardSize, boardSize),
            cornerRadius = CornerRadius(boardSize * 0.045f, boardSize * 0.045f)
        )
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(RoyalGoldBright, RoyalGoldDeep, Color(0xFF6B4817), RoyalGold),
                start = Offset.Zero,
                end = Offset(boardSize, boardSize)
            ),
            topLeft = Offset.Zero,
            size = Size(boardSize, boardSize),
            cornerRadius = CornerRadius(boardSize * 0.042f, boardSize * 0.042f)
        )

        // 2. Crisp ivory board surface
        drawRoundRect(
            color = IvoryBoard,
            topLeft = Offset(framePad, framePad),
            size = Size(inner, inner),
            cornerRadius = CornerRadius(boardSize * 0.028f, boardSize * 0.028f)
        )

        // 3. Draw 52-cell main track background grid
        for (idx in LudoBoardGeometry.mainTrack.indices) {
            val gridCell = LudoBoardGeometry.mainTrack[idx]
            val startColor = LudoBoardGeometry.startColorForTrackIndex(idx)
            val isStar = idx in LudoBoardGeometry.starTrackIndices
            val cellX = framePad + gridCell.col * cell
            val cellY = framePad + gridCell.row * cell

            val fillColor = when {
                startColor != null -> startColor.palette().primary
                isStar -> Color(0xFFF6E8C7)
                else -> IvoryCell
            }

            drawRect(
                color = fillColor,
                topLeft = Offset(cellX, cellY),
                size = Size(cell, cell)
            )
            drawRect(
                color = if (startColor != null) Color.White.copy(alpha = 0.35f) else IvoryCellBorder,
                topLeft = Offset(cellX, cellY),
                size = Size(cell, cell),
                style = Stroke(width = 1.2f)
            )

            // Draw subtle golden star on safe squares
            if (isStar) {
                drawStarShape(
                    center = Offset(cellX + cell * 0.5f, cellY + cell * 0.5f),
                    outerRadius = cell * 0.34f,
                    innerRadius = cell * 0.15f,
                    fillColor = RoyalGold,
                    strokeColor = RoyalGoldDeep
                )
            }

            // Draw white arrow / star emblem on each colored start tile
            if (startColor != null) {
                drawStartArrow(
                    color = startColor,
                    cx = cellX + cell * 0.5f,
                    cy = cellY + cell * 0.5f,
                    radius = cell * 0.32f,
                    tint = Color.White.copy(alpha = 0.9f)
                )
            }
        }

        // 4. Draw colored home entry arrows on turn cells (50, 11, 24, 37)
        drawHomeEntryArrow(PlayerColor.RED, 7, 0, framePad, cell)
        drawHomeEntryArrow(PlayerColor.GREEN, 0, 7, framePad, cell)
        drawHomeEntryArrow(PlayerColor.YELLOW, 7, 14, framePad, cell)
        drawHomeEntryArrow(PlayerColor.BLUE, 14, 7, framePad, cell)

        // 5. Draw 4 colored home lanes (5 cells each)
        for (color in PlayerColor.clockwiseOrder) {
            val pal = color.palette()
            for (step in LudoToken.HOME_LANE_START..55) {
                val gc = LudoBoardGeometry.homeLaneCell(color, step)
                val cx = framePad + gc.col * cell
                val cy = framePad + gc.row * cell
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(pal.primary, pal.primary.copy(alpha = 0.88f)),
                        start = Offset(cx, cy),
                        end = Offset(cx + cell, cy + cell)
                    ),
                    topLeft = Offset(cx, cy),
                    size = Size(cell, cell)
                )
                drawRect(
                    color = Color.White.copy(alpha = 0.32f),
                    topLeft = Offset(cx, cy),
                    size = Size(cell, cell),
                    style = Stroke(width = 1.2f)
                )
                // Inner diamond gem dot for premium texture
                drawCircle(
                    color = Color.White.copy(alpha = 0.18f),
                    radius = cell * 0.12f,
                    center = Offset(cx + cell * 0.5f, cy + cell * 0.5f)
                )
            }
        }

        // 6. Draw 4 Corner Yards (6x6 each)
        for (color in PlayerColor.clockwiseOrder) {
            val p = players.firstOrNull { it.color == color }
            val isOff = p?.type == PlayerType.OFF
            val isActive = color == currentTurnColor && !isOff
            drawCornerYard(
                color = color,
                framePad = framePad,
                cell = cell,
                isActive = isActive,
                isOff = isOff,
                pulse = pulse
            )
        }

        // 7. Draw Center HOME Triangles & Royal Crown Medallion
        drawCenterHome(framePad, cell)

        // 8. Draw Capture Shockwave Burst
        if (captureBurst != null && burstProgress.value < 1f) {
            val t = burstProgress.value
            val bx = framePad + captureBurst.gridX * cell
            val by = framePad + captureBurst.gridY * cell
            val burstColor = captureBurst.color.palette().light
            drawCircle(
                color = RoyalGoldBright.copy(alpha = (1f - t) * 0.9f),
                radius = cell * (0.35f + t * 1.15f),
                center = Offset(bx, by),
                style = Stroke(width = (1f - t) * 8f + 1f)
            )
            drawCircle(
                color = burstColor.copy(alpha = (1f - t) * 0.4f),
                radius = cell * (0.25f + t * 0.75f),
                center = Offset(bx, by)
            )
        }

        // 9. Draw Pawns (non-movable first, then movable on top with pulsing golden halos!)
        val orderedTokens = positionedTokens.sortedWith(
            compareBy<PositionedToken> { it.isMovable }
                .thenBy { it.isCurrentTurn }
                .thenBy { it.gridY }
        )

        for (pt in orderedTokens) {
            val px = framePad + pt.gridX * cell
            val py = framePad + pt.gridY * cell
            val bounceOffset = if (pt.isMovable) -pulse * cell * 0.14f else 0f
            drawLudoPawn(
                color = pt.token.color,
                center = Offset(px, py + bounceOffset),
                baseRadius = cell * 0.36f * pt.scale,
                isMovable = pt.isMovable,
                pulse = pulse
            )
        }

        // Crisp inner gold border stroke around entire 15x15 field
        drawRect(
            color = RoyalGoldDeep.copy(alpha = 0.75f),
            topLeft = Offset(framePad, framePad),
            size = Size(inner, inner),
            style = Stroke(width = 2.4f)
        )
    }
}

private fun buildPositionedTokens(
    players: List<LudoPlayer>,
    currentTurnColor: PlayerColor,
    movableTokenIds: Set<String>
): List<PositionedToken> {
    val activeTokens = players
        .filter { it.type != PlayerType.OFF }
        .flatMap { it.tokens }

    val grouped = activeTokens.groupBy { LudoBoardGeometry.logicalCellKey(it) }
    val result = ArrayList<PositionedToken>(activeTokens.size)

    for ((_, group) in grouped) {
        val count = group.size
        val sample = group.first()
        val (anchorX, anchorY) = LudoBoardGeometry.tokenAnchor(sample.color, sample.index, sample.progress)

        if (count == 1) {
            result.add(
                PositionedToken(
                    token = sample,
                    gridX = anchorX,
                    gridY = anchorY,
                    scale = if (sample.isFinished) 0.74f else 1.0f,
                    isMovable = sample.id in movableTokenIds,
                    isCurrentTurn = sample.color == currentTurnColor
                )
            )
        } else {
            // Fan stacked pawns cleanly inside the cell so every color stays recognizable
            val offsets = when (count) {
                2 -> listOf(-0.22f to 0f, 0.22f to 0f)
                3 -> listOf(-0.22f to -0.17f, 0.22f to -0.17f, 0f to 0.20f)
                else -> listOf(-0.22f to -0.20f, 0.22f to -0.20f, -0.22f to 0.20f, 0.22f to 0.20f)
            }
            val scale = when (count) {
                2 -> 0.78f
                3 -> 0.70f
                else -> 0.64f
            }
            group.forEachIndexed { idx, token ->
                val (ox, oy) = offsets.getOrElse(idx) {
                    val angle = (2.0 * PI * idx) / count
                    (cos(angle) * 0.24).toFloat() to (sin(angle) * 0.24).toFloat()
                }
                result.add(
                    PositionedToken(
                        token = token,
                        gridX = anchorX + ox,
                        gridY = anchorY + oy,
                        scale = scale,
                        isMovable = token.id in movableTokenIds,
                        isCurrentTurn = token.color == currentTurnColor
                    )
                )
            }
        }
    }
    return result
}

private fun DrawScope.drawCornerYard(
    color: PlayerColor,
    framePad: Float,
    cell: Float,
    isActive: Boolean,
    isOff: Boolean,
    pulse: Float
) {
    val (rowStart, colStart) = when (color) {
        PlayerColor.RED -> 0 to 0
        PlayerColor.GREEN -> 0 to 9
        PlayerColor.YELLOW -> 9 to 9
        PlayerColor.BLUE -> 9 to 0
    }
    val x = framePad + colStart * cell
    val y = framePad + rowStart * cell
    val yardSize = cell * 6f
    val pal = color.palette()

    val baseBrush = if (isOff) {
        Brush.linearGradient(listOf(Color(0xFF8C7E70), Color(0xFF6A5E52)))
    } else {
        Brush.linearGradient(
            colors = listOf(pal.primary, pal.deep),
            start = Offset(x, y),
            end = Offset(x + yardSize, y + yardSize)
        )
    }

    drawRect(
        brush = baseBrush,
        topLeft = Offset(x, y),
        size = Size(yardSize, yardSize)
    )

    // Subtle inner golden pulsing border on the active player's yard!
    if (isActive) {
        drawRect(
            color = RoyalGoldBright.copy(alpha = 0.45f + pulse * 0.5f),
            topLeft = Offset(x + 2.5f, y + 2.5f),
            size = Size(yardSize - 5f, yardSize - 5f),
            style = Stroke(width = 4.5f + pulse * 2f)
        )
    } else {
        drawRect(
            color = Color.Black.copy(alpha = 0.16f),
            topLeft = Offset(x, y),
            size = Size(yardSize, yardSize),
            style = Stroke(width = 1.6f)
        )
    }

    // Inner cream ivory medallion tray
    val trayMargin = cell * 0.92f
    val traySize = yardSize - trayMargin * 2f
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.18f),
        topLeft = Offset(x + trayMargin, y + trayMargin + 3f),
        size = Size(traySize, traySize),
        cornerRadius = CornerRadius(cell * 0.65f, cell * 0.65f)
    )
    drawRoundRect(
        color = if (isOff) Color(0xFFD8CEBF) else IvoryBoard,
        topLeft = Offset(x + trayMargin, y + trayMargin),
        size = Size(traySize, traySize),
        cornerRadius = CornerRadius(cell * 0.65f, cell * 0.65f)
    )
    drawRoundRect(
        color = if (isActive) RoyalGold else pal.deep.copy(alpha = 0.25f),
        topLeft = Offset(x + trayMargin, y + trayMargin),
        size = Size(traySize, traySize),
        cornerRadius = CornerRadius(cell * 0.65f, cell * 0.65f),
        style = Stroke(width = if (isActive) 3f else 1.8f)
    )

    // 4 recessed pawn sockets
    for (idx in 0 until 4) {
        val (sx, sy) = LudoBoardGeometry.baseSlotCenter(color, idx)
        val cx = framePad + sx * cell
        val cy = framePad + sy * cell
        val socketR = cell * 0.56f
        drawCircle(
            color = if (isOff) Color(0xFFB5ABA0) else pal.soft,
            radius = socketR,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = if (isOff) Color(0xFF8C7E70) else pal.primary.copy(alpha = 0.55f),
            radius = socketR,
            center = Offset(cx, cy),
            style = Stroke(width = 2.4f)
        )
        drawCircle(
            color = if (isOff) Color(0xFF9C8F82) else pal.primary.copy(alpha = 0.18f),
            radius = socketR * 0.55f,
            center = Offset(cx, cy)
        )
    }
}

private fun DrawScope.drawCenterHome(framePad: Float, cell: Float) {
    val left = framePad + 6f * cell
    val top = framePad + 6f * cell
    val size = 3f * cell
    val right = left + size
    val bottom = top + size
    val center = Offset(left + size / 2f, top + size / 2f)

    // Left (Red)
    drawPath(
        path = Path().apply {
            moveTo(left, top)
            lineTo(center.x, center.y)
            lineTo(left, bottom)
            close()
        },
        brush = Brush.linearGradient(listOf(PlayerColor.RED.palette().light, PlayerColor.RED.palette().primary, PlayerColor.RED.palette().deep))
    )
    // Top (Green)
    drawPath(
        path = Path().apply {
            moveTo(left, top)
            lineTo(right, top)
            lineTo(center.x, center.y)
            close()
        },
        brush = Brush.linearGradient(listOf(PlayerColor.GREEN.palette().light, PlayerColor.GREEN.palette().primary, PlayerColor.GREEN.palette().deep))
    )
    // Right (Yellow)
    drawPath(
        path = Path().apply {
            moveTo(right, top)
            lineTo(right, bottom)
            lineTo(center.x, center.y)
            close()
        },
        brush = Brush.linearGradient(listOf(PlayerColor.YELLOW.palette().light, PlayerColor.YELLOW.palette().primary, PlayerColor.YELLOW.palette().deep))
    )
    // Bottom (Blue)
    drawPath(
        path = Path().apply {
            moveTo(left, bottom)
            lineTo(right, bottom)
            lineTo(center.x, center.y)
            close()
        },
        brush = Brush.linearGradient(listOf(PlayerColor.BLUE.palette().light, PlayerColor.BLUE.palette().primary, PlayerColor.BLUE.palette().deep))
    )

    // Crisp gold divider diagonals
    val dividerStroke = Stroke(width = 2.6f, cap = StrokeCap.Round)
    drawLine(RoyalGoldBright, Offset(left, top), Offset(right, bottom), strokeWidth = dividerStroke.width)
    drawLine(RoyalGoldBright, Offset(right, top), Offset(left, bottom), strokeWidth = dividerStroke.width)
    drawRect(
        color = RoyalGoldDeep,
        topLeft = Offset(left, top),
        size = Size(size, size),
        style = Stroke(width = 2.6f)
    )

    // Center Royal Medallion
    drawCircle(
        color = Color.Black.copy(alpha = 0.25f),
        radius = cell * 0.48f,
        center = Offset(center.x, center.y + 2f)
    )
    drawCircle(
        brush = Brush.radialGradient(listOf(RoyalGoldBright, RoyalGold, RoyalGoldDeep)),
        radius = cell * 0.44f,
        center = center
    )
    drawStarShape(
        center = center,
        outerRadius = cell * 0.26f,
        innerRadius = cell * 0.12f,
        fillColor = IvoryBoard,
        strokeColor = RoyalGoldDeep
    )
}

private fun DrawScope.drawHomeEntryArrow(
    color: PlayerColor,
    row: Int,
    col: Int,
    framePad: Float,
    cell: Float
) {
    val cx = framePad + (col + 0.5f) * cell
    val cy = framePad + (row + 0.5f) * cell
    val r = cell * 0.26f
    val path = Path().apply {
        when (color) {
            PlayerColor.RED -> { // pointing right
                moveTo(cx - r * 0.6f, cy - r * 0.8f)
                lineTo(cx + r * 0.9f, cy)
                lineTo(cx - r * 0.6f, cy + r * 0.8f)
            }
            PlayerColor.GREEN -> { // pointing down
                moveTo(cx - r * 0.8f, cy - r * 0.6f)
                lineTo(cx + r * 0.8f, cy - r * 0.6f)
                lineTo(cx, cy + r * 0.9f)
            }
            PlayerColor.YELLOW -> { // pointing left
                moveTo(cx + r * 0.6f, cy - r * 0.8f)
                lineTo(cx - r * 0.9f, cy)
                lineTo(cx + r * 0.6f, cy + r * 0.8f)
            }
            PlayerColor.BLUE -> { // pointing up
                moveTo(cx - r * 0.8f, cy + r * 0.6f)
                lineTo(cx + r * 0.8f, cy + r * 0.6f)
                lineTo(cx, cy - r * 0.9f)
            }
        }
        close()
    }
    drawPath(path, color = color.palette().primary)
}

private fun DrawScope.drawStartArrow(
    color: PlayerColor,
    cx: Float,
    cy: Float,
    radius: Float,
    tint: Color
) {
    drawStarShape(
        center = Offset(cx, cy),
        outerRadius = radius,
        innerRadius = radius * 0.48f,
        fillColor = tint,
        strokeColor = color.palette().deep.copy(alpha = 0.45f)
    )
}

private fun DrawScope.drawStarShape(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    fillColor: Color,
    strokeColor: Color
) {
    val points = 8
    val path = Path()
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = (i * PI / points) - (PI / 2.0)
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = fillColor)
    drawPath(path, color = strokeColor, style = Stroke(width = 1.2f, join = StrokeJoin.Round))
}

private fun DrawScope.drawLudoPawn(
    color: PlayerColor,
    center: Offset,
    baseRadius: Float,
    isMovable: Boolean,
    pulse: Float
) {
    val pal = color.palette()

    // Pulsing selection halo ring for movable pawns!
    if (isMovable) {
        drawCircle(
            color = RoyalGoldBright.copy(alpha = 0.45f + pulse * 0.45f),
            radius = baseRadius * (1.38f + pulse * 0.25f),
            center = center
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.9f),
            radius = baseRadius * (1.28f + pulse * 0.14f),
            center = center,
            style = Stroke(width = 3.2f)
        )
    }

    // Ground contact shadow
    drawCircle(
        color = Color.Black.copy(alpha = 0.36f),
        radius = baseRadius * 0.98f,
        center = Offset(center.x, center.y + baseRadius * 0.24f)
    )

    // Outer white pedestal ring for unmistakable contrast against matching lanes!
    drawCircle(
        color = Color.White,
        radius = baseRadius,
        center = center
    )

    // Base jewel dome
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(pal.light, pal.primary, pal.deep),
            center = Offset(center.x - baseRadius * 0.26f, center.y - baseRadius * 0.28f),
            radius = baseRadius * 1.2f
        ),
        radius = baseRadius * 0.84f,
        center = center
    )

    // Golden royal collar ring
    drawCircle(
        color = RoyalGoldBright.copy(alpha = 0.78f),
        radius = baseRadius * 0.56f,
        center = center,
        style = Stroke(width = baseRadius * 0.11f)
    )

    // Elevated top crown bead
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.92f), pal.light, pal.primary),
            center = Offset(center.x - baseRadius * 0.14f, center.y - baseRadius * 0.16f),
            radius = baseRadius * 0.48f
        ),
        radius = baseRadius * 0.42f,
        center = Offset(center.x, center.y - baseRadius * 0.08f)
    )

    // Crisp rim outline
    drawCircle(
        color = EspressoDark.copy(alpha = 0.38f),
        radius = baseRadius,
        center = center,
        style = Stroke(width = 1.4f)
    )
}
