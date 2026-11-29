package com.example.veterinariaasher

import com.example.veterinariaasher.data.remote.ClimaApi
import com.example.veterinariaasher.data.remote.ClimaActual
import com.example.veterinariaasher.data.remote.RetrofitClient
import com.example.veterinariaasher.data.repository.ClimaRepository
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test

class ClimaRepositoryTest {

    private fun clima(temp: Double = 20.0, humedad: Int = 60, lluvia: Double = 0.0, codigo: Int = 1, uv: Double = 2.0) =
        ClimaActual("2026-11-28T10:00", temp, temp, humedad, lluvia, codigo, uv)

    @Test
    fun calor_daAlertaDeGolpeDeCalor() {
        val consejos = ClimaRepository.consejos(clima(temp = 31.0))
        assertTrue(consejos.any { it.titulo.contains("golpe de calor") })
    }

    @Test
    fun humedadAlta_sugierePeluqueria() {
        val consejo = ClimaRepository.consejos(clima(humedad = 90)).first { it.titulo.startsWith("Humedad") }
        assertEquals("Peluquería Canina", consejo.servicio)
    }

    @Test
    fun climaNormal_recomiendaPaseo() {
        val consejos = ClimaRepository.consejos(clima())
        assertEquals(1, consejos.size)
        assertTrue(consejos[0].titulo.contains("pasear"))
    }

    @Test
    fun leeRespuestaRealDeOpenMeteo() = runTest {
        val servidor = MockWebServer().apply { start() }
        servidor.enqueue(MockResponse().setHeader("Content-Type", "application/json").setBody("""
            {"latitude":4.81,"longitude":-75.71,
             "current":{"time":"2026-11-28T21:30","interval":900,"temperature_2m":20.3,"apparent_temperature":21.0,
                        "relative_humidity_2m":81,"precipitation":0.00,"weather_code":1,"uv_index":0.00},
             "daily":{"time":["2026-11-28","2026-11-29","2026-11-30"],"weather_code":[3,61,80],
                      "temperature_2m_max":[25.1,24.0,23.5],"temperature_2m_min":[16.2,16.0,15.8],
                      "precipitation_probability_max":[40,85,70]}}
        """.trimIndent()))
        val api = RetrofitClient.crear(servidor.url("/").toString()).create(ClimaApi::class.java)

        val r = ClimaRepository(api).pronostico().getOrThrow()

        val pedido = servidor.takeRequest()
        assertTrue(pedido.path!!.startsWith("/v1/forecast?latitude=4.8133&longitude=-75.6961"))
        assertEquals(20.3, r.current!!.temperatura, 0.01)
        assertEquals(81, r.current!!.humedad)
        assertEquals(3, r.daily!!.time.size)
        assertEquals(85, r.daily!!.probLluvia[1])
        servidor.shutdown()
    }
}
