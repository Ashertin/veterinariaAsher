package com.example.veterinariaasher.data.remote

object ApiConfig {
    /**
     * URL de tu proyecto en https://mockapi.io con el recurso "citas".
     * Ejemplo: "https://6750a1b2c3d4e5f6a7b8c9d0.mockapi.io/api/v1/"
     * (debe terminar en "/"). Ver README, sección "Configurar MockAPI".
     */
    const val MOCKAPI_BASE_URL = "https://REEMPLAZAR.mockapi.io/api/v1/"

    val mockApiConfigurada: Boolean get() = !MOCKAPI_BASE_URL.contains("REEMPLAZAR")
}
