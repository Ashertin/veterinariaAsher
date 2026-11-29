package com.example.veterinariaasher.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    fun crear(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(http)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}

/** Convierte cualquier error de red en un mensaje entendible para el usuario. */
fun Throwable.mensajeAmigable(): String = when (this) {
    is IOException -> "Sin conexión a internet. Revisa tu red e intenta de nuevo."
    is HttpException -> when (code()) {
        404 -> "No se encontró la información en el servidor."
        in 500..599 -> "El servidor no está disponible en este momento (error ${code()})."
        else -> "El servidor respondió con un error (${code()})."
    }
    else -> message ?: "Ocurrió un error inesperado."
}
