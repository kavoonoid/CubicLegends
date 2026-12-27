package com.example.cubiclegends.domain.battle

import com.example.cubiclegends.domain.model.Dice
import java.util.Random

/**
 * Handles drawing from the pile and rolling individual dice faces.
 */
class DiceRoller(
    private val random: Random = Random()
) {

    /**
     * Draws [count] dice from [drawPile].
     * If the pile runs out, shuffles [discardPile] back into it first.
     * Returns (drawnDice, remainingDrawPile, remainingDiscardPile).
     */
    fun draw(
        drawPile: List<Dice>,
        discardPile: List<Dice>,
        count: Int
    ): Triple<List<Dice>, List<Dice>, List<Dice>> {
        var draw = drawPile.toMutableList()
        var discard = discardPile.toMutableList()
        val drawn = mutableListOf<Dice>()

        repeat(count) {
            if (draw.isEmpty()) {
                if (discard.isEmpty()) return@repeat
                // Reshuffle discard into draw
                draw = discard.shuffled(random).toMutableList()
                discard = mutableListOf()
            }
            if (draw.isNotEmpty()) {
                // Take from the front after optional shuffle; order is random enough
                val index = random.nextInt(draw.size)
                val die = draw.removeAt(index).reset().copy(value = 0) // unrolled
                drawn += die
            }
        }

        return Triple(drawn, draw.toList(), discard.toList())
    }

    /** Rolls a single die: value in 1..maxValue. */
    fun rollFace(die: Dice): Dice {
        val face = random.nextInt(die.maxValue) + 1
        return die.withValue(face)
    }
}
