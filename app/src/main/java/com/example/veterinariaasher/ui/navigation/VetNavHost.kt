package com.example.veterinariaasher.ui.navigation

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.veterinariaasher.appContainer
import com.example.veterinariaasher.ui.screens.inicio.InicioScreen
import com.example.veterinariaasher.ui.screens.inicio.ServicioDetalleScreen
import com.example.veterinariaasher.ui.screens.login.LoginScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VetNavHost() {
    val container = appContainer()
    val navController = rememberNavController()
    val entrada by navController.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route

    val sesionId by container.sesion.usuarioId.collectAsStateWithLifecycle()
    val usuario by container.usuarioRepository.usuarioActivo.collectAsStateWithLifecycle(initialValue = null)

    // La pantalla inicial depende de si hay sesión guardada
    val inicio = remember { if (container.sesion.usuarioId.value == null) Rutas.LOGIN else Rutas.INICIO }

    // Si la sesión se cierra, volvemos al login y borramos el historial de pantallas
    LaunchedEffect(sesionId) {
        if (sesionId == null && rutaActual != null && rutaActual != Rutas.LOGIN) {
            navController.irA(Rutas.LOGIN)
        }
    }

    val enLogin = rutaActual == Rutas.LOGIN || rutaActual == null
    val puedeVolver = !enLogin && rutaActual != Rutas.INICIO

    Scaffold(
        topBar = {
            if (!enLogin) {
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
                    actions = {
                        TextButton(onClick = { container.usuarioRepository.cerrarSesion() }) {
                            Text("Salir", color = MaterialTheme.colorScheme.onPrimary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = inicio,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Rutas.LOGIN) {
                LoginScreen(onLoginExitoso = { navController.irA(Rutas.INICIO) })
            }
            composable(Rutas.INICIO) {
                InicioScreen(
                    nombreUsuario = usuario?.nombre ?: "",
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

/** Navega a una ruta raíz borrando todo el historial (login / cierre de sesión). */
private fun NavHostController.irA(ruta: String) {
    navigate(ruta) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
