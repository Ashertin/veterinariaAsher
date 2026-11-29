package com.veterinariaasher.app.ui.screens.citas

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.veterinariaasher.app.ui.components.BotonPrincipal
import com.veterinariaasher.app.ui.components.NumeroPaso
import com.veterinariaasher.app.ui.components.BotonSecundario
import com.veterinariaasher.app.appContainer
import com.veterinariaasher.app.ui.components.BotonesRedes
import com.veterinariaasher.app.ui.components.ContactoPrestador
import com.veterinariaasher.app.data.remote.PrestadorDto
import com.veterinariaasher.app.data.model.CatalogoServicios
import com.veterinariaasher.app.ui.components.EstadoCargando
import com.veterinariaasher.app.ui.components.EstadoError
import com.veterinariaasher.app.ui.components.EstadoVacio
import com.veterinariaasher.app.ui.screens.mascotas.emojiEspecie
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CitaFormScreen(
    citaId: String?,
    servicioInicial: String?,
    prestadorInicial: String? = null,
    onVerPerfil: (String) -> Unit = {},
    onListo: () -> Unit,
    onRegistrarMascota: () -> Unit
) {
    val container = appContainer()
    val vm: CitaFormViewModel = viewModel(
        key = "cita_${citaId ?: "nueva"}_${servicioInicial}_$prestadorInicial",
        factory = viewModelFactory {
            initializer {
                CitaFormViewModel(container.citaRepository, container.mascotaRepository, container.prestadorRepository, citaId, servicioInicial, prestadorInicial)
            }
        }
    )
    val mascotas by vm.misMascotas.collectAsStateWithLifecycle()
    var mostrarCalendario by remember { mutableStateOf(false) }

    when {
        vm.cargando -> { EstadoCargando("Cargando la cita..."); return }
        vm.errorCarga != null -> { EstadoError(vm.errorCarga!!, onReintentar = vm::cargar); return }
        mascotas == null -> { EstadoCargando(); return }
        mascotas!!.isEmpty() && vm.esNueva -> {
            EstadoVacio("🐶", "Primero registra a tu mascota para poder agendarle una cita.") {
                Button(onClick = onRegistrarMascota) { Text("Registrar mascota") }
            }
            return
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            if (vm.esNueva) "Agenda tu cita" else "Edita tu cita",
            fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground
        )

        Paso(1, "¿Para quién es la cita?", completo = vm.mascota.isNotBlank(), resumen = vm.mascota.ifBlank { null }) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                mascotas.orEmpty().forEach { m ->
                    FilterChip(
                        selected = vm.mascota == m.nombre,
                        onClick = { vm.mascota = m.nombre },
                        label = { Text("${emojiEspecie(m.especie)} ${m.nombre}") }
                    )
                }
            }
        }

        val servicioElegido = CatalogoServicios.porNombre(vm.servicio)
        Paso(2, "¿Qué servicio necesita?", completo = servicioElegido != null, resumen = servicioElegido?.let { "${it.emoji} ${it.nombre}" }) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CatalogoServicios.servicios.forEach { s ->
                    FilterChip(
                        selected = vm.servicio == s.nombre,
                        onClick = { vm.elegirServicio(s.nombre) },
                        label = { Text("${s.emoji} ${s.nombre}") }
                    )
                }
            }
        }

        Paso(3, "¿Quién te atiende?", completo = vm.prestador != null, resumen = vm.prestador?.nombre) {
            if (vm.servicio.isBlank()) Text("Elige primero el servicio", color = MaterialTheme.colorScheme.onSurfaceVariant)
            else SeccionPrestador(vm, onVerPerfil)
        }

        Paso(
            4, "¿Cuándo?",
            completo = vm.fecha.isNotBlank() && vm.hora.isNotBlank(),
            resumen = if (vm.fecha.isNotBlank() && vm.hora.isNotBlank()) "${vm.fecha} · ${vm.hora}" else null
        ) {
            BotonSecundario(
                if (vm.fecha.isBlank()) "Elegir fecha" else vm.fecha,
                onClick = { mostrarCalendario = true }, icono = Icons.Rounded.CalendarMonth, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            when {
                vm.prestador == null -> Text(
                    "Elige primero quién te atiende para ver sus horarios",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                vm.fecha.isBlank() -> Text(
                    "Elige la fecha para ver los horarios disponibles",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                vm.cargandoHoras -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Revisando horarios disponibles...")
                }
                vm.errorHoras != null -> Column {
                    Text(vm.errorHoras!!, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = vm::cargarHoras) { Text("Reintentar") }
                }
                else -> {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CitaFormViewModel.HORARIOS.forEach { h ->
                            val libre = vm.horaDisponible(h)
                            FilterChip(
                                selected = vm.hora == h,
                                onClick = { vm.hora = h },
                                enabled = libre,
                                label = { Text(if (h in vm.horasOcupadas) "$h · Ocupado" else h) }
                            )
                        }
                    }
                    val libres = CitaFormViewModel.HORARIOS.count(vm::horaDisponible)
                    Text(
                        if (libres == 0) "No quedan horarios libres este día. Elige otra fecha."
                        else "$libres horarios disponibles",
                        color = if (libres == 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Paso(5, "Notas para quien te atiende (opcional)", completo = vm.notas.isNotBlank(), resumen = null) {
            OutlinedTextField(
                value = vm.notas,
                onValueChange = { if (it.length <= 200) vm.notas = it },
                placeholder = { Text("Síntomas, indicaciones, alergias...") },
                supportingText = { Text("${vm.notas.length}/200") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
        }

        vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold) }

        BotonPrincipal(
            if (vm.enviando) "Enviando..." else if (vm.esNueva) "Agendar cita" else "Guardar cambios",
            onClick = { vm.guardar() },
            enabled = vm.citaConfirmada == null,
            cargando = vm.enviando,
            icono = Icons.Rounded.EventAvailable,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
    }

    // Confirmación: el formulario se cierra cuando el usuario acepta el mensaje
    vm.citaConfirmada?.let { cita ->
        val servicio = CatalogoServicios.porNombre(cita.servicio)
        AlertDialog(
            onDismissRequest = onListo,
            icon = { Text("✅", fontSize = 40.sp) },
            title = {
                Text(
                    if (vm.esNueva) "¡Tu cita ha sido agendada!" else "¡Tu cita ha sido actualizada!",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${servicio?.emoji ?: "📅"} ${cita.servicio}", fontWeight = FontWeight.SemiBold)
                    Text("🐾 ${cita.mascota}")
                    Text("📆 ${cita.fecha}   🕒 ${cita.hora}")
                    vm.prestador?.takeIf { it.id != PrestadorDto.CLINICA_ID }?.let { p ->
                        Spacer(Modifier.height(6.dp))
                        Text("👤 Te atiende ${p.nombre}", fontWeight = FontWeight.SemiBold)
                        ContactoPrestador(
                            p,
                            mensaje = "Hola ${p.nombre}, acabo de agendar ${cita.servicio} para ${cita.mascota} " +
                                "el ${cita.fecha} a las ${cita.hora} en Veterinaria Asher."
                        )
                        Text("Siempre puedes ver este contacto en Mis citas.", fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Te esperamos en Veterinaria Asher 💙", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = { Button(onClick = onListo) { Text("Ver mis citas") } }
        )
    }

    if (mostrarCalendario) {
        val formato = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") } }
        val hoyUtc = remember { formato.parse(CitaFormViewModel.hoy())!!.time }
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = vm.fecha.takeIf { it.isNotBlank() }?.let { runCatching { formato.parse(it)?.time }.getOrNull() },
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= hoyUtc
            }
        )
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let { vm.elegirFecha(formato.format(it)) }
                    mostrarCalendario = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { mostrarCalendario = false }) { Text("Cancelar") } }
        ) { DatePicker(state = estado) }
    }
}

/** Lista de quienes ofrecen el servicio elegido: la Veterinaria Asher y los prestadores registrados. */
@Composable
private fun SeccionPrestador(vm: CitaFormViewModel, onVerPerfil: (String) -> Unit) {
    val opciones = vm.opcionesPrestador
    when {
        vm.cargandoPrestadores -> Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
            Text("Buscando quién ofrece ${vm.servicio}...")
        }
        opciones.isNullOrEmpty() -> Column {
            Text(
                "Todavía no hay prestadores de ${vm.servicio} en Pereira. ¡Pronto habrá más!",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = vm::cargarPrestadores) { Text("Volver a buscar") }
        }
        else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            opciones.forEach { p ->
                val elegido = vm.prestador?.id == p.id
                OutlinedCard(
                    onClick = { vm.elegirPrestador(p) },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        if (elegido) 2.dp else 1.dp,
                        if (elegido) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                        RadioButton(selected = elegido, onClick = { vm.elegirPrestador(p) })
                        Column(Modifier.weight(1f)) {
                            Text(p.nombre, fontWeight = FontWeight.Bold)
                            Text(p.etiqueta, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                            val lugar = listOf(p.direccion, p.barrio).filter { it.isNotBlank() }.joinToString(", ")
                            if (lugar.isNotBlank()) Text("📍 $lugar", fontSize = 13.sp)
                            if (p.descripcion.isNotBlank()) {
                                Text(p.descripcion, fontSize = 13.sp, maxLines = 2,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            BotonesRedes(p.redes(), Modifier.padding(top = 4.dp))
                            if (p.id != PrestadorDto.CLINICA_ID) {
                                TextButton(onClick = { p.id?.let(onVerPerfil) }, contentPadding = PaddingValues(0.dp)) {
                                    Text(if (p.esVeterinario) "🎓 Ver perfil profesional ›" else "Ver perfil ›")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    vm.errorPrestadores?.let {
        Text(it, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
    }
}

/** Tarjeta de un paso del formulario: número (o visto), título, resumen de lo elegido y contenido. */
@Composable
private fun Paso(
    numero: Int,
    titulo: String,
    completo: Boolean,
    resumen: String?,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val color = MaterialTheme.colorScheme.primary
    Card(
        shape = RoundedCornerShape(22.dp),
        // El fondo es translúcido: se indica el color del texto para que no quede negro
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, if (completo) color.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NumeroPaso(numero, completo, color)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(titulo, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (resumen != null) Text(resumen, color = color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(12.dp))
            contenido()
        }
    }
}
