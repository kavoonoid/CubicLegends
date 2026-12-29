package com.example.cubiclegends.ui.screens.reward

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cubiclegends.R
import com.example.cubiclegends.domain.model.Dice
import com.example.cubiclegends.domain.model.GameProgress
import com.example.cubiclegends.ui.audio.LocalGameAudio
import com.example.cubiclegends.ui.components.GameInfoBar
import com.example.cubiclegends.ui.screens.battle.dieStyle

@Composable
fun RewardScreen(
    progress: GameProgress?,
    viewModel: RewardViewModel = viewModel(),
    onOpenSettings: () -> Unit = {},
    onDieChosen: (Dice) -> Unit = {},
    onSkip: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val audio = LocalGameAudio.current

    LaunchedEffect(Unit) {
        if (state == null) {
            viewModel.startReward()
        }
    }

    val reward = state ?: return
    val run = progress ?: return

    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.reward_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(Modifier.fillMaxSize()) {
            GameInfoBar(hero = run.hero, depth = run.depth, onOpenSettings = onOpenSettings)

            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .displayCutoutPadding(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 32.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Награда! Выберите кубик",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Spacer(Modifier.height(20.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        reward.options.forEach { die ->
                            DieOptionCard(
                                die = die,
                                isSelected = die.id == reward.selectedDieId,
                                onClick = { viewModel.selectDie(die.id) }
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Button(
                            onClick = {
                                val chosen = viewModel.confirm()
                                if (chosen != null) {
                                    audio.playRewardPicked()
                                    onDieChosen(chosen)
                                }
                            },
                            enabled = reward.canConfirm,
                            colors = ButtonDefaults.buttonColors(
                                disabledContainerColor = Color.DarkGray,
                                disabledContentColor = Color.LightGray
                            )
                        ) {
                            Text("Выбрать")
                        }
                        Button(
                            onClick = {
                                audio.playRewardSkip()
                                onSkip()
                            }
                        ) {
                            Text("Пропустить")
                        }
                    }
                }
            }
        }
    }
}

/** Flat white die: maximum value and type icon. */
@Composable
private fun DieOptionCard(die: Dice, isSelected: Boolean, onClick: () -> Unit) {
    val style = dieStyle(die)
    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = Modifier
            .size(96.dp)
            .clip(shape)
            .background(Color.White)
            .then(
                if (isSelected) Modifier.border(5.dp, MaterialTheme.colorScheme.primary, shape)
                else Modifier
            )
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = die.maxValue.toString(),
            style = LocalTextStyle.current.copy(
                color = style.color,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                shadow = Shadow(Color.Black.copy(alpha = 0.5f), Offset(2f, 2f), 1f)
            )
        )
        Spacer(Modifier.width(6.dp))
        Image(
            painter = painterResource(style.icon),
            contentDescription = die.type.toString(),
            modifier = Modifier.size(34.dp)
        )
    }
}
