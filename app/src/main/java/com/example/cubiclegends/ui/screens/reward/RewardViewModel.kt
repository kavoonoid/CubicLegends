package com.example.cubiclegends.ui.screens.reward

import androidx.lifecycle.ViewModel
import com.example.cubiclegends.domain.model.Dice
import com.example.cubiclegends.domain.model.RewardState
import com.example.cubiclegends.domain.reward.RewardGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Manages the post-victory reward flow:
 * 1. Generate 3 weighted unique dice
 * 2. Player selects one
 * 3. Confirm → die is returned to the caller (to be added to the deck)
 */
class RewardViewModel(
    private val generator: RewardGenerator = RewardGenerator()
) : ViewModel() {

    private val _state = MutableStateFlow<RewardState?>(null)
    val state: StateFlow<RewardState?> = _state.asStateFlow()

    /**
     * Call after a victorious battle.
     * [gold] is optional flavour; the important part is the die choice.
     */
    fun startReward() {
        val options = generator.generateOptions(count = 3)
        _state.value = RewardState(
            options = options,
        )
    }

    fun selectDie(dieId: String) {
        _state.update { current ->
            current?.copy(selectedDieId = dieId)
        }
    }

    /**
     * Confirms the choice. Returns the chosen Dice so the navigation layer
     * (or GameRepository) can add it to the hero's deck.
     * Returns null if nothing was selected or already confirmed.
     */
    fun confirm(): Dice? {
        val current = _state.value ?: return null
        if (!current.canConfirm) return null

        val chosen = current.selectedDie ?: return null
        _state.value = current.copy(isConfirmed = true)
        return chosen
    }

    fun clear() {
        _state.value = null
    }
}
