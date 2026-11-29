package com.veterinariaasher.app.ui.components

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veterinariaasher.app.data.remote.PrestadorDto

/** 573001234567 -> "+57 300 123 4567" */
fun formatoCelular(numero: String): String {
    val n = numero.removePrefix("57")
    return if (n.length == 10) "+57 ${n.substring(0, 3)} ${n.substring(3, 6)} ${n.substring(6)}" else "+$numero"
}

/**
 * WhatsApp, llamada y redes sociales del veterinario o cuidador con quien se agendó.
 * [mensaje] se escribe ya en el chat de WhatsApp.
 */
@Composable
fun ContactoPrestador(p: PrestadorDto, mensaje: String, modifier: Modifier = Modifier) {
    if (p.whatsapp.isBlank() && p.redes().isEmpty()) return
    val context = LocalContext.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (p.whatsapp.isNotBlank()) {
            Text("📱 ${formatoCelular(p.whatsapp)}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = { abrirEnlace(context, "https://wa.me/${p.whatsapp}?text=${Uri.encode(mensaje)}") },
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFF25D366), contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                ) { Text("💬 WhatsApp", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                OutlinedButton(
                    onClick = {
                        try {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+${p.whatsapp}")))
                        } catch (e: ActivityNotFoundException) {
                            Toast.makeText(context, "Este dispositivo no puede hacer llamadas", Toast.LENGTH_LONG).show()
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                ) { Text("📞 Llamar", fontSize = 13.sp) }
            }
        }
        BotonesRedes(p.redes())
    }
}
