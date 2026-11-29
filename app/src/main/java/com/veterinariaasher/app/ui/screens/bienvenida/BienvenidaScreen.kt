package com.veterinariaasher.app.ui.screens.bienvenida

import com.veterinariaasher.app.ui.components.BotonPrincipal
import com.veterinariaasher.app.ui.components.BotonSecundario
import com.veterinariaasher.app.ui.components.SelectorTema
import com.veterinariaasher.app.ui.theme.TemaApp
import com.veterinariaasher.app.ui.theme.LocalTemaApp
import com.veterinariaasher.app.ui.theme.colorProfundo
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Pets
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
fun BienvenidaScreen(
    onComenzar: (tipoPrestador: Boolean?) -> Unit,
    tema: TemaApp = TemaApp.AZUL,
    onTema: (TemaApp) -> Unit = {}
) {
    Column(
        Modifier
            .fillMaxSize()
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
                            1f to LocalTemaApp.current.colorProfundo().copy(alpha = 0.8f)
                        )
                    )
            )
            // Elegir el color de la app antes de entrar (Azul o Rosa)
            Row(
                Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(14.dp)
                    .clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.25f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tema", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(8.dp))
                SelectorTema(tema, onTema, tamano = 26)
            }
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
            BotonPrincipal("Tengo mascotas", onClick = { onComenzar(null) }, icono = Icons.Rounded.Pets, modifier = Modifier.fillMaxWidth())
            BotonSecundario("Soy veterinario", onClick = { onComenzar(true) }, icono = Icons.Rounded.MedicalServices, modifier = Modifier.fillMaxWidth())
            BotonSecundario("Ofrezco peluquería, paseos, guardería o entrenamiento", onClick = { onComenzar(false) }, icono = Icons.Rounded.ContentCut, modifier = Modifier.fillMaxWidth())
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
