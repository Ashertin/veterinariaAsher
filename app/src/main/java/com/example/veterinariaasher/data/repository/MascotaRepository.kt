package com.example.veterinariaasher.data.repository

import com.example.veterinariaasher.data.local.MascotaDao
import com.example.veterinariaasher.data.local.MascotaEntity
import com.example.veterinariaasher.data.session.SesionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

/** Todas las operaciones usan el usuario activo, así nunca se mezclan datos entre usuarios. */
class MascotaRepository(
    private val dao: MascotaDao,
    private val sesion: SesionManager
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    val mascotas: Flow<List<MascotaEntity>> = sesion.usuarioId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else dao.observarDeUsuario(id)
    }

    private fun usuarioActual(): Int =
        sesion.usuarioId.value ?: throw IllegalStateException("No hay sesión activa")

    suspend fun buscar(id: Int): MascotaEntity? = dao.buscar(id, usuarioActual())

    suspend fun guardar(mascota: MascotaEntity) {
        val propia = mascota.copy(usuarioId = usuarioActual())
        if (propia.id == 0) dao.insertar(propia) else dao.actualizar(propia)
    }

    suspend fun eliminar(mascota: MascotaEntity) = dao.eliminar(mascota)
}
