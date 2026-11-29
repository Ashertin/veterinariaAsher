package com.veterinariaasher.app.data.remote

import retrofit2.Response
import retrofit2.http.*

/** CRUD remoto de veterinarios y cuidadores en MockAPI (recurso "prestadores"). */
interface PrestadorApi {
    @GET("prestadores")
    suspend fun listar(): List<PrestadorDto>

    @GET("prestadores")
    suspend fun porUsuario(@Query("usuario") usuario: String): List<PrestadorDto>

    @GET("prestadores/{id}")
    suspend fun obtener(@Path("id") id: String): PrestadorDto

    @POST("prestadores")
    suspend fun crear(@Body prestador: PrestadorDto): PrestadorDto

    @PUT("prestadores/{id}")
    suspend fun actualizar(@Path("id") id: String, @Body prestador: PrestadorDto): PrestadorDto

    @DELETE("prestadores/{id}")
    suspend fun eliminar(@Path("id") id: String): Response<Unit>
}
