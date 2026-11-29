package com.veterinariaasher.app.ui.screens.mascotas

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veterinariaasher.app.data.local.AlmacenFotos
import com.veterinariaasher.app.data.local.MascotaEntity
import com.veterinariaasher.app.data.model.Razas
import com.veterinariaasher.app.data.model.RedSocial
import com.veterinariaasher.app.data.model.UnidadEdad
import com.veterinariaasher.app.data.repository.MascotaRepository
import kotlinx.coroutines.launch

/** Formulario para crear (id = 0) o editar una mascota. */
class MascotaFormViewModel(
    private val repo: MascotaRepository,
    private val mascotaId: Int
) : ViewModel() {

    val esNueva = mascotaId == 0
    private var original: MascotaEntity? = null
    // Fotos tomadas en esta pantalla; las que no se usen se borran para no llenar el teléfono
    private val fotosNuevas = mutableListOf<String>()
    private var guardado = false

    var cargando by mutableStateOf(!esNueva); private set
    var guardando by mutableStateOf(false); private set
    var noEncontrada by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set

    var nombre by mutableStateOf("")
    /** "Perro", "Gato" u "Otro" */
    var especie by mutableStateOf("Perro"); private set
    /** Animal escrito por el usuario cuando la especie es "Otro" (conejo, hámster...) */
    var otroAnimal by mutableStateOf("")
    /** Opción elegida en la lista de razas */
    var raza by mutableStateOf("")
    /** Raza escrita a mano ("Otra raza" o especie "Otro") */
    var razaEscrita by mutableStateOf("")
    var edad by mutableStateOf("")
    var unidadEdad by mutableStateOf(UnidadEdad.ANIOS)
    var fotoRuta by mutableStateOf<String?>(null)
    /** Lo que el usuario escribió en cada red social (enlace o @usuario). */
    val redes = mutableStateMapOf<RedSocial, String>()

    /** Mensaje de error bajo el campo de cada red, o null si está bien. */
    fun errorRed(red: RedSocial): String? = red.normalizar(redes[red].orEmpty()).exceptionOrNull()?.message

    val opcionesRaza: List<String> get() = Razas.opciones(especie)
    val escribeRaza: Boolean get() = especie == "Otro" || raza == Razas.OTRA

    init {
        if (!esNueva) viewModelScope.launch {
            val m = repo.buscar(mascotaId)
            if (m == null) noEncontrada = true else cargarDatos(m)
            cargando = false
        }
    }

    private fun cargarDatos(m: MascotaEntity) {
        original = m
        nombre = m.nombre
        if (m.especie == "Perro" || m.especie == "Gato") {
            especie = m.especie
            when {
                m.raza.isBlank() -> raza = ""
                m.raza in Razas.opciones(m.especie) -> raza = m.raza
                else -> { raza = Razas.OTRA; razaEscrita = m.raza }
            }
        } else {
            especie = "Otro"
            otroAnimal = m.especie
            razaEscrita = m.raza
        }
        edad = m.edad.toString()
        unidadEdad = m.unidadEdad
        fotoRuta = m.fotoRuta
        m.tiktok?.let { redes[RedSocial.TIKTOK] = it }
        m.instagram?.let { redes[RedSocial.INSTAGRAM] = it }
        m.facebook?.let { redes[RedSocial.FACEBOOK] = it }
        m.youtube?.let { redes[RedSocial.YOUTUBE] = it }
    }

    fun elegirEspecie(nueva: String) {
        if (nueva == especie) return
        especie = nueva
        raza = ""          // las razas de perro no sirven para gato
        razaEscrita = ""
    }

    fun elegirUnidad(nueva: String) { unidadEdad = nueva }

    fun ponerFoto(ruta: String) {
        fotosNuevas += ruta
        fotoRuta = ruta
    }

    fun quitarFoto() { fotoRuta = null }

    /** Borra del disco las fotos que ya no pertenecen a ninguna mascota. */
    private fun limpiarFotos(conservar: String?) {
        (fotosNuevas + listOfNotNull(original?.fotoRuta))
            .filter { it != conservar }
            .forEach(AlmacenFotos::borrar)
        fotosNuevas.clear()
    }

    override fun onCleared() {
        // Si se sale sin guardar, se descartan las fotos nuevas (la original se conserva)
        if (!guardado) fotosNuevas.filter { it != original?.fotoRuta }.forEach(AlmacenFotos::borrar)
    }

    val errorNombre get() = if (nombre.isNotEmpty() && nombre.isBlank()) "El nombre es obligatorio" else null
    val errorEdad: String?
        get() {
            if (edad.isEmpty()) return null
            val rango = UnidadEdad.rango(unidadEdad)
            val n = edad.toIntOrNull()
            return if (n == null || n !in rango) "Entre ${rango.first} y ${rango.last} ${unidadEdad.lowercase()}" else null
        }

    private fun validar(): String? = when {
        nombre.isBlank() -> "Escribe el nombre de tu mascota"
        especie == "Otro" && otroAnimal.isBlank() -> "Escribe qué animal es"
        especie != "Otro" && raza.isBlank() -> "Elige la raza (si no la sabes, elige ${Razas.CRIOLLO})"
        raza == Razas.OTRA && razaEscrita.isBlank() -> "Escribe la raza"
        edad.isBlank() -> "Escribe la edad"
        errorEdad != null -> "Edad: $errorEdad"
        RedSocial.entries.any { errorRed(it) != null } ->
            RedSocial.entries.first { errorRed(it) != null }.let { "${it.nombre}: ${errorRed(it)}" }
        else -> null
    }

    fun guardar(onListo: () -> Unit) {
        if (guardando) return // evita guardar dos veces
        validar()?.let { error = it; return }
        val especieFinal = if (especie == "Otro") otroAnimal.trim().replaceFirstChar { it.uppercase() } else especie
        val razaFinal = if (escribeRaza) razaEscrita.trim() else raza
        guardando = true
        error = null
        viewModelScope.launch {
            runCatching {
                repo.guardar(
                    MascotaEntity(
                        id = mascotaId,
                        usuarioId = 0, // el repositorio asigna el usuario activo
                        nombre = nombre.trim(),
                        especie = especieFinal,
                        raza = razaFinal,
                        edad = edad.toInt(),
                        unidadEdad = unidadEdad,
                        fotoRuta = fotoRuta,
                        tiktok = enlace(RedSocial.TIKTOK),
                        instagram = enlace(RedSocial.INSTAGRAM),
                        facebook = enlace(RedSocial.FACEBOOK),
                        youtube = enlace(RedSocial.YOUTUBE)
                    )
                )
            }.onSuccess {
                guardado = true
                limpiarFotos(conservar = fotoRuta)
                onListo()
            }.onFailure { error = "No se pudo guardar: ${it.message}" }
            guardando = false
        }
    }

    /** Enlace listo para guardar, o null si el campo quedó vacío. */
    private fun enlace(red: RedSocial): String? =
        red.normalizar(redes[red].orEmpty()).getOrNull()?.takeIf { it.isNotEmpty() }

    fun eliminar(onListo: () -> Unit) {
        val m = original ?: return
        if (guardando) return
        guardando = true
        viewModelScope.launch {
            runCatching { repo.eliminar(m) }
                .onSuccess {
                    guardado = true
                    limpiarFotos(conservar = null)
                    onListo()
                }
                .onFailure { error = "No se pudo eliminar: ${it.message}" }
            guardando = false
        }
    }
}
