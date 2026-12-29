package com.example.cubiclegends.ui.screens.battle

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.cubiclegends.R
import com.example.cubiclegends.domain.model.Dice
import com.example.cubiclegends.domain.model.DiceType
import com.example.cubiclegends.domain.model.EnemyIntent

enum class EffectType { SLASH, BLOCK, HEAL, ENERGY }

/** The effect currently playing on one character. */
class EffectTarget {
    // The number makes every effect unique, so the same type can play twice in a row
    var current by mutableStateOf<Pair<Int, EffectType>?>(null)
        private set
    private var counter = 0

    fun play(type: EffectType) {
        current = ++counter to type
    }

    fun finish() {
        current = null
    }
}

class BattleEffects {
    val hero = EffectTarget()
    val enemy = EffectTarget()

    /** Effect of the hero's die. */
    fun onDie(die: Dice) = when (die.type) {
        DiceType.ATTACK -> enemy.play(EffectType.SLASH)
        DiceType.BLOCK -> hero.play(EffectType.BLOCK)
        DiceType.HEAL -> hero.play(EffectType.HEAL)
        DiceType.ENERGY -> hero.play(EffectType.ENERGY)
    }

    /** Effect of the enemy's action. */
    fun onEnemyAction(intent: EnemyIntent) {
        when (intent) {
            is EnemyIntent.Attack -> hero.play(EffectType.SLASH)
            is EnemyIntent.Block -> enemy.play(EffectType.BLOCK)
            is EnemyIntent.Heal -> enemy.play(EffectType.HEAL)
            else -> Unit
        }
    }
}

/** A character sprite with effects drawn over it. */
@Composable
fun WithEffects(
    target: EffectTarget,
    modifier: Modifier = Modifier,
    sprite: @Composable BoxScope.() -> Unit
) {
    Box(modifier) {
        sprite()
        target.current?.let { (number, type) ->
            key(number) {
                val duration = when (type) {
                    EffectType.SLASH -> 450
                    EffectType.BLOCK -> 600
                    else -> 1000
                }
                val progress = remember { Animatable(0f) }
                LaunchedEffect(Unit) {
                    progress.animateTo(1f, tween(duration, easing = LinearEasing))
                    target.finish()
                }
                Box(Modifier.matchParentSize()) {
                    when (type) {
                        EffectType.SLASH -> Slash { progress.value }
                        EffectType.BLOCK -> BlockPulse { progress.value }
                        EffectType.HEAL -> Particles(R.drawable.heal_type) { progress.value }
                        EffectType.ENERGY -> Particles(R.drawable.energy_type) { progress.value }
                    }
                }
            }
        }
    }
}

/** A white cut: a straight diagonal with two curved trails. Appears fast and fades. */
@Composable
private fun Slash(progress: () -> Float) {
    Canvas(Modifier.fillMaxSize()) {
        val p = progress()
        val reveal = (p / 0.35f).coerceAtMost(1f)
        val alpha = ((1f - p) / 0.45f).coerceAtMost(1f)
        val w = size.width
        val h = size.height

        fun cut(path: Path, width: Float) {
            val measure = PathMeasure().apply { setPath(path, false) }
            val visible = Path()
            measure.getSegment(0f, measure.length * reveal, visible, true)
            // dark edge keeps the white line visible on light sprites
            drawPath(visible, Color.Black.copy(alpha = alpha * 0.35f),
                style = Stroke(width * 1.8f, cap = StrokeCap.Round))
            drawPath(visible, Color.White.copy(alpha = alpha),
                style = Stroke(width, cap = StrokeCap.Round))
        }

        cut(Path().apply {
            moveTo(w * 0.80f, h * 0.02f)
            lineTo(w * 0.06f, h * 0.86f)
        }, 7.dp.toPx())
        cut(Path().apply {
            moveTo(w * 0.45f, h * 0.08f)
            cubicTo(w * 0.32f, h * 0.20f, w * 0.38f, h * 0.45f, w * 0.14f, h * 0.76f)
        }, 3.dp.toPx())
        cut(Path().apply {
            moveTo(w * 0.80f, h * 0.29f)
            cubicTo(w * 0.62f, h * 0.48f, w * 0.60f, h * 0.60f, w * 0.29f, h * 0.60f)
        }, 3.dp.toPx())
    }
}

/** A half transparent shield that grows quickly and disappears. */
@Composable
private fun BoxScope.BlockPulse(progress: () -> Float) {
    Image(
        painter = painterResource(R.drawable.block_type),
        contentDescription = null,
        modifier = Modifier
            .align(Alignment.Center)
            .size(100.dp)
            .graphicsLayer {
                val p = progress()
                val scale = 0.3f + 1.2f * (p / 0.6f).coerceAtMost(1f)
                scaleX = scale
                scaleY = scale
                alpha = 0.75f * ((1f - p) / 0.4f).coerceAtMost(1f)
            }
    )
}

// x and y from -1 to 1 inside the sprite, plus the start delay of the particle
private val particleSpots = listOf(
    Triple(-0.8f, 0.7f, 0.00f), Triple(0.7f, 0.5f, 0.05f), Triple(-0.4f, 0.1f, 0.10f),
    Triple(0.3f, 0.9f, 0.12f), Triple(0.9f, -0.2f, 0.18f), Triple(-0.9f, -0.3f, 0.22f),
    Triple(0.1f, -0.5f, 0.28f), Triple(-0.5f, 0.9f, 0.30f), Triple(0.55f, -0.7f, 0.35f),
    Triple(-0.6f, -0.7f, 0.40f)
)

/** Half transparent icons floating up around the character. */
@Composable
private fun BoxScope.Particles(@DrawableRes icon: Int, progress: () -> Float) {
    particleSpots.forEachIndexed { index, (x, y, start) ->
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier
                .align(BiasAlignment(x, y))
                .size(if (index % 2 == 0) 28.dp else 20.dp)
                .graphicsLayer {
                    val p = ((progress() - start) / 0.6f).coerceIn(0f, 1f)
                    translationY = -50.dp.toPx() * p
                    // fades in, then out
                    alpha = 0.7f * minOf(p / 0.2f, (1f - p) / 0.4f, 1f)
                }
        )
    }
}
