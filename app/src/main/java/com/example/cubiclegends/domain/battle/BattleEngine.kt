package com.example.cubiclegends.domain.battle

import com.example.cubiclegends.domain.model.BattlePhase
import com.example.cubiclegends.domain.model.BattleState
import com.example.cubiclegends.domain.model.Enemy
import com.example.cubiclegends.domain.model.EnemyIntent
import com.example.cubiclegends.domain.model.Hero
import java.util.Random

/**
 * Core battle loop. Pure functions over BattleState.
 *
 * Turn flow:
 * 1. createInitialState() — shuffles deck into drawPile, draws 6 into hand
 * 2. selectDie(id) — rolls the die, applies effect (optionally doubled)
 * 3. activateAbility() — spends full energy bar, next die is doubled
 * 4. endPlayerTurn() — hand → discard, enemy acts, draw next hand of 6
 */
class BattleEngine(
    private val diceRoller: DiceRoller = DiceRoller(),
    private val effectApplier: EffectApplier = EffectApplier(),
    private val random: Random = Random()
) {
    private val handSize = 6

    fun createInitialState(hero: Hero, enemy: Enemy): BattleState {
        val shuffled = hero.deck.shuffled(random)
        val (hand, draw, discard) = diceRoller.draw(
            drawPile = shuffled,
            discardPile = emptyList(),
            count = handSize
        )

        return BattleState(
            hero = hero.clearBlock(),
            enemy = enemy.withIntent(pickIntent(enemy)),
            drawPile = draw,
            discardPile = discard,
            hand = hand,
            phase = BattlePhase.PLAYER_TURN,
            turnNumber = 1,
            log = listOf("Battle started — drew ${hand.size} dice")
        )
    }

    /**
     * Player taps a die in hand.
     * It is rolled immediately and its effect is applied.
     * At most 4 dice may be selected per turn.
     */
    fun selectDie(state: BattleState, dieId: String): BattleState {
        if (!state.canSelectDie) return state

        val die = state.hand.find { it.id == dieId && !it.isUsed } ?: return state

        val rolled = diceRoller.rollFace(die)
        var current = state.copy(
            hand = state.hand.map { if (it.id == dieId) rolled else it },
            log = state.log + "Rolled ${rolled.type} → ${rolled.value}"
        )

        val multiplier = if (current.pendingDouble) 2 else 1
        if (current.pendingDouble) {
            current = current.copy(
                pendingDouble = false,
                log = current.log + "Double applied!"
            )
        }

        return effectApplier.apply(current, rolled, multiplier)
    }

    /**
     * Activates the Double ability when energy bar is full.
     * Spends all required energy; the next selected die will be doubled.
     */
    fun activateAbility(state: BattleState): BattleState {
        if (!state.canActivateAbility) return state

        val cost = state.hero.ability.energyCost
        return state.copy(
            hero = state.hero.spendEnergy(cost),
            pendingDouble = true,
            log = state.log + "Ability activated — next die is doubled"
        )
    }

    /**
     * Ends the player turn:
     * - entire hand (used + unused) moves to discard
     * - enemy resolves intent
     * - if battle continues: clear block, new intent, draw 6 for next turn
     */
    fun endPlayerTurn(state: BattleState): BattleState {
        if (!state.canEndTurn) return state

        // Move whole hand to discard
        val newDiscard = state.discardPile + state.hand.map { it.reset() }

        var current = state.copy(
            hand = emptyList(),
            discardPile = newDiscard,
            selectedCount = 0,
            pendingDouble = false,
            phase = BattlePhase.ENEMY_TURN,
            log = state.log + "Hand discarded (${state.hand.size} dice)"
        )

        current = resolveEnemyIntent(current)
        if (current.isFinished) return current

        // Next player turn
        val (newHand, newDraw, newDiscardAfterDraw) = diceRoller.draw(
            drawPile = current.drawPile,
            discardPile = current.discardPile,
            count = handSize
        )

        return current.copy(
            hero = current.hero.clearBlock(),
            enemy = current.enemy.withIntent(pickIntent(current.enemy)),
            drawPile = newDraw,
            discardPile = newDiscardAfterDraw,
            hand = newHand,
            phase = BattlePhase.PLAYER_TURN,
            turnNumber = current.turnNumber + 1,
            log = current.log + "--- Turn ${current.turnNumber + 1} — drew ${newHand.size} dice ---"
        )
    }

    private fun resolveEnemyIntent(state: BattleState): BattleState {
        val intent = state.enemy.currentIntent
        var hero = state.hero
        var enemy = state.enemy
        val messages = mutableListOf<String>()

        when (intent) {
            is EnemyIntent.Attack -> {
                val before = hero.currentHp
                hero = hero.takeDamage(intent.damage)
                val dealt = before - hero.currentHp
                messages += "${enemy.name} attacks for ${intent.damage} (you took $dealt)"
            }
            is EnemyIntent.Block -> {
                messages += "${enemy.name} prepares block ${intent.amount}"
            }
            is EnemyIntent.Heal -> {
                enemy = enemy.heal(intent.amount)
                messages += "${enemy.name} heals for ${intent.amount}"
            }
            is EnemyIntent.Buff -> {
                messages += "${enemy.name}: ${intent.description}"
            }
            EnemyIntent.Unknown -> {
                messages += "${enemy.name} does nothing"
            }
        }

        val newState = state.copy(
            hero = hero,
            enemy = enemy,
            log = state.log + messages
        )

        return when {
            !hero.isAlive -> newState.copy(
                isFinished = true,
                playerWon = false,
                phase = BattlePhase.DEFEAT
            )
            !enemy.isAlive -> newState.copy(
                isFinished = true,
                playerWon = true,
                phase = BattlePhase.VICTORY
            )
            else -> newState
        }
    }

    private fun pickIntent(enemy: Enemy): EnemyIntent {
        if (enemy.moveset.isEmpty()) return EnemyIntent.Unknown
        return enemy.moveset[random.nextInt(enemy.moveset.size)]
    }
}