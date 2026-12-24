package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.catalog.ToyCatalog
import com.example.ui.screens.EggHatchScreen
import com.example.ui.screens.PianoGameScreen
import com.example.ui.screens.StageMapScreen
import com.example.ui.screens.ToyBoxScreen
import com.example.viewmodel.AppProgressViewModel
import com.example.viewmodel.GameSessionViewModel

object PoppyRoutes {
    const val ROUTE_STAGE_MAP = "stage_map"
    const val ROUTE_GAME = "game/{stageNumber}"
    const val ROUTE_EGG_HATCH = "egg_hatch/{stageNumber}/{alreadyCollected}"
    const val ROUTE_TOY_BOX = "toy_box"

    fun gameRoute(stageNumber: Int): String = "game/$stageNumber"
    fun eggHatchRoute(stageNumber: Int, alreadyCollected: Boolean): String =
        "egg_hatch/$stageNumber/$alreadyCollected"
}

@Composable
fun PoppyTilesApp(
    progressViewModel: AppProgressViewModel
) {
    val navController = rememberNavController()
    val appState by progressViewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = PoppyRoutes.ROUTE_STAGE_MAP
    ) {
        composable(PoppyRoutes.ROUTE_STAGE_MAP) {
            StageMapScreen(
                uiState = appState,
                onSelectStage = { stageNumber ->
                    navController.navigate(PoppyRoutes.gameRoute(stageNumber))
                },
                onOpenToyBox = {
                    navController.navigate(PoppyRoutes.ROUTE_TOY_BOX)
                },
                onToggleSound = progressViewModel::toggleSound
            )
        }

        composable(
            route = PoppyRoutes.ROUTE_GAME,
            arguments = listOf(navArgument("stageNumber") { type = NavType.IntType })
        ) { backStackEntry ->
            val stageNumber = backStackEntry.arguments?.getInt("stageNumber") ?: 1
            val sessionViewModel: GameSessionViewModel = viewModel(
                key = "game_stage_$stageNumber",
                factory = GameSessionViewModel.Factory(
                    stageNumber = stageNumber,
                    soundEngine = progressViewModel.soundEngine
                )
            )
            PianoGameScreen(
                viewModel = sessionViewModel,
                soundEnabled = appState.soundEnabled,
                onToggleSound = progressViewModel::toggleSound,
                onStageCleared = { clearedStage, hits, total ->
                    progressViewModel.onStageCompleted(clearedStage, hits, total) { alreadyCollected ->
                        navController.navigate(
                            PoppyRoutes.eggHatchRoute(clearedStage, alreadyCollected)
                        ) {
                            popUpTo(PoppyRoutes.ROUTE_STAGE_MAP) { inclusive = false }
                        }
                    }
                },
                onExitToMap = {
                    navController.popBackStack(PoppyRoutes.ROUTE_STAGE_MAP, inclusive = false)
                }
            )
        }

        composable(
            route = PoppyRoutes.ROUTE_EGG_HATCH,
            arguments = listOf(
                navArgument("stageNumber") { type = NavType.IntType },
                navArgument("alreadyCollected") { type = NavType.BoolType }
            )
        ) { backStackEntry ->
            val stageNumber = backStackEntry.arguments?.getInt("stageNumber") ?: 1
            val alreadyCollected = backStackEntry.arguments?.getBoolean("alreadyCollected") ?: false
            val toy = ToyCatalog.byStage(stageNumber)

            EggHatchScreen(
                stageNumber = stageNumber,
                alreadyCollectedInitial = alreadyCollected,
                soundEngine = progressViewModel.soundEngine,
                onEggHatched = { stageNum, onResult ->
                    progressViewModel.onEggHatched(stageNum, onResult)
                },
                onPlayToyJingle = {
                    progressViewModel.playToyInteraction(toy)
                },
                onPlayNextStage = { nextStage ->
                    navController.navigate(PoppyRoutes.gameRoute(nextStage)) {
                        popUpTo(PoppyRoutes.ROUTE_STAGE_MAP) { inclusive = false }
                    }
                },
                onReplayStage = {
                    navController.navigate(PoppyRoutes.gameRoute(stageNumber)) {
                        popUpTo(PoppyRoutes.ROUTE_STAGE_MAP) { inclusive = false }
                    }
                },
                onOpenToyBox = {
                    navController.navigate(PoppyRoutes.ROUTE_TOY_BOX) {
                        popUpTo(PoppyRoutes.ROUTE_STAGE_MAP) { inclusive = false }
                    }
                },
                onBackToMap = {
                    navController.popBackStack(PoppyRoutes.ROUTE_STAGE_MAP, inclusive = false)
                }
            )
        }

        composable(PoppyRoutes.ROUTE_TOY_BOX) {
            ToyBoxScreen(
                uiState = appState,
                onBack = {
                    navController.popBackStack(PoppyRoutes.ROUTE_STAGE_MAP, inclusive = false)
                },
                onPlayFirstStage = {
                    navController.navigate(PoppyRoutes.gameRoute(1)) {
                        popUpTo(PoppyRoutes.ROUTE_STAGE_MAP) { inclusive = false }
                    }
                },
                onInteractWithToy = progressViewModel::playToyInteraction
            )
        }
    }
}
