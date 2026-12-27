package com.example.cubiclegends.data.source

import com.example.cubiclegends.domain.model.Dice
import com.example.cubiclegends.domain.model.DiceType
import com.example.cubiclegends.domain.model.HeroClass
import java.util.UUID

/**
 * Pre-defined starting decks per hero class.
 */
object StartingDecks {
    fun forClass(heroClass: HeroClass): List<Dice> = when (heroClass) {
        HeroClass.WARRIOR -> warriorDeck()
    }

    private fun warriorDeck(): List<Dice> = listOf(
        die(DiceType.ATTACK, 6),
        die(DiceType.ATTACK, 6),
        die(DiceType.ATTACK, 4),
        die(DiceType.BLOCK, 6),
        die(DiceType.BLOCK, 4),
        die(DiceType.ENERGY, 3),
        die(DiceType.ENERGY, 3)
    )

    private fun die(type: DiceType, maxValue: Int): Dice =
        Dice(
            id = UUID.randomUUID().toString(),
            type = type,
            value = 1,
            maxValue = maxValue
        )
}
