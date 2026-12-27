package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.PlayerColor
import com.example.ui.theme.EspressoDark
import com.example.ui.theme.LudoRed
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.RoyalGoldDeep
import com.example.ui.theme.palette

@Composable
fun DiceWidget(
    value: Int,
    activeColor: PlayerColor,
    isRolling: Boolean,
    canRoll: Boolean,
    contentDescriptionText: String,
    onRoll: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 68.dp
) {
    val infinite = rememberInfiniteTransition(label = "dice_anim")

    val pulseScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val rollRotation by infinite.animateFloat(
        initialValue = -18f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(110, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "roll_rotation"
    )

    val glowAlpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    val scale = when {
        isRolling -> 1.08f
        canRoll -> pulseScale
        else -> 0.96f
    }
    val rotation = if (isRolling) rollRotation else 0f
    val palette = activeColor.palette()

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size + 12.dp)
            .testTag("dice_button")
            .semantics { contentDescription = contentDescriptionText }
            .clickable(
                enabled = canRoll && !isRolling,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = (size / 2) + 8.dp, color = RoyalGoldBright),
                onClick = onRoll
            )
    ) {
        Canvas(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    rotationZ = rotation
                }
        ) {
            val w = this.size.width
            val h = this.size.height
            val corner = w * 0.22f

            // Active turn glowing aura
            if (canRoll || isRolling) {
                drawRoundRect(
                    color = palette.light.copy(alpha = if (isRolling) 0.55f else glowAlpha * 0.5f),
                    topLeft = Offset(-w * 0.08f, -h * 0.08f),
                    size = Size(w * 1.16f, h * 1.16f),
                    cornerRadius = CornerRadius(corner * 1.25f, corner * 1.25f)
                )
            }

            // Ground shadow
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.42f),
                topLeft = Offset(w * 0.03f, h * 0.08f),
                size = Size(w * 0.94f, h * 0.94f),
                cornerRadius = CornerRadius(corner, corner)
            )

            // Outer ivory bevel rim
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = if (canRoll || isRolling) {
                        listOf(RoyalGoldBright, palette.primary, RoyalGoldDeep)
                    } else {
                        listOf(Color(0xFFBBA992), Color(0xFF7D6B59))
                    },
                    start = Offset.Zero,
                    end = Offset(w, h)
                ),
                topLeft = Offset.Zero,
                size = Size(w, h),
                cornerRadius = CornerRadius(corner, corner)
            )

            // Inner cream die face
            val inset = w * 0.075f
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFDF8), Color(0xFFF5E7CE), Color(0xFFE6CFA9)),
                    start = Offset(inset, inset),
                    end = Offset(w - inset, h - inset)
                ),
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2f, h - inset * 2f),
                cornerRadius = CornerRadius(corner * 0.8f, corner * 0.8f)
            )

            // Top specular sheen
            drawRoundRect(
                color = Color.White.copy(alpha = 0.45f),
                topLeft = Offset(inset * 1.5f, inset * 1.25f),
                size = Size(w - inset * 3f, h * 0.16f),
                cornerRadius = CornerRadius(corner * 0.4f, corner * 0.4f)
            )

            // Thin inner stroke
            drawRoundRect(
                color = RoyalGoldDeep.copy(alpha = 0.28f),
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2f, h - inset * 2f),
                cornerRadius = CornerRadius(corner * 0.8f, corner * 0.8f),
                style = Stroke(width = 1.6f)
            )

            // Classic recessed pips
            val pipColor = when (value) {
                1 -> LudoRed
                6 -> palette.deep
                else -> EspressoDark
            }
            drawDicePips(value.coerceIn(1, 6), w, h, pipColor)
        }
    }
}

private fun DrawScope.drawDicePips(value: Int, w: Float, h: Float, color: Color) {
    val left = w * 0.28f
    val midX = w * 0.5f
    val right = w * 0.72f
    val top = h * 0.28f
    val midY = h * 0.5f
    val bottom = h * 0.72f

    val pips = when (value) {
        1 -> listOf(Offset(midX, midY))
        2 -> listOf(Offset(left, top), Offset(right, bottom))
        3 -> listOf(Offset(left, top), Offset(midX, midY), Offset(right, bottom))
        4 -> listOf(Offset(left, top), Offset(right, top), Offset(left, bottom), Offset(right, bottom))
        5 -> listOf(
            Offset(left, top), Offset(right, top),
            Offset(midX, midY),
            Offset(left, bottom), Offset(right, bottom)
        )
        else -> listOf(
            Offset(left, top), Offset(right, top),
            Offset(left, midY), Offset(right, midY),
            Offset(left, bottom), Offset(right, bottom)
        )
    }

    val radius = if (value == 1) w * 0.115f else w * 0.088f
    for (p in pips) {
        // Inner bevel shadow
        drawCircle(
            color = Color.White.copy(alpha = 0.65f),
            radius = radius,
            center = Offset(p.x, p.y + radius * 0.18f)
        )
        // Main pip dot
        drawCircle(
            color = color,
            radius = radius,
            center = p
        )
        // Tiny depth highlight
        drawCircle(
            color = Color.White.copy(alpha = 0.18f),
            radius = radius * 0.35f,
            center = Offset(p.x - radius * 0.22f, p.y - radius * 0.22f)
        )
    }
}
