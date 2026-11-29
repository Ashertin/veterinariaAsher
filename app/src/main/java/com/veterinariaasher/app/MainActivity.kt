package com.veterinariaasher.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veterinariaasher.app.ui.navigation.VetNavHost
import com.veterinariaasher.app.ui.screens.bienvenida.PresentacionScreen
import com.veterinariaasher.app.ui.theme.VeterinariaAsherTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Splash del sistema (logo sobre azul marino) mientras la app arranca
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // El tema (Azul, Rosa o Negro) lo elige cada usuario
            val tema by (application as VetApp).container.preferenciaTema.tema.collectAsStateWithLifecycle()
            VeterinariaAsherTheme(tema = tema) {
                // La presentación animada sale solo al abrir la app (no al rotar ni al volver)
                var mostrarPresentacion by rememberSaveable { mutableStateOf(savedInstanceState == null) }
                Crossfade(targetState = mostrarPresentacion, animationSpec = tween(500), label = "presentacion") { presentando ->
                    if (presentando) PresentacionScreen(onTerminar = { mostrarPresentacion = false })
                    else VetNavHost()
                }
            }
        }
    }
}
