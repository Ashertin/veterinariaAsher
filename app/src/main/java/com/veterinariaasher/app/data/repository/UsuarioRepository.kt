package com.veterinariaasher.app.data.repository

import com.veterinariaasher.app.data.local.UsuarioDao
import com.veterinariaasher.app.data.local.UsuarioEntity
import com.veterinariaasher.app.data.session.SesionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

class UsuarioRepository(
    private val dao: UsuarioDao,
    private val sesion: SesionManager
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    val usuarioActivo: Flow<UsuarioEntity?> = sesion.usuarioId.flatMapLatest { id ->
        if (id == null) flowOf(null) else dao.observarPorId(id)
    }

    /** Crea los usuarios de prueba la primera vez que se abre la app. */
    suspend fun asegurarUsuariosDePrueba() {
        dao.insertarTodos(USUARIOS_DE_PRUEBA)
    }

    suspend fun iniciarSesion(usuario: String, clave: String): Result<UsuarioEntity> {
        asegurarUsuariosDePrueba()
        val encontrado = dao.buscarPorUsuario(usuario.trim().lowercase())
        return if (encontrado != null && encontrado.clave == clave) {
            sesion.iniciar(encontrado.id)
            Result.success(encontrado)
        } else {
            Result.failure(IllegalArgumentException("Usuario o contraseña incorrectos"))
        }
    }

    /** Crea una cuenta nueva y deja la sesión iniciada con ella. */
    suspend fun registrar(nombre: String, usuario: String, clave: String): Result<UsuarioEntity> {
        asegurarUsuariosDePrueba()
        val nuevo = UsuarioEntity(usuario = usuario.trim().lowercase(), clave = clave, nombre = nombre.trim())
        val id = dao.insertar(nuevo)
        if (id == -1L) return Result.failure(IllegalArgumentException("El usuario \"${nuevo.usuario}\" ya existe, elige otro"))
        sesion.iniciar(id.toInt())
        return Result.success(nuevo.copy(id = id.toInt()))
    }

    /** Usuarios registrados en este teléfono (panel del dueño). */
    val todos: Flow<List<UsuarioEntity>> = dao.observarTodos()

    fun cerrarSesion() = sesion.cerrar()

    companion object {
        val USUARIOS_DE_PRUEBA = listOf(
            UsuarioEntity(usuario = "asher", clave = "1234", nombre = "Asher"),
            UsuarioEntity(usuario = "maria", clave = "1234", nombre = "María")
        )
    }
}
