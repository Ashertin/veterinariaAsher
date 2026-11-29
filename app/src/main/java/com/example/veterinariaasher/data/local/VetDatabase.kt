package com.example.veterinariaasher.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [UsuarioEntity::class, MascotaEntity::class],
    version = 2,
    exportSchema = false
)
abstract class VetDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun mascotaDao(): MascotaDao

    companion object {
        @Volatile
        private var instancia: VetDatabase? = null

        fun obtener(context: Context): VetDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    VetDatabase::class.java,
                    "vetcare.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instancia = it }
            }
    }
}
