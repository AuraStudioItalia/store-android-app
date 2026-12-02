package com.example.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.sqrt

/**
 * Stateful accelerometer g-force evaluator for detecting intentional device shakes.
 */
class ShakeDetectorEngine(
    private val gForceThreshold: Float = 2.35f,
    private val strongPeakThreshold: Float = 3.2f,
    private val shakeWindowMs: Long = 750L,
    private val minPeakIntervalMs: Long = 100L,
    private val cooldownMs: Long = 2000L
) {
    private var lastPeakTimeMs = 0L
    private var lastTriggerTimeMs = 0L
    private var shakeCount = 0

    fun onAcceleration(x: Float, y: Float, z: Float, timestampMs: Long): Boolean {
        val gForce = computeGForce(x, y, z)
        if (gForce < gForceThreshold) return false

        if (lastTriggerTimeMs > 0L && timestampMs - lastTriggerTimeMs < cooldownMs) {
            return false
        }

        if (timestampMs - lastPeakTimeMs > shakeWindowMs) {
            shakeCount = 0
        }

        if (shakeCount == 0 || timestampMs - lastPeakTimeMs >= minPeakIntervalMs) {
            shakeCount++
            lastPeakTimeMs = timestampMs
        }

        if (shakeCount >= 2 || gForce >= strongPeakThreshold) {
            shakeCount = 0
            lastTriggerTimeMs = timestampMs
            return true
        }

        return false
    }

    fun reset() {
        shakeCount = 0
        lastPeakTimeMs = 0L
    }

    companion object {
        fun computeGForce(x: Float, y: Float, z: Float): Float {
            val gX = x / SensorManager.GRAVITY_EARTH
            val gY = y / SensorManager.GRAVITY_EARTH
            val gZ = z / SensorManager.GRAVITY_EARTH
            return sqrt(gX * gX + gY * gY + gZ * gZ)
        }
    }
}

/**
 * Lifecycle-aware composable effect that listens for device shake gestures using the accelerometer.
 */
@Composable
fun ShakeDetectorEffect(
    enabled: Boolean = true,
    onShakeDetected: () -> Unit
) {
    if (!enabled) return

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnShake by rememberUpdatedState(onShakeDetected)

    DisposableEffect(context, lifecycleOwner) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (sensorManager == null || accelerometer == null) {
            onDispose {}
        } else {
            val engine = ShakeDetectorEngine()
            var isRegistered = false

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    val values = event?.values ?: return
                    if (values.size < 3) return
                    val now = SystemClock.elapsedRealtime()
                    if (engine.onAcceleration(values[0], values[1], values[2], now)) {
                        currentOnShake()
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }

            fun register() {
                if (!isRegistered) {
                    engine.reset()
                    isRegistered = sensorManager.registerListener(
                        listener,
                        accelerometer,
                        SensorManager.SENSOR_DELAY_UI
                    )
                }
            }

            fun unregister() {
                if (isRegistered) {
                    sensorManager.unregisterListener(listener)
                    isRegistered = false
                }
            }

            if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                register()
            }

            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> register()
                    Lifecycle.Event.ON_PAUSE -> unregister()
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)

            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                unregister()
            }
        }
    }
}

/**
 * Triggers a brief haptic vibration when the shake-to-report modal opens.
 */
fun vibrateOnShake(context: Context) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        if (!vibrator.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createOneShot(180L, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(180L)
        }
    } catch (_: Exception) {
        // Ignore if vibrator hardware or permission is unavailable
    }
}
