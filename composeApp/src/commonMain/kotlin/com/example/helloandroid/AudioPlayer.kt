package com.example.helloandroid

import androidx.compose.runtime.Composable

expect class AudioPlayer {
    fun play(url: String)
    fun pause()
    fun stop()
}

@Composable
expect fun rememberAudioPlayer(): AudioPlayer
