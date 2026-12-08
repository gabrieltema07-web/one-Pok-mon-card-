package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.ScreenRoute
import com.example.ui.screens.BattleScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.theme.MonUnoTheme
import com.example.viewmodel.UnoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MonUnoTheme {
                MonUnoApp()
            }
        }
    }
}

@Composable
fun MonUnoApp(viewModel: UnoViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var lastScreenBeforeRules by remember { mutableStateOf(ScreenRoute.HOME) }

    when (uiState.screen) {
        ScreenRoute.HOME -> {
            HomeScreen(
                uiState = uiState,
                onStartMode = { mode, stage -> viewModel.startGame(mode, stage) },
                onSelectDuelRival = { trainer -> viewModel.selectDuelRival(trainer) },
                onOpenRules = {
                    lastScreenBeforeRules = ScreenRoute.HOME
                    viewModel.openRules()
                },
                onToggleSound = { viewModel.toggleSound() }
            )
        }

        ScreenRoute.BATTLE -> {
            BattleScreen(
                uiState = uiState,
                canPassTurn = uiState.hasDrawnThisTurn && uiState.isHumanTurn,
                onCardTap = { card -> viewModel.onHumanCardTap(card) },
                onDrawTap = { viewModel.onHumanDrawTap() },
                onPassTurn = { viewModel.passTurnAfterDraw() },
                onWildColorPicked = { elem -> viewModel.onWildColorSelected(elem) },
                onUnoTap = { viewModel.onUnoButtonPressed() },
                onRematch = { viewModel.rematch() },
                onNextLeagueStage = { viewModel.startNextLeagueStage() },
                onExitToMenu = { viewModel.navigateHome() },
                onOpenRules = {
                    lastScreenBeforeRules = ScreenRoute.BATTLE
                    viewModel.openRules()
                },
                onToggleSound = { viewModel.toggleSound() }
            )
        }

        ScreenRoute.RULES -> {
            RulesScreen(
                onBack = {
                    if (lastScreenBeforeRules == ScreenRoute.BATTLE && uiState.players.isNotEmpty()) {
                        // Return to ongoing battle without resetting it
                        viewModel.navigateBackToBattleFromRules()
                    } else {
                        viewModel.navigateHome()
                    }
                }
            )
        }
    }
}
