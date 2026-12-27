package com.example.cubiclegends.ui.screens.dungeon

import androidx.lifecycle.ViewModel
import com.example.cubiclegends.data.source.EnemyPool
import com.example.cubiclegends.domain.model.Dice
import com.example.cubiclegends.domain.model.Enemy
import com.example.cubiclegends.domain.model.GameProgress
import com.example.cubiclegends.domain.model.Hero
import com.example.cubiclegends.domain.model.PathChoice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Owns the current dungeon run. Survives across battle/reward screens
 * as long as the same ViewModel instance (or a shared holder) is used.
 */
class DungeonViewModel : ViewModel() {

    private val _progress = MutableStateFlow<GameProgress?>(null)
    val progress: StateFlow<GameProgress?> = _progress.asStateFlow()

    /** Pending enemy for the next battle (set when player picks a path). */
    private val _pendingEnemy = MutableStateFlow<Enemy?>(null)
    val pendingEnemy: StateFlow<Enemy?> = _pendingEnemy.asStateFlow()

    fun startRun(hero: Hero) {
        _progress.value = GameProgress(hero = hero, depth = 1)
        _pendingEnemy.value = null
    }

    /**
     * Player chose left or right (depths 1..9).
     * Picks a random enemy and signals that battle should start.
     */
    fun choosePath(choice: PathChoice): Enemy {
        val enemy = EnemyPool.all().random()
        _pendingEnemy.value = enemy
        _progress.update { it?.copy(path = it.path + choice) }
        return enemy
    }

    /** Called after victory + reward. Advances depth. */
    fun onFloorCleared(chosenDie: Dice?, goldEarned: Int = 10) {
        _progress.update { current ->
            current ?: return@update null
            var next = current
            if (chosenDie != null) {
                next = next.addDie(chosenDie)
            }
            // Advance to next depth after clearing current floor
            if (next.canAdvance) {
                next.copy(depth = next.depth + 1)
            } else {
                next // already at boss floor
            }
        }
        _pendingEnemy.value = null
    }

    fun currentHero(): Hero? = _progress.value?.hero

    /** Sync hero state after a battle (HP, energy, block cleared externally). */
    fun updateHero(hero: Hero) {
        _progress.update { it?.withHero(hero.clearBlock()) }
    }

    fun clear() {
        _progress.value = null
        _pendingEnemy.value = null
    }
}
