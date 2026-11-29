package com.veterinariaasher.app.ui.screens.citas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.veterinariaasher.app.appContainer
import com.veterinariaasher.app.ui.components.EtiquetaEstado
import com.veterinariaasher.app.ui.components.EncabezadoLista
import com.veterinariaasher.app.data.model.CatalogoServicios
import com.veterinariaasher.app.data.remote.CitaDto
import com.veterinariaasher.app.data.remote.PrestadorDto
import com.veterinariaasher.app.ui.components.ContactoPrestador
import com.veterinariaasher.app.ui.components.EstadoCargando
import com.veterinariaasher.app.ui.components.EstadoError
import com.veterinariaasher.app.ui.components.EstadoVacio

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitasScreen(
    onVerPerfil: (String) -> Unit = {},
    onNueva: () -> Unit,
    onEditar: (String) -> Unit
) {
    val container = appContainer()
    val vm: CitasViewModel = viewModel(factory = viewModelFactory {
        initializer { CitasViewModel(container.citaRepository, container.prestadorRepository, container.mascotaRepository) }
    })
    val snackbar = remember { SnackbarHostState() }
    var porCancelar by remember { mutableStateOf<CitaDto?>(null) }

    // Cada vez que se entra a la pantalla se consulta el servidor
    LaunchedEffect(Unit) { vm.cargar() }
    LaunchedEffect(vm.mensaje) {
        vm.mensaje?.let { snackbar.showSnackbar(it); vm.mensajeMostrado() }
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onNueva) { Text("＋ Nueva cita") }
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = vm.refrescando && vm.estado is EstadoCitas.Listo,
            onRefresh = vm::cargar,
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            when (val e = vm.estado) {
                EstadoCitas.Cargando -> EstadoCargando("Consultando tus citas en el servidor...")
                is EstadoCitas.Error -> EstadoError(e.mensaje, onReintentar = vm::cargar)
                is EstadoCitas.Listo ->
                    if (e.citas.isEmpty()) {
                        EstadoVacio("📅", "No tienes citas agendadas.\nToca \"Nueva cita\" para reservar una.")
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                EncabezadoLista(
                                    titulo = "Tus citas",
                                    detalle = if (e.citas.size == 1) "1 cita agendada" else "${e.citas.size} citas agendadas"
                                )
                            }
                            items(e.citas, key = { it.id ?: it.hashCode().toString() }) { cita ->
                                TarjetaCita(
                                    cita = cita,
                                    prestador = cita.prestadorId?.let { vm.contactos[it] },
                                    onVerPerfil = onVerPerfil,
                                    eliminando = vm.eliminando == cita.id,
                                    onEditar = { cita.id?.let(onEditar) },
                                    onCancelar = { porCancelar = cita }
                                )
                            }
                        }
                    }
            }
        }
    }

    porCancelar?.let { cita ->
        AlertDialog(
            onDismissRequest = { porCancelar = null },
            title = { Text("¿Cancelar la cita?") },
            text = { Text("${cita.servicio} para ${cita.mascota} el ${cita.fecha} a las ${cita.hora}. Se eliminará del servidor.") },
            confirmButton = {
                TextButton(onClick = { porCancelar = null; vm.eliminar(cita) }) { Text("Sí, cancelar") }
            },
            dismissButton = { TextButton(onClick = { porCancelar = null }) { Text("No") } }
        )
    }
}

@Composable
private fun TarjetaCita(
    cita: CitaDto,
    prestador: PrestadorDto?,
    onVerPerfil: (String) -> Unit,
    eliminando: Boolean,
    onEditar: () -> Unit,
    onCancelar: () -> Unit
) {
    val servicio = CatalogoServicios.porNombre(cita.servicio)
    val colorEstado = com.veterinariaasher.app.ui.components.estiloEstado(cita.estado).color
    Card(
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, colorEstado.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(servicio?.emoji ?: "📅", fontSize = 28.sp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(cita.servicio, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("🐾 ${cita.mascota}")
                    Text("👤 Con: ${cita.prestadorNombre ?: "Veterinaria Asher"}", fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary)
                }
                EtiquetaEstado(cita.estado)
            }
            Spacer(Modifier.height(8.dp))
            Text("📆 ${cita.fecha}   🕒 ${cita.hora}", fontWeight = FontWeight.SemiBold)
            if (cita.notas.isNotBlank()) {
                Text("📝 ${cita.notas}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            // Contacto del veterinario o cuidador: siempre visible mientras exista la cita
            if (prestador != null) {
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                Text("Contacto de ${prestador.nombre}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text(prestador.etiqueta, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                ContactoPrestador(
                    prestador,
                    mensaje = "Hola ${prestador.nombre}, te escribo por la cita de ${cita.servicio} para ${cita.mascota} " +
                        "el ${cita.fecha} a las ${cita.hora} (agendada en Veterinaria Asher).",
                    modifier = Modifier.padding(top = 4.dp)
                )
                TextButton(onClick = { prestador.id?.let(onVerPerfil) }, contentPadding = PaddingValues(0.dp)) {
                    Text(if (prestador.esVeterinario) "🎓 Ver perfil profesional ›" else "Ver perfil ›")
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onEditar, enabled = !eliminando) { Text("Editar") }
                TextButton(
                    onClick = onCancelar,
                    enabled = !eliminando,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    if (eliminando) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Text("Cancelar cita")
                }
            }
        }
    }
}
