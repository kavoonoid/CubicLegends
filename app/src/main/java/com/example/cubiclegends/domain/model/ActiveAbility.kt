package com.example.cubiclegends.domain.model

/**
 * Hero active ability. Currently only "Double effect of a die".
 * Costs energy points collected from ENERGY dice.
 */
data class ActiveAbility(
    val id: String,
    val name: String,
    val energyCost: Int,
    val description: String
) {
    companion object {
        val DOUBLE_EFFECT = ActiveAbility(
            id = "double_effect",
            name = "Double",
            energyCost = 4,
            description = "Удваивает эффект 1 кубика на этом ходу"
        )
    }
}
