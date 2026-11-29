package com.example.veterinariaasher.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [UsuarioEntity::class, MascotaEntity::class],
    version = 3,
    exportSchema = false
)
abstract class VetDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun mascotaDao(): MascotaDao

    companion object {
        /** v3: la edad puede estar en días, meses o años. Conserva las mascotas existentes. */
        val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE mascotas ADD COLUMN unidadEdad TEXT NOT NULL DEFAULT 'Años'")
            }
        }

        @Volatile
        private var instancia: VetDatabase? = null

        fun obtener(context: Context): VetDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    VetDatabase::class.java,
                    "vetcare.db"
                )
                    .addMigrations(MIGRACION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instancia = it }
            }
    }
}
