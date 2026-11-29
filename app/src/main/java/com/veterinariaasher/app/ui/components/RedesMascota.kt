package com.veterinariaasher.app.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veterinariaasher.app.data.local.MascotaEntity
import com.veterinariaasher.app.data.model.RedSocial

/** Abre un enlace en la app de la red social (si está instalada) o en el navegador. */
fun abrirEnlace(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No hay una app para abrir este enlace", Toast.LENGTH_LONG).show()
    }
}

/** Enlaces guardados de la mascota, en el orden de [RedSocial]. */
fun MascotaEntity.redes(): List<Pair<RedSocial, String>> = listOfNotNull(
    tiktok?.let { RedSocial.TIKTOK to it },
    instagram?.let { RedSocial.INSTAGRAM to it },
    facebook?.let { RedSocial.FACEBOOK to it },
    youtube?.let { RedSocial.YOUTUBE to it }
)

/** Botones para abrir cada red social de la mascota. */
@Composable
fun BotonesRedes(mascota: MascotaEntity, modifier: Modifier = Modifier) = BotonesRedes(mascota.redes(), modifier)

/** Botones para abrir redes sociales (de una mascota o de un prestador). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BotonesRedes(redes: List<Pair<RedSocial, String>>, modifier: Modifier = Modifier) {
    if (redes.isEmpty()) return
    val context = LocalContext.current
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        redes.forEach { (red, url) ->
            AssistChip(
                onClick = { abrirEnlace(context, url) },
                label = { Text("${red.emoji} ${red.nombre}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                shape = RoundedCornerShape(12.dp),
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = red.color.copy(alpha = 0.15f),
                    labelColor = if (red.color == Color(0xFF111111)) Color.Unspecified else red.color
                )
            )
        }
    }
}
