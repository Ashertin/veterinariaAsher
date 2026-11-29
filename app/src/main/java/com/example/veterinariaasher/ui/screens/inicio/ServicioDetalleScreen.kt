package com.example.veterinariaasher.ui.screens.inicio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.veterinariaasher.data.model.CatalogoServicios
import com.example.veterinariaasher.data.model.comoPesos
import com.example.veterinariaasher.ui.components.EstadoVacio

@Composable
fun ServicioDetalleScreen(
    servicioId: Int,
    onAgendar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val servicio = CatalogoServicios.porId(servicioId)
    if (servicio == null) {
        EstadoVacio("🔍", "Servicio no encontrado")
        return
    }
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = servicio.color.copy(alpha = 0.2f)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Text(servicio.emoji, fontSize = 64.sp, modifier = Modifier.padding(24.dp))
        }
        Text(servicio.nombre, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(servicio.descripcion, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(servicio.detalle)
                HorizontalDivider()
                Text("💰 Precio: ${servicio.precio.comoPesos()}", fontWeight = FontWeight.SemiBold)
                val duracion = if (servicio.duracionMin >= 60) "${servicio.duracionMin / 60} h" else "${servicio.duracionMin} min"
                Text("⏱ Duración aproximada: $duracion", fontWeight = FontWeight.SemiBold)
            }
        }
        Button(
            onClick = { onAgendar(servicio.nombre) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = servicio.color)
        ) {
            Text("Agendar ${servicio.nombre}")
        }
    }
}
