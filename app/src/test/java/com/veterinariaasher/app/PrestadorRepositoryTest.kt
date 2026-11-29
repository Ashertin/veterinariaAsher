package com.veterinariaasher.app

import com.veterinariaasher.app.data.remote.CitaApi
import com.veterinariaasher.app.data.remote.PrestadorApi
import com.veterinariaasher.app.data.remote.PrestadorDto
import com.veterinariaasher.app.data.remote.PrestadorDto.Companion.ESTADO_ACTIVO
import com.veterinariaasher.app.data.remote.PrestadorDto.Companion.ESTADO_PENDIENTE
import com.veterinariaasher.app.data.remote.PrestadorDto.Companion.ESTADO_VERIFICADO
import com.veterinariaasher.app.data.remote.PrestadorDto.Companion.TIPO_CUIDADOR
import com.veterinariaasher.app.data.remote.PrestadorDto.Companion.TIPO_VETERINARIO
import com.veterinariaasher.app.data.remote.RetrofitClient
import com.veterinariaasher.app.data.repository.CitaRepository
import com.veterinariaasher.app.data.repository.PrestadorRepository
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/** Reglas de veterinarios y cuidadores contra un servidor simulado. */
class PrestadorRepositoryTest {
    private lateinit var servidor: MockWebServer
    private lateinit var repo: PrestadorRepository
    private lateinit var citas: CitaRepository

    @Before
    fun preparar() {
        servidor = MockWebServer().apply { start() }
        val retrofit = RetrofitClient.crear(servidor.url("/api/v1/").toString())
        repo = PrestadorRepository(retrofit.create(PrestadorApi::class.java)) { "dra_luz" }
        citas = CitaRepository(retrofit.create(CitaApi::class.java), apiConfigurada = true) { "asher" }
    }

    @After
    fun cerrar() = servidor.shutdown()

    private fun json(body: String, code: Int = 200) =
        MockResponse().setResponseCode(code).setHeader("Content-Type", "application/json").setBody(body)

    private val LISTA = """[
      {"id":"1","usuario":"dra_luz","nombre":"Dra. Luz","tipo":"VETERINARIO","servicios":["Consulta General","Peluquería Canina"],
       "whatsapp":"573001112233","estado":"PENDIENTE","atiendeUrgencias":true,"urgencias24h":true},
      {"id":"2","usuario":"dr_juan","nombre":"Dr. Juan","tipo":"VETERINARIO","servicios":["Consulta General"],
       "whatsapp":"573004445566","estado":"VERIFICADO","atiendeUrgencias":true,"urgencias24h":false,"horarioUrgencias":"6 p. m. a 10 p. m."},
      {"id":"3","usuario":"pepa","nombre":"Pepa Paseos","tipo":"CUIDADOR","servicios":["Paseo canino","Peluquería Canina"],
       "whatsapp":"573007778899","estado":"ACTIVO","cedula":"1088123456","aDomicilio":true}
    ]"""

    @Test
    fun consultaMedica_soloClinicaYVeterinariosVerificados() = runTest {
        servidor.enqueue(json(LISTA))
        val nombres = repo.paraServicio("Consulta General").getOrThrow().map { it.nombre }
        assertEquals(listOf("Veterinaria Asher", "Dr. Juan"), nombres) // la Dra. Luz sigue en revisión
    }

    @Test
    fun peluqueria_incluyeCuidadoresYVeterinariosEnRevision() = runTest {
        servidor.enqueue(json(LISTA))
        val nombres = repo.paraServicio("Peluquería Canina").getOrThrow().map { it.nombre }
        assertTrue(nombres.containsAll(listOf("Veterinaria Asher", "Pepa Paseos", "Dra. Luz")))
    }

    @Test
    fun paseo_noLoOfreceLaClinica() = runTest {
        servidor.enqueue(json(LISTA))
        assertEquals(listOf("Pepa Paseos"), repo.paraServicio("Paseo canino").getOrThrow().map { it.nombre })
    }

    @Test
    fun emergencias_soloVeterinariosVerificadosQueAtiendenUrgencias() = runTest {
        servidor.enqueue(json(LISTA))
        val urgencias = repo.paraEmergencias().getOrThrow()
        assertEquals(listOf("Dr. Juan"), urgencias.map { it.nombre })
        assertEquals("6 p. m. a 10 p. m.", urgencias[0].horarioTexto)
        assertTrue(urgencias[0].registradoEnApp)
    }

    @Test
    fun veterinarioNuevo_quedaPendienteAunqueIntenteAutoVerificarse() = runTest {
        servidor.enqueue(json("""{"id":"9","estado":"PENDIENTE"}""", 201))
        repo.guardar(PrestadorDto(nombre = "Dra. Luz", tipo = TIPO_VETERINARIO, estado = ESTADO_VERIFICADO), anterior = null).getOrThrow()
        val cuerpo = servidor.takeRequest().body.readUtf8()
        assertTrue(cuerpo.contains("\"estado\":\"$ESTADO_PENDIENTE\""))
        assertTrue(cuerpo.contains("\"usuario\":\"dra_luz\""))
    }

    @Test
    fun veterinarioVerificado_conservaVerificacionSiNoCambiaLaTarjeta() = runTest {
        val antes = PrestadorDto(id = "1", usuario = "dra_luz", tipo = TIPO_VETERINARIO, tarjetaProfesional = "TP123", estado = ESTADO_VERIFICADO)
        servidor.enqueue(json("""{"id":"1"}"""))
        repo.guardar(antes.copy(descripcion = "Nueva", estado = ESTADO_ACTIVO), antes).getOrThrow()
        assertTrue(servidor.takeRequest().body.readUtf8().contains("\"estado\":\"$ESTADO_VERIFICADO\""))

        servidor.enqueue(json("""{"id":"1"}"""))
        repo.guardar(antes.copy(tarjetaProfesional = "OTRA9"), antes).getOrThrow()
        assertTrue(servidor.takeRequest().body.readUtf8().contains("\"estado\":\"$ESTADO_PENDIENTE\""))
    }

    @Test
    fun cuidador_quedaActivoDeInmediato() = runTest {
        servidor.enqueue(json("""{"id":"5"}""", 201))
        repo.guardar(PrestadorDto(nombre = "Pepa", tipo = TIPO_CUIDADOR, estado = ESTADO_PENDIENTE), null).getOrThrow()
        assertTrue(servidor.takeRequest().body.readUtf8().contains("\"estado\":\"$ESTADO_ACTIVO\""))
    }

    @Test
    fun noSePuedeEditarElPerfilDeOtroUsuario() = runTest {
        val ajeno = PrestadorDto(id = "2", usuario = "dr_juan", tipo = TIPO_VETERINARIO)
        assertTrue(repo.guardar(ajeno, ajeno).isFailure)
        assertEquals(0, servidor.requestCount)
    }

    @Test
    fun horariosOcupados_sonPorPrestador() = runTest {
        val dia = """[
          {"id":"1","fecha":"2026-12-05","hora":"08:00"},
          {"id":"2","fecha":"2026-12-05","hora":"09:00","prestadorId":"3"},
          {"id":"3","fecha":"2026-12-05","hora":"10:00","prestadorId":"3","estado":"Cancelada por el prestador"}
        ]"""
        servidor.enqueue(json(dia))
        assertEquals(setOf("08:00"), citas.horasOcupadas("2026-12-05", PrestadorDto.CLINICA_ID).getOrThrow())
        servidor.enqueue(json(dia))
        // La cita cancelada por el prestador libera su hora
        assertEquals(setOf("09:00"), citas.horasOcupadas("2026-12-05", "3").getOrThrow())
    }

    @Test
    fun agenda_soloCambiaEstadoDeCitasPropias() = runTest {
        val ajena = com.veterinariaasher.app.data.remote.CitaDto(id = "7", prestadorId = "otro")
        assertTrue(citas.cambiarEstadoComoPrestador(ajena, "3", CitaRepository.ESTADO_ATENDIDA).isFailure)
        assertEquals(0, servidor.requestCount)
    }

    @Test
    fun directorio_muestraVerificadosYCuidadoresPeroNoLosQueEstanEnRevision() = runTest {
        servidor.enqueue(json(LISTA))
        val nombres = repo.directorio().getOrThrow().map { it.nombre }
        assertEquals(listOf("Dr. Juan", "Pepa Paseos"), nombres) // veterinarios primero; la Dra. Luz sigue en revisión
    }

    @Test
    fun perfilDeLaClinica_noConsultaElServidor() = runTest {
        assertEquals("Veterinaria Asher", repo.perfil(PrestadorDto.CLINICA_ID).getOrThrow().nombre)
        assertEquals(0, servidor.requestCount)
    }

    private fun comoDueno(): Pair<PrestadorRepository, CitaRepository> {
        val retrofit = RetrofitClient.crear(servidor.url("/api/v1/").toString())
        return PrestadorRepository(retrofit.create(PrestadorApi::class.java)) { "asher" } to
            CitaRepository(retrofit.create(CitaApi::class.java), apiConfigurada = true) { "asher" }
    }

    @Test
    fun soloElDuenoPuedeVerificar() = runTest {
        val vet = PrestadorDto(id = "1", usuario = "dra_luz", tipo = TIPO_VETERINARIO, estado = ESTADO_PENDIENTE)
        // dra_luz (no es la dueña) intenta verificarse
        assertTrue(repo.cambiarEstadoComoDueno(vet, ESTADO_VERIFICADO).isFailure)
        assertTrue(repo.todosComoDueno().isFailure)
        assertEquals(0, servidor.requestCount)

        val (dueno, _) = comoDueno()
        servidor.enqueue(json("""{"id":"1","estado":"VERIFICADO"}"""))
        dueno.cambiarEstadoComoDueno(vet, ESTADO_VERIFICADO).getOrThrow()
        val pedido = servidor.takeRequest()
        assertEquals("PUT", pedido.method)
        assertTrue(pedido.body.readUtf8().contains("\"estado\":\"$ESTADO_VERIFICADO\""))
    }

    @Test
    fun cuidadorNoSePuedeVerificarComoVeterinario() = runTest {
        val (dueno, _) = comoDueno()
        val cuidador = PrestadorDto(id = "3", usuario = "pepa", tipo = TIPO_CUIDADOR, estado = ESTADO_ACTIVO)
        assertTrue(dueno.cambiarEstadoComoDueno(cuidador, ESTADO_VERIFICADO).isFailure)
    }

    @Test
    fun cuidadorSuspendidoSigueSuspendidoAlEditar() = runTest {
        val antes = PrestadorDto(id = "3", usuario = "dra_luz", tipo = TIPO_CUIDADOR, estado = PrestadorDto.ESTADO_RECHAZADO)
        servidor.enqueue(json("""{"id":"3"}"""))
        repo.guardar(antes.copy(descripcion = "Ya me porto bien"), antes).getOrThrow()
        assertTrue(servidor.takeRequest().body.readUtf8().contains("\"estado\":\"${PrestadorDto.ESTADO_RECHAZADO}\""))
    }

    @Test
    fun duenoVeTodasLasCitasYSoloGestionaLasDeLaClinica() = runTest {
        // Un usuario normal no puede ver todas las citas (y no se consulta el servidor)
        val cliente = CitaRepository(
            RetrofitClient.crear(servidor.url("/api/v1/").toString()).create(CitaApi::class.java),
            apiConfigurada = true
        ) { "maria" }
        assertTrue(cliente.todasComoDueno().isFailure)
        assertEquals(0, servidor.requestCount)

        val (_, citasDueno) = comoDueno()
        servidor.enqueue(json("""[{"id":"1","usuario":"luna","fecha":"2026-12-01","hora":"08:00","prestadorId":"3"},
                                  {"id":"2","usuario":"maria","fecha":"2026-11-30","hora":"09:00"}]"""))
        val todas = citasDueno.todasComoDueno().getOrThrow()
        assertEquals(listOf("2", "1"), todas.map { it.id })
        assertEquals("/api/v1/citas", servidor.takeRequest().path)

        // La cita con un prestador la gestiona el prestador, no el dueño
        assertTrue(citasDueno.cambiarEstadoComoDueno(todas[1], CitaRepository.ESTADO_ATENDIDA).isFailure)
        servidor.enqueue(json("""{"id":"2","estado":"Atendida"}"""))
        assertTrue(citasDueno.cambiarEstadoComoDueno(todas[0], CitaRepository.ESTADO_ATENDIDA).isSuccess)
    }

    @Test
    fun lasCuentasDeUsuarioNuncaAparecenComoPrestadores() = runTest {
        val conCuentas = """[
          {"id":"1","usuario":"pepa","nombre":"Pepa Paseos","tipo":"CUIDADOR","servicios":["Paseo canino"],"estado":"ACTIVO"},
          {"id":"2","registro":"cuenta","usuario":"pepa","nombre":"Pepa","clave":"pbkdf2${'$'}x"},
          {"id":"3","registro":"cuenta","usuario":"dra_luz","nombre":"Luz","clave":"pbkdf2${'$'}y"}
        ]"""
        servidor.enqueue(json(conCuentas))
        assertEquals(listOf("Pepa Paseos"), repo.directorio().getOrThrow().map { it.nombre })
        servidor.enqueue(json(conCuentas))
        assertEquals(listOf("Pepa Paseos"), repo.paraServicio("Paseo canino").getOrThrow().map { it.nombre })
        // dra_luz solo tiene cuenta, no perfil de prestador
        servidor.enqueue(json(conCuentas))
        assertNull(repo.miPerfil().getOrThrow())
    }
}
