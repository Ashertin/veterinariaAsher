package com.veterinariaasher.app

import android.content.Context
import com.veterinariaasher.app.data.local.TituloLocal
import com.veterinariaasher.app.data.local.VetDatabase
import com.veterinariaasher.app.data.remote.ApiConfig
import com.veterinariaasher.app.data.remote.CitaApi
import com.veterinariaasher.app.data.remote.ClimaApi
import com.veterinariaasher.app.data.remote.PrestadorApi
import com.veterinariaasher.app.data.remote.UsuarioApi
import com.veterinariaasher.app.data.remote.RetrofitClient
import com.veterinariaasher.app.data.repository.CitaRepository
import com.veterinariaasher.app.data.repository.ClimaRepository
import com.veterinariaasher.app.data.repository.MascotaRepository
import com.veterinariaasher.app.data.repository.PrestadorRepository
import com.veterinariaasher.app.data.repository.UsuarioRepository
import com.veterinariaasher.app.data.session.ModoPrestador
import com.veterinariaasher.app.data.session.PreferenciaTema
import com.veterinariaasher.app.data.session.SesionManager
import kotlinx.coroutines.flow.first

/** Contenedor manual de dependencias: crea una sola vez la base de datos, Retrofit y los repositorios. */
class AppContainer(context: Context) {
    private val db = VetDatabase.obtener(context)
    val sesion = SesionManager(context)
    val tituloLocal = TituloLocal(context)
    val modoPrestador = ModoPrestador(context)
    val preferenciaTema = PreferenciaTema(context)

    private val mockApi = RetrofitClient.crear(ApiConfig.MOCKAPI_BASE_URL)
    private val citaApi: CitaApi = mockApi.create(CitaApi::class.java)
    private val prestadorApi: PrestadorApi = mockApi.create(PrestadorApi::class.java)
    private val climaApi: ClimaApi = RetrofitClient.crear(ClimaApi.BASE_URL).create(ClimaApi::class.java)

    val usuarioRepository = UsuarioRepository(db.usuarioDao(), sesion, mockApi.create(UsuarioApi::class.java))
    val mascotaRepository = MascotaRepository(db.mascotaDao(), sesion)
    val citaRepository = CitaRepository(citaApi) { usuarioRepository.usuarioActivo.first()?.usuario }
    val climaRepository = ClimaRepository(climaApi)
    val prestadorRepository = PrestadorRepository(prestadorApi, modoPrestador::guardar) {
        usuarioRepository.usuarioActivo.first()?.usuario
    }
}
