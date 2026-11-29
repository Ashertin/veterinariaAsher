package com.veterinariaasher.app

import com.veterinariaasher.app.data.model.RedSocial
import org.junit.Assert.*
import org.junit.Test

class RedesSocialesTest {

    @Test
    fun usuarioSoloSeConvierteEnEnlace() {
        assertEquals("https://www.tiktok.com/@lupe_labrador", RedSocial.TIKTOK.normalizar("@lupe_labrador").getOrThrow())
        assertEquals("https://www.instagram.com/lupe.labrador", RedSocial.INSTAGRAM.normalizar("lupe.labrador").getOrThrow())
        assertEquals("https://www.youtube.com/@lupe", RedSocial.YOUTUBE.normalizar(" @lupe ").getOrThrow())
    }

    @Test
    fun enlaceCompletoSeRespetaYUsaHttps() {
        assertEquals("https://www.facebook.com/lupe.labrador",
            RedSocial.FACEBOOK.normalizar("http://www.facebook.com/lupe.labrador").getOrThrow())
        assertEquals("https://vm.tiktok.com/ZM123/", RedSocial.TIKTOK.normalizar("vm.tiktok.com/ZM123/").getOrThrow())
        assertEquals("https://youtu.be/abc", RedSocial.YOUTUBE.normalizar("https://youtu.be/abc").getOrThrow())
    }

    @Test
    fun vacioEsValidoPorqueEsOpcional() {
        assertEquals("", RedSocial.INSTAGRAM.normalizar("   ").getOrThrow())
    }

    @Test
    fun enlaceDeOtraRedSeRechazaConMensajeClaro() {
        val error = RedSocial.TIKTOK.normalizar("https://www.instagram.com/lupe").exceptionOrNull()
        assertEquals("Ese enlace es de Instagram, no de TikTok", error?.message)
    }

    @Test
    fun enlacesYUsuariosInvalidos() {
        assertTrue(RedSocial.INSTAGRAM.normalizar("https://ejemplo.com/lupe").isFailure)
        assertTrue(RedSocial.INSTAGRAM.normalizar("instagram.com/").isFailure)
        assertTrue(RedSocial.TIKTOK.normalizar("lupe labrador").isFailure)
        assertTrue(RedSocial.TIKTOK.normalizar("@").isFailure)
        // Un dominio falso que termina parecido no cuenta como la red
        assertTrue(RedSocial.FACEBOOK.normalizar("https://facebook.com.estafa.co/x").isFailure)
    }
}
