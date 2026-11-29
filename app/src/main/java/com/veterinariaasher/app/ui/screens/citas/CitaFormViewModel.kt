package com.veterinariaasher.app.ui.screens.citas

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veterinariaasher.app.data.local.MascotaEntity
import com.veterinariaasher.app.data.remote.CitaDto
import com.veterinariaasher.app.data.remote.mensajeAmigable
import com.veterinariaasher.app.data.model.CatalogoServicios
import com.veterinariaasher.app.data.remote.PrestadorDto
import com.veterinariaasher.app.data.remote.prestadorReal
import com.veterinariaasher.app.data.repository.CitaRepository
import com.veterinariaasher.app.data.repository.PrestadorRepository
import com.veterinariaasher.app.data.repository.HorarioOcupadoException
import com.veterinariaasher.app.data.repository.MascotaRepository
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
    private val prestadores: PrestadorRepository,
    private val citaId: String?,
    servicioInicial: String?,
    /** Prestador elegido desde su perfil (se preselecciona si ofrece el servicio) */
    private val prestadorInicial: String? = null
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
    var servicio by mutableStateOf(servicioInicial ?: ""); private set
    var fecha by mutableStateOf(""); private set
    var hora by mutableStateOf("")
    var notas by mutableStateOf("")

    // Disponibilidad de horarios del día elegido
    var horasOcupadas by mutableStateOf<Set<String>>(emptySet()); private set
    var cargandoHoras by mutableStateOf(false); private set
    var errorHoras by mutableStateOf<String?>(null); private set

    // Quién atiende: la Veterinaria Asher o un veterinario/cuidador registrado
    var opcionesPrestador by mutableStateOf<List<PrestadorDto>?>(null); private set
    var cargandoPrestadores by mutableStateOf(false); private set
    var errorPrestadores by mutableStateOf<String?>(null); private set
    var prestador by mutableStateOf<PrestadorDto?>(null); private set

    init {
        if (!esNueva) cargar() else if (servicio.isNotBlank()) cargarPrestadores()
    }

    fun elegirServicio(nuevo: String) {
        if (nuevo == servicio) return
        servicio = nuevo
        cargarPrestadores()
    }

    /** Consulta quién ofrece el servicio elegido. */
    fun cargarPrestadores() {
        if (servicio.isBlank()) return
        val deServicio = servicio
        val anteriorId = prestador?.id ?: original?.prestadorReal ?: prestadorInicial
        cargandoPrestadores = true
        errorPrestadores = null
        viewModelScope.launch {
            prestadores.paraServicio(deServicio)
                .onSuccess { lista ->
                    if (deServicio != servicio) return@onSuccess
                    opcionesPrestador = lista
                    // Conserva el elegido si sigue disponible; si no, propone la Veterinaria Asher o el único que haya
                    val nuevo = lista.firstOrNull { it.id == anteriorId }
                        ?: lista.firstOrNull { it.id == PrestadorDto.CLINICA_ID }
                        ?: lista.singleOrNull()
                    elegirPrestador(nuevo)
                }
                .onFailure {
                    // Sin conexión a la lista de prestadores la clínica sigue disponible para sus servicios
                    val clinica = listOf(PrestadorDto.CLINICA).filter { c ->
                        CatalogoServicios.porNombre(deServicio)?.let(c::puedeOfrecer) == true
                    }
                    opcionesPrestador = clinica
                    errorPrestadores = "No se pudo cargar la lista de prestadores: ${it.mensajeAmigable()}"
                    elegirPrestador(clinica.firstOrNull())
                }
            cargandoPrestadores = false
        }
    }

    fun elegirPrestador(nuevo: PrestadorDto?) {
        val cambio = nuevo?.id != prestador?.id
        prestador = nuevo
        if (nuevo == null) { horasOcupadas = emptySet(); hora = "" }
        else if (cambio || horasOcupadas.isEmpty()) cargarHoras()
    }

    fun elegirFecha(nueva: String) {
        if (nueva == fecha) return
        fecha = nueva
        cargarHoras()
    }

    /** Consulta en el servidor qué horas de esa fecha ya le reservaron al prestador elegido. */
    fun cargarHoras() {
        if (fecha.isBlank()) return
        val conQuien = prestador?.id ?: return
        val dia = fecha
        cargandoHoras = true
        errorHoras = null
        viewModelScope.launch {
            citas.horasOcupadas(dia, prestadorId = conQuien, excepto = original?.id)
                .onSuccess { ocupadas ->
                    if (dia != fecha || conQuien != prestador?.id) return@onSuccess // ya cambió de fecha o de prestador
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
                    cargarPrestadores() // elige su prestador y luego carga los horarios
                }
                .onFailure { errorCarga = it.mensajeAmigable() }
            cargando = false
        }
    }

    fun validar(): String? = when {
        mascota.isBlank() -> "Elige la mascota"
        servicio.isBlank() -> "Elige el servicio"
        prestador == null -> "Elige quién atiende a tu mascota"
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
            mascota = mascota, servicio = servicio, fecha = fecha, hora = hora, notas = notas.trim(),
            prestadorId = prestador?.id, prestadorNombre = prestador?.nombre
        ).let { base ->
            // Copia las redes actuales de la mascota elegida (Room) para que el prestador las vea
            val m = misMascotas.value?.firstOrNull { it.nombre == mascota }
            base.copy(
                mascotaTiktok = m?.tiktok, mascotaInstagram = m?.instagram,
                mascotaFacebook = m?.facebook, mascotaYoutube = m?.youtube
            )
        }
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
