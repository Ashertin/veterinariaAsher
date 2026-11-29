package com.veterinariaasher.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Mascota registrada por un usuario. Cada usuario solo ve las suyas.
@Entity(
    tableName = "mascotas",
    foreignKeys = [ForeignKey(
        entity = UsuarioEntity::class,
        parentColumns = ["id"],
        childColumns = ["usuarioId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("usuarioId")]
)
data class MascotaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val usuarioId: Int,
    val nombre: String,
    val especie: String,
    val raza: String,
    // La columna conserva su nombre original para no perder los datos ya guardados
    @ColumnInfo(name = "edadAnios") val edad: Int,
    /** "Días", "Meses" o "Años" */
    @ColumnInfo(defaultValue = "Años") val unidadEdad: String = "Años",
    val fotoRuta: String? = null,
    // Perfiles de la mascota en redes sociales (enlaces completos, opcionales)
    val tiktok: String? = null,
    val instagram: String? = null,
    val facebook: String? = null,
    val youtube: String? = null
)
