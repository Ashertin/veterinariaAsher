package com.veterinariaasher.app.ui.screens.emergencia

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.veterinariaasher.app.data.model.Veterinaria
import com.veterinariaasher.app.data.model.VeterinariasPereira
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

/**
 * Mapa estándar de OpenStreetMap. Su política de uso exige que la app se identifique con
 * un nombre propio (bloquea "com.example...") y que guarde los mapas en caché (osmdroid lo hace).
 * Se usa un nombre de fuente propio para no reutilizar mapas bloqueados guardados antes.
 */
private val MAPA_OSM = XYTileSource(
    "OsmVeterinariaAsher", 0, 19, 256, ".png",
    arrayOf("https://tile.openstreetmap.org/"),
    "© OpenStreetMap contributors"
)

/** Nombre con el que la app se identifica ante el servidor de mapas. */
private const val AGENTE_MAPAS = "VeterinariaAsher/1.0 (Android; proyecto universitario)"

/**
 * Mapa (osmdroid, sin clave de API) que muestra solo las veterinarias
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
        Configuration.getInstance().userAgentValue = AGENTE_MAPAS
        MapView(context).apply {
            setTileSource(MAPA_OSM)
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
                val lat = v.lat ?: return@forEach // sin ubicación conocida: no va en el mapa
                val lon = v.lon ?: return@forEach
                m.overlays += Marker(m).apply {
                    position = GeoPoint(lat, lon)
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
