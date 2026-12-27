package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.AppLanguage
import com.example.game.LocalizedStrings
import com.example.game.LudoUiState
import com.example.ui.components.TabletopBackground
import com.example.ui.theme.EspressoDark
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LudoBlue
import com.example.ui.theme.LudoGreen
import com.example.ui.theme.LudoRed
import com.example.ui.theme.LudoYellow
import com.example.ui.theme.MutedSand
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.RoyalGoldDeep
import com.example.ui.theme.WalnutBorder
import com.example.ui.theme.WalnutElevated

@Composable
fun HomeScreen(
    state: LudoUiState,
    strings: LocalizedStrings,
    onPlayVsBots: () -> Unit,
    onPassAndPlay: () -> Unit,
    onCustomMatch: () -> Unit,
    onResumeMatch: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenSettings: () -> Unit
) {
    TabletopBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Utility Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = WalnutElevated,
                        border = BorderStroke(1.dp, WalnutBorder),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable(onClick = onToggleLanguage)
                            .testTag("home_language_button")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Text(
                                text = if (state.language == AppLanguage.EN) "EN | नेपाली" else "नेपाली | EN",
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalGoldBright
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier.testTag("home_sound_button")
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
                            modifier = Modifier.testTag("home_rules_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HelpOutline,
                                contentDescription = stringResource(R.string.cd_rules),
                                tint = IvoryText
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("home_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.cd_settings),
                                tint = IvoryText
                            )
                        }
                    }
                }

                // Hero Banner Card with generated luxury wooden board artwork
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_ludo_hero_1798384829703)
                } else {
                    null
                }

                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = WalnutElevated,
                    border = BorderStroke(1.5.dp, RoyalGold.copy(alpha = 0.65f)),
                    shadowElevation = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_ludo_hero_1798384829703,
                            contentDescription = stringResource(R.string.cd_hero_board),
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Subtle bottom scrim for unmistakable gold title legibility
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.18f),
                                            EspressoDark.copy(alpha = 0.90f)
                                        )
                                    )
                                )
                        )

                        // Bottom brand lockup + 4 jewel color dots
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf(LudoRed, LudoGreen, LudoYellow, LudoBlue).forEach { c ->
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(c)
                                    )
                                }
                                Text(
                                    text = strings.appSubtitle.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalGoldBright,
                                    modifier = Modifier.padding(start = 4.dp)
                                )
                            }
                            Text(
                                text = strings.appTitle,
                                style = MaterialTheme.typography.displaySmall,
                                color = IvoryText,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // Resume card if a match is currently active
                AnimatedVisibility(
                    visible = state.hasActiveGame,
                    enter = fadeIn() + slideInVertically()
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = RoyalGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.5.dp, RoyalGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .clickable(onClick = onResumeMatch)
                            .testTag("resume_match_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(RoyalGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = EspressoDark,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.resumeMatch,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = RoyalGoldBright
                                )
                                Text(
                                    text = "${strings.turns}: ${state.matchStats.totalTurns} • ${strings.captures}: ${state.matchStats.totalCaptures}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = IvoryText.copy(alpha = 0.85f)
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = RoyalGoldBright
                            )
                        }
                    }
                }

                // Primary Mode Action: Play vs Bots
                ModeActionCard(
                    title = strings.playVsBot,
                    subtitle = strings.playVsBotSubtitle,
                    icon = Icons.Rounded.SmartToy,
                    accentBrush = Brush.linearGradient(listOf(RoyalGoldBright, RoyalGold, RoyalGoldDeep)),
                    isPrimary = true,
                    testTag = "play_vs_bots_button",
                    onClick = onPlayVsBots
                )

                // Local Pass & Play
                ModeActionCard(
                    title = strings.passAndPlay,
                    subtitle = strings.passAndPlaySubtitle,
                    icon = Icons.Rounded.Groups,
                    accentBrush = Brush.linearGradient(listOf(LudoGreen, Color(0xFF136838))),
                    isPrimary = false,
                    testTag = "pass_and_play_button",
                    onClick = onPassAndPlay
                )

                // Custom Match Setup
                ModeActionCard(
                    title = strings.customMatch,
                    subtitle = strings.customMatchSubtitle,
                    icon = Icons.Rounded.Tune,
                    accentBrush = Brush.linearGradient(listOf(LudoBlue, Color(0xFF154391))),
                    isPrimary = false,
                    testTag = "custom_match_button",
                    onClick = onCustomMatch
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ModeActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentBrush: Brush,
    isPrimary: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (isPrimary) Color.Transparent else WalnutElevated,
        border = BorderStroke(
            width = if (isPrimary) 0.dp else 1.2.dp,
            color = if (isPrimary) Color.Transparent else WalnutBorder
        ),
        shadowElevation = if (isPrimary) 10.dp else 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 76.dp)
            .clip(RoundedCornerShape(22.dp))
            .then(if (isPrimary) Modifier.background(accentBrush) else Modifier)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .then(
                        if (isPrimary) {
                            Modifier.background(EspressoDark.copy(alpha = 0.16f))
                        } else {
                            Modifier.background(accentBrush)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isPrimary) EspressoDark else Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isPrimary) EspressoDark else IvoryText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isPrimary) EspressoDark.copy(alpha = 0.78f) else MutedSand
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = if (isPrimary) EspressoDark else RoyalGoldBright
            )
        }
    }
}
