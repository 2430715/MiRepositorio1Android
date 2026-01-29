package com.example.helloandroid

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

class AndroidAccelerometerManager(context: Context) : AccelerometerManager, SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val _data = mutableStateOf(AccelerometerData(0f, 0f, 0f))
    override val data: State<AccelerometerData> = _data

    override fun startListening() {
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            _data.value = AccelerometerData(
                event.values[0],
                event.values[1],
                event.values[2]
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

@Composable
actual fun rememberAccelerometerManager(): AccelerometerManager {
    val context = LocalContext.current
    val manager = remember { AndroidAccelerometerManager(context) }
    DisposableEffect(Unit) {
        manager.startListening()
        onDispose {
            manager.stopListening()
        }
    }
    return manager
}
