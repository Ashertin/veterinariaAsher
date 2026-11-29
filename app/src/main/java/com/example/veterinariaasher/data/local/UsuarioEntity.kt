package com.example.veterinariaasher.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Usuario local de la app (autenticación básica, sin tokens)
@Entity(tableName = "usuarios", indices = [Index(value = ["usuario"], unique = true)])
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val usuario: String,
    val clave: String,
    val nombre: String
)
