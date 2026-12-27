package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.LudoStrings
import com.example.game.LudoViewModel
import com.example.game.ScreenRoute
import com.example.ui.components.ExitConfirmDialog
import com.example.ui.components.RulesBottomSheet
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.components.WinnerDialog
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.theme.LudoRoyalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            LudoRoyalTheme {
                LudoRoyalApp()
            }
        }
    }
}

@Composable
fun LudoRoyalApp(vm: LudoViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val strings = LudoStrings.get(state.language)

    Crossfade(targetState = state.screen, label = "screen_crossfade") { route ->
        when (route) {
            ScreenRoute.HOME -> HomeScreen(
                state = state,
                strings = strings,
                onPlayVsBots = vm::startQuickVsBots,
                onPassAndPlay = { vm.openSetup("PASS_PLAY") },
                onCustomMatch = { vm.openSetup("CUSTOM") },
                onResumeMatch = vm::resumeGame,
                onToggleLanguage = vm::toggleLanguage,
                onToggleSound = vm::toggleSound,
                onOpenRules = { vm.setShowRules(true) },
                onOpenSettings = { vm.setShowSettings(true) }
            )

            ScreenRoute.SETUP -> SetupScreen(
                state = state,
                strings = strings,
                onBack = vm::openHome,
                onApplyPreset = vm::applySetupPreset,
                onCycleSeatType = vm::cycleSeatType,
                onSeatNameChange = vm::setSeatName,
                onToggleTripleSix = vm::toggleTripleSixRule,
                onToggleBonusCapture = vm::toggleBonusOnCapture,
                onToggleAutoMove = vm::toggleAutoMove,
                onStartMatch = vm::startConfiguredMatch
            )

            ScreenRoute.GAME -> GameScreen(
                state = state,
                strings = strings,
                onRollDice = vm::onDiceTapped,
                onTokenTap = vm::onTokenTapped,
                onBackRequest = { vm.setShowExitConfirm(true) },
                onRestartMatch = vm::restartMatch,
                onToggleSound = vm::toggleSound,
                onOpenRules = { vm.setShowRules(true) },
                onOpenSettings = { vm.setShowSettings(true) }
            )
        }
    }

    if (state.showRulesSheet) {
        RulesBottomSheet(
            strings = strings,
            onDismiss = { vm.setShowRules(false) }
        )
    }

    if (state.showSettingsSheet) {
        SettingsBottomSheet(
            strings = strings,
            language = state.language,
            rules = state.rules,
            onToggleLanguage = vm::toggleLanguage,
            onToggleSound = vm::toggleSound,
            onToggleHaptics = vm::toggleHaptics,
            onToggleTripleSix = vm::toggleTripleSixRule,
            onToggleBonusCapture = vm::toggleBonusOnCapture,
            onToggleAutoMove = vm::toggleAutoMove,
            onDismiss = { vm.setShowSettings(false) }
        )
    }

    if (state.showWinnerDialog) {
        val unfinishedCount = state.activePlayers.count { !it.hasWon }
        WinnerDialog(
            strings = strings,
            players = state.players,
            rankings = state.rankings,
            canKeepPlaying = unfinishedCount > 1,
            onPlayAgain = vm::restartMatch,
            onKeepPlaying = vm::keepPlayingAfterWin,
            onBackToMenu = vm::openHome
        )
    }

    if (state.showExitConfirmDialog) {
        ExitConfirmDialog(
            strings = strings,
            onStay = { vm.setShowExitConfirm(false) },
            onLeave = vm::openHome
        )
    }
}
