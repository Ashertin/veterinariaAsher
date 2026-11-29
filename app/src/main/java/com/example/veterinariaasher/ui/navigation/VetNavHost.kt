package com.example.veterinariaasher.ui.navigation

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.veterinariaasher.ui.screens.inicio.InicioScreen
import com.example.veterinariaasher.ui.screens.inicio.ServicioDetalleScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VetNavHost() {
    val navController = rememberNavController()
    val entrada by navController.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route
    val puedeVolver = rutaActual != null && rutaActual != Rutas.INICIO

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🐾", fontSize = 20.sp)
                        Spacer(Modifier.width(8.dp))
                        Text("VetCare - Pereira", fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    if (puedeVolver) {
                        TextButton(onClick = { navController.navigateUp() }) {
                            Text("←", fontSize = 22.sp, color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Rutas.INICIO,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Rutas.INICIO) {
                InicioScreen(
                    nombreUsuario = "bienvenido",
                    onAgendarCita = { },
                    onVerServicio = { navController.navigate(Rutas.servicio(it)) }
                )
            }
            composable(
                Rutas.SERVICIO,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { backStack ->
                ServicioDetalleScreen(
                    servicioId = backStack.arguments?.getInt("id") ?: 0,
                    onAgendar = { }
                )
            }
        }
    }
}
