package com.example.veterinariaasher

import android.content.Context
import com.example.veterinariaasher.data.local.VetDatabase
import com.example.veterinariaasher.data.remote.ApiConfig
import com.example.veterinariaasher.data.remote.CitaApi
import com.example.veterinariaasher.data.remote.ClimaApi
import com.example.veterinariaasher.data.remote.RetrofitClient
import com.example.veterinariaasher.data.repository.CitaRepository
import com.example.veterinariaasher.data.repository.ClimaRepository
import com.example.veterinariaasher.data.repository.MascotaRepository
import com.example.veterinariaasher.data.repository.UsuarioRepository
import com.example.veterinariaasher.data.session.SesionManager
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
