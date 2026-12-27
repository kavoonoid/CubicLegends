package com.example.cubiclegends.domain.model

/**
 * What the enemy plans to do on its next turn.
 * Intent is revealed before the player acts.
 */
sealed class EnemyIntent {
    data class Attack(val damage: Int) : EnemyIntent()
    data class Block(val amount: Int) : EnemyIntent()
    data class Heal(val amount: Int) : EnemyIntent()
    data class Buff(val description: String) : EnemyIntent()
    object Unknown : EnemyIntent()
}
