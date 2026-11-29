package com.veterinariaasher.app

import com.veterinariaasher.app.data.remote.CitaApi
import com.veterinariaasher.app.data.remote.CitaDto
import com.veterinariaasher.app.data.remote.RetrofitClient
import com.veterinariaasher.app.data.remote.mensajeAmigable
import com.veterinariaasher.app.data.repository.CitaRepository
import com.veterinariaasher.app.data.repository.HorarioOcupadoException
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/** Verifica que el CRUD de citas envía las peticiones correctas (servidor simulado). */
class CitaRepositoryTest {
    private lateinit var servidor: MockWebServer
    private lateinit var repo: CitaRepository
    private var usuario: String? = "asher"

    @Before
    fun preparar() {
        servidor = MockWebServer().apply { start() }
        val api = RetrofitClient.crear(servidor.url("/api/v1/").toString()).create(CitaApi::class.java)
        repo = CitaRepository(api, apiConfigurada = true) { usuario }
    }

    @After
    fun cerrar() = servidor.shutdown()

    private fun json(code: Int, body: String) =
        MockResponse().setResponseCode(code).setHeader("Content-Type", "application/json").setBody(body)

    @Test
    fun listar_filtraPorUsuarioYOrdenaPorFecha() = runTest {
        servidor.enqueue(json(200, """[
            {"id":"2","usuario":"asher","mascota":"Toby","servicio":"Vacunación","fecha":"2026-12-10","hora":"09:00"},
            {"id":"1","usuario":"asher","mascota":"Luna","servicio":"Cirugía","fecha":"2026-12-05","hora":"08:00"},
            {"id":"3","usuario":"maria","mascota":"Michi","servicio":"Laboratorio","fecha":"2026-12-01","hora":"08:00"}
        ]"""))

        val citas = repo.listar().getOrThrow()

        val pedido = servidor.takeRequest()
        assertEquals("GET", pedido.method)
        assertEquals("/api/v1/citas?usuario=asher", pedido.path)
        assertEquals(listOf("1", "2"), citas.map { it.id }) // sin la cita de maria, en orden
    }

    @Test
    fun listar_404DeMockApiEsListaVacia() = runTest {
        servidor.enqueue(json(404, "\"Not found\""))
        assertTrue(repo.listar().getOrThrow().isEmpty())
    }

    @Test
    fun guardar_nuevaRevisaHorarioYHacePostConElUsuarioActivo() = runTest {
        servidor.enqueue(json(200, "[]")) // nadie tiene ese horario
        servidor.enqueue(json(201, """{"id":"7","usuario":"asher","mascota":"Toby"}"""))

        val creada = repo.guardar(CitaDto(mascota = "Toby", usuario = "otro", fecha = "2026-12-05", hora = "10:00")).getOrThrow()

        assertEquals("/api/v1/citas?fecha=2026-12-05", servidor.takeRequest().path)
        val pedido = servidor.takeRequest()
        assertEquals("POST", pedido.method)
        assertEquals("/api/v1/citas", pedido.path)
        assertTrue(pedido.body.readUtf8().contains("\"usuario\":\"asher\""))
        assertEquals("7", creada.id)
    }

    @Test
    fun guardar_existenteHacePutAunqueSuPropiaHoraEsteOcupada() = runTest {
        // La única cita a esa hora es la misma que se edita: no cuenta como choque
        servidor.enqueue(json(200, """[{"id":"7","usuario":"asher","fecha":"2026-12-05","hora":"10:00"}]"""))
        servidor.enqueue(json(200, """{"id":"7","usuario":"asher","mascota":"Toby","hora":"10:00"}"""))

        repo.guardar(CitaDto(id = "7", mascota = "Toby", fecha = "2026-12-05", hora = "10:00")).getOrThrow()

        servidor.takeRequest() // consulta de horarios
        val pedido = servidor.takeRequest()
        assertEquals("PUT", pedido.method)
        assertEquals("/api/v1/citas/7", pedido.path)
    }

    @Test
    fun guardar_horarioTomadoPorOtroUsuarioNoCreaLaCita() = runTest {
        servidor.enqueue(json(200, """[{"id":"3","usuario":"maria","fecha":"2026-12-05","hora":"10:00"}]"""))

        val resultado = repo.guardar(CitaDto(mascota = "Toby", fecha = "2026-12-05", hora = "10:00"))

        assertTrue(resultado.exceptionOrNull() is HorarioOcupadoException)
        assertEquals(1, servidor.requestCount) // nunca se envió el POST
    }

    @Test
    fun horasOcupadas_soloDeEsaFechaExacta() = runTest {
        servidor.enqueue(json(200, """[
            {"id":"1","usuario":"maria","fecha":"2026-12-05","hora":"08:00"},
            {"id":"2","usuario":"pepe","fecha":"2026-12-05","hora":"15:00"},
            {"id":"3","usuario":"pepe","fecha":"2026-12-050","hora":"09:00"}
        ]"""))

        val horas = repo.horasOcupadas("2026-12-05").getOrThrow()

        assertEquals(setOf("08:00", "15:00"), horas)
    }

    @Test
    fun eliminar_haceDelete() = runTest {
        servidor.enqueue(json(200, """{"id":"7"}"""))

        assertTrue(repo.eliminar("7").isSuccess)

        val pedido = servidor.takeRequest()
        assertEquals("DELETE", pedido.method)
        assertEquals("/api/v1/citas/7", pedido.path)
    }

    @Test
    fun obtener_citaDeOtroUsuarioFalla() = runTest {
        servidor.enqueue(json(200, """{"id":"3","usuario":"maria"}"""))
        assertTrue(repo.obtener("3").isFailure)
    }

    @Test
    fun sinInternet_mensajeClaro() = runTest {
        servidor.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        val error = repo.listar().exceptionOrNull()
        assertNotNull(error)
        assertTrue(error!!.mensajeAmigable().contains("Sin conexión"))
    }

    @Test
    fun sinSesion_noConsultaElServidor() = runTest {
        usuario = null
        assertTrue(repo.listar().isFailure)
        assertEquals(0, servidor.requestCount)
    }

    @Test
    fun redesDeLaMascota_viajanConLaCitaYSoloSalenLasQueExisten() = runTest {
        val cita = CitaDto(mascota = "Luna", fecha = "2026-12-05", hora = "10:00",
            mascotaInstagram = "https://www.instagram.com/luna", mascotaTiktok = "", mascotaYoutube = null)
        assertEquals(listOf("Instagram"), cita.redesMascota().map { it.first.nombre })

        servidor.enqueue(json(200, "[]"))
        servidor.enqueue(json(201, """{"id":"8"}"""))
        repo.guardar(cita).getOrThrow()
        servidor.takeRequest() // consulta de horarios
        assertTrue(servidor.takeRequest().body.readUtf8().contains("\"mascotaInstagram\":\"https://www.instagram.com/luna\""))
    }

    @Test
    fun sincronizarRedes_actualizaSoloCitasPropiasQueCambiaron() = runTest {
        val vieja = CitaDto(id = "3", usuario = "asher", mascota = "Luna", prestadorId = "1")
        val alDia = CitaDto(id = "4", usuario = "asher", mascota = "Toby", mascotaInstagram = "https://www.instagram.com/toby")
        val ajena = CitaDto(id = "5", usuario = "maria", mascota = "Luna")
        servidor.enqueue(json(200, """{"id":"3"}"""))

        val n = repo.sincronizarRedesMascotas(
            listOf(vieja, alDia, ajena),
            mapOf(
                "Luna" to listOf("https://www.tiktok.com/@luna", null, null, null),
                "Toby" to listOf(null, "https://www.instagram.com/toby", null, null)
            )
        ).getOrThrow()

        assertEquals(1, n) // solo la cita vieja de Luna; Toby ya estaba al día y la de maria no se toca
        val pedido = servidor.takeRequest()
        assertEquals("PUT", pedido.method)
        assertEquals("/api/v1/citas/3", pedido.path)
        assertTrue(pedido.body.readUtf8().contains("\"mascotaTiktok\":\"https://www.tiktok.com/@luna\""))
    }
}
