package com.example.cubiclegends.ui.screens.dungeon

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.cubiclegends.data.local.RunStorage
import com.example.cubiclegends.data.local.SavedRun
import com.example.cubiclegends.data.source.EnemyPool
import com.example.cubiclegends.domain.model.BattleState
import com.example.cubiclegends.domain.model.Dice
import com.example.cubiclegends.domain.model.Enemy
import com.example.cubiclegends.domain.model.GameProgress
import com.example.cubiclegends.domain.model.Hero
import com.example.cubiclegends.domain.model.PathChoice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Owns the current dungeon run and saves it after every change. */
class DungeonViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = RunStorage(application)
    private val saved = storage.load()

    private val _progress = MutableStateFlow(saved?.progress)
    val progress: StateFlow<GameProgress?> = _progress.asStateFlow()

    private val _pendingEnemy = MutableStateFlow(saved?.battle?.enemy)
    val pendingEnemy: StateFlow<Enemy?> = _pendingEnemy.asStateFlow()

    /** Unfinished battle, if any. */
    var battle: BattleState? = saved?.battle
        private set

    /** The battle is won but the reward is not taken yet. */
    var rewardPending: Boolean = saved?.rewardPending ?: false
        private set

    fun startRun(hero: Hero) {
        _progress.value = GameProgress(hero = hero, depth = 1)
        _pendingEnemy.value = null
        battle = null
        rewardPending = false
        persist()
    }

    fun choosePath(choice: PathChoice): Enemy {
        val enemy = EnemyPool.all().random()
        _progress.value = _progress.value?.let { it.copy(path = it.path + choice) }
        prepareBattle(enemy)
        return enemy
    }

    fun startBoss() = prepareBattle(EnemyPool.boss())

    private fun prepareBattle(enemy: Enemy) {
        battle = null
        _pendingEnemy.value = enemy
        persist()
    }

    fun saveBattle(state: BattleState) {
        battle = state
        persist()
    }

    fun onBattleWon(hero: Hero) {
        _progress.value = _progress.value?.withHero(hero.clearBlock())
        battle = null
        rewardPending = true
        persist()
    }

    fun onFloorCleared(chosenDie: Dice?, goldEarned: Int = 10) {
        if (!rewardPending) return // protects against a double tap
        val current = _progress.value ?: return
        val next = if (chosenDie != null) current.addDie(chosenDie) else current
        _progress.value = if (next.canAdvance) next.copy(depth = next.depth + 1) else next
        _pendingEnemy.value = null
        rewardPending = false
        persist()
    }

    fun currentHero(): Hero? = _progress.value?.hero

    /** Ends the run and removes the save. */
    fun clear() {
        _progress.value = null
        _pendingEnemy.value = null
        battle = null
        rewardPending = false
        storage.clear()
    }

    private fun persist() {
        val run = _progress.value ?: return
        storage.save(SavedRun(run, battle, rewardPending))
    }
}
