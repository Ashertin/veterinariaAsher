package com.veterinariaasher.app.data.model

import java.util.Calendar
import kotlin.math.*

/**
 * Veterinaria real de Pereira para emergencias.
 * Datos verificados en la página oficial de cada clínica (noviembre de 2026).
 * Las coordenadas son aproximadas (barrio o avenida) salvo cuando la clínica publica su ubicación.
 */
data class Veterinaria(
    val nombre: String,
    val direccion: String,
    /** null si no se conoce la ubicación (p. ej. veterinario a domicilio registrado en la app) */
    val lat: Double?,
    val lon: Double?,
    /** Números de WhatsApp con indicativo de país, sin + ni espacios (ej. 573001234567) */
    val whatsapp: List<String>,
    val telefono: String? = null,
    val horarioTexto: String,
    /** true si la clínica anuncia atención de urgencias las 24 horas */
    val urgencias24h: Boolean = false,
    /** Por día (Calendar.MONDAY..SUNDAY) la hora de apertura y cierre en minutos; null = horario sin confirmar */
    val horario: Map<Int, IntRange>? = null,
    val fuente: String,
    /** true si es un veterinario verificado que se registró en la app */
    val registradoEnApp: Boolean = false
) {
    /** true / false, o null si no se conoce el horario. */
    fun abiertaAhora(ahora: Calendar = Calendar.getInstance()): Boolean? {
        if (urgencias24h) return true
        val h = horario ?: return null
        val rango = h[ahora.get(Calendar.DAY_OF_WEEK)] ?: return false
        val minutos = ahora.get(Calendar.HOUR_OF_DAY) * 60 + ahora.get(Calendar.MINUTE)
        return minutos in rango
    }

    /** Distancia en km (fórmula de Haversine), o null si no se conoce su ubicación. */
    fun distanciaKm(lat2: Double, lon2: Double): Double? {
        val lat = lat ?: return null
        val lon = lon ?: return null
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat)
        val dLon = Math.toRadians(lon2 - lon)
        val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return 2 * r * asin(sqrt(a))
    }
}

private fun horas(desde: Int, hasta: Int) = (desde * 60)..(hasta * 60)
private val LUN_SAB = listOf(Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY, Calendar.SATURDAY)
private val MAR_DOM = listOf(Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY)

object VeterinariasPereira {
    /** Centro de Pereira (Plaza de Bolívar), para el mapa cuando no hay ubicación. */
    const val CENTRO_LAT = 4.8133
    const val CENTRO_LON = -75.6961

    val lista = listOf(
        Veterinaria(
            nombre = "MascoVet Clínica Veterinaria",
            direccion = "Av. Santander #2E-41, vía a Kennedy",
            lat = 4.8078, lon = -75.6738,
            whatsapp = listOf("573126128385", "573217924092"),
            horarioTexto = "Urgencias 24 horas · Clínica lun–sáb 9 a. m.–6 p. m.",
            urgencias24h = true,
            fuente = "veterinariamascovet.com"
        ),
        Veterinaria(
            nombre = "Animales Mágicos",
            direccion = "Carrera 12 #1a-07, Popular Modelo",
            lat = 4.8084, lon = -75.6803,
            whatsapp = listOf("573116790321"),
            telefono = "6063441113",
            horarioTexto = "Todos los días, las 24 horas",
            urgencias24h = true,
            fuente = "veterinariaanimalesmagicos.com"
        ),
        Veterinaria(
            nombre = "ASVET Sede Pereira",
            direccion = "Carrera 12B #08-48, Los Rosales",
            lat = 4.8085, lon = -75.6864,
            whatsapp = listOf("573007493929"),
            horarioTexto = "Horario por confirmar: escríbeles por WhatsApp",
            fuente = "asvets.com"
        ),
        Veterinaria(
            nombre = "Clinimascotas",
            direccion = "Carrera 2 #25-64, Centro",
            lat = 4.8196, lon = -75.7000,
            whatsapp = listOf("573219269095"),
            horarioTexto = "Martes a domingo, 8 a. m.–9 p. m.",
            horario = MAR_DOM.associateWith { horas(8, 21) },
            fuente = "clinimascotas.com.co"
        ),
        Veterinaria(
            nombre = "Veterinaria Felican",
            direccion = "Calle 32 #8-17, piso 2",
            lat = 4.81449, lon = -75.70531,
            whatsapp = listOf("573188041816", "573157296833"),
            horarioTexto = "Lunes a sábado, 8 a. m.–7 p. m.",
            horario = LUN_SAB.associateWith { horas(8, 19) },
            fuente = "veterinariafelican.com"
        )
    )

    /**
     * Orden para una emergencia: primero las abiertas ahora, luego las de horario
     * desconocido y al final las cerradas; dentro de cada grupo, la más cercana primero.
     */
    fun ordenadas(
        lat: Double?,
        lon: Double?,
        ahora: Calendar = Calendar.getInstance(),
        registradas: List<Veterinaria> = emptyList()
    ): List<Veterinaria> =
        (lista + registradas).sortedWith(
            compareBy<Veterinaria>({
                when (it.abiertaAhora(ahora)) { true -> 0; null -> 1; false -> 2 }
            }, {
                if (lat != null && lon != null) it.distanciaKm(lat, lon) ?: Double.MAX_VALUE else 0.0
            })
        )
}
