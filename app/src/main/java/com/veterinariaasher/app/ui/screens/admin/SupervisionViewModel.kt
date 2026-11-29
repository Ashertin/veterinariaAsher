package com.veterinariaasher.app.ui.screens.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veterinariaasher.app.data.local.UsuarioEntity
import com.veterinariaasher.app.data.remote.CitaDto
import com.veterinariaasher.app.data.remote.PrestadorDto
import com.veterinariaasher.app.data.remote.mensajeAmigable
import com.veterinariaasher.app.data.remote.prestadorReal
import com.veterinariaasher.app.data.repository.CitaRepository
import com.veterinariaasher.app.data.repository.PrestadorRepository
import com.veterinariaasher.app.data.repository.UsuarioRepository
import com.veterinariaasher.app.data.session.Roles
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Tipo de cuenta para mostrar en el panel. */
data class RolCuenta(val emoji: String, val texto: String, val color: Color)

/** Datos del panel del dueño. */
data class DatosSupervision(val citas: List<CitaDto>, val prestadores: List<PrestadorDto>) {
    val hoy: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val citasHoy get() = citas.count { it.fecha == hoy }
    val pendientes get() = prestadores.count { it.esVeterinario && it.estado == PrestadorDto.ESTADO_PENDIENTE }
    val mias get() = citas.count { it.prestadorReal == PrestadorDto.CLINICA_ID }

    /** Usuario que agendó -> número de citas */
    val clientes: List<Pair<String, Int>>
        get() = citas.groupingBy { it.usuario }.eachCount().toList().sortedByDescending { it.second }

    /** Tipo de cuenta: dueño, veterinario o cuidador (servidores) o usuario (cliente). */
    fun rol(usuario: String): RolCuenta {
        if (Roles.esDueno(usuario)) return RolCuenta("👑", "Dueño", Color(0xFF0D9DB1))
        val p = prestadores.firstOrNull { it.usuario == usuario }
            ?: return RolCuenta("👤", "Usuario", Color(0xFF90A4AE))
        val estado = when (p.estado) {
            PrestadorDto.ESTADO_VERIFICADO -> "verificado"
            PrestadorDto.ESTADO_PENDIENTE -> "en revisión"
            PrestadorDto.ESTADO_RECHAZADO -> if (p.esVeterinario) "rechazado" else "suspendido"
            else -> "activo"
        }
        return if (p.esVeterinario) RolCuenta("🩺", "Servidor · Veterinario $estado", Color(0xFF2E7D32))
        else RolCuenta("🐾", "Servidor · Cuidador $estado", Color(0xFFE08A1E))
    }

    fun nombrePrestador(c: CitaDto): String =
        if (c.prestadorReal == PrestadorDto.CLINICA_ID) "Veterinaria Asher (tú)"
        else prestadores.firstOrNull { it.id == c.prestadorId }?.nombre ?: c.prestadorNombre ?: "Prestador eliminado"
}

sealed interface EstadoSupervision {
    data object Cargando : EstadoSupervision
    data class Listo(val datos: DatosSupervision) : EstadoSupervision
    data class Error(val mensaje: String) : EstadoSupervision
}

class SupervisionViewModel(
    private val citas: CitaRepository,
    private val prestadores: PrestadorRepository,
    usuarios: UsuarioRepository
) : ViewModel() {
    var estado by mutableStateOf<EstadoSupervision>(EstadoSupervision.Cargando); private set
    var mensaje by mutableStateOf<String?>(null); private set
    /** id de la cita o prestador que se está actualizando */
    var ocupado by mutableStateOf<String?>(null); private set

    /** Usuarios registrados en este teléfono (las cuentas viven en cada dispositivo). */
    val usuariosLocales: StateFlow<List<UsuarioEntity>> =
        usuarios.todos.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun cargar() {
        if (estado !is EstadoSupervision.Listo) estado = EstadoSupervision.Cargando
        viewModelScope.launch {
            val c = async { citas.todasComoDueno() }
            val p = async { prestadores.todosComoDueno() }
            val rc = c.await()
            val rp = p.await()
            val error = rc.exceptionOrNull() ?: rp.exceptionOrNull()
            estado = if (error != null) {
                if (estado is EstadoSupervision.Listo) { mensaje = error.mensajeAmigable(); estado }
                else EstadoSupervision.Error(error.mensajeAmigable())
            } else EstadoSupervision.Listo(DatosSupervision(rc.getOrThrow(), rp.getOrThrow()))
        }
    }

    fun cambiarEstadoCita(cita: CitaDto, nuevo: String) {
        val listo = estado as? EstadoSupervision.Listo ?: return
        if (ocupado != null) return
        ocupado = cita.id
        viewModelScope.launch {
            citas.cambiarEstadoComoDueno(cita, nuevo)
                .onSuccess { act ->
                    estado = EstadoSupervision.Listo(listo.datos.copy(citas = listo.datos.citas.map { if (it.id == act.id) act else it }))
                    mensaje = "Cita de ${cita.mascota}: $nuevo"
                }
                .onFailure { mensaje = "No se pudo actualizar: ${it.mensajeAmigable()}" }
            ocupado = null
        }
    }

    fun cambiarEstadoPrestador(p: PrestadorDto, nuevo: String) {
        val listo = estado as? EstadoSupervision.Listo ?: return
        if (ocupado != null) return
        ocupado = p.id
        viewModelScope.launch {
            prestadores.cambiarEstadoComoDueno(p, nuevo)
                .onSuccess { act ->
                    estado = EstadoSupervision.Listo(listo.datos.copy(prestadores = listo.datos.prestadores.map { if (it.id == act.id) act else it }))
                    mensaje = when (nuevo) {
                        PrestadorDto.ESTADO_VERIFICADO -> "✅ ${p.nombre} quedó verificado"
                        PrestadorDto.ESTADO_RECHAZADO -> if (p.esVeterinario) "❌ ${p.nombre} fue rechazado" else "⛔ ${p.nombre} fue suspendido"
                        else -> "${p.nombre}: perfil activo"
                    }
                }
                .onFailure { mensaje = "No se pudo actualizar: ${it.mensajeAmigable()}" }
            ocupado = null
        }
    }

    fun mensajeMostrado() { mensaje = null }
}
