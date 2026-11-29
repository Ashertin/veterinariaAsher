package com.example.veterinariaasher

import android.content.Context
import com.example.veterinariaasher.data.local.VetDatabase
import com.example.veterinariaasher.data.repository.MascotaRepository
import com.example.veterinariaasher.data.repository.UsuarioRepository
import com.example.veterinariaasher.data.session.SesionManager

/** Contenedor manual de dependencias: crea una sola vez la base de datos y los repositorios. */
class AppContainer(context: Context) {
    private val db = VetDatabase.obtener(context)
    val sesion = SesionManager(context)

    val usuarioRepository = UsuarioRepository(db.usuarioDao(), sesion)
    val mascotaRepository = MascotaRepository(db.mascotaDao(), sesion)
}
