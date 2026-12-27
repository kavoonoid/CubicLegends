package com.example.cubiclegends.domain.model

/**
 * State of the post-battle reward screen.
 * Player must pick exactly one die from the offered options.
 */
data class RewardState(
    val options: List<Dice>,
    val selectedDieId: String? = null,
    val isConfirmed: Boolean = false,
) {
    val canConfirm: Boolean
        get() = selectedDieId != null && !isConfirmed

    val selectedDie: Dice?
        get() = options.find { it.id == selectedDieId }
}
