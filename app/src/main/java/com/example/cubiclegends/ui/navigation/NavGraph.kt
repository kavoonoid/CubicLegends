package com.example.cubiclegends.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cubiclegends.domain.battle.BattleEngine
import com.example.cubiclegends.domain.model.Enemy
import com.example.cubiclegends.ui.screens.battle.BattleScreen
import com.example.cubiclegends.ui.screens.battle.BattleViewModel
import com.example.cubiclegends.ui.screens.character.CharacterSelectScreen
import com.example.cubiclegends.ui.screens.dungeon.DungeonMapScreen
import com.example.cubiclegends.ui.screens.dungeon.DungeonViewModel
import com.example.cubiclegends.ui.screens.mainmenu.AboutScreen
import com.example.cubiclegends.ui.screens.mainmenu.MainMenuScreen
import com.example.cubiclegends.ui.screens.mainmenu.SettingsScreen
import com.example.cubiclegends.ui.screens.reward.RewardScreen
import com.example.cubiclegends.ui.screens.reward.RewardViewModel

/**
 * Root navigation graph.
 *
 * Flow:
 * MainMenu → CharacterSelect → Dungeon ⇄ Battle → Reward → Dungeon
 *                         ↳ Settings / About (placeholders)
 */
@Composable
fun CubicLegendsNavGraph(
    navController: NavHostController = rememberNavController()
) {
    // Shared across dungeon / battle / reward so the run state survives
    val dungeonViewModel: DungeonViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.MAIN_MENU
    ) {
        composable(Routes.MAIN_MENU) {
            MainMenuScreen(
                onPlay = { navController.navigate(Routes.CHARACTER_SELECT) },
                onSettings = { navController.navigate(Routes.SETTINGS) },
                onAbout = { navController.navigate(Routes.ABOUT) }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.ABOUT) {
            AboutScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.CHARACTER_SELECT) {
            CharacterSelectScreen(
                onCharacterSelected = { hero ->
                    dungeonViewModel.startRun(hero)
                    navController.navigate(Routes.DUNGEON) {
                        // Clear character select from back stack
                        popUpTo(Routes.CHARACTER_SELECT) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.DUNGEON) {
            DungeonMapScreen(
                viewModel = dungeonViewModel,
                onPathChosen = {
                    navController.navigate(Routes.BATTLE)
                },
                onBoss = {
                    // Boss not implemented yet — stay on dungeon
                },
                onBackToMenu = {
                    dungeonViewModel.clear()
                    navController.navigate(Routes.MAIN_MENU) {
                        popUpTo(Routes.MAIN_MENU) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.BATTLE) {
            val enemy by dungeonViewModel.pendingEnemy.collectAsState()
            val hero = dungeonViewModel.currentHero()

            // Navigate back outside composition if required state is missing
            LaunchedEffect(hero, enemy) {
                if (hero == null || enemy == null) {
                    navController.popBackStack()
                }
            }

            if (hero == null || enemy == null) return@composable

            enemy?.let { currentEnemy ->
                val battleViewModel = remember(hero.id, currentEnemy.id) {
                    BattleViewModel(BattleEngine()).also { vm ->
                        vm.startBattle(hero, currentEnemy)
                    }
                }

                BattleScreen(
                    viewModel = battleViewModel,
                    onVictory = {
                        // Persist post-battle hero (HP, energy, deck) into the run
                        battleViewModel.currentHero()?.let { dungeonViewModel.updateHero(it) }
                        navController.navigate(Routes.REWARD) {
                            popUpTo(Routes.BATTLE) { inclusive = true }
                        }
                    },
                    onDefeat = {
                        dungeonViewModel.clear()
                        navController.navigate(Routes.MAIN_MENU) {
                            popUpTo(Routes.MAIN_MENU) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable(Routes.REWARD) {
            val rewardViewModel: RewardViewModel = viewModel()

            RewardScreen(
                viewModel = rewardViewModel,
                onDieChosen = { chosenDie ->
                    dungeonViewModel.onFloorCleared(chosenDie, goldEarned = 10)
                    navController.navigate(Routes.DUNGEON) {
                        popUpTo(Routes.REWARD) { inclusive = true }
                    }
                },
                onSkip = {
                    // Optional: allow skipping the die (still get gold)
                    dungeonViewModel.onFloorCleared(chosenDie = null, goldEarned = 10)
                    navController.navigate(Routes.DUNGEON) {
                        popUpTo(Routes.REWARD) { inclusive = true }
                    }
                }
            )
        }
    }
}
