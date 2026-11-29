package com.example.veterinariaasher.ui.screens.mascotas

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinariaasher.data.local.AlmacenFotos
import com.example.veterinariaasher.data.local.MascotaEntity
import com.example.veterinariaasher.data.repository.MascotaRepository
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
    var especie by mutableStateOf("Perro")
    var raza by mutableStateOf("")
    var edad by mutableStateOf("")
    var fotoRuta by mutableStateOf<String?>(null)

    init {
        if (!esNueva) viewModelScope.launch {
            val m = repo.buscar(mascotaId)
            if (m == null) noEncontrada = true else {
                original = m
                nombre = m.nombre; especie = m.especie; raza = m.raza
                edad = m.edadAnios.toString(); fotoRuta = m.fotoRuta
            }
            cargando = false
        }
    }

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
    val errorEdad get() = edad.toIntOrNull().let {
        if (edad.isNotEmpty() && (it == null || it !in 0..40)) "Edad entre 0 y 40 años" else null
    }

    fun guardar(onListo: () -> Unit) {
        if (guardando) return // evita guardar dos veces
        val edadNum = edad.toIntOrNull()
        if (nombre.isBlank() || edadNum == null || edadNum !in 0..40) {
            error = "Completa el nombre y una edad válida"
            return
        }
        guardando = true
        error = null
        viewModelScope.launch {
            runCatching {
                repo.guardar(
                    MascotaEntity(
                        id = mascotaId,
                        usuarioId = 0, // el repositorio asigna el usuario activo
                        nombre = nombre.trim(),
                        especie = especie,
                        raza = raza.trim(),
                        edadAnios = edadNum,
                        fotoRuta = fotoRuta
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
