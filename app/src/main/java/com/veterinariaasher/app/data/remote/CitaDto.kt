package com.veterinariaasher.app.data.remote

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
    val prestadorNombre: String? = null
)
