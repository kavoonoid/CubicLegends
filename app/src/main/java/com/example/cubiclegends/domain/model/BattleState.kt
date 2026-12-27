package com.example.cubiclegends.domain.model

/**
 * Immutable snapshot of the current battle.
 *
 * Deck flow per player turn:
 * - drawPile → hand (6 dice, unrolled)
 * - player selects up to 4 → each is rolled + applied immediately
 * - end turn: entire hand goes to discardPile
 * - if drawPile is empty when drawing, discard is shuffled back
 */
data class BattleState(
    val hero: Hero,
    val enemy: Enemy,
    val drawPile: List<Dice> = emptyList(),
    val discardPile: List<Dice> = emptyList(),
    val hand: List<Dice> = emptyList(),
    val selectedCount: Int = 0,
    val pendingDouble: Boolean = false,
    val phase: BattlePhase = BattlePhase.PLAYER_TURN,
    val turnNumber: Int = 1,
    val isFinished: Boolean = false,
    val playerWon: Boolean = false,
    val log: List<String> = emptyList()
) {
    val maxSelectable: Int get() = 4

    val canSelectDie: Boolean
        get() = phase == BattlePhase.PLAYER_TURN
                && !isFinished
                && selectedCount < maxSelectable
                && hand.any { !it.isUsed }

    val canActivateAbility: Boolean
        get() = phase == BattlePhase.PLAYER_TURN
                && !isFinished
                && !pendingDouble
                && hero.energy >= hero.ability.energyCost

    val canEndTurn: Boolean
        get() = phase == BattlePhase.PLAYER_TURN && !isFinished

    val drawPileCount: Int get() = drawPile.size
    val discardPileCount: Int get() = discardPile.size
}

enum class BattlePhase {
    PLAYER_TURN,
    ENEMY_TURN,
    VICTORY,
    DEFEAT
}