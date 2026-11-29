package com.veterinariaasher.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

// Rutas de navegación de la app
object Rutas {
    const val BIENVENIDA = "bienvenida"
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val INICIO = "inicio"
    const val SERVICIO = "servicio/{id}"
    const val MASCOTAS = "mascotas"
    const val MASCOTA_FORM = "mascota/{id}"
    const val CITAS = "citas"
    const val CITA_NUEVA = "cita/nueva?servicio={servicio}&prestador={prestador}"
    const val CITA_EDITAR = "cita/editar/{id}"
    const val CLIMA = "clima"
    const val EMERGENCIA = "emergencia"
    const val MI_NEGOCIO = "mi_negocio"
    const val DIRECTORIO = "profesionales"
    const val SUPERVISION = "supervision"
    const val PERFIL_PRESTADOR = "perfil/{id}"
    fun perfilPrestador(id: String) = "perfil/${android.net.Uri.encode(id)}"
    /** tipo: "vet", "cuidador" o vacío (perfil existente) */
    const val PRESTADOR_FORM = "prestador?tipo={tipo}"

    fun servicio(id: Int) = "servicio/$id"
    /** id = 0 crea una mascota nueva */
    fun mascota(id: Int = 0) = "mascota/$id"
    fun citaNueva(servicio: String? = null, prestador: String? = null): String {
        val params = listOfNotNull(
            servicio?.let { "servicio=${android.net.Uri.encode(it)}" },
            prestador?.let { "prestador=${android.net.Uri.encode(it)}" }
        )
        return if (params.isEmpty()) "cita/nueva" else "cita/nueva?" + params.joinToString("&")
    }
    fun citaEditar(id: String) = "cita/editar/$id"
    fun prestadorForm(veterinario: Boolean? = null) = when (veterinario) {
        true -> "prestador?tipo=vet"
        false -> "prestador?tipo=cuidador"
        null -> "prestador"
    }
}

/** Pestañas de la barra inferior */
data class Pestana(val ruta: String, val icono: ImageVector, val etiqueta: String) {
    /** Cada pestaña tiene su propio color (casita naranja, calendario rojo, sol amarillo...). */
    val color: Color get() = when (ruta) {
        Rutas.INICIO -> Color(0xFFFFA552)       // naranja
        Rutas.CITAS -> Color(0xFFFF6B6B)        // rojo coral
        Rutas.SUPERVISION -> Color(0xFFB58BFF)  // violeta
        Rutas.MASCOTAS -> Color(0xFFD9A066)     // café claro
        Rutas.CLIMA -> Color(0xFFFFD54F)        // amarillo sol
        Rutas.MI_NEGOCIO -> Color(0xFF4DD0E1)   // turquesa
        else -> Color.White
    }
}

/** Barra del dueño de mascotas */
val pestanasCliente = listOf(
    Pestana(Rutas.INICIO, Icons.Rounded.Home, "Inicio"),
    Pestana(Rutas.MASCOTAS, Icons.Rounded.Pets, "Mascotas"),
    Pestana(Rutas.CITAS, Icons.Rounded.CalendarMonth, "Citas"),
    Pestana(Rutas.CLIMA, Icons.Rounded.WbSunny, "Clima")
)

/** Barra del dueño de Veterinaria Asher: la del cliente más el panel de supervisión */
val pestanasDueno = listOf(
    Pestana(Rutas.INICIO, Icons.Rounded.Home, "Inicio"),
    Pestana(Rutas.CITAS, Icons.Rounded.CalendarMonth, "Citas"),
    Pestana(Rutas.SUPERVISION, Icons.Rounded.AdminPanelSettings, "Supervisión"),
    Pestana(Rutas.MASCOTAS, Icons.Rounded.Pets, "Mascotas"),
    Pestana(Rutas.CLIMA, Icons.Rounded.WbSunny, "Clima")
)

/** Barra del veterinario o cuidador: su agenda siempre a la mano */
val pestanasPrestador = listOf(
    Pestana(Rutas.MI_NEGOCIO, Icons.Rounded.WorkOutline, "Mi agenda"),
    Pestana(Rutas.INICIO, Icons.Rounded.Home, "Inicio"),
    Pestana(Rutas.CLIMA, Icons.Rounded.WbSunny, "Clima")
)

/** Título de la barra superior según la pantalla (null = la marca con el logo). */
fun tituloDe(ruta: String?): String? = when {
    ruta == null || ruta == Rutas.INICIO -> null
    ruta == Rutas.MASCOTAS -> "Mis mascotas"
    ruta == Rutas.MASCOTA_FORM -> "Mascota"
    ruta == Rutas.CITAS -> "Mis citas"
    ruta.startsWith("cita/nueva") -> "Agendar cita"
    ruta == Rutas.CITA_EDITAR -> "Editar cita"
    ruta == Rutas.CLIMA -> "Clima y cuidados"
    ruta == Rutas.EMERGENCIA -> "Emergencia"
    ruta == Rutas.SERVICIO -> "Servicio"
    ruta == Rutas.MI_NEGOCIO -> "Mi agenda"
    ruta.startsWith("prestador") -> "Mi perfil de prestador"
    ruta == Rutas.DIRECTORIO -> "Profesionales"
    ruta == Rutas.PERFIL_PRESTADOR -> "Perfil profesional"
    ruta == Rutas.SUPERVISION -> "Supervisión"
    else -> null
}
