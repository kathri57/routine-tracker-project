package si.uni_lj.fri.pbd.routinetracker.data.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class LightSensorReader(private val context: Context) {

    // Reads one ambient light value in Lux and then unregisters the listener.
    suspend fun readOnce(): Float = suspendCancellableCoroutine { continuation ->
        val sensorManager =
            context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

        val lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

        if (lightSensor == null) {
            continuation.resume(-1f)
            return@suspendCancellableCoroutine
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val lux = event?.values?.firstOrNull() ?: -1f

                sensorManager.unregisterListener(this)

                if (continuation.isActive) {
                    continuation.resume(lux)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                // Accuracy changes are not needed for this task.
            }
        }

        sensorManager.registerListener(
            listener,
            lightSensor,
            SensorManager.SENSOR_DELAY_NORMAL
        )

        continuation.invokeOnCancellation {
            sensorManager.unregisterListener(listener)
        }
    }
}