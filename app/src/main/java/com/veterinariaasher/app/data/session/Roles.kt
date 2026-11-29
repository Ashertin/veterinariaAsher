package com.veterinariaasher.app.data.session

/** Roles de la app. El dueño de la Veterinaria Asher supervisa citas, usuarios y prestadores. */
object Roles {
    /** Usuario del dueño (cuenta creada por la app en el primer arranque). */
    const val DUENO = "asher"

    fun esDueno(usuario: String?) = usuario == DUENO
}
