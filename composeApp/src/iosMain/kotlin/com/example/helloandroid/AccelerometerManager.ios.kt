package com.example.helloandroid

import androidx.compose.runtime.*
import platform.CoreMotion.CMMotionManager
import platform.Foundation.NSOperationQueue

class IosAccelerometerManager : AccelerometerManager {
    private val motionManager = CMMotionManager()
    private val _data = mutableStateOf(AccelerometerData(0f, 0f, 0f))
    override val data: State<AccelerometerData> = _data

    override fun startListening() {
        if (motionManager.isAccelerometerAvailable()) {
            motionManager.accelerometerUpdateInterval = 0.1
            motionManager.startAccelerometerUpdatesToQueue(NSOperationQueue.mainQueue()) { data, error ->
                data?.acceleration?.let { acceleration ->
                    _data.value = AccelerometerData(
                        acceleration.x.toFloat(),
                        acceleration.y.toFloat(),
                        acceleration.z.toFloat()
                    )
                }
            }
        }
    }

    override fun stopListening() {
        motionManager.stopAccelerometerUpdates()
    }
}

@Composable
actual fun rememberAccelerometerManager(): AccelerometerManager {
    return remember { IosAccelerometerManager() }
}
