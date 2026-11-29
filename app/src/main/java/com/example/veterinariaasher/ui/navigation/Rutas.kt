package com.example.veterinariaasher.ui.navigation

// Rutas de navegación de la app
object Rutas {
    const val LOGIN = "login"
    const val INICIO = "inicio"
    const val SERVICIO = "servicio/{id}"
    fun servicio(id: Int) = "servicio/$id"
}
