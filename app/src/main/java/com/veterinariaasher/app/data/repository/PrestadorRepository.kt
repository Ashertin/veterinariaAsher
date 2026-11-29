package com.veterinariaasher.app.data.repository

import com.veterinariaasher.app.data.model.CatalogoServicios
import com.veterinariaasher.app.data.model.Veterinaria
import com.veterinariaasher.app.data.remote.PrestadorApi
import com.veterinariaasher.app.data.remote.PrestadorDto
import com.veterinariaasher.app.data.remote.PrestadorDto.Companion.ESTADO_ACTIVO
import com.veterinariaasher.app.data.remote.PrestadorDto.Companion.ESTADO_PENDIENTE
import com.veterinariaasher.app.data.remote.PrestadorDto.Companion.ESTADO_VERIFICADO
import retrofit2.HttpException

/**
 * Veterinarios y cuidadores registrados en la app.
 * Un veterinario nuevo queda PENDIENTE: solo la Veterinaria Asher puede marcarlo como
 * VERIFICADO (desde MockAPI) después de revisar su tarjeta profesional.
 */
class PrestadorRepository(
    private val api: PrestadorApi,
    /** Avisa si el usuario tiene (true) o no (false) perfil de prestador, para adaptar la navegación. */
    private val alConocerPerfil: (usuario: String, esPrestador: Boolean) -> Unit = { _, _ -> },
    private val usuarioActivo: suspend () -> String?
) {
    /** Todos los prestadores por id (para mostrar el contacto del prestador en las citas del cliente). */
    suspend fun porId(): Result<Map<String, PrestadorDto>> = runCatching {
        vacioSi404 { api.listar() }.filter { it.id != null }.associateBy { it.id!! }
    }

    private suspend fun usuarioActual(): String =
        usuarioActivo() ?: throw IllegalStateException("No hay sesión activa")

    private suspend fun <T> vacioSi404(bloque: suspend () -> List<T>): List<T> = try {
        bloque()
    } catch (e: HttpException) {
        // MockAPI responde 404 si el recurso o el filtro no tienen resultados
        if (e.code() == 404) emptyList() else throw e
    }

    /** Quienes pueden atender ese servicio: la Veterinaria Asher (si lo presta) y los prestadores habilitados. */
    suspend fun paraServicio(nombreServicio: String): Result<List<PrestadorDto>> = runCatching {
        val servicio = CatalogoServicios.porNombre(nombreServicio)
            ?: return@runCatching emptyList()
        val clinica = listOf(PrestadorDto.CLINICA).filter { it.puedeOfrecer(servicio) }
        val registrados = vacioSi404 { api.listar() }
            .filter { it.id != null && it.puedeOfrecer(servicio) }
            .sortedWith(compareByDescending<PrestadorDto> { it.verificado }.thenBy { it.nombre.lowercase() })
        clinica + registrados
    }

    /** Directorio público: veterinarios verificados y cuidadores activos (nunca los que están en revisión). */
    suspend fun directorio(): Result<List<PrestadorDto>> = runCatching {
        vacioSi404 { api.listar() }
            .filter { it.id != null && (it.verificado || (!it.esVeterinario && it.estado == ESTADO_ACTIVO)) }
            .sortedWith(compareByDescending<PrestadorDto> { it.esVeterinario }.thenBy { it.nombre.lowercase() })
    }

    /** Perfil público de un prestador. */
    suspend fun perfil(id: String): Result<PrestadorDto> = runCatching {
        if (id == PrestadorDto.CLINICA_ID) PrestadorDto.CLINICA else api.obtener(id)
    }

    /** Veterinarios verificados que marcaron "Atiendo urgencias", listos para la pantalla de Emergencia. */
    suspend fun paraEmergencias(): Result<List<Veterinaria>> = runCatching {
        vacioSi404 { api.listar() }
            .filter { it.apareceEnEmergencias }
            .map { p ->
                Veterinaria(
                    nombre = p.nombre,
                    direccion = listOf(
                        p.direccion.ifBlank { if (p.aDomicilio) "Atiende a domicilio" else "" },
                        p.barrio
                    ).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "Pereira" },
                    lat = null, lon = null,
                    whatsapp = listOf(p.whatsapp),
                    horarioTexto = p.horarioUrgencias.ifBlank { if (p.urgencias24h) "Urgencias 24 horas" else "Horario por confirmar" },
                    urgencias24h = p.urgencias24h,
                    fuente = "Veterinario verificado por Veterinaria Asher",
                    registradoEnApp = true
                )
            }
    }

    /** Perfil de prestador del usuario activo, o null si no tiene. */
    suspend fun miPerfil(): Result<PrestadorDto?> = runCatching {
        val usuario = usuarioActual()
        vacioSi404 { api.porUsuario(usuario) }.firstOrNull { it.usuario == usuario }
            .also { alConocerPerfil(usuario, it != null) }
    }

    /**
     * Crea o actualiza el perfil del usuario activo.
     * El estado lo decide la app, nunca el formulario: así nadie se auto-verifica.
     */
    suspend fun guardar(perfil: PrestadorDto, anterior: PrestadorDto?): Result<PrestadorDto> = runCatching {
        val usuario = usuarioActual()
        check(anterior == null || anterior.usuario == usuario) { "Este perfil pertenece a otro usuario" }
        val estado = when {
            !perfil.esVeterinario -> ESTADO_ACTIVO
            // Conserva la verificación si no cambió el tipo ni la tarjeta profesional
            anterior?.estado == ESTADO_VERIFICADO && anterior.esVeterinario &&
                anterior.tarjetaProfesional == perfil.tarjetaProfesional -> ESTADO_VERIFICADO
            else -> ESTADO_PENDIENTE
        }
        val propio = perfil.copy(usuario = usuario, estado = estado)
        val id = anterior?.id
        (if (id == null) api.crear(propio.copy(id = null)) else api.actualizar(id, propio.copy(id = id)))
            .also { alConocerPerfil(usuario, true) }
    }

    suspend fun eliminar(perfil: PrestadorDto): Result<Unit> = runCatching {
        check(perfil.usuario == usuarioActual()) { "Este perfil pertenece a otro usuario" }
        val r = api.eliminar(perfil.id ?: return@runCatching)
        if (!r.isSuccessful) throw HttpException(r)
        alConocerPerfil(perfil.usuario, false)
    }
}
