package com.veterinariaasher.app.ui.screens.emergencia

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veterinariaasher.app.appContainer
import com.veterinariaasher.app.data.model.Veterinaria
import com.veterinariaasher.app.data.model.VeterinariasPereira
import java.util.Locale

private const val MENSAJE_URGENCIA =
    "🚨 Hola, tengo una urgencia veterinaria con mi mascota. ¿Están atendiendo en este momento? (Mensaje enviado desde la app Veterinaria Asher)"

/** Se abre con el botón Ayuda o al agitar el teléfono. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergenciaScreen() {
    val context = LocalContext.current
    val ubicacion = rememberUbicacion()
    val pos = ubicacion.estado as? EstadoUbicacion.Lista
    var verMapa by rememberSaveable { mutableStateOf(false) }
    var verPrimerosAuxilios by rememberSaveable { mutableStateOf(false) }

    // Veterinarios verificados de la app que atienden urgencias (si no hay internet, se muestran solo las clínicas)
    val container = appContainer()
    var registradas by remember { mutableStateOf<List<Veterinaria>>(emptyList()) }
    LaunchedEffect(Unit) {
        container.prestadorRepository.paraEmergencias().onSuccess { registradas = it }
    }

    // Se recalcula cuando llega la ubicación o los veterinarios registrados
    val lista = remember(pos, registradas) { VeterinariasPereira.ordenadas(pos?.lat, pos?.lon, registradas = registradas) }

    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFC62828)), // rojo fijo: se lee igual en modo claro y oscuro
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("🚨 Emergencia veterinaria", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Escribe o llama a la primera de la lista. Si no responde en 2 minutos, intenta con la siguiente.",
                        color = Color.White
                    )
                }
            }
        }

        item { BarraUbicacion(ubicacion) }

        item {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                SegmentedButton(selected = !verMapa, onClick = { verMapa = false }, shape = SegmentedButtonDefaults.itemShape(0, 2)) {
                    Text("📋 Lista")
                }
                SegmentedButton(selected = verMapa, onClick = { verMapa = true }, shape = SegmentedButtonDefaults.itemShape(1, 2)) {
                    Text("🗺️ Mapa")
                }
            }
        }

        if (verMapa) {
            item {
                MapaVeterinarias(
                    veterinarias = lista,
                    miLat = pos?.lat, miLon = pos?.lon,
                    modifier = Modifier.fillMaxWidth().height(380.dp).clip(RoundedCornerShape(20.dp))
                )
            }
            item {
                Text(
                    "Toca un marcador para ver la dirección y el WhatsApp. Mapa © colaboradores de OpenStreetMap.",
                    fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(lista, key = { it.nombre }) { vet ->
            TarjetaVeterinaria(vet, pos, context)
        }

        item {
            OutlinedCard(onClick = { verPrimerosAuxilios = !verPrimerosAuxilios }, shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp).fillMaxWidth()) {
                    Text(
                        (if (verPrimerosAuxilios) "▾" else "▸") + "  Primeros auxilios mientras llegas",
                        fontWeight = FontWeight.Bold
                    )
                    if (verPrimerosAuxilios) {
                        Spacer(Modifier.height(8.dp))
                        listOf(
                            "Mantén a tu mascota quieta, abrigada y en un lugar tranquilo.",
                            "Si sangra, presiona la herida con una tela limpia sin soltar.",
                            "Si comió algo tóxico, no la hagas vomitar sin indicación del veterinario.",
                            "Si tiene un golpe de calor, mójala con agua fresca (no helada).",
                            "No le des medicamentos para humanos."
                        ).forEach { Text("• $it", modifier = Modifier.padding(vertical = 2.dp)) }
                    }
                }
            }
        }

        item {
            Text(
                "Datos tomados de la página oficial de cada clínica (nov. 2026). Los horarios pueden cambiar: confirma antes de ir.",
                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BarraUbicacion(ubicacion: ControlUbicacion) {
    val (texto, accion) = when (ubicacion.estado) {
        EstadoUbicacion.SinPermiso -> "Activa tu ubicación para ver primero la más cercana" to "📍 Usar mi ubicación"
        EstadoUbicacion.Denegada -> "Sin permiso de ubicación: se ordenan por horario de atención" to "Intentar de nuevo"
        EstadoUbicacion.NoDisponible -> "No pudimos obtener tu ubicación. Revisa que el GPS esté encendido" to "Reintentar"
        EstadoUbicacion.Buscando -> "Buscando tu ubicación..." to null
        is EstadoUbicacion.Lista -> "📍 Ordenadas por: abiertas ahora y más cercanas a ti" to null
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (ubicacion.estado == EstadoUbicacion.Buscando) {
            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
        }
        Text(texto, Modifier.weight(1f), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (accion != null) TextButton(onClick = ubicacion.pedir) { Text(accion) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaVeterinaria(vet: Veterinaria, pos: EstadoUbicacion.Lista?, context: Context) {
    val abierta = vet.abiertaAhora()
    Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(vet.nombre, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                val km = pos?.let { vet.distanciaKm(it.lat, it.lon) }
                if (km != null) {
                    Text(
                        if (km < 1) "≈ ${(km * 1000).toInt()} m" else "≈ ${String.format(Locale("es", "CO"), "%.1f", km)} km",
                        fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (vet.registradoEnApp) Etiqueta("✅ Veterinario verificado", Color(0xFF0D9DB1))
                if (vet.urgencias24h) Etiqueta("24 horas", Color(0xFFE53935))
                when (abierta) {
                    true -> Etiqueta("Abierta ahora", Color(0xFF43A047))
                    false -> Etiqueta("Cerrada ahora", Color(0xFF757575))
                    null -> Etiqueta("Horario por confirmar", Color(0xFFB26A00))
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("📍 ${vet.direccion}, Pereira")
            Text("🕒 ${vet.horarioTexto}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { abrirWhatsApp(context, vet.whatsapp.first()) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366), contentColor = Color.White),
                    modifier = Modifier.weight(1f)
                ) { Text("💬 WhatsApp", fontWeight = FontWeight.Bold) }
                OutlinedButton(
                    onClick = { llamar(context, vet.telefono ?: vet.whatsapp.first()) },
                    modifier = Modifier.weight(1f)
                ) { Text("📞 Llamar") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (vet.whatsapp.size > 1) {
                    TextButton(onClick = { abrirWhatsApp(context, vet.whatsapp[1]) }) { Text("Otro WhatsApp") }
                }
                if (vet.lat != null || !vet.registradoEnApp) {
                    TextButton(onClick = { comoLlegar(context, vet) }) { Text("🧭 Cómo llegar") }
                }
            }
        }
    }
}

@Composable
private fun Etiqueta(texto: String, color: Color) {
    Box(
        Modifier.clip(RoundedCornerShape(8.dp)).background(color.copy(alpha = 0.15f)).padding(horizontal = 8.dp, vertical = 3.dp)
    ) { Text(texto, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
}

private fun abrir(context: Context, uri: String, error: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, error, Toast.LENGTH_LONG).show()
    }
}

/** wa.me abre WhatsApp si está instalado, o la web de WhatsApp si no. */
private fun abrirWhatsApp(context: Context, numero: String) =
    abrir(context, "https://wa.me/$numero?text=${Uri.encode(MENSAJE_URGENCIA)}", "No se pudo abrir WhatsApp")

/** ACTION_DIAL abre el marcador con el número escrito: no requiere permiso de llamadas. */
private fun llamar(context: Context, numero: String) {
    val tel = if (numero.length > 10) "+$numero" else numero
    try {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$tel")))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "Este dispositivo no puede hacer llamadas", Toast.LENGTH_LONG).show()
    }
}

/** Abre la ruta en Google Maps (o en el navegador) usando la dirección escrita. */
private fun comoLlegar(context: Context, vet: Veterinaria) {
    val destino = Uri.encode("${vet.nombre}, ${vet.direccion}, Pereira, Risaralda")
    abrir(context, "https://www.google.com/maps/dir/?api=1&destination=$destino", "No se pudo abrir el mapa")
}
