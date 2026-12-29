package com.example.cubiclegends.ui.screens.battle

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cubiclegends.R
import com.example.cubiclegends.data.source.EnemyPool
import com.example.cubiclegends.domain.model.BattlePhase
import com.example.cubiclegends.domain.model.BattleState
import com.example.cubiclegends.domain.model.Dice
import com.example.cubiclegends.domain.model.Enemy
import com.example.cubiclegends.domain.model.EnemyIntent
import com.example.cubiclegends.domain.model.Hero
import com.example.cubiclegends.ui.audio.LocalGameAudio
import com.example.cubiclegends.ui.components.GameInfoBar
import com.example.cubiclegends.ui.screens.battle.BattleEffects
import kotlinx.coroutines.delay

/** The die being animated, plus the state as it was before the throw. */
private data class Roll(val die: Dice, val result: Int, val before: BattleState)

@Composable
fun BattleScreen(
    viewModel: BattleViewModel = viewModel(),
    depth: Int = 1,
    onOpenSettings: () -> Unit = {},
    onVictory: () -> Unit,
    onDefeat: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        if (viewModel.state.value == null) {
            viewModel.startBattle()
        }
    }

    val battle = state ?: return
    val audio = LocalGameAudio.current
    val effects = remember { BattleEffects() }

    // Random background, kept when returning from settings
    val background = rememberSaveable {
        R.drawable.battle_02
    }
    val darkBlue = colorResource(id = R.color.dark_blue)
    var roll by remember { mutableStateOf<Roll?>(null) }
    var zoneTop by remember { mutableFloatStateOf(0f) }

    // While a die is rolling, show old values so the result is not spoiled
    val shown = roll?.before ?: battle
    val idle = roll == null && !battle.isFinished

    val isBoss = battle.enemy.name == EnemyPool.BOSS_NAME
    LaunchedEffect(Unit) {
        if (!battle.isFinished && isBoss) {
            audio.playMusic(R.raw.boss_theme)
        }
    }

    // Short message after the boss buffs itself
    var message by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(message) {
        if (message != null) {
            delay(1800)
            message = null
        }
    }

    LaunchedEffect(battle.isFinished, roll) {
        if (battle.isFinished && roll == null) {
            audio.playResult(battle.playerWon)
            delay(1000)
            if (battle.playerWon) onVictory() else onDefeat()
        }
    }

    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            Modifier
                .fillMaxSize()
        ) {
            // Game info bar: hero health comes from the same state as the badge above the hero
            GameInfoBar(
                hero = shown.hero,
                depth = depth,
                onOpenSettings = onOpenSettings,
                settingsEnabled = roll == null
            )

            // Battlefield
            BoxWithConstraints(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .displayCutoutPadding()
                    .padding(horizontal = 16.dp)
            ) {
                // Hero and enemy stand closer to the centre: at 31% and 70% of the width
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = maxWidth * 0.31f - 110.dp)
                        .width(220.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StatBadge(
                        R.drawable.health_icon,
                        "${shown.hero.currentHp}/${shown.hero.maxHp}",
                        HealthRed
                    )
                    if (shown.hero.block > 0) {
                        StatBadge(R.drawable.block_type, "${shown.hero.block}", BlockBlue)
                    }
                    WithEffects(effects.hero, Modifier.size(180.dp)) {
                        HeroSprite(shown.hero, Modifier.fillMaxSize())
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = maxWidth * 0.70f - 110.dp)
                        .width(220.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IntentBadge(shown.enemy)
                        StatBadge(
                            R.drawable.health_icon,
                            "${shown.enemy.currentHp}/${shown.enemy.maxHp}",
                            HealthRed
                        )
                    }
                    if (shown.enemy.block > 0) {
                        StatBadge(R.drawable.block_type, "${shown.enemy.block}", BlockBlue)
                    }
                    WithEffects(effects.enemy, Modifier.size(180.dp)) {
                        EnemySprite(shown.enemy.name, Modifier.fillMaxSize())
                    }
                }

                // Rolled numbers, top center
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 15.dp)
                        .padding(horizontal = 30.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    battle.hand
                        .filter { it.isUsed && it.id != roll?.die?.id }
                        .forEach { Die3D(die = it, number = it.value, size = 56.dp) }
                }

                roll?.let { current ->
                    Box(Modifier.align(Alignment.Center)) {
                        key(current.die.id) {
                            RollingDie(current.die, current.result) {
                                audio.playDie(current.die)
                                effects.onDie(current.die)
                                roll = null
                            }
                        }
                    }
                }

                message?.let { OutlinedLabel(it, Modifier.align(Alignment.Center)) }

                if (shown.pendingDouble) {
                    OutlinedLabel("Следующий кубик x2", Modifier.align(Alignment.BottomCenter))
                }
                if (battle.isFinished && roll == null) {
                    OutlinedLabel(
                        if (battle.playerWon) "Победа!" else "Поражение...",
                        Modifier.align(Alignment.Center)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Controls: end turn, dice zone, ability
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.width(110.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedLabel("${shown.selectedCount}/${shown.maxSelectable}")
                    Button(
                        onClick = {
                            val intent = battle.enemy.currentIntent
                            viewModel.endTurn()
                            audio.playIntent(intent)
                            effects.onEnemyAction(intent)
                            if (intent is EnemyIntent.Buff) message = intent.description
                        },
                        enabled = idle && battle.canEndTurn,
                        colors = buttonColors()
                    ) {
                        Text("Конец хода")
                    }
                }

                // Dice zone; the border is visible for testing
                Row(
                    modifier = Modifier
                        .onGloballyPositioned { zoneTop = it.boundsInRoot().top }
                        .border(3.dp, Color(0x00000000), RoundedCornerShape(4.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    battle.hand.forEach { die ->
                        key(die.id) {
                            if (die.isUsed) {
                                // Empty slot keeps the other dice in place
                                Spacer(Modifier.size(64.dp))
                            } else {
                                DraggableDie(
                                    die = die,
                                    enabled = idle
                                            && battle.canSelectDie
                                            && battle.phase == BattlePhase.PLAYER_TURN,
                                    zoneTop = { zoneTop },
                                    onThrow = {
                                        val before = battle
                                        viewModel.selectDie(die.id)
                                        viewModel.state.value?.hand
                                            ?.find { it.id == die.id && it.isUsed }
                                            ?.let { roll = Roll(die, it.value, before) }
                                    }
                                )
                            }
                        }
                    }
                }

                // Energy counter above the ability button
                Column(
                    modifier = Modifier.width(110.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StatBadge(
                        R.drawable.energy_type,
                        "${shown.hero.energy}/${shown.hero.maxEnergy}",
                        EnergyYellow,
                        glow = false,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    AbilityButton(
                        enabled = idle && battle.canActivateAbility,
                        onClick = {
                            viewModel.activateAbility()
                            audio.playAbility()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AbilityButton(enabled: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = Modifier
            .size(68.dp)
            .background(Color.White, shape)
            .border(3.dp, Color.Black, shape)
            .clickable(enabled = enabled, onClickLabel = "Удвоение", onClick = onClick)
            .padding(8.dp)
            .alpha(if (enabled) 1f else 0.35f)
    ) {
        Image(
            painter = painterResource(R.drawable.ability_double),
            contentDescription = "Удвоить следующий кубик",
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun HeroSprite(hero: Hero, modifier: Modifier = Modifier) {
    if (hero.heroClass.toString() == "WARRIOR") {
        Image(painterResource(R.drawable.hero_warrior), heroName(hero), modifier)
    } else {
        StickFigure(Color.Black, modifier)
    }
}

@Composable
private fun EnemySprite(name: String, modifier: Modifier = Modifier) {
    val sprite = when (name) {
        "Goblin" -> R.drawable.goblin
        "Skeleton" -> R.drawable.skeleton
        "Slime" -> R.drawable.slime
        "Dark Mage" -> R.drawable.dark_mage
        "Stone Golem" -> R.drawable.stone_golem
        EnemyPool.BOSS_NAME -> R.drawable.boss_hector
        else -> null
    }
    if (sprite != null) {
        Image(painterResource(sprite), contentDescription = name, modifier = modifier)
    } else {
        StickFigure(Color.Red, modifier)
    }
}

private fun heroName(hero: Hero): String = when (val id = hero.heroClass.toString()) {
    "WARRIOR" -> "Воин"
    else -> id
}

private val HealthRed = Color(0xFFE5202A)
private val BlockBlue = Color(0xFF0091D5)
private val EnergyYellow = Color(0xFFFFC107)

@Composable
private fun buttonColors() = ButtonDefaults.buttonColors(
    disabledContainerColor = Color.DarkGray,
    disabledContentColor = Color.LightGray
)

/** Number and icon of the enemy's next action. */
@Composable
private fun IntentBadge(enemy: Enemy) {
    when (val intent = enemy.currentIntent) {
        is EnemyIntent.Attack ->
            StatBadge(R.drawable.attack_type, "${intent.damage + enemy.attackBonus}", HealthRed)
        is EnemyIntent.Block ->
            StatBadge(R.drawable.block_type, "${intent.amount}", BlockBlue)
        is EnemyIntent.Heal ->
            StatBadge(R.drawable.heal_type, "${intent.amount}", Color(0xFF2E9E44))
        is EnemyIntent.Buff ->
            StatBadge(R.drawable.buff_icon, "+${Enemy.ATTACK_BUFF}", Color(0xFF8E24AA))
        else -> Unit
    }
}
