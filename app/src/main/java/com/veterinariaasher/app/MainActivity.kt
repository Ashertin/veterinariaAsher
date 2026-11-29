package com.veterinariaasher.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.veterinariaasher.app.ui.navigation.VetNavHost
import com.veterinariaasher.app.ui.theme.VeterinariaAsherTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VeterinariaAsherTheme {
                VetNavHost()
            }
        }
    }
}
