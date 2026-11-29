package com.example.veterinariaasher.ui.screens.citas

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinariaasher.data.local.MascotaEntity
import com.example.veterinariaasher.data.remote.CitaDto
import com.example.veterinariaasher.data.remote.mensajeAmigable
import com.example.veterinariaasher.data.repository.CitaRepository
import com.example.veterinariaasher.data.repository.HorarioOcupadoException
import com.example.veterinariaasher.data.repository.MascotaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Crear (citaId = null) o editar una cita remota. */
class CitaFormViewModel(
    private val citas: CitaRepository,
    mascotas: MascotaRepository,
    private val citaId: String?,
    servicioInicial: String?
) : ViewModel() {

    val esNueva = citaId == null
    private var original: CitaDto? = null

    /** Las mascotas del usuario activo (Room) para elegir a quién es la cita. */
    val misMascotas: StateFlow<List<MascotaEntity>?> = mascotas.mascotas
        .map<List<MascotaEntity>, List<MascotaEntity>?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var cargando by mutableStateOf(!esNueva); private set
    var errorCarga by mutableStateOf<String?>(null); private set
    var enviando by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set
    /** Cita que el servidor confirmó; mientras no sea null se muestra el mensaje de éxito. */
    var citaConfirmada by mutableStateOf<CitaDto?>(null); private set

    var mascota by mutableStateOf("")
    var servicio by mutableStateOf(servicioInicial ?: "")
    var fecha by mutableStateOf(""); private set
    var hora by mutableStateOf("")
    var notas by mutableStateOf("")

    // Disponibilidad de horarios del día elegido
    var horasOcupadas by mutableStateOf<Set<String>>(emptySet()); private set
    var cargandoHoras by mutableStateOf(false); private set
    var errorHoras by mutableStateOf<String?>(null); private set

    init { if (!esNueva) cargar() }

    fun elegirFecha(nueva: String) {
        if (nueva == fecha) return
        fecha = nueva
        cargarHoras()
    }

    /** Consulta en el servidor qué horas de esa fecha ya reservó cualquier usuario. */
    fun cargarHoras() {
        if (fecha.isBlank()) return
        val dia = fecha
        cargandoHoras = true
        errorHoras = null
        viewModelScope.launch {
            citas.horasOcupadas(dia, excepto = original?.id)
                .onSuccess { ocupadas ->
                    if (dia != fecha) return@onSuccess // el usuario ya cambió de fecha
                    horasOcupadas = ocupadas
                    if (!horaDisponible(hora)) hora = "" // la hora elegida ya no sirve
                }
                .onFailure { errorHoras = "No se pudo revisar la disponibilidad: ${it.mensajeAmigable()}" }
            cargandoHoras = false
        }
    }

    /** Libre = nadie la reservó y, si la cita es para hoy, la hora aún no pasó. */
    fun horaDisponible(h: String): Boolean {
        if (h.isBlank() || h in horasOcupadas) return false
        return fecha != hoy() || h > horaActual()
    }

    fun cargar() {
        val id = citaId ?: return
        cargando = true
        errorCarga = null
        viewModelScope.launch {
            citas.obtener(id)
                .onSuccess {
                    original = it
                    mascota = it.mascota; servicio = it.servicio
                    fecha = it.fecha; hora = it.hora; notas = it.notas
                    cargarHoras()
                }
                .onFailure { errorCarga = it.mensajeAmigable() }
            cargando = false
        }
    }

    fun validar(): String? = when {
        mascota.isBlank() -> "Elige la mascota"
        servicio.isBlank() -> "Elige el servicio"
        fecha.isBlank() -> "Elige la fecha"
        fecha < hoy() -> "La fecha no puede ser anterior a hoy"
        hora.isBlank() -> "Elige la hora"
        cargandoHoras -> "Espera, estamos revisando los horarios disponibles"
        !horaDisponible(hora) -> "Ese horario no está disponible, elige otra hora"
        notas.length > 200 -> "Las notas no pueden superar 200 caracteres"
        else -> null
    }

    fun guardar() {
        if (enviando || citaConfirmada != null) return // evita crear la misma cita dos veces
        validar()?.let { error = it; return }
        enviando = true
        error = null
        val cita = (original ?: CitaDto()).copy(
            mascota = mascota, servicio = servicio, fecha = fecha, hora = hora, notas = notas.trim()
        )
        viewModelScope.launch {
            citas.guardar(cita)
                .onSuccess { citaConfirmada = it }
                .onFailure {
                    if (it is HorarioOcupadoException) {
                        // Otra persona reservó ese horario mientras llenábamos el formulario
                        error = it.message
                        cargarHoras()
                    } else {
                        error = "No se pudo ${if (esNueva) "agendar" else "actualizar"} la cita: ${it.mensajeAmigable()}"
                    }
                }
            enviando = false
        }
    }

    companion object {
        val HORARIOS = listOf("08:00", "09:00", "10:00", "11:00", "14:00", "15:00", "16:00", "17:00")
        fun hoy(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        fun horaActual(): String = SimpleDateFormat("HH:mm", Locale.US).format(Date())
    }
}
