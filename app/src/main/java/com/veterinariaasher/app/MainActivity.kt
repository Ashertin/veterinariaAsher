package com.veterinariaasher.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.veterinariaasher.app.ui.navigation.VetNavHost
import com.veterinariaasher.app.ui.theme.VeterinariaAsherTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // El tema (Azul o Rosa) lo elige cada usuario
            val tema by (application as VetApp).container.preferenciaTema.tema.collectAsStateWithLifecycle()
            VeterinariaAsherTheme(tema = tema) {
                VetNavHost()
            }
        }
    }
}
