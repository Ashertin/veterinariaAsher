package com.veterinariaasher.app.data.local

import android.content.Context
import androidx.core.content.edit

/**
 * Ruta de la foto del título profesional de cada veterinario.
 * La foto se queda en su teléfono (es un documento personal); al servidor solo va
 * "tituloCargado" y el número de tarjeta profesional, que es lo que se verifica.
 */
class TituloLocal(context: Context) {
    private val prefs = context.getSharedPreferences("titulos", Context.MODE_PRIVATE)

    fun ruta(usuario: String): String? = prefs.getString(usuario, null)

    fun guardar(usuario: String, ruta: String?) = prefs.edit {
        if (ruta == null) remove(usuario) else putString(usuario, ruta)
    }
}
