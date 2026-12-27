package com.example.cubiclegends.ui.screens.character

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cubiclegends.data.source.StartingDecks
import com.example.cubiclegends.domain.model.Hero
import com.example.cubiclegends.domain.model.HeroClass
import java.util.UUID

@Composable
fun CharacterSelectScreen(
    onCharacterSelected: (Hero) -> Unit,
    onBack: () -> Unit
) {
    val warriorDeck = StartingDecks.forClass(HeroClass.WARRIOR)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Выбор персонажа",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Воин",
            style = MaterialTheme.typography.titleLarge
        )
        Text(text = "HP: 50  |  Способность: Double (4 энергии)")

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Стартовая колода:")
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 8.dp)
        ) {
            items(warriorDeck) { die ->
                Text(text = "• ${die.type.name}  d${die.maxValue}")
            }
        }

        Button(
            onClick = {
                val hero = Hero(
                    id = UUID.randomUUID().toString(),
                    heroClass = HeroClass.WARRIOR,
                    maxHp = 50,
                    currentHp = 50,
                    deck = warriorDeck
                )
                onCharacterSelected(hero)
            }
        ) {
            Text("Выбрать воина")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = onBack) {
            Text("Назад")
        }
    }
}