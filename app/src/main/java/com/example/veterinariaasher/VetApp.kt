package com.example.veterinariaasher

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

class VetApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

/** Acceso al contenedor desde cualquier Composable. */
@Composable
fun appContainer(): AppContainer = (LocalContext.current.applicationContext as VetApp).container
