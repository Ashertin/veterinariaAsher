package com.example.veterinariaasher.ui.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.sqrt

/**
 * Detecta cuando el usuario agita el teléfono usando el acelerómetro.
 * Se pide dos sacudidas fuertes seguidas para evitar falsas alarmas al caminar.
 */
class DetectorAgitado(private val onAgitado: () -> Unit) : SensorEventListener {
    private var ultimaSacudida = 0L
    private var sacudidas = 0
    private var ultimoAviso = 0L

    override fun onSensorChanged(event: SensorEvent) {
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        val fuerzaG = sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH
        if (fuerzaG < UMBRAL_G) return

        val ahora = System.currentTimeMillis()
        if (ahora - ultimaSacudida < 150) return // misma sacudida
        sacudidas = if (ahora - ultimaSacudida > 1_000) 1 else sacudidas + 1
        ultimaSacudida = ahora

        if (sacudidas >= 2 && ahora - ultimoAviso > 3_000) {
            sacudidas = 0
            ultimoAviso = ahora
            onAgitado()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private companion object {
        const val UMBRAL_G = 2.5f
    }
}

/**
 * Escucha el acelerómetro solo mientras la pantalla está visible (ON_RESUME → ON_PAUSE)
 * y [habilitado] es true. Devuelve false si el teléfono no tiene acelerómetro.
 */
@Composable
fun EscucharAgitado(habilitado: Boolean, onAgitado: () -> Unit): Boolean {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val accion by rememberUpdatedState(onAgitado)

    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager }
    val acelerometro = remember { sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    val detector = remember { DetectorAgitado { accion() } }

    DisposableEffect(lifecycleOwner, habilitado, acelerometro) {
        if (!habilitado || sensorManager == null || acelerometro == null) {
            return@DisposableEffect onDispose { }
        }
        val registrar = { sensorManager.registerListener(detector, acelerometro, SensorManager.SENSOR_DELAY_UI) }
        val observador = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_RESUME -> registrar()
                Lifecycle.Event.ON_PAUSE -> sensorManager.unregisterListener(detector)
                else -> Unit
            }
        }
        // addObserver repite ON_RESUME si la pantalla ya está visible, así se registra una sola vez
        lifecycleOwner.lifecycle.addObserver(observador)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observador)
            sensorManager.unregisterListener(detector)
        }
    }
    return acelerometro != null
}
