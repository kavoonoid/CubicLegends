package com.example.cubiclegends.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cubiclegends.data.source.EnemyPool
import com.example.cubiclegends.domain.battle.BattleEngine
import com.example.cubiclegends.ui.screens.battle.BattleScreen
import com.example.cubiclegends.ui.screens.battle.BattleSettingsScreen
import com.example.cubiclegends.ui.screens.battle.BattleViewModel
import com.example.cubiclegends.ui.screens.character.CharacterSelectScreen
import com.example.cubiclegends.ui.screens.dungeon.DungeonMapScreen
import com.example.cubiclegends.ui.screens.dungeon.DungeonViewModel
import com.example.cubiclegends.ui.screens.mainmenu.AboutScreen
import com.example.cubiclegends.ui.screens.mainmenu.MainMenuScreen
import com.example.cubiclegends.ui.screens.mainmenu.SettingsScreen
import com.example.cubiclegends.ui.screens.reward.RewardScreen
import com.example.cubiclegends.ui.screens.reward.RewardViewModel

/*** Root navigation graph. */
@Composable
fun CubicLegendsNavGraph(
    navController: NavHostController = rememberNavController()
) {
    val dungeonViewModel: DungeonViewModel = viewModel()

    fun goToMenu() {
        navController.navigate(Routes.MAIN_MENU) {
            popUpTo(Routes.MAIN_MENU) { inclusive = true }
        }
    }

    fun openRunSettings() {
        navController.navigate(Routes.BATTLE_SETTINGS) { launchSingleTop = true }
    }

    fun continueRun() {
        navController.navigate(Routes.DUNGEON) { launchSingleTop = true }
        when {
            dungeonViewModel.rewardPending -> navController.navigate(Routes.REWARD)
            dungeonViewModel.battle != null -> navController.navigate(Routes.BATTLE)
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.MAIN_MENU
    ) {
        composable(Routes.MAIN_MENU) {
            val progress by dungeonViewModel.progress.collectAsState()
            val hasSave = progress != null
            MainMenuScreen(
                hasSave = hasSave,
                onPlay = {
                    if (hasSave) continueRun()
                    else navController.navigate(Routes.CHARACTER_SELECT)
                },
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
                        popUpTo(Routes.CHARACTER_SELECT) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.DUNGEON) {
            DungeonMapScreen(
                viewModel = dungeonViewModel,
                onPathChosen = { navController.navigate(Routes.BATTLE) },
                onBoss = {
                    dungeonViewModel.startBoss()
                    navController.navigate(Routes.BATTLE)
                },
                onOpenSettings = ::openRunSettings,
                onBackToMenu = ::goToMenu // the run stays saved
            )
        }

        composable(Routes.BATTLE) {
            val enemy by dungeonViewModel.pendingEnemy.collectAsState()
            val progress by dungeonViewModel.progress.collectAsState()
            val hero = progress?.hero
            val currentEnemy = enemy

            LaunchedEffect(hero, currentEnemy) {
                val onBattle = navController.currentBackStackEntry?.destination?.route == Routes.BATTLE
                if (onBattle && (hero == null || currentEnemy == null)) {
                    navController.popBackStack()
                }
            }

            if (hero == null || currentEnemy == null) return@composable

            val battleViewModel: BattleViewModel = viewModel {
                BattleViewModel(BattleEngine()).also { vm ->
                    val saved = dungeonViewModel.battle
                    if (saved != null) vm.restore(saved) else vm.startBattle(hero, currentEnemy)
                }
            }

            // Save after every action
            LaunchedEffect(battleViewModel) {
                battleViewModel.state.collect { state ->
                    if (state != null) dungeonViewModel.saveBattle(state)
                }
            }

            // System "back" must not leave the battle
            BackHandler { openRunSettings() }

            BattleScreen(
                viewModel = battleViewModel,
                depth = progress?.depth ?: 1,
                onOpenSettings = ::openRunSettings,
                onVictory = {
                    if (currentEnemy.name == EnemyPool.BOSS_NAME) {
                        dungeonViewModel.clear() // the game is beaten, start over
                        goToMenu()
                    } else {
                        battleViewModel.currentHero()?.let { dungeonViewModel.onBattleWon(it) }
                        navController.navigate(Routes.REWARD) {
                            popUpTo(Routes.BATTLE) { inclusive = true }
                        }
                    }
                },
                onDefeat = {
                    dungeonViewModel.clear()
                    goToMenu()
                }
            )
        }

        composable(Routes.BATTLE_SETTINGS) {
            BattleSettingsScreen(
                onResume = { navController.popBackStack() },
                onMainMenu = ::goToMenu
            )
        }

        composable(Routes.REWARD) {
            val rewardViewModel: RewardViewModel = viewModel()
            val progress by dungeonViewModel.progress.collectAsState()

            fun finish() {
                navController.navigate(Routes.DUNGEON) {
                    popUpTo(Routes.DUNGEON) { inclusive = true }
                }
            }

            BackHandler { openRunSettings() }

            RewardScreen(
                progress = progress,
                viewModel = rewardViewModel,
                onOpenSettings = ::openRunSettings,
                onDieChosen = { chosenDie ->
                    dungeonViewModel.onFloorCleared(chosenDie)
                    finish()
                },
                onSkip = {
                    dungeonViewModel.onFloorCleared(chosenDie = null)
                    finish()
                }
            )
        }
    }
}
