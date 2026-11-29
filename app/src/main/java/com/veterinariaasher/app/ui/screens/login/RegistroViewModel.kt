package com.veterinariaasher.app.ui.screens.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veterinariaasher.app.data.repository.UsuarioRepository
import kotlinx.coroutines.launch

class RegistroViewModel(private val repo: UsuarioRepository) : ViewModel() {
    var nombre by mutableStateOf("")
    var usuario by mutableStateOf("")
    var clave by mutableStateOf("")
    var confirmar by mutableStateOf("")
    /** null = dueño de mascota, true = veterinario, false = peluquero/paseador/cuidador */
    var tipoPrestador by mutableStateOf<Boolean?>(null)

    var error by mutableStateOf<String?>(null); private set
    var cargando by mutableStateOf(false); private set

    // Mensajes bajo cada campo (solo cuando ya se escribió algo)
    val errorUsuario: String?
        get() = when {
            usuario.isEmpty() -> null
            usuario.length < 3 -> "Mínimo 3 caracteres"
            !usuario.all { it.isLetterOrDigit() || it == '_' || it == '.' } -> "Solo letras, números, punto o guion bajo"
            else -> null
        }
    val errorClave: String? get() = if (clave.isNotEmpty() && clave.length < 4) "Mínimo 4 caracteres" else null
    val errorConfirmar: String? get() = if (confirmar.isNotEmpty() && confirmar != clave) "Las contraseñas no coinciden" else null

    fun registrar(onExito: (tipoPrestador: Boolean?) -> Unit) {
        if (cargando) return // evita crear la cuenta dos veces
        error = when {
            nombre.isBlank() -> "Escribe tu nombre"
            usuario.isBlank() -> "Elige un nombre de usuario"
            errorUsuario != null -> errorUsuario
            clave.isEmpty() -> "Escribe una contraseña"
            errorClave != null -> errorClave
            confirmar != clave -> "Las contraseñas no coinciden"
            else -> null
        }
        if (error != null) return

        cargando = true
        viewModelScope.launch {
            repo.registrar(nombre, usuario, clave)
                .onSuccess { onExito(tipoPrestador) }
                .onFailure { error = it.message }
            cargando = false
        }
    }
}
