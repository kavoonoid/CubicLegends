package com.example.cubiclegends.ui.screens.battle

import androidx.lifecycle.ViewModel
import com.example.cubiclegends.data.source.EnemyPool
import com.example.cubiclegends.data.source.StartingDecks
import com.example.cubiclegends.domain.battle.BattleEngine
import com.example.cubiclegends.domain.model.BattleState
import com.example.cubiclegends.domain.model.Hero
import com.example.cubiclegends.domain.model.Enemy
import com.example.cubiclegends.domain.model.HeroClass
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

/**
 * Holds battle state and exposes actions to the UI.
 * All mutations go through BattleEngine.
 */
class BattleViewModel(
    private val engine: BattleEngine = BattleEngine()
) : ViewModel() {

    private val _state = MutableStateFlow<BattleState?>(null)
    val state: StateFlow<BattleState?> = _state.asStateFlow()

    fun startBattle(
        hero: Hero = createDefaultHero(),
        enemy : Enemy = EnemyPool.all().random()
    ) {
        _state.value = engine.createInitialState(hero, enemy)
    }

    /** Select a die from hand → it is rolled and applied immediately. */
    fun selectDie(dieId: String) {
        _state.update { current ->
            current?.let { engine.selectDie(it, dieId) }
        }
    }

    /** Activate Double when energy bar is full. */
    fun activateAbility() {
        _state.update { current ->
            current?.let { engine.activateAbility(it) }
        }
    }

    fun endTurn() {
        _state.update { current ->
            current?.let { engine.endPlayerTurn(it) }
        }
    }

    /** Current hero snapshot (HP, energy, deck) for syncing back to the run. */
    fun currentHero(): Hero? = _state.value?.hero

    private fun createDefaultHero(): Hero {
        return Hero(
            id = UUID.randomUUID().toString(),
            heroClass = HeroClass.WARRIOR,
            maxHp = 50,
            currentHp = 50,
            deck = StartingDecks.forClass(HeroClass.WARRIOR)
        )
    }
}