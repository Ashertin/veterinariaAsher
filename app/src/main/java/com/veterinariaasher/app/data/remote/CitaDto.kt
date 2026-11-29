package com.veterinariaasher.app.data.remote

import com.veterinariaasher.app.data.model.RedSocial

/** Cita tal como se guarda en MockAPI (recurso "citas"). */
data class CitaDto(
    val id: String? = null,
    val usuario: String = "",
    val mascota: String = "",
    val servicio: String = "",
    val fecha: String = "",   // yyyy-MM-dd
    val hora: String = "",    // HH:mm
    val notas: String = "",
    val estado: String = "Pendiente",
    /** Quién atiende la cita. null en citas antiguas = la Veterinaria Asher */
    val prestadorId: String? = null,
    val prestadorNombre: String? = null,
    // Redes sociales de la mascota (si el cliente las registró), para que el prestador las vea
    val mascotaTiktok: String? = null,
    val mascotaInstagram: String? = null,
    val mascotaFacebook: String? = null,
    val mascotaYoutube: String? = null
) {
    /** Solo las redes que el cliente subió, en el orden de [RedSocial]. */
    fun redesMascota(): List<Pair<RedSocial, String>> = listOf(
        RedSocial.TIKTOK to mascotaTiktok, RedSocial.INSTAGRAM to mascotaInstagram,
        RedSocial.FACEBOOK to mascotaFacebook, RedSocial.YOUTUBE to mascotaYoutube
    ).mapNotNull { (red, url) -> url?.takeIf { it.isNotBlank() }?.let { red to it } }
}
