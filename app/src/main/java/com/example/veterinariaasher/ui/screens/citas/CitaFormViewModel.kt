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
    var fecha by mutableStateOf("")
    var hora by mutableStateOf("")
    var notas by mutableStateOf("")

    init { if (!esNueva) cargar() }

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
                    error = "No se pudo ${if (esNueva) "agendar" else "actualizar"} la cita: ${it.mensajeAmigable()}"
                }
            enviando = false
        }
    }

    companion object {
        val HORARIOS = listOf("08:00", "09:00", "10:00", "11:00", "14:00", "15:00", "16:00", "17:00")
        fun hoy(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
