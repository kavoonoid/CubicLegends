package com.example.cubiclegends.ui.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.cubiclegends.R
import com.example.cubiclegends.domain.model.Dice
import com.example.cubiclegends.domain.model.EnemyIntent
import com.example.cubiclegends.ui.navigation.Routes

private const val MUSIC_VOLUME = 0.6f

/** Music (one track at a time) and short sound effects. */
class GameAudio(private val context: Context) {

    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private val soundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(attributes)
        .build()

    // Loaded in advance, so effects play without delay
    private val sounds = listOf(
        R.raw.hero_attack, R.raw.enemy_attack, R.raw.block, R.raw.energy,
        R.raw.heal, R.raw.ability_use, R.raw.reward_picked, R.raw.reward_skip
    ).associateWith { soundPool.load(context, it, 1) }

    private var player: MediaPlayer? = null
    private var track: Int? = null
    private var foreground = true

    fun playMusic(resId: Int, loop: Boolean = true) {
        // Let the victory or defeat melody finish before the menu theme starts
        if ((track == R.raw.defeat || track == R.raw.victory) && resId == R.raw.main_menu && player?.isPlaying == true) {
            player?.setOnCompletionListener { start(resId, loop = true) }
            return
        }
        // Same track: keep playing without a restart
        if (track != resId) start(resId, loop)
    }

    private fun start(resId: Int, loop: Boolean) {
        stopMusic()
        track = resId
        player = MediaPlayer.create(context, resId)?.apply {
            isLooping = loop
            setVolume(MUSIC_VOLUME, MUSIC_VOLUME)
            if (foreground) start()
        }
    }

    fun stopMenuMusic() {
        if (track == R.raw.main_menu) stopMusic()
    }

    fun stopMusic() {
        player?.release()
        player = null
        track = null
    }

    private fun play(resId: Int) {
        sounds[resId]?.let { soundPool.play(it, 1f, 1f, 1, 0, 1f) }
    }

    fun playDie(die: Dice) {
        val type = die.type.toString().uppercase()
        when {
            "ATTACK" in type -> play(R.raw.hero_attack)
            "BLOCK" in type || "DEF" in type -> play(R.raw.block)
            "ENERGY" in type -> play(R.raw.energy)
            "HEAL" in type -> play(R.raw.heal)
        }
    }

    fun playIntent(intent: EnemyIntent) {
        when (intent) {
            is EnemyIntent.Attack -> play(R.raw.enemy_attack)
            is EnemyIntent.Block -> play(R.raw.block)
            is EnemyIntent.Heal -> play(R.raw.heal)
            else -> Unit
        }
    }

    fun playAbility() = play(R.raw.ability_use)
    fun playRewardPicked() = play(R.raw.reward_picked)
    fun playRewardSkip() = play(R.raw.reward_skip)

    fun playResult(won: Boolean) =
        playMusic(if (won) R.raw.victory else R.raw.defeat, loop = false)

    private var wasPlaying = false

    fun onBackground() {
        foreground = false
        wasPlaying = player?.isPlaying == true
        if (wasPlaying) player?.pause()
        soundPool.autoPause()
    }

    fun onForeground() {
        foreground = true
        if (wasPlaying) player?.start()
        wasPlaying = false
        soundPool.autoResume()
    }

    fun release() {
        stopMusic()
        soundPool.release()
    }
}

val LocalGameAudio = staticCompositionLocalOf<GameAudio> { error("GameAudio is not provided") }

/** Creates the audio, chooses music by the current screen and pauses it in the background. */
@Composable
fun GameAudioProvider(navController: NavHostController, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val audio = remember { GameAudio(context.applicationContext) }

    DisposableEffect(audio) {
        val activity = context as? ComponentActivity
        activity?.volumeControlStream = AudioManager.STREAM_MUSIC
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> audio.onBackground()
                Lifecycle.Event.ON_START -> audio.onForeground()
                else -> Unit
            }
        }
        activity?.lifecycle?.addObserver(observer)
        onDispose {
            activity?.lifecycle?.removeObserver(observer)
            audio.release()
        }
    }

    CompositionLocalProvider(LocalGameAudio provides audio, content = content)

    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route

    LaunchedEffect(route) {
        when (route) {
            Routes.MAIN_MENU, Routes.CHARACTER_SELECT,
            Routes.SETTINGS, Routes.ABOUT -> audio.playMusic(R.raw.main_menu)
            Routes.DUNGEON -> audio.playMusic(R.raw.battle)
            // Continuing a saved game straight to the reward
            Routes.REWARD -> audio.stopMenuMusic()
            // BATTLE chooses its own music, settings keep the current one
        }
    }
}
