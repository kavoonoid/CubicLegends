package com.example.cubiclegends.domain.model

/**
 * Runtime progress of a single dungeon run.
 * Depth goes from 1 to [maxDepth]. Level 10 is the boss floor (empty for now).
 */
data class GameProgress(
    val hero: Hero,
    val depth: Int = 1,
    val maxDepth: Int = 10,
    val path: List<PathChoice> = emptyList()
) {
    val isBossFloor: Boolean get() = depth >= maxDepth

    val canAdvance: Boolean get() = depth < maxDepth

    fun withHero(newHero: Hero): GameProgress = copy(hero = newHero)

    fun advance(choice: PathChoice): GameProgress = copy(
        depth = depth + 1,
        path = path + choice
    )

    fun addDie(die: Dice): GameProgress = copy(
        hero = hero.withDeck(hero.deck + die)
    )
}

enum class PathChoice {
    LEFT,
    RIGHT
}
