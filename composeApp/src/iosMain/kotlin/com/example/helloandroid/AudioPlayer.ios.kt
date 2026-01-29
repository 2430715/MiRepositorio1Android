package com.example.helloandroid

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.play
import platform.AVFoundation.pause
import platform.AVFoundation.replaceCurrentItemWithPlayerItem
import platform.AVFoundation.AVPlayerItem
import platform.Foundation.NSURL

actual class AudioPlayer {
    private var player: AVPlayer? = null

    actual fun play(url: String) {
        val nsUrl = NSURL.URLWithString(url) ?: return
        if (player == null) {
            val playerItem = AVPlayerItem(nsUrl)
            player = AVPlayer(playerItem)
        }
        player?.play()
    }

    actual fun pause() {
        player?.pause()
    }

    actual fun stop() {
        player?.pause()
        player?.replaceCurrentItemWithPlayerItem(null)
        player = null
    }

    fun release() {
        stop()
    }
}

@Composable
actual fun rememberAudioPlayer(): AudioPlayer {
    val player = remember { AudioPlayer() }
    DisposableEffect(Unit) {
        onDispose {
            player.release()
        }
    }
    return player
}
