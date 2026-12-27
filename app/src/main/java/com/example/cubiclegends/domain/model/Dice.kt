package com.example.cubiclegends.domain.model

/**
 * Single die that can be rolled and applied during a battle turn.
 * value is the face result (1..N depending on die sides).
 */
data class Dice(
    val id: String,
    val type: DiceType,
    val value: Int,
    val maxValue: Int = 6,
    val isUsed: Boolean = false
) {
    fun withValue(newValue: Int): Dice = copy(value = newValue.coerceIn(1, maxValue))

    fun markUsed(): Dice = copy(isUsed = true)

    fun reset(): Dice = copy(isUsed = false)
}
