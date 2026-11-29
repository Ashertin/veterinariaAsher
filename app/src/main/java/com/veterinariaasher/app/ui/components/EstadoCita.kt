package com.veterinariaasher.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veterinariaasher.app.ui.theme.EstadoAtendida
import com.veterinariaasher.app.ui.theme.EstadoCancelada
import com.veterinariaasher.app.ui.theme.EstadoConfirmada
import com.veterinariaasher.app.ui.theme.EstadoPendiente

/** Color, ícono y texto corto de cada estado de una cita. */
data class EstiloEstado(val color: Color, val icono: ImageVector, val texto: String)

fun estiloEstado(estado: String): EstiloEstado = when {
    estado.startsWith("Confirmada") -> EstiloEstado(EstadoConfirmada, Icons.Rounded.CheckCircle, "Confirmada")
    estado.startsWith("Atendida") -> EstiloEstado(EstadoAtendida, Icons.Rounded.TaskAlt, "Atendida")
    estado.startsWith("Cancelada") -> EstiloEstado(EstadoCancelada, Icons.Rounded.Cancel, "Cancelada")
    else -> EstiloEstado(EstadoPendiente, Icons.Rounded.Schedule, "Pendiente")
}

/** Píldora de color con el estado de la cita: Pendiente, Confirmada, Atendida o Cancelada. */
@Composable
fun EtiquetaEstado(estado: String, modifier: Modifier = Modifier) {
    val e = estiloEstado(estado)
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(e.color.copy(alpha = 0.18f))
            .border(1.dp, e.color.copy(alpha = 0.7f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(e.icono, contentDescription = null, tint = e.color, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(5.dp))
        Text(e.texto, color = e.color, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

/** Número de paso en un círculo; muestra un visto cuando el paso está completo. */
@Composable
fun NumeroPaso(numero: Int, completo: Boolean, colorActivo: Color, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(if (completo) colorActivo else colorActivo.copy(alpha = 0.15f))
            .border(1.5.dp, colorActivo, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (completo) Icon(Icons.Rounded.CheckCircle, contentDescription = "Completo", tint = Color.White, modifier = Modifier.size(20.dp))
        else Text("$numero", color = colorActivo, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
    }
}

/** Encabezado de una lista: título grande y un contador debajo. */
@Composable
fun EncabezadoLista(titulo: String, detalle: String, modifier: Modifier = Modifier) {
    Column(modifier.padding(bottom = 4.dp)) {
        Text(titulo, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
        Text(detalle, fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
