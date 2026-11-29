package com.example.veterinariaasher.data.model

import androidx.compose.ui.graphics.Color

// Clase de datos: evita repetir código en cada tarjeta de servicio
data class ServicioVet(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val detalle: String,
    val emoji: String,
    val color: Color,
    val precio: Int,
    val duracionMin: Int
)

// Catálogo fijo de servicios de la veterinaria
object CatalogoServicios {
    val servicios = listOf(
        ServicioVet(
            1, "Consulta General", "Revisión completa y diagnóstico",
            "Examen físico completo, control de peso, revisión de piel, oídos, ojos y dientes. Incluye plan de desparasitación.",
            "🩺", Color(0xFF81C784), 45000, 30
        ),
        ServicioVet(
            2, "Vacunación", "Carnet de vacunas al día",
            "Aplicación de vacunas según edad y especie (rabia, moquillo, parvovirus, triple felina). Se actualiza el carnet.",
            "💉", Color(0xFF64B5F6), 35000, 15
        ),
        ServicioVet(
            3, "Peluquería Canina", "Baño, corte y estilo",
            "Baño con champú medicado o hipoalergénico, corte de pelo según raza, limpieza de oídos y corte de uñas.",
            "✂", Color(0xFFFFB74D), 40000, 90
        ),
        ServicioVet(
            4, "Cirugía", "Procedimientos seguros",
            "Esterilizaciones y cirugías de tejidos blandos con anestesia monitoreada y control posoperatorio.",
            "🏥", Color(0xFFE57373), 250000, 120
        ),
        ServicioVet(
            5, "Hospitalización", "Cuidado 24/7",
            "Hospitalización con monitoreo permanente, suero, medicación y reportes diarios al dueño.",
            "🐾", Color(0xFFBA68C8), 120000, 1440
        ),
        ServicioVet(
            6, "Laboratorio", "Exámenes rápidos",
            "Cuadro hemático, química sanguínea, coprológico y parcial de orina con resultados el mismo día.",
            "🔬", Color(0xFF4DB6AC), 60000, 20
        )
    )

    fun porId(id: Int): ServicioVet? = servicios.find { it.id == id }
    fun porNombre(nombre: String): ServicioVet? = servicios.find { it.nombre == nombre }
}

/** 45000 -> "$45.000" */
fun Int.comoPesos(): String = "$" + "%,d".format(this).replace(',', '.')
