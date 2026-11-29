package com.example.veterinariaasher.ui.screens.inicio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.veterinariaasher.data.model.CatalogoServicios
import com.example.veterinariaasher.data.model.ServicioVet
import com.example.veterinariaasher.ui.theme.VeterinariaAsherTheme

@Composable
fun InicioScreen(
    nombreUsuario: String,
    tieneAcelerometro: Boolean,
    onEmergencia: () -> Unit,
    onAgendarCita: () -> Unit,
    onVerServicio: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("¡Hola, $nombreUsuario! 👋", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("¿Cómo está tu peludito hoy?", fontSize = 16.sp)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onAgendarCita) {
                        Text("❤️", fontSize = 16.sp)
                        Spacer(Modifier.width(8.dp))
                        Text("Agendar Cita")
                    }
                }
            }
        }
        item {
            TarjetaEmergencia(tieneAcelerometro, onEmergencia)
        }
        item {
            Text("Nuestros Servicios", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        // Recorremos la colección para no repetir Cards
        items(CatalogoServicios.servicios, key = { it.id }) { servicio ->
            CardServicio(servicio, onVer = { onVerServicio(servicio.id) })
        }
    }
}

@Composable
private fun TarjetaEmergencia(tieneAcelerometro: Boolean, onEmergencia: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (tieneAcelerometro) "📳" else "🚨", fontSize = 32.sp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("¿Una emergencia?", fontWeight = FontWeight.Bold)
                Text(
                    if (tieneAcelerometro) "Agita el teléfono para pedir ayuda al instante"
                    else "Tu teléfono no tiene acelerómetro: usa este botón",
                    fontSize = 13.sp
                )
            }
            Button(
                onClick = onEmergencia,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) { Text("Ayuda") }
        }
    }
}

@Composable
fun CardServicio(servicio: ServicioVet, onVer: () -> Unit) {
    Card(
        onClick = onVer,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = servicio.color.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(servicio.emoji, fontSize = 32.sp, modifier = Modifier.padding(12.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(servicio.nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(servicio.descripcion, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(
                onClick = onVer,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = servicio.color)
            ) {
                Text("Ver", fontSize = 12.sp)
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewInicio() {
    VeterinariaAsherTheme {
        InicioScreen("Asher", tieneAcelerometro = true, onEmergencia = {}, onAgendarCita = {}, onVerServicio = {})
    }
}
