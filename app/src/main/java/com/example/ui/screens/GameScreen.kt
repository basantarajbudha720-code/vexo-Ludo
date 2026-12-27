package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GamePhase
import com.example.game.LocalizedStrings
import com.example.game.LudoPlayer
import com.example.game.LudoUiState
import com.example.game.PlayerColor
import com.example.game.PlayerType
import com.example.ui.components.DiceWidget
import com.example.ui.components.LudoBoardCanvas
import com.example.ui.components.TabletopBackground
import com.example.ui.theme.EspressoDark
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSand
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.WalnutBorder
import com.example.ui.theme.WalnutElevated
import com.example.ui.theme.WalnutSurface
import com.example.ui.theme.palette

@Composable
fun GameScreen(
    state: LudoUiState,
    strings: LocalizedStrings,
    onRollDice: () -> Unit,
    onTokenTap: (String) -> Unit,
    onBackRequest: () -> Unit,
    onRestartMatch: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenSettings: () -> Unit
) {
    BackHandler(onBack = onBackRequest)
    val haptics = LocalHapticFeedback.current

    val handleRoll: () -> Unit = {
        if (state.rules.hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onRollDice()
    }

    val handleTokenTap: (String) -> Unit = { id ->
        if (state.rules.hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onTokenTap(id)
    }

    val activePlayer = state.currentPlayer
    val canHumanRoll = state.phase == GamePhase.IDLE_ROLL &&
        activePlayer?.type == PlayerType.HUMAN &&
        activePlayer.hasWon == false &&
        !state.showWinnerDialog

    TabletopBackground {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            val isWideLayout = maxWidth >= 680.dp && maxWidth > maxHeight

            if (isWideLayout) {
                // Adaptive canonical side-by-side layout for tablets & landscape
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Board column
                    Box(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        LudoBoardCanvas(
                            players = state.players,
                            currentTurnColor = state.currentTurnColor,
                            movableTokenIds = state.movableTokenIds,
                            captureBurst = state.captureBurst,
                            boardContentDescription = stringResource(R.string.cd_board),
                            onTokenTap = handleTokenTap,
                            modifier = Modifier.padding(4.dp)
                        )
                        FloatingEventBanner(state = state)
                    }

                    // Right Control Panel
                    Column(
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        GameTopBar(
                            strings = strings,
                            state = state,
                            onBackRequest = onBackRequest,
                            onRestartMatch = onRestartMatch,
                            onToggleSound = onToggleSound,
                            onOpenRules = onOpenRules,
                            onOpenSettings = onOpenSettings
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PlayerRowPair(
                                leftPlayer = state.playerByColor(PlayerColor.RED),
                                rightPlayer = state.playerByColor(PlayerColor.GREEN),
                                activeColor = state.currentTurnColor,
                                canHumanRoll = canHumanRoll,
                                onCardTap = handleRoll
                            )
                            PlayerRowPair(
                                leftPlayer = state.playerByColor(PlayerColor.BLUE),
                                rightPlayer = state.playerByColor(PlayerColor.YELLOW),
                                activeColor = state.currentTurnColor,
                                canHumanRoll = canHumanRoll,
                                onCardTap = handleRoll
                            )
                        }

                        DiceControlBar(
                            state = state,
                            strings = strings,
                            canHumanRoll = canHumanRoll,
                            onRollDice = handleRoll
                        )
                    }
                }
            } else {
                // Mobile-first vertical portrait layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    GameTopBar(
                        strings = strings,
                        state = state,
                        onBackRequest = onBackRequest,
                        onRestartMatch = onRestartMatch,
                        onToggleSound = onToggleSound,
                        onOpenRules = onOpenRules,
                        onOpenSettings = onOpenSettings
                    )

                    // Top corner player cards (Red left, Green right — matches board yards!)
                    PlayerRowPair(
                        leftPlayer = state.playerByColor(PlayerColor.RED),
                        rightPlayer = state.playerByColor(PlayerColor.GREEN),
                        activeColor = state.currentTurnColor,
                        canHumanRoll = canHumanRoll,
                        onCardTap = handleRoll
                    )

                    // Maximized square board with floating event banner
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        LudoBoardCanvas(
                            players = state.players,
                            currentTurnColor = state.currentTurnColor,
                            movableTokenIds = state.movableTokenIds,
                            captureBurst = state.captureBurst,
                            boardContentDescription = stringResource(R.string.cd_board),
                            onTokenTap = handleTokenTap
                        )
                        FloatingEventBanner(state = state)
                    }

                    // Bottom corner player cards (Blue left, Yellow right — matches board yards!)
                    PlayerRowPair(
                        leftPlayer = state.playerByColor(PlayerColor.BLUE),
                        rightPlayer = state.playerByColor(PlayerColor.YELLOW),
                        activeColor = state.currentTurnColor,
                        canHumanRoll = canHumanRoll,
                        onCardTap = handleRoll
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Bottom tactile Dice Control Bar
                    DiceControlBar(
                        state = state,
                        strings = strings,
                        canHumanRoll = canHumanRoll,
                        onRollDice = handleRoll
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}

@Composable
private fun GameTopBar(
    strings: LocalizedStrings,
    state: LudoUiState,
    onBackRequest: () -> Unit,
    onRestartMatch: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onBackRequest,
            modifier = Modifier.testTag("game_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                tint = IvoryText
            )
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = WalnutElevated,
            border = BorderStroke(1.dp, WalnutBorder)
        ) {
            Text(
                text = strings.appTitle,
                style = MaterialTheme.typography.labelLarge,
                color = RoyalGoldBright,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onToggleSound,
                modifier = Modifier.testTag("game_sound_button")
            ) {
                Icon(
                    imageVector = if (state.rules.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    contentDescription = stringResource(
                        if (state.rules.soundEnabled) R.string.cd_sound_on else R.string.cd_sound_off
                    ),
                    tint = if (state.rules.soundEnabled) RoyalGoldBright else MutedSand
                )
            }
            IconButton(
                onClick = onOpenRules,
                modifier = Modifier.testTag("game_rules_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.HelpOutline,
                    contentDescription = stringResource(R.string.cd_rules),
                    tint = IvoryText
                )
            }
            IconButton(
                onClick = onRestartMatch,
                modifier = Modifier.testTag("game_restart_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.cd_restart),
                    tint = IvoryText
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("game_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = IvoryText
                )
            }
        }
    }
}

@Composable
private fun PlayerRowPair(
    leftPlayer: LudoPlayer?,
    rightPlayer: LudoPlayer?,
    activeColor: PlayerColor,
    canHumanRoll: Boolean,
    onCardTap: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (leftPlayer != null) {
            PlayerBadgeCard(
                player = leftPlayer,
                isActive = leftPlayer.color == activeColor && leftPlayer.type != PlayerType.OFF,
                isRollable = leftPlayer.color == activeColor && canHumanRoll,
                onTap = onCardTap,
                modifier = Modifier.weight(1f)
            )
        }
        if (rightPlayer != null) {
            PlayerBadgeCard(
                player = rightPlayer,
                isActive = rightPlayer.color == activeColor && rightPlayer.type != PlayerType.OFF,
                isRollable = rightPlayer.color == activeColor && canHumanRoll,
                onTap = onCardTap,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PlayerBadgeCard(
    player: LudoPlayer,
    isActive: Boolean,
    isRollable: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOff = player.type == PlayerType.OFF
    val pal = player.color.palette()

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = when {
            isOff -> WalnutSurface.copy(alpha = 0.55f)
            isActive -> pal.primary.copy(alpha = 0.24f)
            else -> WalnutElevated
        },
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = when {
                isOff -> WalnutBorder.copy(alpha = 0.45f)
                isActive -> RoyalGoldBright
                else -> pal.primary.copy(alpha = 0.45f)
            }
        ),
        modifier = modifier
            .heightIn(min = 56.dp)
            .clickable(enabled = isRollable, onClick = onTap)
            .testTag("player_card_${player.color.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Jewel color avatar
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isOff) Color(0xFF5D5248) else pal.primary),
                contentAlignment = Alignment.Center
            ) {
                if (player.finishRank != null) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = RoyalGoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Icon(
                        imageVector = if (player.type == PlayerType.BOT) Icons.Rounded.SmartToy else Icons.Rounded.Person,
                        contentDescription = null,
                        tint = if (isOff) MutedSand else pal.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = when {
                        isOff -> MutedSand.copy(alpha = 0.55f)
                        isActive -> IvoryText
                        else -> IvoryText.copy(alpha = 0.88f)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold
                )

                // 4 mini progress dots representing tokens finished
                if (!isOff) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        player.tokens.forEach { t ->
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            t.isFinished -> RoyalGoldBright
                                            !t.isInBase -> pal.light
                                            else -> WalnutBorder
                                        }
                                    )
                            )
                        }
                        if (player.finishRank != null) {
                            Text(
                                text = "#${player.finishRank}",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalGoldBright,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiceControlBar(
    state: LudoUiState,
    strings: LocalizedStrings,
    canHumanRoll: Boolean,
    onRollDice: () -> Unit
) {
    val activePlayer = state.currentPlayer
    val activeColor = state.currentTurnColor
    val pal = activeColor.palette()

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = WalnutSurface.copy(alpha = 0.96f),
        border = BorderStroke(1.5.dp, if (canHumanRoll) RoyalGold else WalnutBorder),
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Turn identity, status cue & recent rolls
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(pal.primary)
                    )
                    Text(
                        text = if (activePlayer != null) "${activePlayer.name}${strings.turnSuffix}" else "",
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = state.statusMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (canHumanRoll || state.phase == GamePhase.SELECT_TOKEN) RoyalGoldBright else MutedSand,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Recent roll pip history strip
                if (state.recentRolls.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        state.recentRolls.forEachIndexed { idx, (color, roll) ->
                            val rPal = color.palette()
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(rPal.primary.copy(alpha = if (idx == 0) 0.95f else 0.45f))
                            ) {
                                Text(
                                    text = roll.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (idx == 0) rPal.onPrimary else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Right: Tactile 3D Ivory Dice
            DiceWidget(
                value = state.displayedDiceFace,
                activeColor = activeColor,
                isRolling = state.phase == GamePhase.ROLLING,
                canRoll = canHumanRoll,
                contentDescriptionText = stringResource(R.string.cd_dice),
                onRoll = onRollDice,
                size = 64.dp
            )
        }
    }
}

@Composable
private fun FloatingEventBanner(state: LudoUiState) {
    val banner = state.banner
    AnimatedVisibility(
        visible = banner != null,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.85f),
        exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.9f)
    ) {
        if (banner != null) {
            val accent = banner.accentColor?.palette()?.primary ?: RoyalGold
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (banner.isHighlight) accent else EspressoDark.copy(alpha = 0.92f),
                border = BorderStroke(1.5.dp, RoyalGoldBright),
                shadowElevation = 12.dp
            ) {
                Text(
                    text = banner.text,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (banner.isHighlight && banner.accentColor == PlayerColor.YELLOW) {
                        EspressoDark
                    } else {
                        Color.White
                    },
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }
        }
    }
}
