package com.example.cubiclegends.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cubiclegends.R
import com.example.cubiclegends.domain.model.Hero

private val HealthRed = Color(0xFFE5202A)
private val DarkBlue = Color(0xFF003153)

/** White status bar: hero and health, level, deck size and settings. */
@Composable
fun GameInfoBar(
    hero: Hero,
    depth: Int,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    settingsEnabled: Boolean = true
) {
    Column(modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(DarkBlue) // before the padding: the white fills the whole width
                .displayCutoutPadding()
                .height(44.dp)
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(heroName(hero), color = Color.White, fontSize = 18.sp)
                Spacer(Modifier.width(12.dp))
                BarStat(R.drawable.health_icon, "${hero.currentHp}/${hero.maxHp}", HealthRed)
            }

            Text(
                "Уровень $depth",
                color = Color.White,
                fontSize = 18.sp,
                modifier = Modifier.align(Alignment.Center)
            )

            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BarStat(R.drawable.dice_icon, "${hero.deck.size}", Color.White)
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = onOpenSettings, enabled = settingsEnabled) {
                    Icon(Icons.Filled.Settings, "Настройки", tint = Color.Black)
                }
            }
        }
        HorizontalDivider(thickness = 3.dp, color = Color.Black)
    }
}

@Composable
private fun BarStat(@DrawableRes icon: Int, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(icon), contentDescription = null, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(4.dp))
        Text(value, color = color, fontSize = 18.sp)
    }
}

private fun heroName(hero: Hero): String = when (val id = hero.heroClass.toString()) {
    "WARRIOR" -> "Воин"
    "MAGE" -> "Маг"
    "ROGUE" -> "Разбойник"
    else -> id
}
