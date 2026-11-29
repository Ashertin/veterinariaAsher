package com.example.veterinariaasher.data.remote

import retrofit2.Response
import retrofit2.http.*

/** CRUD remoto de citas en MockAPI. */
interface CitaApi {
    @GET("citas")
    suspend fun listar(@Query("usuario") usuario: String): List<CitaDto>

    /** Citas de un día (de todos los usuarios) para saber qué horas están ocupadas. */
    @GET("citas")
    suspend fun porFecha(@Query("fecha") fecha: String): List<CitaDto>

    @GET("citas/{id}")
    suspend fun obtener(@Path("id") id: String): CitaDto

    @POST("citas")
    suspend fun crear(@Body cita: CitaDto): CitaDto

    @PUT("citas/{id}")
    suspend fun actualizar(@Path("id") id: String, @Body cita: CitaDto): CitaDto

    @DELETE("citas/{id}")
    suspend fun eliminar(@Path("id") id: String): Response<Unit>
}
