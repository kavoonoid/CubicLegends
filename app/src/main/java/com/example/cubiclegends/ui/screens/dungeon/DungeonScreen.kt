package com.example.cubiclegends.ui.screens.dungeon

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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cubiclegends.domain.model.PathChoice

@Composable
fun DungeonMapScreen(
    viewModel: DungeonViewModel,
    onPathChosen: () -> Unit,
    onBoss: () -> Unit = {},
    onBackToMenu: () -> Unit = {}
) {
    val progress by viewModel.progress.collectAsState()
    val run = progress ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Подземелье",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(text = "Глубина: ${run.depth} / ${run.maxDepth}")
        Text(text = "HP: ${run.hero.currentHp}/${run.hero.maxHp}")
        Text(text = "Кубиков в колоде: ${run.hero.deck.size}")

        Spacer(modifier = Modifier.height(32.dp))

        when {
            // Depth 10 — boss floor (placeholder)
            run.isBossFloor -> {
                Text(text = "Этаж босса")
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onBoss) {
                    Text("К боссу")
                }
                Text(
                    text = "(босс пока не реализован)",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Depths 1..9 — path choice
            else -> {
                Text(text = "Выберите путь")
                Spacer(modifier = Modifier.height(16.dp))
                Row {
                    Button(onClick = {
                        viewModel.choosePath(PathChoice.LEFT)
                        onPathChosen()
                    }) {
                        Text("Налево")
                    }
                    Spacer(modifier = Modifier.width(24.dp))
                    Button(onClick = {
                        viewModel.choosePath(PathChoice.RIGHT)
                        onPathChosen()
                    }) {
                        Text("Направо")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Button(onClick = onBackToMenu) {
            Text("В главное меню")
        }
    }
}