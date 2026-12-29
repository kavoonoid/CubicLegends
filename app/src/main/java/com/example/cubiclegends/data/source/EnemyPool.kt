package com.example.cubiclegends.data.source

import com.example.cubiclegends.domain.model.Enemy
import com.example.cubiclegends.domain.model.EnemyIntent
import java.util.UUID

/**
 * Simple pool of enemy templates. Real generation will pick & scale them.
 */
object EnemyPool {

    fun goblin(): Enemy = Enemy(
        id = UUID.randomUUID().toString(),
        name = "Goblin",
        maxHp = 20,
        currentHp = 20,
        moveset = listOf(
            EnemyIntent.Attack(5),
            EnemyIntent.Attack(7),
            EnemyIntent.Block(3)
        )
    )

    fun skeleton(): Enemy = Enemy(
        id = UUID.randomUUID().toString(),
        name = "Skeleton",
        maxHp = 28,
        currentHp = 28,
        moveset = listOf(
            EnemyIntent.Attack(4),
            EnemyIntent.Attack(6),
            EnemyIntent.Attack(8)
        )
    )

    fun slime(): Enemy = Enemy(
        id = UUID.randomUUID().toString(),
        name = "Slime",
        maxHp = 35,
        currentHp = 35,
        moveset = listOf(
            EnemyIntent.Attack(4),
            EnemyIntent.Heal(5),
            EnemyIntent.Attack(6)
        )
    )

    fun darkMage(): Enemy = Enemy(
        id = UUID.randomUUID().toString(),
        name = "Dark Mage",
        maxHp = 18,
        currentHp = 18,
        moveset = listOf(
            EnemyIntent.Attack(3),
            EnemyIntent.Attack(11),
            EnemyIntent.Block(2)
        )
    )

    fun stoneGolem(): Enemy = Enemy(
        id = UUID.randomUUID().toString(),
        name = "Stone Golem",
        maxHp = 45,
        currentHp = 45,
        moveset = listOf(
            EnemyIntent.Attack(6),
            EnemyIntent.Block(8),
            EnemyIntent.Block(5)
        )
    )

    const val BOSS_NAME = "Boss Hector"

    fun boss(): Enemy = Enemy(
        id = UUID.randomUUID().toString(),
        name = BOSS_NAME,
        maxHp = 80,
        currentHp = 80,
        moveset = listOf(
            EnemyIntent.Attack(6),
            EnemyIntent.Attack(7),
            EnemyIntent.Buff(description = "Урон от атак +${Enemy.ATTACK_BUFF}")
        )
    )

    /** Used when loading a save. The boss is not part of [all]. */
    fun byName(name: String): Enemy = (all() + boss()).first { it.name == name }

    fun all(): List<Enemy> = listOf(
        goblin(),
        skeleton(),
        slime(),
        darkMage(),
        stoneGolem()
    )
}