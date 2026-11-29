package com.example.veterinariaasher.data.repository

import com.example.veterinariaasher.data.remote.ClimaActual
import com.example.veterinariaasher.data.remote.ClimaApi
import com.example.veterinariaasher.data.remote.ClimaRespuesta

/** Recomendación para el dueño según el clima, con un servicio sugerido opcional. */
data class Consejo(val emoji: String, val titulo: String, val detalle: String, val servicio: String? = null)

class ClimaRepository(private val api: ClimaApi) {

    suspend fun pronostico(): Result<ClimaRespuesta> = runCatching { api.pronostico() }

    companion object {
        /** Traduce el clima actual en cuidados concretos para perros y gatos. */
        fun consejos(c: ClimaActual): List<Consejo> = buildList {
            if (c.temperatura >= 28 || c.sensacion >= 30) add(
                Consejo("🥵", "Riesgo de golpe de calor",
                    "Pasea antes de las 9 a.m. o después de las 5 p.m., deja agua fresca y nunca dejes a tu mascota en el carro.")
            )
            if ((c.uv ?: 0.0) >= 6) add(
                Consejo("☀️", "Índice UV alto (${c.uv?.toInt()})",
                    "Evita el sol de 10 a.m. a 3 p.m. Las mascotas de pelo claro o corto pueden quemarse en nariz y orejas.")
            )
            if (c.precipitation > 0 || c.codigo in CODIGOS_LLUVIA) add(
                Consejo("🌧️", "Está lloviendo",
                    "Seca bien a tu mascota al volver, sobre todo entre los dedos, para evitar hongos.")
            )
            if (c.humedad >= 85) add(
                Consejo("💧", "Humedad alta (${c.humedad}%)",
                    "La humedad favorece hongos en piel y oídos. Un baño medicado ayuda a prevenirlos.",
                    servicio = "Peluquería Canina")
            )
            if (c.temperatura <= 12) add(
                Consejo("🥶", "Hace frío",
                    "Abriga a cachorros, mascotas pequeñas y mayores. Si tose o estornuda, agenda una consulta.",
                    servicio = "Consulta General")
            )
            if (isEmpty()) add(
                Consejo("🐕", "Buen clima para pasear",
                    "Aprovecha para un paseo largo. Recuerda llevar agua y bolsas.")
            )
        }

        private val CODIGOS_LLUVIA = setOf(51, 53, 55, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99)

        fun descripcion(codigo: Int): Pair<String, String> = when (codigo) {
            0 -> "☀️" to "Despejado"
            1, 2 -> "🌤️" to "Parcialmente nublado"
            3 -> "☁️" to "Nublado"
            45, 48 -> "🌫️" to "Niebla"
            51, 53, 55 -> "🌦️" to "Llovizna"
            61, 63, 65, 66, 67 -> "🌧️" to "Lluvia"
            80, 81, 82 -> "🌦️" to "Aguaceros"
            95, 96, 99 -> "⛈️" to "Tormenta"
            else -> "🌡️" to "Variable"
        }
    }
}
