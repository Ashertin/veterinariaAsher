package com.example.veterinariaasher.data.remote

/** Cita tal como se guarda en MockAPI (recurso "citas"). */
data class CitaDto(
    val id: String? = null,
    val usuario: String = "",
    val mascota: String = "",
    val servicio: String = "",
    val fecha: String = "",   // yyyy-MM-dd
    val hora: String = "",    // HH:mm
    val notas: String = "",
    val estado: String = "Pendiente"
)
