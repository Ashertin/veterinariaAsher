package com.veterinariaasher.app.data.remote

import retrofit2.http.*

/** Cuenta de usuario en MockAPI (recurso "usuarios"). La clave va siempre como hash. */
data class UsuarioDto(
    val id: String? = null,
    val usuario: String = "",
    val nombre: String = "",
    /** Hash PBKDF2 ("pbkdf2$..."), nunca la contraseña real */
    val clave: String = ""
)

/** Cuentas compartidas entre dispositivos: se puede iniciar sesión desde cualquier teléfono. */
interface UsuarioApi {
    @GET("usuarios")
    suspend fun buscar(@Query("usuario") usuario: String): List<UsuarioDto>

    @POST("usuarios")
    suspend fun crear(@Body usuario: UsuarioDto): UsuarioDto

    @PUT("usuarios/{id}")
    suspend fun actualizar(@Path("id") id: String, @Body usuario: UsuarioDto): UsuarioDto
}
