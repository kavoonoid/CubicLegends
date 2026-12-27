package com.example.cubiclegends.ui.screens.battle

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cubiclegends.domain.model.BattlePhase

/**
 * Minimal battle screen skeleton reflecting the new turn flow.
 */
@Composable
fun BattleScreen(
    viewModel: BattleViewModel = viewModel(),
    onVictory: () -> Unit,
    onDefeat: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        if (state == null) {
            viewModel.startBattle()
        }
    }

    val battle = state ?: return

    // Automatically navigate when the battle is finished
    LaunchedEffect(battle.isFinished, battle.playerWon) {
        if (battle.isFinished) {
            if (battle.playerWon) {
                onVictory()
            } else {
                onDefeat()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Enemy
        Text(text = "${battle.enemy.name}  HP: ${battle.enemy.currentHp}/${battle.enemy.maxHp}")
        Text(text = "Intent: ${battle.enemy.currentIntent}")

        Spacer(modifier = Modifier.height(12.dp))

        // Player
        Text(text = "Hero HP: ${battle.hero.currentHp}/${battle.hero.maxHp}")
        Text(text = "Block: ${battle.hero.block}   Energy: ${battle.hero.energy}/${battle.hero.maxEnergy}")
        if (battle.pendingDouble) {
            Text(text = "Double ready for next die")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Pile counts
        Text(text = "Deck: ${battle.drawPileCount}   Discard: ${battle.discardPileCount}")
        Text(text = "Selected this turn: ${battle.selectedCount}/${battle.maxSelectable}")

        Spacer(modifier = Modifier.height(16.dp))

        // Hand — show type + maxValue; after select also show rolled value
        Text(text = "Hand (${battle.hand.size}):")
        battle.hand.forEach { die ->
            val label = if (die.isUsed) {
                "${die.type} [${die.maxValue}] ${die.value} (used)"
            } else {
                "${die.type} [${die.maxValue}]"
            }
            Button(
                onClick = { viewModel.selectDie(die.id) },
                enabled = !die.isUsed
                        && battle.canSelectDie
                        && battle.phase == BattlePhase.PLAYER_TURN
            ) {
                Text(label)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Ability button — available only when energy is full
        Button(
            onClick = { viewModel.activateAbility() },
            enabled = battle.canActivateAbility
        ) {
            Text("Activate Double (cost ${battle.hero.ability.energyCost})")
        }

        Button(
            onClick = { viewModel.endTurn() },
            enabled = battle.canEndTurn
        ) {
            Text("End Turn")
        }

        if (battle.isFinished) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = if (battle.playerWon) "Victory!" else "Defeat...")
        }

        Spacer(modifier = Modifier.height(16.dp))
        battle.log.takeLast(6).forEach { line ->
            Text(text = line)
        }
    }
}
