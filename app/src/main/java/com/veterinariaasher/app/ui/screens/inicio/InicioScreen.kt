package com.veterinariaasher.app.ui.screens.inicio

import com.veterinariaasher.app.ui.components.BotonPrincipal
import com.veterinariaasher.app.ui.components.BotonSecundario
import com.veterinariaasher.app.ui.theme.LocalTemaApp
import com.veterinariaasher.app.ui.theme.colorProfundo
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veterinariaasher.app.R
import com.veterinariaasher.app.data.model.CatalogoServicios
import com.veterinariaasher.app.data.model.ServicioVet
import com.veterinariaasher.app.data.model.comoPesos
import com.veterinariaasher.app.ui.theme.VeterinariaAsherTheme

@Composable
fun InicioScreen(
    nombreUsuario: String,
    tieneAcelerometro: Boolean,
    onEmergencia: () -> Unit,
    onMiNegocio: () -> Unit,
    onAgendarCita: () -> Unit,
    onProfesionales: () -> Unit = {},
    esPrestador: Boolean = false,
    onVerServicio: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        item { Portada(nombreUsuario, onAgendarCita) }
        item { TarjetaEmergencia(tieneAcelerometro, onEmergencia) }
        item { TarjetaProfesionales(onProfesionales) }
        item { TarjetaNegocio(esPrestador, onMiNegocio) }
        item {
            Text(
                "Nuestros servicios",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        // Recorremos la colección para no repetir Cards
        items(CatalogoServicios.servicios, key = { it.id }) { servicio ->
            CardServicio(servicio, onVer = { onVerServicio(servicio.id) })
        }
    }
}

/** Tarjeta principal con la foto de la veterinaria, el saludo y el botón para agendar. */
@Composable
private fun Portada(nombreUsuario: String, onAgendarCita: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(28.dp))
    ) {
        Image(
            painter = painterResource(R.drawable.perro_veterinaria),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier.fillMaxSize().background(
                LocalTemaApp.current.colorProfundo().let { c -> Brush.horizontalGradient(listOf(c.copy(alpha = 0.9f), c.copy(alpha = 0.4f), Color.Transparent)) }
            )
        )
        Column(
            Modifier.align(Alignment.CenterStart).padding(20.dp).fillMaxWidth(0.62f)
        ) {
            Text("¡Hola, $nombreUsuario! 👋", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(4.dp))
            Text("¿Cómo está tu peludito hoy?", color = Color.White.copy(alpha = 0.9f), fontSize = 15.sp)
            Spacer(Modifier.height(14.dp))
            BotonPrincipal(
                "Agendar cita", onClick = onAgendarCita, icono = Icons.Rounded.CalendarMonth, alto = 48.dp,
                degradado = Brush.linearGradient(listOf(Color(0xFFF5B97A), Color(0xFFE08A3C)))
            )
        }
    }
}

/** Abre el directorio de veterinarios verificados y cuidadores. */
@Composable
private fun TarjetaProfesionales(onAbrir: () -> Unit) {
    Card(
        onClick = onAbrir,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("🩺", fontSize = 30.sp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Nuestros profesionales", fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text("Veterinarios verificados y cuidadores: su formación, contacto y redes", fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Text("›", fontSize = 28.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}

/** Invita a veterinarios y cuidadores a ofrecer sus servicios (o abre su panel). */
@Composable
private fun TarjetaNegocio(esPrestador: Boolean, onMiNegocio: () -> Unit) {
    Card(
        onClick = onMiNegocio,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("💼", fontSize = 30.sp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(if (esPrestador) "Mi agenda" else "¿Eres veterinario o cuidador?", fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer)
                Text(if (esPrestador) "Mira las citas que te agendaron" else "Ofrece tus servicios y recibe citas · Mi negocio", fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onTertiaryContainer)
            }
            Text("›", fontSize = 28.sp, color = MaterialTheme.colorScheme.onTertiaryContainer)
        }
    }
}

@Composable
private fun TarjetaEmergencia(tieneAcelerometro: Boolean, onEmergencia: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.error.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) { Text(if (tieneAcelerometro) "📳" else "🚨", fontSize = 24.sp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("¿Una emergencia?", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                Text(
                    if (tieneAcelerometro) "Agita el teléfono para pedir ayuda al instante"
                    else "Tu teléfono no tiene acelerómetro: usa este botón",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Button(
                onClick = onEmergencia,
                shape = RoundedCornerShape(12.dp),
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
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(58.dp).clip(RoundedCornerShape(18.dp)).background(servicio.color.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Text(servicio.emoji, fontSize = 28.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(servicio.nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(servicio.descripcion, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Desde ${servicio.precio.comoPesos()}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text("›", fontSize = 30.sp, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewInicio() {
    VeterinariaAsherTheme {
        InicioScreen("Asher", tieneAcelerometro = true, onEmergencia = {}, onMiNegocio = {}, onAgendarCita = {}, onVerServicio = {})
    }
}
