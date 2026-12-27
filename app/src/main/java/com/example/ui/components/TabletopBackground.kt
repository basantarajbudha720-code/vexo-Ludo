package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.EspressoDark
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.WalnutSurface

@Composable
fun TabletopBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2B1C14),
                        WalnutSurface,
                        EspressoDark
                    )
                )
            )
            .drawBehind {
                // Warm overhead lantern glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            RoyalGold.copy(alpha = 0.13f),
                            Color(0xFF5A3722).copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.36f),
                        radius = size.maxDimension * 0.65f
                    ),
                    radius = size.maxDimension * 0.65f,
                    center = Offset(size.width * 0.5f, size.height * 0.36f)
                )

                // Subtle wood-grain horizontal lines for tabletop warmth
                val spacing = 28f
                var y = 0f
                var index = 0
                while (y < size.height) {
                    val alpha = if (index % 3 == 0) 0.032f else 0.015f
                    drawLine(
                        color = Color(0xFFD6A86E).copy(alpha = alpha),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = if (index % 4 == 0) 2.2f else 1.1f
                    )
                    y += spacing
                    index++
                }
            },
        content = content
    )
}
