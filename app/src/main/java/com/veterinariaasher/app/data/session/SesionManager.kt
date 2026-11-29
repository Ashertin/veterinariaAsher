package com.veterinariaasher.app.data.session

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Guarda el id del usuario activo en SharedPreferences para que la sesión
 * se mantenga al cerrar y reabrir la app.
 */
/** Sesión del usuario activo (interfaz para poder probar los repositorios sin Android). */
interface Sesion {
    val usuarioId: StateFlow<Int?>
    fun iniciar(id: Int)
    fun cerrar()
}

class SesionManager(context: Context) : Sesion {
    private val prefs = context.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    private val _usuarioId = MutableStateFlow(prefs.getInt(CLAVE_ID, SIN_SESION).takeIf { it != SIN_SESION })
    override val usuarioId: StateFlow<Int?> = _usuarioId.asStateFlow()

    override fun iniciar(id: Int) {
        prefs.edit { putInt(CLAVE_ID, id) }
        _usuarioId.value = id
    }

    override fun cerrar() {
        prefs.edit { remove(CLAVE_ID) }
        _usuarioId.value = null
    }

    private companion object {
        const val CLAVE_ID = "usuario_id"
        const val SIN_SESION = -1
    }
}
