package com.example.cubiclegends.domain.reward

import com.example.cubiclegends.data.source.DicePool
import com.example.cubiclegends.data.source.DiceTemplate
import com.example.cubiclegends.domain.model.Dice
import kotlin.random.Random

/**
 * Picks a fixed number of unique reward dice using weighted random selection
 * without replacement (each template can appear at most once in the offer).
 */
class RewardGenerator(
    private val random: Random = Random.Default
) {

    /**
     * Returns [count] concrete Dice instances with unique ids.
     * Probability of each template is proportional to its weight.
     */
    fun generateOptions(count: Int = 3): List<Dice> {
        require(count > 0) { "count must be positive" }

        val available = DicePool.templates.toMutableList()
        if (available.isEmpty()) return emptyList()

        val selected = mutableListOf<DiceTemplate>()

        repeat(count.coerceAtMost(available.size)) {
            val picked = pickWeighted(available) ?: return@repeat
            selected += picked
            available.remove(picked) // ensure uniqueness of template
        }

        return selected.map { DicePool.instantiate(it) }
    }

    /**
     * Classic weighted selection: cumulative weights + single random draw.
     */
    private fun pickWeighted(templates: List<DiceTemplate>): DiceTemplate? {
        if (templates.isEmpty()) return null

        val totalWeight = templates.sumOf { it.weight }
        if (totalWeight <= 0.0) return templates.random(random)

        var roll = random.nextDouble() * totalWeight
        for (template in templates) {
            roll -= template.weight
            if (roll <= 0.0) return template
        }
        return templates.last()
    }
}
