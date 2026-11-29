package com.veterinariaasher.app.ui.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
import com.veterinariaasher.app.R
import com.veterinariaasher.app.appContainer
import com.veterinariaasher.app.ui.components.CambiarClaveDialog
import com.veterinariaasher.app.ui.components.MenuPerfil
import com.veterinariaasher.app.ui.theme.FondoPatron
import com.veterinariaasher.app.ui.components.degradadoMarca
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.ui.graphics.Color
import com.veterinariaasher.app.ui.screens.bienvenida.BienvenidaScreen
import com.veterinariaasher.app.ui.sensor.EscucharAgitado
import com.veterinariaasher.app.ui.screens.citas.CitaFormScreen
import com.veterinariaasher.app.ui.screens.citas.CitasScreen
import com.veterinariaasher.app.ui.screens.clima.ClimaScreen
import com.veterinariaasher.app.ui.screens.emergencia.EmergenciaScreen
import com.veterinariaasher.app.ui.screens.inicio.InicioScreen
import com.veterinariaasher.app.ui.screens.inicio.ServicioDetalleScreen
import com.veterinariaasher.app.ui.screens.login.LoginScreen
import com.veterinariaasher.app.ui.screens.login.RegistroScreen
import com.veterinariaasher.app.ui.screens.mascotas.MascotaFormScreen
import com.veterinariaasher.app.ui.screens.mascotas.MascotasScreen
import com.veterinariaasher.app.data.session.Roles
import com.veterinariaasher.app.ui.screens.admin.SupervisionScreen
import com.veterinariaasher.app.ui.screens.prestador.DirectorioScreen
import com.veterinariaasher.app.ui.screens.prestador.MiNegocioScreen
import com.veterinariaasher.app.ui.screens.prestador.PerfilPrestadorScreen
import com.veterinariaasher.app.ui.screens.prestador.PrestadorFormScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VetNavHost() {
    val container = appContainer()
    val navController = rememberNavController()
    val entrada by navController.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route

    val sesionId by container.sesion.usuarioId.collectAsStateWithLifecycle()
    val temaActual by container.preferenciaTema.tema.collectAsStateWithLifecycle()
    val usuario by container.usuarioRepository.usuarioActivo.collectAsStateWithLifecycle(initialValue = null)

    // La pantalla inicial depende de si hay sesión guardada
    val inicio = remember { if (container.sesion.usuarioId.value == null) Rutas.BIENVENIDA else Rutas.INICIO }

    // Si la sesión se cierra, volvemos al login y borramos el historial de pantallas
    LaunchedEffect(sesionId) {
        if (sesionId == null && rutaActual != null && rutaActual != Rutas.LOGIN && rutaActual != Rutas.BIENVENIDA && rutaActual != Rutas.REGISTRO) {
            navController.irARaiz(Rutas.LOGIN)
        }
    }

    // Lo que eligió en la bienvenida: 0 = dueño de mascota, 1 = veterinario, 2 = otro prestador
    var tipoInicio by rememberSaveable { mutableStateOf(0) }
    val tipoPrestadorInicio: Boolean? = when (tipoInicio) { 1 -> true; 2 -> false; else -> null }

    val enLogin = rutaActual == Rutas.LOGIN || rutaActual == Rutas.REGISTRO ||
        rutaActual == Rutas.BIENVENIDA || rutaActual == null
    // El prestador tiene su propia barra con "Mi agenda"
    val esPrestador by container.modoPrestador.esPrestador.collectAsStateWithLifecycle()
    LaunchedEffect(usuario?.usuario) {
        container.modoPrestador.cargar(usuario?.usuario)
        container.preferenciaTema.cargar(usuario?.usuario)
        // Se confirma con el servidor (si no hay internet se usa lo recordado)
        if (usuario != null) container.prestadorRepository.miPerfil()
    }
    val esDueno = Roles.esDueno(usuario?.usuario)
    val pestanas = when {
        esDueno -> pestanasDueno
        esPrestador -> pestanasPrestador
        else -> pestanasCliente
    }
    // Al abrir la app, el prestador empieza en su agenda
    var abrioAgenda by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(esPrestador, rutaActual) {
        if (esPrestador && !esDueno && !abrioAgenda && rutaActual == Rutas.INICIO) {
            abrioAgenda = true
            navController.irAPestana(Rutas.MI_NEGOCIO)
        }
        if (!esPrestador) abrioAgenda = false
    }
    val enPestana = pestanas.any { it.ruta == rutaActual }
    var mostrarCambiarClave by rememberSaveable { mutableStateOf(false) }
    if (mostrarCambiarClave && sesionId != null) CambiarClaveDialog(onCerrar = { mostrarCambiarClave = false })

    // Sensor: agitar el teléfono abre la pantalla de emergencia (solo con sesión iniciada)
    val abrirEmergencia = {
        if (navController.currentDestination?.route != Rutas.EMERGENCIA) {
            navController.navigate(Rutas.EMERGENCIA) { launchSingleTop = true }
        }
    }
    val tieneAcelerometro = EscucharAgitado(
        habilitado = !enLogin && rutaActual != Rutas.EMERGENCIA,
        onAgitado = abrirEmergencia
    )

    FondoPatron {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            if (!enLogin) {
                val titulo = tituloDe(rutaActual)
                Box(Modifier.background(degradadoMarca())) {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (titulo == null) {
                                    Image(
                                        painter = painterResource(R.drawable.logo_perro),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(36.dp).clip(CircleShape)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                }
                                Text(titulo ?: "Veterinaria Asher", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                            }
                        },
                        navigationIcon = {
                            if (!enPestana) {
                                IconButton(onClick = { navController.navigateUp() }) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = Color.White)
                                }
                            }
                        },
                        actions = {
                            usuario?.let { u ->
                                MenuPerfil(
                                    nombre = u.nombre,
                                    usuario = u.usuario,
                                    rol = when { esDueno -> "Dueño"; esPrestador -> "Prestador"; else -> "Usuario" },
                                    temaActual = temaActual,
                                    onTema = container.preferenciaTema::elegir,
                                    onCambiarClave = { mostrarCambiarClave = true },
                                    onCerrarSesion = { container.usuarioRepository.cerrarSesion() }
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = Color.White
                        )
                    )
                }
            }
        },
        bottomBar = {
            if (enPestana) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f), tonalElevation = 0.dp) {
                    pestanas.forEach { p ->
                        val elegida = rutaActual == p.ruta
                        NavigationBarItem(
                            selected = elegida,
                            onClick = { navController.irAPestana(p.ruta) },
                            // Ícono con su propio color: brillante si está elegida, más tenue si no
                            icon = {
                                Icon(
                                    p.icono, contentDescription = p.etiqueta,
                                    tint = if (elegida) p.color else p.color.copy(alpha = 0.7f)
                                )
                            },
                            label = {
                                Text(
                                    p.etiqueta, fontWeight = if (elegida) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (elegida) p.color else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(indicatorColor = p.color.copy(alpha = 0.18f))
                        )
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = inicio,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Rutas.BIENVENIDA) {
                BienvenidaScreen(tema = temaActual, onTema = container.preferenciaTema::elegir, onComenzar = { tipo ->
                    tipoInicio = when (tipo) { true -> 1; false -> 2; null -> 0 }
                    navController.navigate(Rutas.LOGIN)
                })
            }
            composable(Rutas.LOGIN) {
                LoginScreen(
                    tipoPrestador = tipoPrestadorInicio,
                    onLoginExitoso = {
                        navController.irARaiz(Rutas.INICIO)
                        // Veterinarios y prestadores entran directo a su panel
                        if (tipoPrestadorInicio != null) navController.irAPestana(Rutas.MI_NEGOCIO)
                    },
                    onRegistrarse = { navController.navigate(Rutas.REGISTRO) { launchSingleTop = true } },
                    onVolver = {
                        // Tras cerrar sesión el login queda solo en el historial: se abre la bienvenida
                        if (navController.previousBackStackEntry != null) navController.navigateUp()
                        else navController.irARaiz(Rutas.BIENVENIDA)
                    }
                )
            }
            composable(Rutas.REGISTRO) {
                RegistroScreen(
                    tipoInicial = tipoPrestadorInicio,
                    onRegistrado = { esPrestador ->
                        navController.irARaiz(Rutas.INICIO)
                        // Quien se registró como prestador sigue directo a completar su perfil
                        if (esPrestador != null) navController.navigate(Rutas.prestadorForm(esPrestador))
                    },
                    onIrALogin = { navController.popBackStack() }
                )
            }
            composable(Rutas.INICIO) {
                InicioScreen(
                    nombreUsuario = usuario?.nombre ?: "",
                    tieneAcelerometro = tieneAcelerometro,
                    onEmergencia = abrirEmergencia,
                    esPrestador = esPrestador,
                    onMiNegocio = { navController.irAPestana(Rutas.MI_NEGOCIO) },
                    onProfesionales = { navController.navigate(Rutas.DIRECTORIO) },
                    onAgendarCita = { navController.navigate(Rutas.citaNueva()) },
                    onVerServicio = { navController.navigate(Rutas.servicio(it)) }
                )
            }
            composable(
                Rutas.SERVICIO,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { backStack ->
                ServicioDetalleScreen(
                    servicioId = backStack.arguments?.getInt("id") ?: 0,
                    onAgendar = { navController.navigate(Rutas.citaNueva(it)) }
                )
            }
            composable(Rutas.MASCOTAS) {
                MascotasScreen(
                    onNueva = { navController.navigate(Rutas.mascota()) },
                    onAbrir = { navController.navigate(Rutas.mascota(it)) }
                )
            }
            composable(
                Rutas.MASCOTA_FORM,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { backStack ->
                MascotaFormScreen(
                    mascotaId = backStack.arguments?.getInt("id") ?: 0,
                    onListo = { navController.popBackStack() }
                )
            }
            composable(Rutas.SUPERVISION) {
                // Solo el dueño puede abrir el panel (los repositorios también lo exigen)
                if (esDueno) SupervisionScreen(onVerPerfil = { navController.navigate(Rutas.perfilPrestador(it)) })
            }
            composable(Rutas.DIRECTORIO) {
                DirectorioScreen(onAbrir = { navController.navigate(Rutas.perfilPrestador(it)) })
            }
            composable(
                Rutas.PERFIL_PRESTADOR,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { backStack ->
                val id = backStack.arguments?.getString("id").orEmpty()
                PerfilPrestadorScreen(
                    prestadorId = id,
                    onAgendar = { servicio -> navController.navigate(Rutas.citaNueva(servicio, id)) }
                )
            }
            composable(Rutas.MI_NEGOCIO) {
                MiNegocioScreen(
                    onRegistrar = { navController.navigate(Rutas.prestadorForm(it)) },
                    onEditar = { navController.navigate(Rutas.prestadorForm()) }
                )
            }
            composable(
                Rutas.PRESTADOR_FORM,
                arguments = listOf(navArgument("tipo") { type = NavType.StringType; nullable = true; defaultValue = null })
            ) { backStack ->
                val tipo = backStack.arguments?.getString("tipo")
                PrestadorFormScreen(
                    veterinarioInicial = when (tipo) { "vet" -> true; "cuidador" -> false; else -> null },
                    onListo = {
                        // Vuelve a Mi negocio (o lo abre si venía del registro de cuenta)
                        if (!navController.popBackStack(Rutas.MI_NEGOCIO, inclusive = false)) {
                            navController.irAPestana(Rutas.MI_NEGOCIO)
                        }
                    }
                )
            }
            composable(Rutas.EMERGENCIA) {
                EmergenciaScreen()
            }
            composable(Rutas.CLIMA) {
                ClimaScreen(onAgendar = { navController.navigate(Rutas.citaNueva(it)) })
            }
            composable(Rutas.CITAS) {
                CitasScreen(
                    onVerPerfil = { navController.navigate(Rutas.perfilPrestador(it)) },
                    onNueva = { navController.navigate(Rutas.citaNueva()) },
                    onEditar = { navController.navigate(Rutas.citaEditar(it)) }
                )
            }
            composable(
                Rutas.CITA_NUEVA,
                arguments = listOf(
                    navArgument("servicio") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("prestador") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { backStack ->
                CitaFormScreen(
                    citaId = null,
                    servicioInicial = backStack.arguments?.getString("servicio"),
                    prestadorInicial = backStack.arguments?.getString("prestador"),
                    onVerPerfil = { navController.navigate(Rutas.perfilPrestador(it)) },
                    onListo = { navController.volverACitas() },
                    onRegistrarMascota = { navController.navigate(Rutas.mascota()) }
                )
            }
            composable(
                Rutas.CITA_EDITAR,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { backStack ->
                CitaFormScreen(
                    citaId = backStack.arguments?.getString("id"),
                    servicioInicial = null,
                    onVerPerfil = { navController.navigate(Rutas.perfilPrestador(it)) },
                    onListo = { navController.popBackStack() },
                    onRegistrarMascota = { navController.navigate(Rutas.mascota()) }
                )
            }
        }
    }
    }
}

/** Navega a una ruta raíz borrando todo el historial (login / cierre de sesión). */
private fun NavHostController.irARaiz(ruta: String) {
    navigate(ruta) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

/** Cambia de pestaña sin acumular pantallas repetidas. */
private fun NavHostController.irAPestana(ruta: String) {
    navigate(ruta) {
        popUpTo(Rutas.INICIO) { saveState = true } // Inicio siempre es la raíz tras el login
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * Cierra el formulario de cita y muestra la lista de citas (que se recarga al entrar).
 * Si se llegó desde la pestaña Citas se regresa a ella; si se llegó desde Inicio o
 * desde un servicio, se abre Citas encima de Inicio. No se restaura estado guardado
 * para no volver a mostrar el formulario.
 */
private fun NavHostController.volverACitas() {
    if (!popBackStack(Rutas.CITAS, inclusive = false)) {
        navigate(Rutas.CITAS) {
            popUpTo(Rutas.INICIO)
            launchSingleTop = true
        }
    }
}
