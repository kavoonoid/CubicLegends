package com.example.cubiclegends.ui.screens.battle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Opened by the gear button during a run. */
@Composable
fun BattleSettingsScreen(onResume: () -> Unit, onMainMenu: () -> Unit) {
    Surface(Modifier.fillMaxSize()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Настройки", style = MaterialTheme.typography.headlineMedium)
            Button(onClick = onResume, modifier = Modifier.width(240.dp)) { Text("Вернуться") }
            Button(onClick = onMainMenu, modifier = Modifier.width(240.dp)) { Text("В главное меню") }
        }
    }
}
