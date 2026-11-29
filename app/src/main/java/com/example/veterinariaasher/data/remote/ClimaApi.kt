package com.example.veterinariaasher.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Segunda API (externa e independiente): Open-Meteo, pronóstico del clima sin clave.
 * https://open-meteo.com/en/docs
 */
interface ClimaApi {
    @GET("v1/forecast")
    suspend fun pronostico(
        @Query("latitude") latitud: Double = PEREIRA_LAT,
        @Query("longitude") longitud: Double = PEREIRA_LON,
        @Query("current") actual: String = "temperature_2m,apparent_temperature,relative_humidity_2m,precipitation,weather_code,uv_index",
        @Query("daily") diario: String = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max",
        @Query("forecast_days") dias: Int = 3,
        @Query("timezone") zona: String = "America/Bogota"
    ): ClimaRespuesta

    companion object {
        const val BASE_URL = "https://api.open-meteo.com/"
        const val PEREIRA_LAT = 4.8133
        const val PEREIRA_LON = -75.6961
    }
}

data class ClimaRespuesta(
    val current: ClimaActual?,
    val daily: ClimaDiario?
)

data class ClimaActual(
    val time: String,
    @SerializedName("temperature_2m") val temperatura: Double,
    @SerializedName("apparent_temperature") val sensacion: Double,
    @SerializedName("relative_humidity_2m") val humedad: Int,
    val precipitation: Double,
    @SerializedName("weather_code") val codigo: Int,
    @SerializedName("uv_index") val uv: Double?
)

data class ClimaDiario(
    val time: List<String>,
    @SerializedName("weather_code") val codigo: List<Int>,
    @SerializedName("temperature_2m_max") val maxima: List<Double>,
    @SerializedName("temperature_2m_min") val minima: List<Double>,
    @SerializedName("precipitation_probability_max") val probLluvia: List<Int?>
)
