package com.veterinariaasher.app.ui.screens.prestador

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veterinariaasher.app.data.local.AlmacenFotos
import com.veterinariaasher.app.data.local.TituloLocal
import com.veterinariaasher.app.data.model.CatalogoServicios
import com.veterinariaasher.app.data.model.RedSocial
import com.veterinariaasher.app.data.model.ServicioVet
import com.veterinariaasher.app.data.remote.PrestadorDto
import com.veterinariaasher.app.data.remote.mensajeAmigable
import com.veterinariaasher.app.data.repository.PrestadorRepository
import kotlinx.coroutines.launch

/** Registrar o editar el perfil de veterinario o cuidador del usuario activo. */
class PrestadorFormViewModel(
    private val repo: PrestadorRepository,
    private val titulos: TituloLocal,
    private val usuario: String
) : ViewModel() {

    private var anterior: PrestadorDto? = null
    val esNuevo get() = anterior == null

    var cargando by mutableStateOf(true); private set
    var errorCarga by mutableStateOf<String?>(null); private set
    var guardando by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set
    var guardado by mutableStateOf<PrestadorDto?>(null); private set

    var esVeterinario by mutableStateOf(false); private set
    var nombre by mutableStateOf("")
    var whatsapp by mutableStateOf("")
    val servicios = mutableStateListOf<String>()
    var descripcion by mutableStateOf("")
    var aDomicilio by mutableStateOf(false)
    var direccion by mutableStateOf("")
    var barrio by mutableStateOf("")
    var tarjeta by mutableStateOf("")
    var tituloProfesional by mutableStateOf("")
    var universidad by mutableStateOf("")
    var cedula by mutableStateOf("")
    var fotoTitulo by mutableStateOf<String?>(titulos.ruta(usuario))
    var atiendeUrgencias by mutableStateOf(false)
    var urgencias24h by mutableStateOf(false)
    var horarioUrgencias by mutableStateOf("")
    val redes = mutableStateMapOf<RedSocial, String>()

    init { cargar() }

    fun cargar() {
        cargando = true
        errorCarga = null
        viewModelScope.launch {
            repo.miPerfil()
                .onSuccess { p -> if (p != null) llenar(p) }
                .onFailure { errorCarga = it.mensajeAmigable() }
            cargando = false
        }
    }

    private fun llenar(p: PrestadorDto) {
        anterior = p
        esVeterinario = p.esVeterinario
        nombre = p.nombre
        whatsapp = p.whatsapp.removePrefix("57")
        servicios.clear(); servicios += p.servicios
        descripcion = p.descripcion
        aDomicilio = p.aDomicilio
        direccion = p.direccion
        barrio = p.barrio
        tarjeta = p.tarjetaProfesional
        tituloProfesional = p.tituloProfesional
        universidad = p.universidad
        cedula = p.cedula
        atiendeUrgencias = p.atiendeUrgencias
        urgencias24h = p.urgencias24h
        horarioUrgencias = p.horarioUrgencias
        p.redes().forEach { (red, url) -> redes[red] = url }
    }

    /** Servicios que puede marcar según su tipo: el cuidador no ve los servicios médicos. */
    val serviciosDisponibles: List<ServicioVet>
        get() = CatalogoServicios.servicios.filter { esVeterinario || !it.requiereTitulo }

    fun elegirTipo(veterinario: Boolean) {
        esVeterinario = veterinario
        if (!veterinario) {
            // Quita servicios médicos y datos de veterinario
            servicios.removeAll { n -> CatalogoServicios.porNombre(n)?.requiereTitulo == true }
            atiendeUrgencias = false
        }
    }

    fun alternarServicio(nombreServicio: String) {
        if (nombreServicio in servicios) servicios.remove(nombreServicio) else servicios += nombreServicio
    }

    fun ponerTitulo(ruta: String) {
        if (fotoTitulo != null && fotoTitulo != titulos.ruta(usuario)) AlmacenFotos.borrar(fotoTitulo)
        fotoTitulo = ruta
    }

    fun quitarTitulo() { fotoTitulo = null }

    fun errorRed(red: RedSocial): String? = red.normalizar(redes[red].orEmpty()).exceptionOrNull()?.message
    private fun enlace(red: RedSocial) = red.normalizar(redes[red].orEmpty()).getOrNull().orEmpty()

    val errorCedula: String?
        get() = if (cedula.isNotEmpty() && cedula.length < 6) "La cédula tiene entre 6 y 10 dígitos" else null

    val errorWhatsapp: String?
        get() = if (whatsapp.isNotEmpty() && !Regex("3\\d{9}").matches(whatsapp))
            "Celular colombiano de 10 dígitos que empieza por 3" else null

    private fun validar(): String? = when {
        nombre.trim().length < 3 -> "Escribe tu nombre o el de tu negocio"
        !Regex("3\\d{9}").matches(whatsapp) -> "Escribe un WhatsApp válido (10 dígitos, empieza por 3)"
        servicios.isEmpty() -> "Marca al menos un servicio"
        esVeterinario && tituloProfesional.isBlank() -> "Escribe tu título profesional"
        esVeterinario && universidad.isBlank() -> "Escribe la universidad donde te graduaste"
        esVeterinario && tarjeta.trim().length < 4 -> "Escribe tu número de tarjeta profesional"
        !esVeterinario && !Regex("\\d{6,10}").matches(cedula) -> "Escribe tu número de cédula (6 a 10 dígitos)"
        esVeterinario && fotoTitulo == null -> "Adjunta la foto de tu título o tarjeta profesional"
        esVeterinario && direccion.isBlank() -> "Los veterinarios deben indicar la dirección de su consultorio"
        !esVeterinario && !aDomicilio && direccion.isBlank() -> "Indica tu dirección o marca que atiendes a domicilio"
        esVeterinario && atiendeUrgencias && !urgencias24h && horarioUrgencias.isBlank() ->
            "Indica en qué horario atiendes urgencias"
        RedSocial.entries.any { errorRed(it) != null } ->
            RedSocial.entries.first { errorRed(it) != null }.let { "${it.nombre}: ${errorRed(it)}" }
        else -> null
    }

    fun guardar() {
        if (guardando) return // evita registrar el perfil dos veces
        validar()?.let { error = it; return }
        guardando = true
        error = null
        val perfil = PrestadorDto(
            nombre = nombre.trim(),
            tipo = if (esVeterinario) PrestadorDto.TIPO_VETERINARIO else PrestadorDto.TIPO_CUIDADOR,
            servicios = CatalogoServicios.servicios.map { it.nombre }.filter { it in servicios },
            whatsapp = "57$whatsapp",
            direccion = direccion.trim(),
            barrio = barrio.trim(),
            descripcion = descripcion.trim(),
            aDomicilio = aDomicilio,
            tarjetaProfesional = if (esVeterinario) tarjeta.trim() else "",
            tituloProfesional = if (esVeterinario) tituloProfesional.trim() else "",
            universidad = if (esVeterinario) universidad.trim() else "",
            cedula = if (esVeterinario) "" else cedula,
            tituloCargado = esVeterinario && fotoTitulo != null,
            tiktok = enlace(RedSocial.TIKTOK),
            instagram = enlace(RedSocial.INSTAGRAM),
            facebook = enlace(RedSocial.FACEBOOK),
            youtube = enlace(RedSocial.YOUTUBE),
            atiendeUrgencias = esVeterinario && atiendeUrgencias,
            urgencias24h = esVeterinario && atiendeUrgencias && urgencias24h,
            horarioUrgencias = if (esVeterinario && atiendeUrgencias && !urgencias24h) horarioUrgencias.trim() else ""
        )
        viewModelScope.launch {
            repo.guardar(perfil, anterior)
                .onSuccess {
                    val viejo = titulos.ruta(usuario)
                    if (viejo != null && viejo != fotoTitulo) AlmacenFotos.borrar(viejo)
                    titulos.guardar(usuario, if (esVeterinario) fotoTitulo else null)
                    anterior = it
                    guardado = it
                }
                .onFailure { error = "No se pudo guardar tu perfil: ${it.mensajeAmigable()}" }
            guardando = false
        }
    }

    fun mensajeLeido() { guardado = null }
}
