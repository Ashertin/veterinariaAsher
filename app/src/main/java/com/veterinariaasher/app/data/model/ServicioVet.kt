package com.veterinariaasher.app.data.model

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
    val duracionMin: Int,
    /** true si solo lo puede prestar un veterinario con título verificado */
    val requiereTitulo: Boolean = true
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
            "✂", Color(0xFFFFB74D), 40000, 90, requiereTitulo = false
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
        ),
        ServicioVet(
            7, "Paseo canino", "Paseos y ejercicio diario",
            "Paseos de 30 a 60 minutos por el barrio o parques cercanos, con recogida en casa y reporte al dueño.",
            "🦮", Color(0xFF8D6E63), 15000, 45, requiereTitulo = false
        ),
        ServicioVet(
            8, "Guardería", "Cuidado por horas o días",
            "Cuidado en casa o en el hogar del cuidador mientras el dueño trabaja o viaja: comida, paseos y compañía.",
            "🏠", Color(0xFF7986CB), 35000, 480, requiereTitulo = false
        ),
        ServicioVet(
            9, "Entrenamiento", "Adiestramiento básico",
            "Obediencia básica, paseo con correa, socialización y corrección de conductas con refuerzo positivo.",
            "🎓", Color(0xFFFFD54F), 50000, 60, requiereTitulo = false
        )
    )

    /** Servicios que presta la propia Veterinaria Asher (los demás solo los ofrecen cuidadores). */
    val deLaClinica: List<ServicioVet> get() = servicios.filter { it.id <= 6 }

    fun porId(id: Int): ServicioVet? = servicios.find { it.id == id }
    fun porNombre(nombre: String): ServicioVet? = servicios.find { it.nombre == nombre }
}

/** 45000 -> "$45.000" */
fun Int.comoPesos(): String = "$" + "%,d".format(this).replace(',', '.')
