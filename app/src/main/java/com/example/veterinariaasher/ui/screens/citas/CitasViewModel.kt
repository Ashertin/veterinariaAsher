package com.example.veterinariaasher.ui.screens.citas

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinariaasher.data.remote.CitaDto
import com.example.veterinariaasher.data.remote.mensajeAmigable
import com.example.veterinariaasher.data.repository.CitaRepository
import kotlinx.coroutines.launch

sealed interface EstadoCitas {
    data object Cargando : EstadoCitas
    data class Listo(val citas: List<CitaDto>) : EstadoCitas
    data class Error(val mensaje: String) : EstadoCitas
}

class CitasViewModel(private val repo: CitaRepository) : ViewModel() {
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
                .onSuccess { estado = EstadoCitas.Listo(it) }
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
