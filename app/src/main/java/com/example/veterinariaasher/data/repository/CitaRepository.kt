package com.example.veterinariaasher.data.repository

import com.example.veterinariaasher.data.remote.ApiConfig
import com.example.veterinariaasher.data.remote.CitaApi
import com.example.veterinariaasher.data.remote.CitaDto
import retrofit2.HttpException

class HorarioOcupadoException(fecha: String, hora: String) :
    Exception("El horario de las $hora del $fecha ya fue reservado. Elige otra hora.")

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

    /**
     * Horas ya reservadas ese día por CUALQUIER usuario (la veterinaria atiende una cita por horario).
     * [excepto] es el id de la cita que se está editando, para no bloquear su propia hora.
     * Solo se usan las horas: los datos de otros usuarios nunca se muestran.
     */
    suspend fun horasOcupadas(fecha: String, excepto: String? = null): Result<Set<String>> = runCatching {
        verificarConfiguracion()
        consultarOcupadas(fecha, excepto)
    }

    private suspend fun consultarOcupadas(fecha: String, excepto: String?): Set<String> = try {
        api.porFecha(fecha)
            .filter { it.fecha == fecha && it.id != excepto } // MockAPI filtra por coincidencia parcial
            .map { it.hora }
            .toSet()
    } catch (e: HttpException) {
        if (e.code() == 404) emptySet() else throw e
    }

    suspend fun guardar(cita: CitaDto): Result<CitaDto> = runCatching {
        verificarConfiguracion()
        val propia = cita.copy(usuario = usuarioActual())
        // Se vuelve a revisar justo antes de enviar, por si otra persona tomó el horario
        if (propia.hora in consultarOcupadas(propia.fecha, propia.id)) {
            throw HorarioOcupadoException(propia.fecha, propia.hora)
        }
        if (propia.id == null) api.crear(propia) else api.actualizar(propia.id, propia)
    }

    suspend fun eliminar(id: String): Result<Unit> = runCatching {
        verificarConfiguracion()
        val respuesta = api.eliminar(id)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }
}
