package io.github.smithjustinn.ui.game

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import io.github.smithjustinn.di.LocalAppGraph
import io.github.smithjustinn.services.AudioService
import io.github.smithjustinn.services.HapticsService

@Composable
fun GameEventHandler(
    component: GameComponent,
    onTheNuts: () -> Unit,
) {
    val currentOnTheNuts by rememberUpdatedState(onTheNuts)
    val graph = LocalAppGraph.current
    val audioService = graph.audioService
    val hapticsService = graph.hapticsService

    LaunchedEffect(Unit) {
        audioService.startMusic()
        component.events.collect { event ->
            handleGameEvent(event, audioService, hapticsService, currentOnTheNuts)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            audioService.stopMusic()
        }
    }
}

private fun handleGameEvent(
    event: GameUiEvent,
    audioService: AudioService,
    hapticsService: HapticsService,
    onTheNuts: () -> Unit,
) {
    when (event) {
        GameUiEvent.PlayFlip -> audioService.playEffect(AudioService.SoundEffect.FLIP)
        GameUiEvent.PlayMatch -> playMatch(audioService, hapticsService)
        GameUiEvent.PlayMismatch -> playMismatch(audioService, hapticsService)
        GameUiEvent.PlayTheNuts -> playTheNuts(audioService, onTheNuts)
        GameUiEvent.PlayWin -> playWin(audioService)
        GameUiEvent.PlayLose -> playLose(audioService)
        GameUiEvent.PlayHighScore -> audioService.playEffect(AudioService.SoundEffect.HIGH_SCORE)
        GameUiEvent.PlayDeal -> audioService.playEffect(AudioService.SoundEffect.DEAL)
        GameUiEvent.VibrateMatch -> hapticsService.vibrateMatch()
        GameUiEvent.VibrateMismatch -> hapticsService.vibrateMismatch()
        GameUiEvent.VibrateTick -> hapticsService.vibrateTick()
        GameUiEvent.VibrateWarning -> hapticsService.vibrateWarning()
        GameUiEvent.VibrateHeat -> hapticsService.vibrateHeat()
    }
}

private fun playMatch(
    audioService: AudioService,
    hapticsService: HapticsService,
) {
    audioService.playEffect(AudioService.SoundEffect.MATCH)
    hapticsService.vibrateMatch()
}

private fun playMismatch(
    audioService: AudioService,
    hapticsService: HapticsService,
) {
    audioService.playEffect(AudioService.SoundEffect.MISMATCH)
    hapticsService.vibrateMismatch()
}

private fun playTheNuts(
    audioService: AudioService,
    onTheNuts: () -> Unit,
) {
    audioService.playEffect(AudioService.SoundEffect.THE_NUTS)
    onTheNuts()
}

private fun playWin(audioService: AudioService) {
    audioService.stopMusic()
    audioService.playEffect(AudioService.SoundEffect.WIN)
}

private fun playLose(audioService: AudioService) {
    audioService.stopMusic()
    audioService.playEffect(AudioService.SoundEffect.LOSE)
}
