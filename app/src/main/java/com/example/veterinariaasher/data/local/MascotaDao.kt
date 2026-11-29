package com.example.veterinariaasher.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MascotaDao {
    @Query("SELECT * FROM mascotas WHERE usuarioId = :usuarioId ORDER BY nombre COLLATE NOCASE")
    fun observarDeUsuario(usuarioId: Int): Flow<List<MascotaEntity>>

    @Query("SELECT * FROM mascotas WHERE id = :id AND usuarioId = :usuarioId")
    suspend fun buscar(id: Int, usuarioId: Int): MascotaEntity?

    @Insert
    suspend fun insertar(mascota: MascotaEntity): Long

    @Update
    suspend fun actualizar(mascota: MascotaEntity)

    @Delete
    suspend fun eliminar(mascota: MascotaEntity)
}
