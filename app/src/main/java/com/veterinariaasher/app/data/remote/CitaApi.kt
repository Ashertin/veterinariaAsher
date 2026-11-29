package com.veterinariaasher.app.data.remote

import retrofit2.Response
import retrofit2.http.*

/** CRUD remoto de citas en MockAPI. */
interface CitaApi {
    @GET("citas")
    suspend fun listar(@Query("usuario") usuario: String): List<CitaDto>

    /** Todas las citas (solo para el panel del dueño). */
    @GET("citas")
    suspend fun todas(): List<CitaDto>

    /** Citas de un día (de todos los usuarios) para saber qué horas están ocupadas. */
    @GET("citas")
    suspend fun porFecha(@Query("fecha") fecha: String): List<CitaDto>

    /** Agenda de un prestador: las citas que le reservaron los clientes. */
    @GET("citas")
    suspend fun porPrestador(@Query("prestadorId") prestadorId: String): List<CitaDto>

    @GET("citas/{id}")
    suspend fun obtener(@Path("id") id: String): CitaDto

    @POST("citas")
    suspend fun crear(@Body cita: CitaDto): CitaDto

    @PUT("citas/{id}")
    suspend fun actualizar(@Path("id") id: String, @Body cita: CitaDto): CitaDto

    @DELETE("citas/{id}")
    suspend fun eliminar(@Path("id") id: String): Response<Unit>
}
