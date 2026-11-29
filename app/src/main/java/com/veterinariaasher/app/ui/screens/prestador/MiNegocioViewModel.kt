package com.veterinariaasher.app.ui.screens.prestador

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veterinariaasher.app.data.remote.CitaDto
import com.veterinariaasher.app.data.remote.PrestadorDto
import com.veterinariaasher.app.data.remote.mensajeAmigable
import com.veterinariaasher.app.data.repository.CitaRepository
import com.veterinariaasher.app.data.repository.PrestadorRepository
import kotlinx.coroutines.launch

sealed interface EstadoNegocio {
    data object Cargando : EstadoNegocio
    /** El usuario aún no ofrece servicios */
    data object SinPerfil : EstadoNegocio
    data class Listo(val perfil: PrestadorDto, val agenda: List<CitaDto>) : EstadoNegocio
    data class Error(val mensaje: String) : EstadoNegocio
}

/** Perfil del prestador y su agenda de citas. */
class MiNegocioViewModel(
    private val prestadores: PrestadorRepository,
    private val citas: CitaRepository
) : ViewModel() {
    var estado by mutableStateOf<EstadoNegocio>(EstadoNegocio.Cargando); private set
    var mensaje by mutableStateOf<String?>(null); private set
    /** Id de la cita que se está actualizando (bloquea sus botones) */
    var actualizando by mutableStateOf<String?>(null); private set
    var eliminando by mutableStateOf(false); private set

    fun cargar() {
        if (estado !is EstadoNegocio.Listo) estado = EstadoNegocio.Cargando
        viewModelScope.launch {
            val perfil = prestadores.miPerfil().getOrElse {
                estado = EstadoNegocio.Error(it.mensajeAmigable()); return@launch
            }
            if (perfil?.id == null) { estado = EstadoNegocio.SinPerfil; return@launch }
            citas.agenda(perfil.id)
                .onSuccess { estado = EstadoNegocio.Listo(perfil, it) }
                .onFailure { estado = EstadoNegocio.Error(it.mensajeAmigable()) }
        }
    }

    fun cambiarEstado(cita: CitaDto, nuevo: String) {
        val listo = estado as? EstadoNegocio.Listo ?: return
        val miId = listo.perfil.id ?: return
        if (actualizando != null) return
        actualizando = cita.id
        viewModelScope.launch {
            citas.cambiarEstadoComoPrestador(cita, miId, nuevo)
                .onSuccess { act ->
                    estado = listo.copy(agenda = listo.agenda.map { if (it.id == act.id) act else it })
                    mensaje = "Cita de ${cita.mascota}: $nuevo"
                }
                .onFailure { mensaje = "No se pudo actualizar: ${it.mensajeAmigable()}" }
            actualizando = null
        }
    }

    fun eliminarPerfil() {
        val listo = estado as? EstadoNegocio.Listo ?: return
        if (eliminando) return
        eliminando = true
        viewModelScope.launch {
            prestadores.eliminar(listo.perfil)
                .onSuccess { estado = EstadoNegocio.SinPerfil; mensaje = "Tu perfil de prestador fue eliminado" }
                .onFailure { mensaje = "No se pudo eliminar: ${it.mensajeAmigable()}" }
            eliminando = false
        }
    }

    fun mensajeMostrado() { mensaje = null }
}
