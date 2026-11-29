package com.example.veterinariaasher.ui.screens.mascotas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun emojiEspecie(especie: String) = when (especie) {
    "Perro" -> "🐶"
    "Gato" -> "🐱"
    else -> "🐾"
}

/** Muestra la foto de la mascota o, si no tiene, el emoji de su especie. */
@Composable
fun FotoMascota(fotoRuta: String?, especie: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(emojiEspecie(especie), fontSize = 32.sp)
    }
}
