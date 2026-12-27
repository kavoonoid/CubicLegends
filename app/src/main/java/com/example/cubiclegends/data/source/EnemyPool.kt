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
            EnemyIntent.Attack(6),
            EnemyIntent.Attack(4),
            EnemyIntent.Attack(9)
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

    fun all(): List<Enemy> = listOf(goblin(), skeleton(), slime())
}
