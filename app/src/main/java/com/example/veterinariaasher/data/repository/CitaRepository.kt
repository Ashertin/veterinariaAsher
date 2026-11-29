package com.example.veterinariaasher.data.repository

import com.example.veterinariaasher.data.remote.ApiConfig
import com.example.veterinariaasher.data.remote.CitaApi
import com.example.veterinariaasher.data.remote.CitaDto
import retrofit2.HttpException

/**
 * Citas guardadas en el servidor (MockAPI). Cada cita lleva el usuario que la creó
 * y la consulta se filtra por él, así un usuario nunca ve las citas de otro.
 */
class CitaRepository(
    private val api: CitaApi,
    private val apiConfigurada: Boolean = ApiConfig.mockApiConfigurada,
    /** Devuelve el nombre de usuario de la sesión activa (null si no hay sesión). */
    private val usuarioActivo: suspend () -> String?
) {
    private suspend fun usuarioActual(): String =
        usuarioActivo() ?: throw IllegalStateException("No hay sesión activa")

    private fun verificarConfiguracion() {
        check(apiConfigurada) {
            "Falta configurar la URL de MockAPI en data/remote/ApiConfig.kt"
        }
    }

    suspend fun listar(): Result<List<CitaDto>> = runCatching {
        verificarConfiguracion()
        val usuario = usuarioActual()
        try {
            api.listar(usuario)
                .filter { it.usuario == usuario } // doble verificación del dueño
                .sortedWith(compareBy({ it.fecha }, { it.hora }))
        } catch (e: HttpException) {
            // MockAPI responde 404 cuando el filtro no tiene resultados: es una lista vacía
            if (e.code() == 404) emptyList() else throw e
        }
    }

    suspend fun obtener(id: String): Result<CitaDto> = runCatching {
        verificarConfiguracion()
        val cita = api.obtener(id)
        check(cita.usuario == usuarioActual()) { "Esta cita pertenece a otro usuario" }
        cita
    }

    suspend fun guardar(cita: CitaDto): Result<CitaDto> = runCatching {
        verificarConfiguracion()
        val propia = cita.copy(usuario = usuarioActual())
        if (propia.id == null) api.crear(propia) else api.actualizar(propia.id, propia)
    }

    suspend fun eliminar(id: String): Result<Unit> = runCatching {
        verificarConfiguracion()
        val respuesta = api.eliminar(id)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }
}
