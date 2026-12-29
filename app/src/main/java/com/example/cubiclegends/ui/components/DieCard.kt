package com.example.cubiclegends.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cubiclegends.domain.model.Dice
import com.example.cubiclegends.ui.screens.battle.dieStyle

/** Flat white die: maximum value and type icon. */
@Composable
fun DieCard(die: Dice, size: Dp = 64.dp) {
    val style = dieStyle(die)
    val shape = RoundedCornerShape(size / 6)
    Row(
        modifier = Modifier
            .size(size)
            .background(Color.White, shape)
            .border(1.dp, Color.LightGray, shape),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = die.maxValue.toString(),
            style = LocalTextStyle.current.copy(
                color = style.color,
                fontSize = (size.value * 0.35f).sp,
                fontWeight = FontWeight.Bold,
                shadow = Shadow(Color.Black.copy(alpha = 0.5f), Offset(2f, 2f), 1f)
            )
        )
        Image(painterResource(style.icon), die.type.name, Modifier.size(size * 0.35f))
    }
}
