package com.example.veterinariaasher.data.model

/** Razas más comunes para elegir de la lista desplegable. */
object Razas {
    const val CRIOLLO = "Criollo / Mestizo"
    const val OTRA = "Otra raza (escribir)"

    val PERRO = listOf(
        "Labrador Retriever",
        "Golden Retriever",
        "Pastor Alemán",
        "Bulldog Francés",
        "French Poodle",
        "Shih Tzu"
    )

    val GATO = listOf(
        "Siamés",
        "Persa",
        "Angora",
        "Maine Coon",
        "Bengalí",
        "British Shorthair"
    )

    /** Opciones del menú según la especie (vacío para "Otro": se escribe libremente). */
    fun opciones(especie: String): List<String> = when (especie) {
        "Perro" -> PERRO + CRIOLLO + OTRA
        "Gato" -> GATO + CRIOLLO + OTRA
        else -> emptyList()
    }
}

/** Unidades de edad: un cachorro puede tener días o meses de nacido. */
object UnidadEdad {
    const val DIAS = "Días"
    const val MESES = "Meses"
    const val ANIOS = "Años"
    val todas = listOf(DIAS, MESES, ANIOS)

    /** Rango permitido para cada unidad. */
    fun rango(unidad: String): IntRange = when (unidad) {
        DIAS -> 0..90
        MESES -> 1..24
        else -> 1..40
    }

    /** 1 + "Años" -> "1 año", 3 + "Meses" -> "3 meses", 15 + "Días" -> "15 días de nacido" */
    fun texto(edad: Int, unidad: String): String = when (unidad) {
        DIAS -> if (edad == 1) "1 día de nacido" else "$edad días de nacido"
        MESES -> if (edad == 1) "1 mes" else "$edad meses"
        else -> if (edad == 1) "1 año" else "$edad años"
    }
}
