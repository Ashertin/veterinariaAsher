package com.example.veterinariaasher.ui.screens.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinariaasher.data.repository.UsuarioRepository
import kotlinx.coroutines.launch

class LoginViewModel(private val repo: UsuarioRepository) : ViewModel() {
    var usuario by mutableStateOf("")
        private set
    var clave by mutableStateOf("")
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var cargando by mutableStateOf(false)
        private set

    fun cambiarUsuario(valor: String) { usuario = valor; error = null }
    fun cambiarClave(valor: String) { clave = valor; error = null }

    fun iniciarSesion(onExito: () -> Unit) {
        if (cargando) return // evita doble envío
        if (usuario.isBlank() || clave.isBlank()) {
            error = "Escribe tu usuario y contraseña"
            return
        }
        cargando = true
        viewModelScope.launch {
            repo.iniciarSesion(usuario, clave)
                .onSuccess {
                    clave = ""
                    onExito()
                }
                .onFailure { error = it.message }
            cargando = false
        }
    }
}
