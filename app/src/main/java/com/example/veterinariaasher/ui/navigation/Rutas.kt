package com.example.veterinariaasher.ui.navigation

// Rutas de navegación de la app
object Rutas {
    const val LOGIN = "login"
    const val INICIO = "inicio"
    const val SERVICIO = "servicio/{id}"
    const val MASCOTAS = "mascotas"
    const val MASCOTA_FORM = "mascota/{id}"

    fun servicio(id: Int) = "servicio/$id"
    /** id = 0 crea una mascota nueva */
    fun mascota(id: Int = 0) = "mascota/$id"
}

/** Pestañas de la barra inferior */
data class Pestana(val ruta: String, val emoji: String, val etiqueta: String)

val pestanas = listOf(
    Pestana(Rutas.INICIO, "🏠", "Inicio"),
    Pestana(Rutas.MASCOTAS, "🐶", "Mascotas")
)
