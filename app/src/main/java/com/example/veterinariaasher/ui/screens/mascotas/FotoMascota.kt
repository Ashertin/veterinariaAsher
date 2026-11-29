package com.example.veterinariaasher.ui.screens.mascotas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import java.io.File

fun emojiEspecie(especie: String) = when (especie) {
    "Perro" -> "🐶"
    "Gato" -> "🐱"
    else -> "🐾"
}

/** Muestra la foto guardada de la mascota o, si no tiene (o se borró), el emoji de su especie. */
@Composable
fun FotoMascota(fotoRuta: String?, especie: String, modifier: Modifier = Modifier) {
    val archivo = remember(fotoRuta) { fotoRuta?.let(::File)?.takeIf { it.exists() } }
    Box(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        if (archivo != null) {
            AsyncImage(
                model = archivo,
                contentDescription = "Foto de la mascota",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(emojiEspecie(especie), fontSize = 32.sp)
        }
    }
}
