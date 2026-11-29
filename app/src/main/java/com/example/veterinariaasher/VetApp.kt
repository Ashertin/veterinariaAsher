package com.example.veterinariaasher

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class VetApp : Application() {
    lateinit var container: AppContainer
        private set

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // Garantiza que los usuarios de prueba existan desde el primer arranque
        scope.launch { container.usuarioRepository.asegurarUsuariosDePrueba() }
    }
}

/** Acceso al contenedor desde cualquier Composable. */
@Composable
fun appContainer(): AppContainer = (LocalContext.current.applicationContext as VetApp).container
