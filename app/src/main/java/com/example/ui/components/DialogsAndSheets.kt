package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.game.AppLanguage
import com.example.game.GameRules
import com.example.game.LocalizedStrings
import com.example.game.LudoPlayer
import com.example.game.PlayerColor
import com.example.game.PlayerType
import com.example.ui.theme.EspressoDark
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSand
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.WalnutBorder
import com.example.ui.theme.WalnutElevated
import com.example.ui.theme.WalnutSurface
import com.example.ui.theme.palette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesBottomSheet(
    strings: LocalizedStrings,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = WalnutSurface,
        contentColor = IvoryText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = RoyalGoldBright
                    )
                    Text(
                        text = strings.rulesHeader,
                        style = MaterialTheme.typography.headlineSmall,
                        color = RoyalGoldBright
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = MutedSand
                    )
                }
            }

            val icons = listOf(
                Icons.Rounded.Casino,
                Icons.Rounded.AutoAwesome,
                Icons.Rounded.Replay,
                Icons.Rounded.Shield,
                Icons.Rounded.EmojiEvents
            )

            strings.ruleItems.forEachIndexed { idx, (title, body) ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = WalnutElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, WalnutBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(RoyalGold.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icons.getOrElse(idx) { Icons.Rounded.Star },
                                contentDescription = null,
                                tint = RoyalGoldBright,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryText
                            )
                            Text(
                                text = body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSand
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    strings: LocalizedStrings,
    language: AppLanguage,
    rules: GameRules,
    onToggleLanguage: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleTripleSix: () -> Unit,
    onToggleBonusCapture: () -> Unit,
    onToggleAutoMove: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = WalnutSurface,
        contentColor = IvoryText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.settings,
                    style = MaterialTheme.typography.headlineSmall,
                    color = RoyalGoldBright
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = MutedSand
                    )
                }
            }

            // Language row
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = WalnutElevated,
                border = androidx.compose.foundation.BorderStroke(1.dp, WalnutBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleLanguage)
                    .testTag("settings_language_row")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = RoyalGoldBright
                        )
                        Text(
                            text = strings.languageTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = RoyalGold
                    ) {
                        Text(
                            text = if (language == AppLanguage.EN) "English" else "नेपाली",
                            style = MaterialTheme.typography.labelLarge,
                            color = EspressoDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            RuleToggleRow(
                icon = Icons.Rounded.VolumeUp,
                title = strings.soundTitle,
                checked = rules.soundEnabled,
                onCheckedChange = { onToggleSound() },
                testTag = "toggle_sound"
            )
            RuleToggleRow(
                icon = Icons.Rounded.Vibration,
                title = strings.hapticsTitle,
                checked = rules.hapticsEnabled,
                onCheckedChange = { onToggleHaptics() },
                testTag = "toggle_haptics"
            )

            HorizontalDivider(color = WalnutBorder)

            RuleToggleRow(
                icon = Icons.Rounded.Casino,
                title = strings.tripleSixTitle,
                subtitle = strings.tripleSixDesc,
                checked = rules.tripleSixForfeits,
                onCheckedChange = { onToggleTripleSix() },
                testTag = "toggle_triple_six"
            )
            RuleToggleRow(
                icon = Icons.Rounded.AutoAwesome,
                title = strings.bonusCaptureTitle,
                subtitle = strings.bonusCaptureDesc,
                checked = rules.bonusOnCapture,
                onCheckedChange = { onToggleBonusCapture() },
                testTag = "toggle_bonus_capture"
            )
            RuleToggleRow(
                icon = Icons.Rounded.TouchApp,
                title = strings.autoMoveTitle,
                subtitle = strings.autoMoveDesc,
                checked = rules.autoMoveSingleOption,
                onCheckedChange = { onToggleAutoMove() },
                testTag = "toggle_auto_move"
            )
        }
    }
}

@Composable
fun RuleToggleRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    testTag: String = ""
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = WalnutElevated,
        border = androidx.compose.foundation.BorderStroke(1.dp, WalnutBorder),
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) RoyalGoldBright else MutedSand
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSand
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = EspressoDark,
                    checkedTrackColor = RoyalGold,
                    uncheckedThumbColor = MutedSand,
                    uncheckedTrackColor = WalnutSurface
                )
            )
        }
    }
}

@Composable
fun WinnerDialog(
    strings: LocalizedStrings,
    players: List<LudoPlayer>,
    rankings: List<PlayerColor>,
    canKeepPlaying: Boolean,
    onPlayAgain: () -> Unit,
    onKeepPlaying: () -> Unit,
    onBackToMenu: () -> Unit
) {
    val winner = rankings.firstOrNull()?.let { color -> players.firstOrNull { it.color == color } }
    val activePlayers = players.filter { it.type != PlayerType.OFF }
    val orderedStandings = buildList {
        rankings.forEach { c -> activePlayers.firstOrNull { it.color == c }?.let(::add) }
        activePlayers
            .filter { it.color !in rankings }
            .sortedByDescending { it.finishedCount * 100 + it.tokens.sumOf { t -> t.progress.coerceAtLeast(0) } }
            .forEach(::add)
    }

    Dialog(onDismissRequest = { if (canKeepPlaying) onKeepPlaying() }) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = WalnutSurface,
            border = androidx.compose.foundation.BorderStroke(2.dp, RoyalGold)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(RoyalGoldBright, RoyalGold, Color(0xFF8A5D12))
                            )
                        )
                        .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = EspressoDark,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = strings.winnerTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = RoyalGoldBright,
                        textAlign = TextAlign.Center
                    )
                    if (winner != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = winner.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = winner.color.palette().light,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.matchPodium,
                        style = MaterialTheme.typography.labelLarge,
                        color = MutedSand
                    )
                    orderedStandings.forEachIndexed { idx, player ->
                        val pal = player.color.palette()
                        val medalColor = when (idx) {
                            0 -> RoyalGoldBright
                            1 -> Color(0xFFD5D8DC)
                            2 -> Color(0xFFCD8B5B)
                            else -> MutedSand
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = WalnutElevated,
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (idx == 0) 1.5.dp else 1.dp,
                                color = if (idx == 0) RoyalGold else WalnutBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(medalColor.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = medalColor
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(pal.primary)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = player.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = IvoryText
                                    )
                                    Text(
                                        text = "${strings.home} ${player.finishedCount}/4 • ${strings.captures} ${player.capturesMade} • ${strings.sixes} ${player.sixesRolled}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSand
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onPlayAgain,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("winner_play_again_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalGold,
                            contentColor = EspressoDark
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Replay, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.playAgain, style = MaterialTheme.typography.labelLarge)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (canKeepPlaying) {
                            OutlinedButton(
                                onClick = onKeepPlaying,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("winner_keep_playing_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, RoyalGold)
                            ) {
                                Text(
                                    text = strings.keepPlaying,
                                    color = RoyalGoldBright,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onBackToMenu,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("winner_home_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, WalnutBorder)
                        ) {
                            Icon(
                                Icons.Rounded.Home,
                                contentDescription = null,
                                tint = IvoryText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.home,
                                color = IvoryText,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExitConfirmDialog(
    strings: LocalizedStrings,
    onStay: () -> Unit,
    onLeave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onStay,
        containerColor = WalnutSurface,
        titleContentColor = RoyalGoldBright,
        textContentColor = IvoryText,
        title = {
            Text(text = strings.leaveMatchTitle, style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Text(text = strings.leaveMatchDesc, style = MaterialTheme.typography.bodyLarge)
        },
        confirmButton = {
            Button(
                onClick = onLeave,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalGold,
                    contentColor = EspressoDark
                ),
                modifier = Modifier.testTag("confirm_leave_button")
            ) {
                Text(strings.leave, style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onStay,
                modifier = Modifier.testTag("cancel_leave_button")
            ) {
                Text(strings.stay, color = MutedSand, style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}
