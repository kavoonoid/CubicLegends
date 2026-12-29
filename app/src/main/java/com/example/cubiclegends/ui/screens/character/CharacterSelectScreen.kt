package com.example.cubiclegends.ui.screens.character

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.cubiclegends.R
import com.example.cubiclegends.data.source.StartingDecks
import com.example.cubiclegends.domain.model.Hero
import com.example.cubiclegends.domain.model.HeroClass
import com.example.cubiclegends.ui.components.DieCard
import java.util.UUID

@Composable
fun CharacterSelectScreen(
    onCharacterSelected: (Hero) -> Unit,
    onBack: () -> Unit
) {
    val hero = remember {
        Hero(
            id = UUID.randomUUID().toString(),
            heroClass = HeroClass.WARRIOR,
            maxHp = 50,
            currentHp = 50,
            deck = StartingDecks.forClass(HeroClass.WARRIOR)
        )
    }

    Surface(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .displayCutoutPadding()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.hero_warrior),
                contentDescription = "Воин",
                modifier = Modifier.size(240.dp)
            )
            Spacer(Modifier.width(24.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Воин", style = MaterialTheme.typography.headlineMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.health_icon), null, Modifier.size(22.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${hero.maxHp}", style = MaterialTheme.typography.titleLarge)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.ability_double), null, Modifier.size(40.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            "Способность: Удвоение (${hero.ability.energyCost} энергии)",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text("Удваивает эффект следующего брошенного кубика.")
                    }
                }
                Text("Колода кубиков (${hero.deck.size}):")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    hero.deck.forEach { DieCard(it) }
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(onClick = { onCharacterSelected(hero) }) { Text("Выбрать воина") }
                    OutlinedButton(onClick = onBack) { Text("Назад") }
                }
            }
        }
    }
}
