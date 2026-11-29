package com.example.veterinariaasher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.veterinariaasher.ui.navigation.VetNavHost
import com.example.veterinariaasher.ui.theme.VeterinariaAsherTheme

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
