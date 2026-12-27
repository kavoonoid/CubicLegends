package com.example.cubiclegends.domain.model

/**
 * Player hero. Holds deck, energy, block and HP.
 */
data class Hero(
    val id: String,
    val heroClass: HeroClass,
    val maxHp: Int,
    val currentHp: Int,
    val energy: Int = 0,
    val maxEnergy: Int = 4,
    val block: Int = 0,
    val deck: List<Dice>,
    val ability: ActiveAbility = ActiveAbility.DOUBLE_EFFECT
) {
    val isAlive: Boolean get() = currentHp > 0

    fun takeDamage(rawDamage: Int): Hero {
        val absorbed = minOf(block, rawDamage)
        val remaining = rawDamage - absorbed
        val newHp = (currentHp - remaining).coerceAtLeast(0)
        return copy(
            currentHp = newHp,
            block = block - absorbed
        )
    }

    fun addBlock(amount: Int): Hero = copy(block = block + amount)

    fun heal(amount: Int): Hero {
        val newHp = (currentHp + amount).coerceAtMost(maxHp)
        return copy(currentHp = newHp)
    }

    fun addEnergy(amount: Int): Hero {
        val newEnergy = (energy + amount).coerceAtMost(maxEnergy)
        return copy(energy = newEnergy)
    }

    fun spendEnergy(amount: Int): Hero {
        require(energy >= amount) { "Not enough energy" }
        return copy(energy = energy - amount)
    }

    fun clearBlock(): Hero = copy(block = 0)

    fun withDeck(newDeck: List<Dice>): Hero = copy(deck = newDeck)
}
