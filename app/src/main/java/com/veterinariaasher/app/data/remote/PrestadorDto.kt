package com.veterinariaasher.app.data.remote

import com.veterinariaasher.app.data.model.CatalogoServicios
import com.veterinariaasher.app.data.model.RedSocial
import com.veterinariaasher.app.data.model.ServicioVet

/**
 * Perfil de un veterinario o cuidador de Pereira (recurso "prestadores" en MockAPI).
 * Todos los campos tienen valor por defecto para que Gson nunca deje nulos.
 */
data class PrestadorDto(
    val id: String? = null,
    /** "" en perfiles de prestador; "cuenta" en cuentas de usuario guardadas en el mismo recurso */
    val registro: String = "",
    /** Usuario de la app dueño del perfil */
    val usuario: String = "",
    val nombre: String = "",
    /** VETERINARIO o CUIDADOR */
    val tipo: String = TIPO_CUIDADOR,
    /** Nombres de los servicios del catálogo que ofrece */
    val servicios: List<String> = emptyList(),
    /** Con indicativo de país, sin + (573001234567) */
    val whatsapp: String = "",
    val direccion: String = "",
    val barrio: String = "",
    val descripcion: String = "",
    /** true si atiende en la casa del cliente (no necesita local) */
    val aDomicilio: Boolean = false,
    /** Cédula de ciudadanía (cuidadores sin título). Nunca se muestra a los clientes. */
    val cedula: String = "",
    /** Título obtenido, p. ej. "Médico Veterinario Zootecnista" (solo veterinarios, público) */
    val tituloProfesional: String = "",
    /** Universidad donde se graduó (solo veterinarios, público) */
    val universidad: String = "",
    /** Número de tarjeta profesional (solo veterinarios) */
    val tarjetaProfesional: String = "",
    /** El veterinario adjuntó la foto de su título o tarjeta profesional */
    val tituloCargado: Boolean = false,
    /** PENDIENTE (veterinario en revisión), VERIFICADO, ACTIVO (cuidador) o RECHAZADO */
    val estado: String = ESTADO_ACTIVO,
    // Redes sociales donde muestra su trabajo (enlaces completos; "" si no tiene)
    val tiktok: String = "",
    val instagram: String = "",
    val facebook: String = "",
    val youtube: String = "",
    // Urgencias: solo cuenta si el veterinario está verificado
    val atiendeUrgencias: Boolean = false,
    val urgencias24h: Boolean = false,
    /** Ej. "Lunes a sábado, 6 p. m. a 10 p. m." */
    val horarioUrgencias: String = ""
) {
    /** Aparece en la pantalla de Emergencia: veterinario verificado que atiende urgencias y tiene WhatsApp. */
    val apareceEnEmergencias get() = verificado && atiendeUrgencias && whatsapp.isNotBlank()

    /** Redes con enlace, en el orden de [RedSocial]. */
    fun redes(): List<Pair<RedSocial, String>> = listOf(
        RedSocial.TIKTOK to tiktok, RedSocial.INSTAGRAM to instagram,
        RedSocial.FACEBOOK to facebook, RedSocial.YOUTUBE to youtube
    ).filter { it.second.isNotBlank() }

    val esVeterinario get() = tipo == TIPO_VETERINARIO
    val verificado get() = esVeterinario && estado == ESTADO_VERIFICADO

    /** Un servicio médico solo lo puede ofrecer un veterinario verificado. */
    fun puedeOfrecer(servicio: ServicioVet): Boolean {
        if (servicio.nombre !in servicios || estado == ESTADO_RECHAZADO) return false
        return if (servicio.requiereTitulo) verificado
        else estado == ESTADO_ACTIVO || estado == ESTADO_VERIFICADO || (esVeterinario && estado == ESTADO_PENDIENTE)
    }

    /** Etiqueta corta para mostrar al cliente. */
    val etiqueta: String
        get() = when {
            id == CLINICA_ID -> "🏥 Sede principal"
            verificado -> "✅ Veterinario verificado"
            esVeterinario -> "⏳ Veterinario en revisión"
            else -> "🐾 Cuidador" + if (cedula.isNotBlank()) " · 🪪 Identidad registrada" else ""
        } + if (aDomicilio) " · A domicilio" else ""

    companion object {
        const val TIPO_VETERINARIO = "VETERINARIO"
        const val TIPO_CUIDADOR = "CUIDADOR"
        const val ESTADO_PENDIENTE = "PENDIENTE"
        const val ESTADO_VERIFICADO = "VERIFICADO"
        const val ESTADO_ACTIVO = "ACTIVO"
        const val ESTADO_RECHAZADO = "RECHAZADO"

        /** La propia Veterinaria Asher también es un prestador (el de siempre). */
        const val CLINICA_ID = "clinica"
        val CLINICA = PrestadorDto(
            id = CLINICA_ID,
            nombre = "Veterinaria Asher",
            tipo = TIPO_VETERINARIO,
            servicios = CatalogoServicios.deLaClinica.map { it.nombre },
            estado = ESTADO_VERIFICADO
        )
    }
}

/** Las citas antiguas no tienen prestador: eran de la Veterinaria Asher. */
val CitaDto.prestadorReal: String get() = prestadorId ?: PrestadorDto.CLINICA_ID
