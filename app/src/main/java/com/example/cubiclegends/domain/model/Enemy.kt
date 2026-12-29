package com.example.cubiclegends.domain.model

/**
 * Enemy present in a battle room.
 * The engine walks through the moveset in order.
 */
data class Enemy(
    val id: String,
    val name: String,
    val maxHp: Int,
    val currentHp: Int,
    val moveset: List<EnemyIntent>,
    val currentIntent: EnemyIntent = EnemyIntent.Unknown,
    val block: Int = 0,
    val attackBonus: Int = 0,
    val intentIndex: Int = -1
) {
    val isAlive: Boolean get() = currentHp > 0

    fun takeDamage(amount: Int): Enemy {
        val absorbed = minOf(block, amount)
        return copy(
            block = block - absorbed,
            currentHp = (currentHp - (amount - absorbed)).coerceAtLeast(0)
        )
    }

    fun heal(amount: Int): Enemy =
        copy(currentHp = (currentHp + amount).coerceAtMost(maxHp))

    fun addBlock(amount: Int): Enemy = copy(block = block + amount)

    fun clearBlock(): Enemy = copy(block = 0)

    fun buffAttack(): Enemy = copy(attackBonus = attackBonus + ATTACK_BUFF)

    fun nextIntent(): Enemy {
        if (moveset.isEmpty()) return copy(currentIntent = EnemyIntent.Unknown)
        val next = intentIndex + 1
        return copy(intentIndex = next, currentIntent = moveset[next % moveset.size])
    }

    companion object {
        const val ATTACK_BUFF = 2
    }
}