package com.veterinariaasher.app.data.session

import android.content.Context
import androidx.core.content.edit
import com.veterinariaasher.app.ui.theme.TemaApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Tema de color (Azul o Rosa) elegido por cada cuenta. Sin sesión se usa el último elegido
 * en el teléfono, así la bienvenida y el login ya salen con el color que se prefiere.
 */
class PreferenciaTema(context: Context) {
    private val prefs = context.getSharedPreferences("tema", Context.MODE_PRIVATE)
    private var usuario: String? = null

    private val _tema = MutableStateFlow(TemaApp.desde(prefs.getString(ULTIMO, null)))
    val tema: StateFlow<TemaApp> = _tema.asStateFlow()

    /** Al cambiar de usuario se aplica su tema (o el último usado si nunca eligió). */
    fun cargar(usuario: String?) {
        this.usuario = usuario
        val propio = usuario?.let { prefs.getString(clave(it), null) }
        _tema.value = TemaApp.desde(propio ?: prefs.getString(ULTIMO, null))
    }

    fun elegir(tema: TemaApp) {
        prefs.edit {
            putString(ULTIMO, tema.name)
            usuario?.let { putString(clave(it), tema.name) }
        }
        _tema.value = tema
    }

    private fun clave(usuario: String) = "tema_$usuario"

    private companion object {
        const val ULTIMO = "ultimo"
    }
}
