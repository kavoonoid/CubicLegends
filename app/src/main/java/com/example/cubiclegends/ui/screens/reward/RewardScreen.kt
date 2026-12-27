package com.example.cubiclegends.ui.screens.reward

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cubiclegends.domain.model.Dice

/**
 * Minimal reward screen skeleton.
 * Shows 3 offered dice; player taps one, then confirms.
 * Real visual polish (cards, icons) comes later.
 */
@Composable
fun RewardScreen(
    viewModel: RewardViewModel = viewModel(),
    onDieChosen: (Dice) -> Unit = {},
    onSkip: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        if (state == null) {
            viewModel.startReward()
        }
    }

    val reward = state ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Victory! Choose a die",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            reward.options.forEach { die ->
                DieOptionCard(
                    die = die,
                    isSelected = die.id == reward.selectedDieId,
                    onClick = { viewModel.selectDie(die.id) }
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                val chosen = viewModel.confirm()
                if (chosen != null) {
                    onDieChosen(chosen)
                }
            },
            enabled = reward.canConfirm
        ) {
            Text("Take this die")
        }
    }
}

@Composable
private fun DieOptionCard(
    die: Dice,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray

    Column(
        modifier = Modifier
            .width(100.dp)
            .border(2.dp, borderColor)
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = die.type.name)
        Text(text = "d${die.maxValue}")
        Text(
            text = die.id.take(6) + "…",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
