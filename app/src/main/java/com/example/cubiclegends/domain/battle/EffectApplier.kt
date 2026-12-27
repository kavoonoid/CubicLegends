package com.example.cubiclegends.domain.battle

import com.example.cubiclegends.domain.model.BattlePhase
import com.example.cubiclegends.domain.model.BattleState
import com.example.cubiclegends.domain.model.Dice
import com.example.cubiclegends.domain.model.DiceType

/**
 * Applies a single already-rolled die effect to BattleState.
 * Multiplier is used by the Double ability.
 */
class EffectApplier {

    fun apply(
        state: BattleState,
        die: Dice,
        multiplier: Int = 1
    ): BattleState {
        if (die.isUsed) return state

        val effectiveValue = die.value * multiplier
        val logEntry: String
        var newState: BattleState

        when (die.type) {
            DiceType.ATTACK -> {
                val newEnemy = state.enemy.takeDamage(effectiveValue)
                logEntry = "Dealt $effectiveValue damage to ${state.enemy.name}"
                newState = state.copy(
                    enemy = newEnemy,
                    hand = markUsed(state.hand, die.id),
                    selectedCount = state.selectedCount + 1,
                    log = state.log + logEntry
                )
            }

            DiceType.BLOCK -> {
                logEntry = "Gained $effectiveValue block"
                newState = state.copy(
                    hero = state.hero.addBlock(effectiveValue),
                    hand = markUsed(state.hand, die.id),
                    selectedCount = state.selectedCount + 1,
                    log = state.log + logEntry
                )
            }

            DiceType.HEAL -> {
                logEntry = "Healed for $effectiveValue"
                newState = state.copy(
                    hero = state.hero.heal(effectiveValue),
                    hand = markUsed(state.hand, die.id),
                    selectedCount = state.selectedCount + 1,
                    log = state.log + logEntry
                )
            }

            DiceType.ENERGY -> {
                logEntry = "Gained $effectiveValue energy"
                newState = state.copy(
                    hero = state.hero.addEnergy(effectiveValue),
                    hand = markUsed(state.hand, die.id),
                    selectedCount = state.selectedCount + 1,
                    log = state.log + logEntry
                )
            }
        }

        return newState.checkFinish()
    }

    private fun markUsed(hand: List<Dice>, id: String): List<Dice> =
        hand.map { if (it.id == id) it.markUsed() else it }

    private fun BattleState.checkFinish(): BattleState = when {
        !enemy.isAlive -> copy(
            isFinished = true,
            playerWon = true,
            phase = BattlePhase.VICTORY
        )
        !hero.isAlive -> copy(
            isFinished = true,
            playerWon = false,
            phase = BattlePhase.DEFEAT
        )
        else -> this
    }
}