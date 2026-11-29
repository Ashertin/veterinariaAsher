package com.veterinariaasher.app.data.repository

import com.veterinariaasher.app.data.local.UsuarioDao
import com.veterinariaasher.app.data.local.UsuarioEntity
import com.veterinariaasher.app.data.remote.REGISTRO_CUENTA
import com.veterinariaasher.app.data.remote.UsuarioApi
import com.veterinariaasher.app.data.remote.UsuarioDto
import com.veterinariaasher.app.data.session.Claves
import com.veterinariaasher.app.data.session.Sesion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

/**
 * Cuentas de usuario.
 * - El servidor (MockAPI, recurso "usuarios") es la fuente principal: así se puede entrar desde cualquier teléfono.
 * - Room guarda una copia para iniciar sesión sin internet y para los datos locales (mascotas).
 * - Las contraseñas se guardan siempre como hash PBKDF2 (nunca en texto plano).
 * - Las cuentas creadas antes en un teléfono se suben solas la primera vez que inician sesión.
 */
class UsuarioRepository(
    private val dao: UsuarioDao,
    private val sesion: Sesion,
    private val api: UsuarioApi? = null
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    val usuarioActivo: Flow<UsuarioEntity?> = sesion.usuarioId.flatMapLatest { id ->
        if (id == null) flowOf(null) else dao.observarPorId(id)
    }

    /** Usuarios guardados en este teléfono (panel del dueño). */
    val todos: Flow<List<UsuarioEntity>> = dao.observarTodos()

    /** Crea los usuarios de prueba en el teléfono la primera vez que se abre la app. */
    suspend fun asegurarUsuariosDePrueba() = withContext(Dispatchers.Default) {
        val faltan = USUARIOS_DE_PRUEBA.filter { dao.buscarPorUsuario(it.usuario) == null }
        if (faltan.isNotEmpty()) dao.insertarTodos(faltan.map { it.copy(clave = Claves.hash(it.clave)) })
    }

    private fun normalizar(usuario: String) = usuario.trim().lowercase()

    /** Busca la cuenta en el servidor. null = no existe. Lanza IOException si no hay internet. */
    private suspend fun buscarRemoto(usuario: String): UsuarioDto? {
        val api = api ?: return null
        return try {
            api.buscar(usuario)
                .firstOrNull { it.usuario == usuario && it.registro == REGISTRO_CUENTA } // MockAPI filtra por coincidencia parcial
        } catch (e: HttpException) {
            if (e.code() == 404) null else throw e
        }
    }

    /** Guarda o actualiza la copia local de la cuenta y devuelve su id local. */
    private suspend fun guardarLocal(usuario: String, nombre: String, claveHash: String): UsuarioEntity {
        val local = dao.buscarPorUsuario(usuario)
        return if (local == null) {
            val nuevo = UsuarioEntity(usuario = usuario, clave = claveHash, nombre = nombre)
            nuevo.copy(id = dao.insertar(nuevo).toInt())
        } else {
            val act = local.copy(clave = claveHash, nombre = nombre.ifBlank { local.nombre })
            if (act != local) dao.actualizar(act)
            act
        }
    }

    private fun incorrecto() = IllegalArgumentException("Usuario o contraseña incorrectos")

    suspend fun iniciarSesion(usuario: String, clave: String): Result<UsuarioEntity> = withContext(Dispatchers.Default) { runCatching {
        asegurarUsuariosDePrueba()
        val u = normalizar(usuario)
        val local = dao.buscarPorUsuario(u)

        val remoto = try {
            buscarRemoto(u)
        } catch (e: IOException) {
            // Sin internet: se entra con la copia guardada en este teléfono
            if (local != null && Claves.verificar(clave, local.clave)) {
                sesion.iniciar(local.id)
                return@runCatching local
            }
            throw IOException("Sin conexión. Para entrar desde este teléfono por primera vez necesitas internet.")
        }

        val entidad = if (remoto != null) {
            // La cuenta del servidor manda (puede haber cambiado la contraseña en otro teléfono)
            if (!Claves.verificar(clave, remoto.clave)) throw incorrecto()
            guardarLocal(u, remoto.nombre, remoto.clave)
        } else {
            // No existe en el servidor: cuenta antigua de este teléfono → se sube con la clave cifrada
            if (local == null || !Claves.verificar(clave, local.clave)) throw incorrecto()
            val hash = if (Claves.esHash(local.clave)) local.clave else Claves.hash(clave)
            runCatching { api?.crear(UsuarioDto(usuario = u, nombre = local.nombre, clave = hash)) }
            guardarLocal(u, local.nombre, hash)
        }
        sesion.iniciar(entidad.id)
        entidad
    } }

    /** Crea una cuenta nueva (en el servidor y en el teléfono) y deja la sesión iniciada. */
    suspend fun registrar(nombre: String, usuario: String, clave: String): Result<UsuarioEntity> = withContext(Dispatchers.Default) { runCatching {
        asegurarUsuariosDePrueba()
        val u = normalizar(usuario)
        val yaExiste = IllegalArgumentException("El usuario \"$u\" ya existe, elige otro")
        if (dao.buscarPorUsuario(u) != null) throw yaExiste
        val hash = Claves.hash(clave)
        if (api != null) {
            val remoto = try {
                buscarRemoto(u)
            } catch (e: IOException) {
                throw IOException("Necesitas internet para crear tu cuenta (así podrás entrar desde cualquier teléfono).")
            }
            if (remoto != null) throw yaExiste
            try {
                api.crear(UsuarioDto(usuario = u, nombre = nombre.trim(), clave = hash))
            } catch (e: HttpException) {
                throw IllegalStateException(
                    if (e.code() == 404) "El servidor aún no tiene el recurso \"prestadores\" (créalo en MockAPI)"
                    else "No se pudo crear la cuenta en el servidor (error ${e.code()})"
                )
            }
        }
        val entidad = guardarLocal(u, nombre.trim(), hash)
        sesion.iniciar(entidad.id)
        entidad
    } }

    /** Cambia la contraseña del usuario activo en el servidor y en el teléfono. */
    suspend fun cambiarClave(actual: String, nueva: String): Result<Unit> = withContext(Dispatchers.Default) { runCatching {
        val yo = usuarioActivo.first() ?: throw IllegalStateException("No hay sesión activa")
        require(nueva.length >= 4) { "La nueva contraseña debe tener al menos 4 caracteres" }
        val remoto = try {
            buscarRemoto(yo.usuario)
        } catch (e: IOException) {
            throw IOException("Necesitas internet para cambiar la contraseña.")
        }
        val guardada = remoto?.clave ?: yo.clave
        if (!Claves.verificar(actual, guardada)) throw IllegalArgumentException("La contraseña actual no es correcta")
        val hash = Claves.hash(nueva)
        if (api != null) {
            if (remoto?.id != null) api.actualizar(remoto.id, remoto.copy(clave = hash))
            else api.crear(UsuarioDto(usuario = yo.usuario, nombre = yo.nombre, clave = hash))
        }
        guardarLocal(yo.usuario, yo.nombre, hash)
        Unit
    } }

    fun cerrarSesion() = sesion.cerrar()

    companion object {
        /** Contraseñas de prueba en claro solo aquí; se guardan cifradas. */
        val USUARIOS_DE_PRUEBA = listOf(
            UsuarioEntity(usuario = "asher", clave = "1234", nombre = "Asher"),
            UsuarioEntity(usuario = "maria", clave = "1234", nombre = "María")
        )
    }
}
