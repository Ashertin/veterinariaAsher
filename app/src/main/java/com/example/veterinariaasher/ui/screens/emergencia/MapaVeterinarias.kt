package com.example.veterinariaasher.ui.screens.emergencia

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.veterinariaasher.data.model.Veterinaria
import com.example.veterinariaasher.data.model.VeterinariasPereira
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

/**
 * Mapa de OpenStreetMap (osmdroid, sin clave de API) que muestra solo las veterinarias
 * de emergencia y, si hay permiso, la posición del usuario.
 */
@Composable
fun MapaVeterinarias(
    veterinarias: List<Veterinaria>,
    miLat: Double?,
    miLon: Double?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapa = remember {
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(14.0)
            controller.setCenter(GeoPoint(VeterinariasPereira.CENTRO_LAT, VeterinariasPereira.CENTRO_LON))
        }
    }

    // El mapa se pausa y libera junto con la pantalla
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, e ->
            when (e) {
                Lifecycle.Event.ON_RESUME -> mapa.onResume()
                Lifecycle.Event.ON_PAUSE -> mapa.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(obs)
            mapa.onDetach()
        }
    }

    AndroidView(
        factory = { mapa },
        modifier = modifier,
        update = { m ->
            m.overlays.clear()
            veterinarias.forEach { v ->
                m.overlays += Marker(m).apply {
                    position = GeoPoint(v.lat, v.lon)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    title = v.nombre
                    snippet = "${v.direccion}<br>${v.horarioTexto}<br>WhatsApp: ${v.whatsapp.first().removePrefix("57")}"
                }
            }
            if (miLat != null && miLon != null) {
                m.overlays += Marker(m).apply {
                    position = GeoPoint(miLat, miLon)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    title = "Tú estás aquí"
                    icon = androidx.core.content.ContextCompat.getDrawable(
                        m.context, org.osmdroid.library.R.drawable.person
                    )
                }
                m.controller.setCenter(GeoPoint(miLat, miLon))
            }
            m.invalidate()
        }
    )
}
