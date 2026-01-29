package com.example.helloandroid

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State

data class AccelerometerData(val x: Float, val y: Float, val z: Float)

interface AccelerometerManager {
    val data: State<AccelerometerData>
    fun startListening()
    fun stopListening()
}

@Composable
expect fun rememberAccelerometerManager(): AccelerometerManager
