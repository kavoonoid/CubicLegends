package com.example.cubiclegends.ui.screens.battle

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.cubiclegends.R
import com.example.cubiclegends.domain.model.Dice
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

internal data class DieStyle(@DrawableRes val icon: Int, val color: Color)

// Matches by name, so it works for both ATTACK and Attack style values
internal fun dieStyle(die: Dice): DieStyle {
    val type = die.type.toString().uppercase()
    return when {
        "ATTACK" in type -> DieStyle(R.drawable.attack_type, Color(0xFFD32F2F))
        "BLOCK" in type || "DEF" in type -> DieStyle(R.drawable.block_type, Color(0xFF29B6F6))
        "ENERGY" in type -> DieStyle(R.drawable.energy_type, Color(0xFFFFC107))
        "HEAL" in type -> DieStyle(R.drawable.heal_type, Color(0xFF2E9E44))
        else -> error("Unknown die type: ${die.type}")
    }
}

/** A die in hand. Dragging it above [zoneTop] and releasing throws it. */
@Composable
fun DraggableDie(
    die: Dice,
    enabled: Boolean,
    zoneTop: () -> Float,
    onThrow: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val offset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    var drag by remember { mutableStateOf<Offset?>(null) }
    var home by remember { mutableStateOf(Rect.Zero) }
    val currentOnThrow by rememberUpdatedState(onThrow)

    Box(
        modifier = Modifier
            .zIndex(if (drag != null) 1f else 0f)
            .onGloballyPositioned { home = it.boundsInRoot() }
            .offset {
                val o = drag ?: offset.value
                IntOffset(o.x.roundToInt(), o.y.roundToInt())
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput

                fun release(mayThrow: Boolean) {
                    val last = drag ?: return
                    if (mayThrow && home.center.y + last.y < zoneTop()) {
                        drag = null
                        currentOnThrow()
                    } else {
                        // Not far enough: fly back to the slot
                        scope.launch {
                            offset.snapTo(last)
                            drag = null
                            offset.animateTo(Offset.Zero)
                        }
                    }
                }

                detectDragGestures(
                    onDragStart = { drag = Offset.Zero },
                    onDrag = { change, amount ->
                        change.consume()
                        drag = (drag ?: Offset.Zero) + amount
                    },
                    onDragEnd = { release(mayThrow = true) },
                    onDragCancel = { release(mayThrow = false) }
                )
            }
            .alpha(if (enabled) 1f else 0.45f)
    ) {
        Die3D(die = die, number = die.maxValue)
    }
}

/** The die flies, tumbles in 3D, bounces and lands with the result facing the player. */
@Composable
fun RollingDie(die: Dice, result: Int, onFinished: () -> Unit) {
    val progress = remember { Animatable(0f) }
    val currentOnFinished by rememberUpdatedState(onFinished)

    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis = 650, easing = LinearEasing))
        delay(250)
        currentOnFinished()
    }

    Die3D(
        die = die,
        number = result,
        size = 96.dp,
        modifier = Modifier.graphicsLayer {
            val p = progress.value
            translationX = -(1f - p) * 120.dp.toPx()
            translationY = -abs(sin(p * 3 * PI.toFloat())) * (1f - p) * 90.dp.toPx()
        },
        rotation = {
            // Spin slows down smoothly and ends exactly in the resting pose
            val rest = (1f - progress.value).let { it * it }
            CubeRotation(
                pitch = RestingRotation.pitch + 360f * rest,
                yaw = RestingRotation.yaw + 720f * rest,
                roll = 360f * rest
            )
        }
    )
}

/** Icon followed by a value, used for health, block and energy. */
@Composable
fun StatBadge(
    @DrawableRes icon: Int,
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    glow: Boolean = true
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            style = LocalTextStyle.current.copy(
                color = color,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                // white glow keeps the digits readable on dark backgrounds
                shadow = if (glow) Shadow(Color.White, Offset.Zero, 8f) else null
            )
        )
    }
}

/** White text with a dark shadow, readable on any background. */
@Composable
fun OutlinedLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = LocalTextStyle.current.copy(
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            shadow = Shadow(Color.Black, Offset(2f, 2f), 4f)
        )
    )
}

/** Temporary stick figure until there are real character sprites. */
@Composable
fun StickFigure(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val stroke = 4.dp.toPx()
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) = drawLine(
            color, Offset(w * x1, h * y1), Offset(w * x2, h * y2), stroke, StrokeCap.Round
        )
        drawCircle(color, radius = h * 0.11f, center = Offset(w * 0.5f, h * 0.13f))
        line(0.5f, 0.22f, 0.5f, 0.6f)
        line(0.5f, 0.3f, 0.15f, 0.5f)
        line(0.5f, 0.3f, 0.85f, 0.5f)
        line(0.5f, 0.6f, 0.2f, 1f)
        line(0.5f, 0.6f, 0.8f, 1f)
    }
}
