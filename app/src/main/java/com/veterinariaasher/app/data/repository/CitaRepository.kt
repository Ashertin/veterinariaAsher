package com.veterinariaasher.app.data.repository

import com.veterinariaasher.app.data.remote.ApiConfig
import com.veterinariaasher.app.data.remote.CitaApi
import com.veterinariaasher.app.data.remote.CitaDto
import com.veterinariaasher.app.data.remote.PrestadorDto
import com.veterinariaasher.app.data.remote.prestadorReal
import com.veterinariaasher.app.data.session.Roles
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
     * Horas ya reservadas ese día con ese prestador, por CUALQUIER usuario
     * (cada prestador atiende una cita por horario).
     * [excepto] es el id de la cita que se está editando, para no bloquear su propia hora.
     * Solo se usan las horas: los datos de otros usuarios nunca se muestran.
     */
    suspend fun horasOcupadas(
        fecha: String,
        prestadorId: String = PrestadorDto.CLINICA_ID,
        excepto: String? = null
    ): Result<Set<String>> = runCatching {
        verificarConfiguracion()
        consultarOcupadas(fecha, prestadorId, excepto)
    }

    private suspend fun consultarOcupadas(fecha: String, prestadorId: String, excepto: String?): Set<String> = try {
        api.porFecha(fecha)
            .filter { it.fecha == fecha && it.prestadorReal == prestadorId && it.id != excepto } // MockAPI filtra por coincidencia parcial
            .filter { it.estado != ESTADO_CANCELADA }
            .map { it.hora }
            .toSet()
    } catch (e: HttpException) {
        if (e.code() == 404) emptySet() else throw e
    }

    suspend fun guardar(cita: CitaDto): Result<CitaDto> = runCatching {
        verificarConfiguracion()
        val propia = cita.copy(usuario = usuarioActual())
        // Se vuelve a revisar justo antes de enviar, por si otra persona tomó el horario
        if (propia.hora in consultarOcupadas(propia.fecha, propia.prestadorReal, propia.id)) {
            throw HorarioOcupadoException(propia.fecha, propia.hora)
        }
        if (propia.id == null) api.crear(propia) else api.actualizar(propia.id, propia)
    }

    /** Citas que los clientes reservaron con este prestador (su agenda). */
    /**
     * Actualiza en el servidor las redes de la mascota guardadas en las citas del usuario activo,
     * para que el prestador vea las redes actuales (también en citas agendadas antes).
     * [redesPorMascota]: nombre de la mascota -> (tiktok, instagram, facebook, youtube).
     * Devuelve cuántas citas se actualizaron.
     */
    suspend fun sincronizarRedesMascotas(
        citas: List<CitaDto>,
        redesPorMascota: Map<String, List<String?>>
    ): Result<Int> = runCatching {
        verificarConfiguracion()
        val usuario = usuarioActual()
        var cambiadas = 0
        citas.filter { it.usuario == usuario && it.id != null }.forEach { c ->
            val r = redesPorMascota[c.mascota] ?: return@forEach
            val actual = listOf(c.mascotaTiktok, c.mascotaInstagram, c.mascotaFacebook, c.mascotaYoutube)
                .map { it?.takeIf(String::isNotBlank) }
            val nuevas = r.map { it?.takeIf(String::isNotBlank) }
            if (actual != nuevas) {
                api.actualizar(c.id!!, c.copy(
                    mascotaTiktok = nuevas[0], mascotaInstagram = nuevas[1],
                    mascotaFacebook = nuevas[2], mascotaYoutube = nuevas[3]
                ))
                cambiadas++
            }
        }
        cambiadas
    }

    private suspend fun exigirDueno() =
        check(Roles.esDueno(usuarioActual())) { "Solo el dueño de la Veterinaria Asher puede hacer esto" }

    /** Panel del dueño: todas las citas de todos los usuarios y prestadores. */
    suspend fun todasComoDueno(): Result<List<CitaDto>> = runCatching {
        verificarConfiguracion()
        exigirDueno()
        try {
            api.todas().sortedWith(compareBy({ it.fecha }, { it.hora }))
        } catch (e: HttpException) {
            if (e.code() == 404) emptyList() else throw e
        }
    }

    /** El dueño gestiona las citas de la Veterinaria Asher (las de otros prestadores solo las ve). */
    suspend fun cambiarEstadoComoDueno(cita: CitaDto, estado: String): Result<CitaDto> = runCatching {
        verificarConfiguracion()
        exigirDueno()
        check(cita.prestadorReal == PrestadorDto.CLINICA_ID) { "Esa cita la gestiona su prestador" }
        api.actualizar(checkNotNull(cita.id) { "Cita sin id" }, cita.copy(estado = estado))
    }

    suspend fun agenda(prestadorId: String): Result<List<CitaDto>> = runCatching {
        verificarConfiguracion()
        try {
            api.porPrestador(prestadorId)
                .filter { it.prestadorId == prestadorId }
                .sortedWith(compareBy({ it.fecha }, { it.hora }))
        } catch (e: HttpException) {
            if (e.code() == 404) emptyList() else throw e
        }
    }

    /**
     * El prestador cambia el estado de una cita de su agenda (Confirmada, Atendida, Cancelada).
     * No toca los demás datos ni el usuario dueño de la cita.
     */
    suspend fun cambiarEstadoComoPrestador(cita: CitaDto, miPrestadorId: String, estado: String): Result<CitaDto> = runCatching {
        verificarConfiguracion()
        val id = checkNotNull(cita.id) { "Cita sin id" }
        check(cita.prestadorId == miPrestadorId) { "Esta cita no es de tu agenda" }
        api.actualizar(id, cita.copy(estado = estado))
    }

    suspend fun eliminar(id: String): Result<Unit> = runCatching {
        verificarConfiguracion()
        val respuesta = api.eliminar(id)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }

    companion object {
        const val ESTADO_PENDIENTE = "Pendiente"
        const val ESTADO_CONFIRMADA = "Confirmada"
        const val ESTADO_ATENDIDA = "Atendida"
        const val ESTADO_CANCELADA = "Cancelada por el prestador"
    }
}
