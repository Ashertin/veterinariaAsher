package com.veterinariaasher.app.ui.screens.bienvenida

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veterinariaasher.app.R
import com.veterinariaasher.app.ui.theme.VeterinariaAsherTheme

/** Primera pantalla: presenta la veterinaria antes de pedir el inicio de sesión. */
@Composable
/** [onComenzar] recibe null = dueño de mascota, true = veterinario, false = otro prestador. */
fun BienvenidaScreen(onComenzar: (tipoPrestador: Boolean?) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(0.95f)
                .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
        ) {
            Image(
                painter = painterResource(R.drawable.perro_veterinaria),
                contentDescription = "Golden retriever en la Veterinaria Asher",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Degradado para que el texto se lea sobre la foto
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.55f to Color.Transparent,
                            1f to Color(0xCC0C3E61)
                        )
                    )
            )
            Column(Modifier.align(Alignment.BottomStart).padding(24.dp)) {
                Text("Veterinaria Asher", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                Text("Cuidamos a quienes más amas 💙", color = Color.White, fontSize = 17.sp)
            }
        }

        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Beneficio("🐾", "Tus mascotas, con foto", "Su ficha siempre a la mano")
            Beneficio("📅", "Citas en línea", "Agenda, cambia o cancela sin llamar")
            Beneficio("🌤️", "Cuidados según el clima", "Consejos diarios para Pereira")
            Beneficio("📳", "Emergencias 24/7", "Agita el teléfono y te ayudamos")

            Beneficio("💼", "Veterinarios y cuidadores", "Ofrece tus servicios y recibe citas")

            // Comenzar: cada tipo de usuario elige su camino
            Spacer(Modifier.height(8.dp))
            Text("¿Cómo quieres usar la app?", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground)
            Button(
                onClick = { onComenzar(null) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("🐶  Tengo mascotas", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { onComenzar(true) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("🩺  Soy veterinario", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { onComenzar(false) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) {
                Text("✂️  Ofrezco peluquería, paseos, guardería o entrenamiento",
                    fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
            Text(
                "Pereira, Risaralda",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun Beneficio(emoji: String, titulo: String, detalle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) { Text(emoji, fontSize = 22.sp) }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(titulo, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text(detalle, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PreviewBienvenida() {
    VeterinariaAsherTheme { BienvenidaScreen(onComenzar = {}) }
}
