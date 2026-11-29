package com.veterinariaasher.app.ui.screens.citas

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veterinariaasher.app.data.remote.CitaDto
import com.veterinariaasher.app.data.remote.mensajeAmigable
import com.veterinariaasher.app.data.remote.PrestadorDto
import com.veterinariaasher.app.data.repository.CitaRepository
import com.veterinariaasher.app.data.repository.PrestadorRepository
import com.veterinariaasher.app.data.repository.MascotaRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed interface EstadoCitas {
    data object Cargando : EstadoCitas
    data class Listo(val citas: List<CitaDto>) : EstadoCitas
    data class Error(val mensaje: String) : EstadoCitas
}

class CitasViewModel(
    private val repo: CitaRepository,
    private val prestadores: PrestadorRepository,
    private val mascotas: MascotaRepository? = null
) : ViewModel() {
    /** Datos de contacto de cada prestador, por id (WhatsApp y redes para mostrar en la cita). */
    var contactos by mutableStateOf<Map<String, PrestadorDto>>(emptyMap()); private set

    var estado by mutableStateOf<EstadoCitas>(EstadoCitas.Cargando); private set
    var refrescando by mutableStateOf(false); private set
    var mensaje by mutableStateOf<String?>(null); private set
    /** Id de la cita que se está eliminando (bloquea el botón para no borrar dos veces). */
    var eliminando by mutableStateOf<String?>(null); private set

    fun cargar() {
        if (refrescando) return
        // Si ya hay datos se muestran mientras se actualizan
        if (estado !is EstadoCitas.Listo) estado = EstadoCitas.Cargando
        refrescando = true
        viewModelScope.launch {
            repo.listar()
                .onSuccess { lista ->
                    estado = EstadoCitas.Listo(lista)
                    // Lleva las redes actuales de cada mascota (Room) a sus citas, para que el prestador las vea
                    mascotas?.let { repoMascotas ->
                        val redes = repoMascotas.mascotas.first()
                            .associate { m -> m.nombre to listOf(m.tiktok, m.instagram, m.facebook, m.youtube) }
                        repo.sincronizarRedesMascotas(lista, redes)
                    }
                    // Si alguna cita es con un prestador, se traen sus datos de contacto
                    if (lista.any { it.prestadorId != null && it.prestadorId != PrestadorDto.CLINICA_ID }) {
                        prestadores.porId().onSuccess { contactos = it }
                    }
                }
                .onFailure {
                    val msg = it.mensajeAmigable()
                    if (estado is EstadoCitas.Listo) mensaje = msg else estado = EstadoCitas.Error(msg)
                }
            refrescando = false
        }
    }

    fun eliminar(cita: CitaDto) {
        val id = cita.id ?: return
        if (eliminando != null) return
        eliminando = id
        viewModelScope.launch {
            repo.eliminar(id)
                .onSuccess {
                    val actual = (estado as? EstadoCitas.Listo)?.citas.orEmpty()
                    estado = EstadoCitas.Listo(actual.filterNot { it.id == id })
                    mensaje = "Cita de ${cita.mascota} cancelada"
                }
                .onFailure { mensaje = "No se pudo cancelar: ${it.mensajeAmigable()}" }
            eliminando = null
        }
    }

    fun mensajeMostrado() { mensaje = null }
}
