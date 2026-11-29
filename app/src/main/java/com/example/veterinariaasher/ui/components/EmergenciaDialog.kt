package com.example.veterinariaasher.ui.components

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Línea de urgencias de la clínica (cámbiala por el número real). */
const val TELEFONO_URGENCIAS = "3001234567"

/** Se abre al agitar el teléfono o con el botón de emergencia de Inicio. */
@Composable
fun EmergenciaDialog(onCerrar: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onCerrar,
        icon = { Text("🚨", fontSize = 40.sp) },
        title = { Text("Emergencia veterinaria 24/7", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Mientras te comunicas con nosotros:")
                Text("• Mantén a tu mascota quieta y en un lugar tranquilo.")
                Text("• Si sangra, presiona la herida con una tela limpia.")
                Text("• Si comió algo tóxico, no la hagas vomitar sin indicación.")
                Text("• No le des medicamentos para humanos.")
                Text("Línea de urgencias: $TELEFONO_URGENCIAS", fontWeight = FontWeight.Bold)
            }
        },
        confirmButton = {
            Button(onClick = {
                // ACTION_DIAL abre el marcador con el número: no requiere permiso de llamadas
                try {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$TELEFONO_URGENCIAS")))
                    onCerrar()
                } catch (e: ActivityNotFoundException) {
                    Toast.makeText(context, "Este dispositivo no puede hacer llamadas", Toast.LENGTH_LONG).show()
                }
            }) { Text("📞 Llamar ahora") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cerrar") } }
    )
}
