package com.veterinariaasher.app.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.veterinariaasher.app.appContainer
import com.veterinariaasher.app.ui.components.EtiquetaEstado
import com.veterinariaasher.app.data.model.CatalogoServicios
import com.veterinariaasher.app.data.remote.CitaDto
import com.veterinariaasher.app.data.remote.PrestadorDto
import com.veterinariaasher.app.data.remote.prestadorReal
import com.veterinariaasher.app.data.repository.CitaRepository
import com.veterinariaasher.app.ui.components.ContactoPrestador
import com.veterinariaasher.app.ui.components.EstadoCargando
import com.veterinariaasher.app.ui.components.EstadoError

/** Panel del dueño: todas las citas, verificación de prestadores y usuarios. */
@Composable
fun SupervisionScreen(onVerPerfil: (String) -> Unit) {
    val container = appContainer()
    val vm: SupervisionViewModel = viewModel(factory = viewModelFactory {
        initializer { SupervisionViewModel(container.citaRepository, container.prestadorRepository, container.usuarioRepository) }
    })
    val snackbar = remember { SnackbarHostState() }
    var seccion by rememberSaveable { mutableIntStateOf(0) } // 0 citas, 1 prestadores, 2 usuarios
    var filtroCitas by rememberSaveable { mutableIntStateOf(0) } // 0 todas, 1 mías, 2 otros prestadores
    val locales by vm.usuariosLocales.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { vm.cargar() }
    LaunchedEffect(vm.mensaje) { vm.mensaje?.let { snackbar.showSnackbar(it); vm.mensajeMostrado() } }

    Scaffold(containerColor = androidx.compose.ui.graphics.Color.Transparent, contentWindowInsets = WindowInsets(0), snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (val e = vm.estado) {
                EstadoSupervision.Cargando -> EstadoCargando("Cargando la supervisión...")
                is EstadoSupervision.Error -> EstadoError(e.mensaje, onReintentar = vm::cargar)
                is EstadoSupervision.Listo -> {
                    val d = e.datos
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("🛡️ Supervisión", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("Panel del dueño de Veterinaria Asher", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                TextButton(onClick = vm::cargar) { Text("↻ Actualizar") }
                            }
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Indicador("📅", d.citas.size.toString(), "citas", Modifier.weight(1f))
                                Indicador("🕒", d.citasHoy.toString(), "hoy", Modifier.weight(1f))
                                Indicador("⏳", d.pendientes.toString(), "por verificar", Modifier.weight(1f),
                                    alerta = d.pendientes > 0)
                            }
                        }
                        item {
                            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                                listOf("Citas", "Prestadores", "Usuarios").forEachIndexed { i, t ->
                                    SegmentedButton(
                                        selected = seccion == i, onClick = { seccion = i },
                                        shape = SegmentedButtonDefaults.itemShape(i, 3)
                                    ) { Text(if (i == 1 && d.pendientes > 0) "$t (${d.pendientes})" else t) }
                                }
                            }
                        }
                        when (seccion) {
                            0 -> seccionCitas(d, filtroCitas, { filtroCitas = it }, vm)
                            1 -> seccionPrestadores(d, vm, onVerPerfil)
                            else -> seccionUsuarios(d, locales.map { it.usuario to it.nombre })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Indicador(emoji: String, valor: String, texto: String, modifier: Modifier, alerta: Boolean = false) {
    Card(
        modifier, shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (alerta) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(Modifier.padding(12.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$emoji $valor", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Text(texto, fontSize = 12.sp)
        }
    }
}

private fun LazyListScope.seccionCitas(
    d: DatosSupervision, filtro: Int, onFiltro: (Int) -> Unit, vm: SupervisionViewModel
) {
    item {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Todas (${d.citas.size})", "Mías (${d.mias})", "Otros (${d.citas.size - d.mias})").forEachIndexed { i, t ->
                FilterChip(selected = filtro == i, onClick = { onFiltro(i) }, label = { Text(t) })
            }
        }
    }
    val lista = d.citas.filter {
        when (filtro) {
            1 -> it.prestadorReal == PrestadorDto.CLINICA_ID
            2 -> it.prestadorReal != PrestadorDto.CLINICA_ID
            else -> true
        }
    }
    if (lista.isEmpty()) item { Text("No hay citas en esta vista.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
    items(lista, key = { "c" + (it.id ?: it.hashCode()) }) { c -> TarjetaCitaDueno(c, d, vm) }
}

@Composable
private fun TarjetaCitaDueno(c: CitaDto, d: DatosSupervision, vm: SupervisionViewModel) {
    val mia = c.prestadorReal == PrestadorDto.CLINICA_ID
    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(CatalogoServicios.porNombre(c.servicio)?.emoji ?: "📅", fontSize = 26.sp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(c.servicio, fontWeight = FontWeight.Bold)
                    Text("📆 ${c.fecha}  🕒 ${c.hora}", fontSize = 13.sp)
                }
                EtiquetaEstado(c.estado)
            }
            Spacer(Modifier.height(4.dp))
            Text("👤 Agendó: ${c.usuario}  ·  🐾 ${c.mascota}", fontSize = 13.sp)
            Text(
                "🏥 Atiende: ${d.nombrePrestador(c)}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                color = if (mia) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
            )
            if (c.notas.isNotBlank()) Text("📝 ${c.notas}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            // Solo las citas de la Veterinaria Asher las gestiona el dueño
            if (mia && c.estado != CitaRepository.ESTADO_ATENDIDA) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    if (vm.ocupado == c.id) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    else {
                        if (c.estado == CitaRepository.ESTADO_PENDIENTE) {
                            TextButton(onClick = { vm.cambiarEstadoCita(c, CitaRepository.ESTADO_CONFIRMADA) }) { Text("Confirmar") }
                        }
                        TextButton(onClick = { vm.cambiarEstadoCita(c, CitaRepository.ESTADO_ATENDIDA) }) { Text("Atendida") }
                        TextButton(
                            onClick = { vm.cambiarEstadoCita(c, CitaRepository.ESTADO_CANCELADA) },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) { Text("Cancelar") }
                    }
                }
            }
        }
    }
}

private fun LazyListScope.seccionPrestadores(d: DatosSupervision, vm: SupervisionViewModel, onVerPerfil: (String) -> Unit) {
    if (d.prestadores.isEmpty()) item {
        Text("Todavía no hay veterinarios ni cuidadores registrados.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    items(d.prestadores, key = { "p" + it.id }) { p -> TarjetaPrestadorDueno(p, vm, onVerPerfil) }
}

@Composable
private fun TarjetaPrestadorDueno(p: PrestadorDto, vm: SupervisionViewModel, onVerPerfil: (String) -> Unit) {
    val (estadoTxt, color) = when (p.estado) {
        PrestadorDto.ESTADO_PENDIENTE -> "⏳ Pendiente de verificación" to Color(0xFFB26A00)
        PrestadorDto.ESTADO_VERIFICADO -> "✅ Verificado" to Color(0xFF2E7D32)
        PrestadorDto.ESTADO_RECHAZADO -> (if (p.esVeterinario) "❌ Rechazado" else "⛔ Suspendido") to Color(0xFFC62828)
        else -> "✅ Activo" to Color(0xFF2E7D32)
    }
    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (p.esVeterinario) "🩺" else "🐾", fontSize = 26.sp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(p.nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Usuario: ${p.usuario} · ${if (p.esVeterinario) "Veterinario" else "Cuidador"}", fontSize = 12.sp)
                }
            }
            Box(Modifier.clip(RoundedCornerShape(8.dp)).background(color.copy(alpha = 0.15f)).padding(horizontal = 8.dp, vertical = 3.dp)) {
                Text(estadoTxt, color = color, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            // Datos para verificar (el dueño sí ve la cédula; los clientes no)
            if (p.esVeterinario) {
                Text("🎓 ${p.tituloProfesional.ifBlank { "Título sin indicar" }}", fontSize = 13.sp)
                Text("🏛️ ${p.universidad.ifBlank { "Universidad sin indicar" }}", fontSize = 13.sp)
                Text("🪪 Tarjeta profesional: ${p.tarjetaProfesional.ifBlank { "—" }}  ·  Foto del título: ${if (p.tituloCargado) "adjunta" else "no"}", fontSize = 13.sp)
            } else {
                Text("🪪 Cédula: ${p.cedula.ifBlank { "—" }}", fontSize = 13.sp)
            }
            Text("📍 ${listOf(p.direccion, p.barrio).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "Sin dirección" }}" +
                if (p.aDomicilio) " · A domicilio" else "", fontSize = 13.sp)
            Text("Servicios: " + p.servicios.joinToString(), fontSize = 13.sp)
            ContactoPrestador(p, mensaje = "Hola ${p.nombre}, te escribe la Veterinaria Asher sobre tu perfil en la app.")

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { p.id?.let(onVerPerfil) }) { Text("Ver perfil") }
                if (vm.ocupado == p.id) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else if (p.esVeterinario) {
                    if (p.estado != PrestadorDto.ESTADO_VERIFICADO) {
                        Button(onClick = { vm.cambiarEstadoPrestador(p, PrestadorDto.ESTADO_VERIFICADO) }) { Text("✅ Verificar") }
                    }
                    if (p.estado != PrestadorDto.ESTADO_RECHAZADO) {
                        TextButton(
                            onClick = { vm.cambiarEstadoPrestador(p, PrestadorDto.ESTADO_RECHAZADO) },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) { Text("Rechazar") }
                    }
                } else {
                    if (p.estado == PrestadorDto.ESTADO_RECHAZADO) {
                        Button(onClick = { vm.cambiarEstadoPrestador(p, PrestadorDto.ESTADO_ACTIVO) }) { Text("Reactivar") }
                    } else {
                        TextButton(
                            onClick = { vm.cambiarEstadoPrestador(p, PrestadorDto.ESTADO_RECHAZADO) },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) { Text("Suspender") }
                    }
                }
            }
        }
    }
}

private fun LazyListScope.seccionUsuarios(d: DatosSupervision, locales: List<Pair<String, String>>) {
    item { Text("Clientes que han agendado", fontWeight = FontWeight.Bold, fontSize = 17.sp) }
    if (d.clientes.isEmpty()) item { Text("Nadie ha agendado todavía.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
    items(d.clientes, key = { "u" + it.first }) { (usuario, n) ->
        val rol = d.rol(usuario)
        OutlinedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(rol.emoji, fontSize = 22.sp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(usuario, fontWeight = FontWeight.SemiBold)
                    EtiquetaRol(rol)
                }
                Text(if (n == 1) "1 cita" else "$n citas")
            }
        }
    }
    item {
        Spacer(Modifier.height(8.dp))
        Text("Cuentas registradas en este teléfono", fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text("Las cuentas se guardan en cada teléfono (Room); las citas y los prestadores están en el servidor.",
            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    items(locales, key = { "l" + it.first }) { (usuario, nombre) ->
        val rol = d.rol(usuario)
        OutlinedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(rol.emoji, fontSize = 22.sp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(nombre, fontWeight = FontWeight.SemiBold)
                    Text("@$usuario", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                EtiquetaRol(rol)
            }
        }
    }
}

/** Etiqueta de color con el tipo de cuenta. */
@Composable
private fun EtiquetaRol(rol: RolCuenta) {
    Box(Modifier.clip(RoundedCornerShape(8.dp)).background(rol.color.copy(alpha = 0.15f)).padding(horizontal = 8.dp, vertical = 3.dp)) {
        Text(rol.texto, color = rol.color, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}
