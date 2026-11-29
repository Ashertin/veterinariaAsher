package com.veterinariaasher.app.data.session

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Recuerda si el usuario activo tiene perfil de veterinario o cuidador, para mostrarle su propia
 * navegación (Mi agenda) incluso sin internet. Se confirma con el servidor al iniciar sesión.
 */
class ModoPrestador(context: Context) {
    private val prefs = context.getSharedPreferences("modo_prestador", Context.MODE_PRIVATE)
    private var usuarioActual: String? = null

    private val _esPrestador = MutableStateFlow(false)
    val esPrestador: StateFlow<Boolean> = _esPrestador.asStateFlow()

    /** Se llama cuando cambia el usuario de la sesión. */
    fun cargar(usuario: String?) {
        usuarioActual = usuario
        _esPrestador.value = usuario != null && prefs.getBoolean(usuario, false)
    }

    /** Se llama al publicar, eliminar o consultar el perfil de prestador. */
    fun guardar(usuario: String, es: Boolean) {
        prefs.edit { putBoolean(usuario, es) }
        if (usuario == usuarioActual) _esPrestador.value = es
    }
}
