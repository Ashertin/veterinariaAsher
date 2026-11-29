package com.veterinariaasher.app.data.remote

import retrofit2.http.*

/** Marca de los registros que son cuentas de usuario (no perfiles de prestador). */
const val REGISTRO_CUENTA = "cuenta"

/**
 * Cuenta de usuario en MockAPI. El plan gratis permite solo 2 recursos, así que las cuentas se
 * guardan en el recurso "prestadores" marcadas con registro = "cuenta" (la app las separa).
 * La clave va siempre como hash.
 */
data class UsuarioDto(
    val id: String? = null,
    val registro: String = REGISTRO_CUENTA,
    val usuario: String = "",
    val nombre: String = "",
    /** Hash PBKDF2 ("pbkdf2$..."), nunca la contraseña real */
    val clave: String = ""
)

/** Cuentas compartidas entre dispositivos: se puede iniciar sesión desde cualquier teléfono. */
interface UsuarioApi {
    @GET("prestadores")
    suspend fun buscar(
        @Query("usuario") usuario: String,
        @Query("registro") registro: String = REGISTRO_CUENTA
    ): List<UsuarioDto>

    @POST("prestadores")
    suspend fun crear(@Body usuario: UsuarioDto): UsuarioDto

    @PUT("prestadores/{id}")
    suspend fun actualizar(@Path("id") id: String, @Body usuario: UsuarioDto): UsuarioDto
}
