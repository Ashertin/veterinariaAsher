package com.example.veterinariaasher

import com.example.veterinariaasher.data.model.VeterinariasPereira
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar

class VeterinariasTest {

    private fun dia(diaSemana: Int, hora: Int): Calendar = Calendar.getInstance().apply {
        set(2026, Calendar.NOVEMBER, 29, hora, 0) // 29 nov 2026 es domingo
        set(Calendar.DAY_OF_WEEK, diaSemana)
    }

    private fun vet(nombre: String) = VeterinariasPereira.lista.first { it.nombre.startsWith(nombre) }

    @Test
    fun todasTienenWhatsAppConIndicativoDeColombia() {
        VeterinariasPereira.lista.forEach { v ->
            assertTrue(v.nombre, v.whatsapp.isNotEmpty())
            v.whatsapp.forEach { assertTrue("$it de ${v.nombre}", it.matches(Regex("57[3]\\d{9}"))) }
        }
    }

    @Test
    fun horarios() {
        assertEquals(true, vet("Animales").abiertaAhora(dia(Calendar.SUNDAY, 3)))   // 24 h
        assertEquals(false, vet("Veterinaria Felican").abiertaAhora(dia(Calendar.SUNDAY, 10))) // cierra domingos
        assertEquals(true, vet("Veterinaria Felican").abiertaAhora(dia(Calendar.MONDAY, 10)))
        assertEquals(false, vet("Clinimascotas").abiertaAhora(dia(Calendar.MONDAY, 10)))     // cierra lunes
        assertNull(vet("ASVET").abiertaAhora(dia(Calendar.MONDAY, 10)))                     // sin confirmar
    }

    @Test
    fun deMadrugadaPrimeroLas24HorasYLuegoLaMasCercana() {
        // Junto a Felican (centro) a las 3 a. m.: Felican está más cerca pero cerrada
        val orden = VeterinariasPereira.ordenadas(4.8145, -75.7053, dia(Calendar.TUESDAY, 3))
        assertTrue(orden[0].urgencias24h && orden[1].urgencias24h)
        assertEquals("ASVET Sede Pereira", orden[2].nombre) // horario desconocido antes que las cerradas
        assertTrue(orden.drop(3).all { it.abiertaAhora(dia(Calendar.TUESDAY, 3)) == false })
    }

    @Test
    fun deDiaLaMasCercanaAbiertaVaPrimero() {
        val orden = VeterinariasPereira.ordenadas(4.8145, -75.7053, dia(Calendar.TUESDAY, 10))
        assertEquals("Veterinaria Felican", orden[0].nombre)
    }
}
