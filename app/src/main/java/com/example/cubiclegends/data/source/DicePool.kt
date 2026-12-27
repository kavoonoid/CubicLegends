package com.example.cubiclegends.data.source

import com.example.cubiclegends.domain.model.Dice
import com.example.cubiclegends.domain.model.DiceType
import java.util.UUID

/**
 * Template for a die that can appear in the reward pool.
 * weight controls relative probability (default 1.0, heal dice use 0.5).
 */
data class DiceTemplate(
    val type: DiceType,
    val maxValue: Int,
    val weight: Double = 1.0,
    val displayName: String = "${type.name} d$maxValue"
)

/**
 * Global pool of dice templates available as battle rewards.
 * Selection is weighted; each offered die gets a fresh unique id.
 */
object DicePool {

    val templates: List<DiceTemplate> = listOf(
        // Attack dice
        DiceTemplate(DiceType.ATTACK, maxValue = 4, weight = 1.0),
        DiceTemplate(DiceType.ATTACK, maxValue = 6, weight = 1.0),
        DiceTemplate(DiceType.ATTACK, maxValue = 8, weight = 0.8),
        DiceTemplate(DiceType.ATTACK, maxValue = 10, weight = 0.7),

        // Block dice
        DiceTemplate(DiceType.BLOCK, maxValue = 4, weight = 1.0),
        DiceTemplate(DiceType.BLOCK, maxValue = 6, weight = 1.0),
        DiceTemplate(DiceType.BLOCK, maxValue = 8, weight = 0.8),

        // Heal dice — lower weight so they appear less often
        DiceTemplate(DiceType.HEAL, maxValue = 2, weight = 0.5),
        DiceTemplate(DiceType.HEAL, maxValue = 3, weight = 0.4),

        // Energy dice
        DiceTemplate(DiceType.ENERGY, maxValue = 2, weight = 1.0),
        DiceTemplate(DiceType.ENERGY, maxValue = 3, weight = 1.0),
        DiceTemplate(DiceType.ENERGY, maxValue = 4, weight = 0.8)
    )

    /**
     * Creates a concrete Dice instance from a template.
     * Always generates a brand-new unique id.
     */
    fun instantiate(template: DiceTemplate): Dice {
        return Dice(
            id = UUID.randomUUID().toString(),
            type = template.type,
            value = 1,
            maxValue = template.maxValue,
            isUsed = false
        )
    }
}
