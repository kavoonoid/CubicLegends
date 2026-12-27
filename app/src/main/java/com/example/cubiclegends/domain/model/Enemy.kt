package com.example.cubiclegends.domain.model

/**
 * Enemy present in a battle room.
 * Moveset is a simple list of possible intents; the engine picks one each turn.
 */
data class Enemy(
    val id: String,
    val name: String,
    val maxHp: Int,
    val currentHp: Int,
    val moveset: List<EnemyIntent>,
    val currentIntent: EnemyIntent = EnemyIntent.Unknown
) {
    val isAlive: Boolean get() = currentHp > 0

    fun takeDamage(amount: Int): Enemy {
        val newHp = (currentHp - amount).coerceAtLeast(0)
        return copy(currentHp = newHp)
    }

    fun heal(amount: Int): Enemy {
        val newHp = (currentHp + amount).coerceAtMost(maxHp)
        return copy(currentHp = newHp)
    }

    fun withIntent(intent: EnemyIntent): Enemy = copy(currentIntent = intent)
}
