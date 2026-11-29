package com.veterinariaasher.app.ui.screens.prestador

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.veterinariaasher.app.appContainer
import com.veterinariaasher.app.ui.components.EtiquetaEstado
import com.veterinariaasher.app.data.model.CatalogoServicios
import com.veterinariaasher.app.data.remote.CitaDto
import com.veterinariaasher.app.data.remote.PrestadorDto
import com.veterinariaasher.app.data.repository.CitaRepository
import com.veterinariaasher.app.ui.components.BotonesRedes
import com.veterinariaasher.app.ui.components.EstadoCargando
import com.veterinariaasher.app.ui.components.EstadoError

/** Panel del veterinario o cuidador: estado de su perfil y su agenda de citas. */
@Composable
fun MiNegocioScreen(onRegistrar: (veterinario: Boolean?) -> Unit, onEditar: () -> Unit) {
    val container = appContainer()
    val vm: MiNegocioViewModel = viewModel(factory = viewModelFactory {
        initializer { MiNegocioViewModel(container.prestadorRepository, container.citaRepository) }
    })
    val snackbar = remember { SnackbarHostState() }
    var confirmarEliminar by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.cargar() } // se recarga cada vez que se entra
    LaunchedEffect(vm.mensaje) { vm.mensaje?.let { snackbar.showSnackbar(it); vm.mensajeMostrado() } }

    Scaffold(containerColor = androidx.compose.ui.graphics.Color.Transparent, contentWindowInsets = WindowInsets(0), snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (val e = vm.estado) {
                EstadoNegocio.Cargando -> EstadoCargando("Cargando tu negocio...")
                is EstadoNegocio.Error -> EstadoError(e.mensaje, onReintentar = vm::cargar)
                EstadoNegocio.SinPerfil -> SinPerfil(onRegistrar)
                is EstadoNegocio.Listo -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { TarjetaPerfil(e.perfil, onEditar, onEliminar = { confirmarEliminar = true }) }
                    item {
                        Text("Mi agenda", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(top = 8.dp))
                    }
                    val proximas = e.agenda.filter { it.estado != CitaRepository.ESTADO_CANCELADA }
                    if (proximas.isEmpty()) item {
                        Text("Todavía no tienes citas. Cuando un cliente agende contigo, aparecerá aquí.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    items(proximas, key = { it.id ?: it.hashCode().toString() }) { cita ->
                        TarjetaCitaAgenda(cita, ocupado = vm.actualizando == cita.id) { nuevo -> vm.cambiarEstado(cita, nuevo) }
                    }
                }
            }
        }
    }

    if (confirmarEliminar) {
        AlertDialog(
            onDismissRequest = { confirmarEliminar = false },
            title = { Text("¿Eliminar tu perfil de prestador?") },
            text = { Text("Dejarás de aparecer para los clientes. Tu cuenta de la app se conserva.") },
            confirmButton = { TextButton(onClick = { confirmarEliminar = false; vm.eliminarPerfil() }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { confirmarEliminar = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun SinPerfil(onRegistrar: (Boolean?) -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("💼", fontSize = 56.sp)
        Text("Ofrece tus servicios en Veterinaria Asher", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Text("Llega a dueños de mascotas de Pereira y recibe citas desde la app.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(20.dp))
        Button(onClick = { onRegistrar(true) }, modifier = Modifier.fillMaxWidth()) { Text("🩺 Soy veterinario") }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = { onRegistrar(false) }, modifier = Modifier.fillMaxWidth()) {
            Text("✂️ Peluquería, paseos, guardería o entrenamiento")
        }
    }
}

@Composable
private fun TarjetaPerfil(p: PrestadorDto, onEditar: () -> Unit, onEliminar: () -> Unit) {
    val (titulo, detalle, color) = when (p.estado) {
        PrestadorDto.ESTADO_PENDIENTE -> Triple("⏳ En revisión",
            "La Veterinaria Asher está verificando tu tarjeta profesional ${p.tarjetaProfesional}. " +
                "Mientras tanto no apareces para servicios médicos" + (if (p.atiendeUrgencias) " ni en Emergencias." else "."),
            Color(0xFFB26A00))
        PrestadorDto.ESTADO_VERIFICADO -> Triple("✅ Veterinario verificado",
            "Los clientes ya pueden agendar tus servicios" + (if (p.atiendeUrgencias) " y apareces en Emergencias." else "."),
            Color(0xFF2E7D32))
        PrestadorDto.ESTADO_RECHAZADO -> Triple("❌ Verificación rechazada",
            "No pudimos verificar tu tarjeta profesional. Revisa el número y vuelve a guardar tu perfil.",
            Color(0xFFC62828))
        else -> Triple("✅ Perfil publicado", "Los clientes ya pueden agendar contigo.", Color(0xFF2E7D32))
    }
    Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(p.nombre, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(if (p.esVeterinario) "Veterinario" else "Cuidador" + if (p.aDomicilio) " · A domicilio" else "",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            Box(Modifier.clip(RoundedCornerShape(12.dp)).background(color.copy(alpha = 0.15f)).padding(12.dp)) {
                Column {
                    Text(titulo, color = color, fontWeight = FontWeight.Bold)
                    Text(detalle, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("Servicios: " + p.servicios.joinToString { n -> "${CatalogoServicios.porNombre(n)?.emoji ?: ""} $n" })
            Row {
                TextButton(onClick = onEditar) { Text("✏️ Editar perfil") }
                TextButton(onClick = onEliminar,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Eliminar") }
            }
        }
    }
}

@Composable
private fun TarjetaCitaAgenda(cita: CitaDto, ocupado: Boolean, onEstado: (String) -> Unit) {
    val servicio = CatalogoServicios.porNombre(cita.servicio)
    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(servicio?.emoji ?: "📅", fontSize = 28.sp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(cita.servicio, fontWeight = FontWeight.Bold)
                    Text("🐾 ${cita.mascota} · cliente: ${cita.usuario}", fontSize = 13.sp)
                }
                EtiquetaEstado(cita.estado)
            }
            Text("📆 ${cita.fecha}   🕒 ${cita.hora}", fontWeight = FontWeight.SemiBold)
            if (cita.notas.isNotBlank()) Text("📝 ${cita.notas}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            // Redes que el cliente subió de su mascota: un botón por cada una
            val redes = cita.redesMascota()
            if (redes.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text("Redes de ${cita.mascota}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                BotonesRedes(redes)
            }
            if (cita.estado != CitaRepository.ESTADO_ATENDIDA) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    if (ocupado) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    else {
                        if (cita.estado == CitaRepository.ESTADO_PENDIENTE) {
                            TextButton(onClick = { onEstado(CitaRepository.ESTADO_CONFIRMADA) }) { Text("Confirmar") }
                        }
                        TextButton(onClick = { onEstado(CitaRepository.ESTADO_ATENDIDA) }) { Text("Atendida") }
                        TextButton(
                            onClick = { onEstado(CitaRepository.ESTADO_CANCELADA) },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) { Text("No puedo") }
                    }
                }
            }
        }
    }
}
