package com.veterinariaasher.app

import android.content.Context
import com.veterinariaasher.app.data.local.VetDatabase
import com.veterinariaasher.app.data.remote.ApiConfig
import com.veterinariaasher.app.data.remote.CitaApi
import com.veterinariaasher.app.data.remote.ClimaApi
import com.veterinariaasher.app.data.remote.RetrofitClient
import com.veterinariaasher.app.data.repository.CitaRepository
import com.veterinariaasher.app.data.repository.ClimaRepository
import com.veterinariaasher.app.data.repository.MascotaRepository
import com.veterinariaasher.app.data.repository.UsuarioRepository
import com.veterinariaasher.app.data.session.SesionManager
import kotlinx.coroutines.flow.first

/** Contenedor manual de dependencias: crea una sola vez la base de datos, Retrofit y los repositorios. */
class AppContainer(context: Context) {
    private val db = VetDatabase.obtener(context)
    val sesion = SesionManager(context)

    private val citaApi: CitaApi = RetrofitClient.crear(ApiConfig.MOCKAPI_BASE_URL).create(CitaApi::class.java)
    private val climaApi: ClimaApi = RetrofitClient.crear(ClimaApi.BASE_URL).create(ClimaApi::class.java)

    val usuarioRepository = UsuarioRepository(db.usuarioDao(), sesion)
    val mascotaRepository = MascotaRepository(db.mascotaDao(), sesion)
    val citaRepository = CitaRepository(citaApi) { usuarioRepository.usuarioActivo.first()?.usuario }
    val climaRepository = ClimaRepository(climaApi)
}
