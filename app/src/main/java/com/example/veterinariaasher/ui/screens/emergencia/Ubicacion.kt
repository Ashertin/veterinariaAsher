package com.example.veterinariaasher.ui.screens.emergencia

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat

sealed interface EstadoUbicacion {
    data object SinPermiso : EstadoUbicacion
    data object Denegada : EstadoUbicacion
    data object Buscando : EstadoUbicacion
    data object NoDisponible : EstadoUbicacion
    data class Lista(val lat: Double, val lon: Double) : EstadoUbicacion
}

/** Estado de la ubicación del usuario y acción para pedirla. */
class ControlUbicacion(val estado: EstadoUbicacion, val pedir: () -> Unit)

private fun tienePermiso(context: Context) =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

/**
 * Pide el permiso de ubicación (aproximada basta) y obtiene la posición actual.
 * Si el usuario no da permiso, la app sigue funcionando: solo no ordena por distancia.
 */
@Composable
fun rememberUbicacion(): ControlUbicacion {
    val context = LocalContext.current
    var estado by remember {
        mutableStateOf<EstadoUbicacion>(if (tienePermiso(context)) EstadoUbicacion.Buscando else EstadoUbicacion.SinPermiso)
    }

    val lanzador = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { r ->
        estado = if (r.values.any { it }) EstadoUbicacion.Buscando else EstadoUbicacion.Denegada
    }

    LaunchedEffect(estado) {
        if (estado == EstadoUbicacion.Buscando) {
            obtenerUbicacion(context) { loc ->
                estado = if (loc != null) EstadoUbicacion.Lista(loc.latitude, loc.longitude) else EstadoUbicacion.NoDisponible
            }
        }
    }

    return ControlUbicacion(estado) {
        if (tienePermiso(context)) estado = EstadoUbicacion.Buscando
        else lanzador.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
    }
}

@SuppressLint("MissingPermission") // se verifica con tienePermiso() antes de llamar
private fun obtenerUbicacion(context: Context, alTerminar: (Location?) -> Unit) {
    if (!tienePermiso(context)) return alTerminar(null)
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return alTerminar(null)
    val proveedores = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
        .filter { runCatching { lm.isProviderEnabled(it) }.getOrDefault(false) }

    // Si la ubicación del teléfono está apagada, usamos la última conocida (si existe)
    val ultima = proveedores.ifEmpty { lm.allProviders }
        .mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
        .maxByOrNull { it.time }
    if (proveedores.isEmpty()) return alTerminar(ultima)

    LocationManagerCompat.getCurrentLocation(
        lm, proveedores.first(), null as android.os.CancellationSignal?, ContextCompat.getMainExecutor(context),
        androidx.core.util.Consumer<Location?> { actual -> alTerminar(actual ?: ultima) }
    )
}
