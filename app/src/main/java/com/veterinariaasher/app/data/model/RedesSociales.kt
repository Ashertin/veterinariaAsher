package com.veterinariaasher.app.data.model

import androidx.compose.ui.graphics.Color

/**
 * Redes sociales que puede tener el perfil de una mascota.
 * El usuario puede pegar el enlace completo o escribir solo el nombre de usuario.
 */
enum class RedSocial(
    val nombre: String,
    val emoji: String,
    val color: Color,
    private val dominios: List<String>,
    /** Cómo se arma el enlace a partir del usuario */
    private val plantilla: (String) -> String,
    val ejemplo: String
) {
    TIKTOK("TikTok", "🎵", Color(0xFF111111), listOf("tiktok.com"),
        { "https://www.tiktok.com/@$it" }, "@lupe_labrador o tiktok.com/@..."),
    INSTAGRAM("Instagram", "📸", Color(0xFFC13584), listOf("instagram.com", "instagr.am"),
        { "https://www.instagram.com/$it" }, "@lupe_labrador o instagram.com/..."),
    FACEBOOK("Facebook", "👍", Color(0xFF1877F2), listOf("facebook.com", "fb.com", "fb.me"),
        { "https://www.facebook.com/$it" }, "lupe.labrador o facebook.com/..."),
    YOUTUBE("YouTube", "▶️", Color(0xFFFF0000), listOf("youtube.com", "youtu.be"),
        { "https://www.youtube.com/@$it" }, "@lupe_labrador o youtube.com/@...");

    /**
     * Convierte lo que escribió el usuario en un enlace válido.
     * Devuelve el enlace, o un error con el mensaje para mostrar bajo el campo.
     * Un texto vacío es válido (la red es opcional) y devuelve "".
     */
    fun normalizar(texto: String): Result<String> {
        val t = texto.trim()
        if (t.isEmpty()) return Result.success("")

        val pareceEnlace = t.contains("/") || t.contains(".com") || t.startsWith("http")
        if (pareceEnlace) {
            val conEsquema = if (t.startsWith("http://") || t.startsWith("https://")) t else "https://$t"
            val host = conEsquema.substringAfter("://").substringBefore("/").substringBefore("?").lowercase()
            val esDeEstaRed = dominios.any { host == it || host.endsWith(".$it") }
            if (!esDeEstaRed) {
                val otra = entries.firstOrNull { r -> r.dominios.any { host == it || host.endsWith(".$it") } }
                return Result.failure(
                    IllegalArgumentException(
                        if (otra != null) "Ese enlace es de ${otra.nombre}, no de $nombre"
                        else "Pega un enlace de $nombre"
                    )
                )
            }
            if (conEsquema.substringAfter(host).trim('/').isEmpty()) {
                return Result.failure(IllegalArgumentException("Falta el perfil después de ${dominios.first()}/"))
            }
            return Result.success(conEsquema.replace("http://", "https://"))
        }

        val usuario = t.removePrefix("@")
        val valido = usuario.length in 2..60 && usuario.all { it.isLetterOrDigit() || it in "._-" }
        return if (valido) Result.success(plantilla(usuario))
        else Result.failure(IllegalArgumentException("Usuario no válido: usa letras, números, punto o guion bajo"))
    }
}
