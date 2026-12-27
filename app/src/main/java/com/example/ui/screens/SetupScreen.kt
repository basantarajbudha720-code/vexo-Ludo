package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.LocalizedStrings
import com.example.game.LudoUiState
import com.example.game.PlayerColor
import com.example.game.PlayerType
import com.example.game.SeatConfig
import com.example.ui.components.RuleToggleRow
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
fun SetupScreen(
    state: LudoUiState,
    strings: LocalizedStrings,
    onBack: () -> Unit,
    onApplyPreset: (Int) -> Unit,
    onCycleSeatType: (PlayerColor) -> Unit,
    onSeatNameChange: (PlayerColor, String) -> Unit,
    onToggleTripleSix: () -> Unit,
    onToggleBonusCapture: () -> Unit,
    onToggleAutoMove: () -> Unit,
    onStartMatch: () -> Unit
) {
    BackHandler(onBack = onBack)

    TabletopBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("setup_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = IvoryText
                    )
                }
                Text(
                    text = strings.setupTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = RoyalGoldBright,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            // Scrollable configuration content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Quick Presets
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.quickPresets,
                        style = MaterialTheme.typography.labelLarge,
                        color = MutedSand
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val presets = listOf(2 to strings.players2, 3 to strings.players3, 4 to strings.players4)
                        presets.forEach { (count, label) ->
                            val selected = state.activeSeatCount == count
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) RoyalGold else WalnutElevated,
                                border = BorderStroke(1.dp, if (selected) RoyalGoldBright else WalnutBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clickable { onApplyPreset(count) }
                                    .testTag("preset_${count}p")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) EspressoDark else IvoryText
                                    )
                                }
                            }
                        }
                    }
                }

                // Configure 4 corner seats
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.configureSeats,
                        style = MaterialTheme.typography.labelLarge,
                        color = MutedSand
                    )
                    state.seatConfigs.forEach { seat ->
                        SeatConfigCard(
                            seat = seat,
                            strings = strings,
                            onCycleType = { onCycleSeatType(seat.color) },
                            onNameChange = { onSeatNameChange(seat.color, it) }
                        )
                    }
                }

                // House Rules
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.houseRules,
                        style = MaterialTheme.typography.labelLarge,
                        color = MutedSand
                    )
                    RuleToggleRow(
                        icon = Icons.Rounded.Casino,
                        title = strings.tripleSixTitle,
                        subtitle = strings.tripleSixDesc,
                        checked = state.rules.tripleSixForfeits,
                        onCheckedChange = { onToggleTripleSix() },
                        testTag = "setup_toggle_triple_six"
                    )
                    RuleToggleRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = strings.bonusCaptureTitle,
                        subtitle = strings.bonusCaptureDesc,
                        checked = state.rules.bonusOnCapture,
                        onCheckedChange = { onToggleBonusCapture() },
                        testTag = "setup_toggle_bonus_capture"
                    )
                    RuleToggleRow(
                        icon = Icons.Rounded.TouchApp,
                        title = strings.autoMoveTitle,
                        subtitle = strings.autoMoveDesc,
                        checked = state.rules.autoMoveSingleOption,
                        onCheckedChange = { onToggleAutoMove() },
                        testTag = "setup_toggle_auto_move"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Sticky Bottom CTA
            Surface(
                color = WalnutSurface.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, WalnutBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    val canStart = state.activeSeatCount >= 2
                    Button(
                        onClick = onStartMatch,
                        enabled = canStart,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalGold,
                            contentColor = EspressoDark
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 580.dp)
                            .heightIn(min = 56.dp)
                            .testTag("start_match_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (canStart) strings.startMatch else strings.needTwoPlayers,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SeatConfigCard(
    seat: SeatConfig,
    strings: LocalizedStrings,
    onCycleType: () -> Unit,
    onNameChange: (String) -> Unit
) {
    val pal = seat.color.palette()
    val isOff = seat.type == PlayerType.OFF
    val typeLabel = when (seat.type) {
        PlayerType.HUMAN -> strings.human
        PlayerType.BOT -> strings.bot
        PlayerType.OFF -> strings.off
    }
    val typeIcon = when (seat.type) {
        PlayerType.HUMAN -> Icons.Rounded.Person
        PlayerType.BOT -> Icons.Rounded.SmartToy
        PlayerType.OFF -> Icons.Rounded.Block
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isOff) WalnutSurface else WalnutElevated,
        border = BorderStroke(
            width = if (isOff) 1.dp else 1.5.dp,
            color = if (isOff) WalnutBorder else pal.primary.copy(alpha = 0.72f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (isOff) Color(0xFF5A4E44) else pal.primary),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = if (isOff) 0.25f else 0.9f))
                )
            }

            OutlinedTextField(
                value = seat.name,
                onValueChange = onNameChange,
                enabled = !isOff,
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    color = if (isOff) MutedSand else IvoryText
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = pal.primary,
                    unfocusedBorderColor = WalnutBorder,
                    disabledBorderColor = WalnutBorder.copy(alpha = 0.45f),
                    focusedContainerColor = WalnutSurface,
                    unfocusedContainerColor = WalnutSurface,
                    disabledContainerColor = Color.Transparent,
                    cursorColor = RoyalGoldBright
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("seat_name_${seat.color.name.lowercase()}")
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = when (seat.type) {
                    PlayerType.HUMAN -> pal.primary
                    PlayerType.BOT -> RoyalGold.copy(alpha = 0.2f)
                    PlayerType.OFF -> WalnutSurface
                },
                border = BorderStroke(
                    1.dp,
                    when (seat.type) {
                        PlayerType.HUMAN -> pal.light
                        PlayerType.BOT -> RoyalGold
                        PlayerType.OFF -> WalnutBorder
                    }
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onCycleType)
                    .testTag("seat_type_${seat.color.name.lowercase()}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = typeIcon,
                        contentDescription = null,
                        tint = when (seat.type) {
                            PlayerType.HUMAN -> pal.onPrimary
                            PlayerType.BOT -> RoyalGoldBright
                            PlayerType.OFF -> MutedSand
                        },
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = typeLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = when (seat.type) {
                            PlayerType.HUMAN -> pal.onPrimary
                            PlayerType.BOT -> RoyalGoldBright
                            PlayerType.OFF -> MutedSand
                        }
                    )
                }
            }
        }
    }
}
