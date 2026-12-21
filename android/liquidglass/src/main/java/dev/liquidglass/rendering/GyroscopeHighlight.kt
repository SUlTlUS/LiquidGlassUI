package dev.liquidglass.rendering

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.Looper

/** Shares a single rotation-vector sensor listener to drive Kyant0's DefaultHighlightShaderString angle.
 * Clients register only for visible, attached glass; a process shares one sensor.
 */
internal object GyroscopeHighlight {
    private val clients = mutableSetOf<() -> Unit>()
    private val matrix = FloatArray(9)
    private var manager: SensorManager? = null
    private var listener: SensorEventListener? = null
    private val tilt = GyroscopeHighlightMath()

    fun register(context: Context, onChange: () -> Unit) {
        clients.add(onChange)
        if (listener != null) return
        val sensors = context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return
        val sensor = sensors.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sensors.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) ?: return
        val callback = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(matrix, event.values)
                if (tilt.sample(-matrix[6], -matrix[7])) clients.toList().forEach { it() }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (runCatching {
            sensors.registerListener(callback, sensor, SensorManager.SENSOR_DELAY_GAME, Handler(Looper.getMainLooper()))
        }.getOrDefault(false)) {
            manager = sensors
            listener = callback
        }
    }

    fun unregister(onChange: () -> Unit) {
        clients.remove(onChange)
        if (clients.isNotEmpty()) return
        listener?.let { manager?.unregisterListener(it) }
        listener = null
        manager = null
        tilt.reset()
    }

    fun angleDegrees(rotation: Int, baseAngleDegrees: Float): Float =
        tilt.angleDegrees(rotation, baseAngleDegrees)
}
