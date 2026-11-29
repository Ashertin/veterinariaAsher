package com.veterinariaasher.app.data.session

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Las contraseñas nunca se guardan tal cual: se guarda un hash PBKDF2 con sal aleatoria,
 * con el formato "pbkdf2$iteraciones$sal$hash" (sal y hash en hexadecimal).
 * Así, quien lea MockAPI o la base de datos no ve las contraseñas.
 */
object Claves {
    private const val PREFIJO = "pbkdf2"
    private const val ITERACIONES = 20_000
    private const val BITS = 256
    // PBKDF2WithHmacSHA1 está disponible desde Android 1.x (minSdk 24); SHA256 requiere API 26
    private const val ALGORITMO = "PBKDF2WithHmacSHA1"

    fun hash(clave: String): String {
        val sal = ByteArray(16).also { SecureRandom().nextBytes(it) }
        return "$PREFIJO$$ITERACIONES$${sal.hex()}$${derivar(clave, sal, ITERACIONES).hex()}"
    }

    /** Compara la clave con lo guardado. Acepta cuentas antiguas guardadas en texto plano. */
    fun verificar(clave: String, guardado: String): Boolean {
        val partes = guardado.split('$')
        if (partes.size != 4 || partes[0] != PREFIJO) return clave == guardado // cuenta antigua
        val iter = partes[1].toIntOrNull() ?: return false
        val sal = partes[2].unhex() ?: return false
        val esperado = partes[3].unhex() ?: return false
        return MessageDigest.isEqual(derivar(clave, sal, iter), esperado)
    }

    fun esHash(guardado: String) = guardado.startsWith("$PREFIJO$")

    private fun derivar(clave: String, sal: ByteArray, iteraciones: Int): ByteArray {
        val spec = PBEKeySpec(clave.toCharArray(), sal, iteraciones, BITS)
        return try {
            SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun ByteArray.hex() = joinToString("") { "%02x".format(it) }
    private fun String.unhex(): ByteArray? =
        if (length % 2 != 0) null
        else runCatching { ByteArray(length / 2) { i -> substring(i * 2, i * 2 + 2).toInt(16).toByte() } }.getOrNull()
}
