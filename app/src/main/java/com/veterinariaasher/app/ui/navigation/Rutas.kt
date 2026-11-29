package com.veterinariaasher.app.ui.navigation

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
data class Pestana(val ruta: String, val emoji: String, val etiqueta: String)

/** Barra del dueño de mascotas */
val pestanasCliente = listOf(
    Pestana(Rutas.INICIO, "🏠", "Inicio"),
    Pestana(Rutas.MASCOTAS, "🐶", "Mascotas"),
    Pestana(Rutas.CITAS, "📅", "Citas"),
    Pestana(Rutas.CLIMA, "🌤️", "Clima")
)

/** Barra del dueño de Veterinaria Asher: la del cliente más el panel de supervisión */
val pestanasDueno = listOf(
    Pestana(Rutas.INICIO, "🏠", "Inicio"),
    Pestana(Rutas.CITAS, "📅", "Citas"),
    Pestana(Rutas.SUPERVISION, "🛡️", "Supervisión"),
    Pestana(Rutas.MASCOTAS, "🐶", "Mascotas"),
    Pestana(Rutas.CLIMA, "🌤️", "Clima")
)

/** Barra del veterinario o cuidador: su agenda siempre a la mano */
val pestanasPrestador = listOf(
    Pestana(Rutas.MI_NEGOCIO, "💼", "Mi agenda"),
    Pestana(Rutas.INICIO, "🏠", "Inicio"),
    Pestana(Rutas.CLIMA, "🌤️", "Clima")
)
