package com.veterinariaasher.app.ui.screens.bienvenida

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veterinariaasher.app.R
import com.veterinariaasher.app.ui.theme.FondoPatron
import com.veterinariaasher.app.ui.theme.LocalTemaApp
import com.veterinariaasher.app.ui.theme.colorProfundo
import kotlinx.coroutines.delay

/**
 * Presentación animada al abrir la app, con el color del tema del usuario:
 * el logo aparece creciendo con un brillo, luego el nombre, el lema y tres huellitas de carga.
 */
@Composable
fun PresentacionScreen(onTerminar: () -> Unit) {
    val escala = remember { Animatable(0.6f) }
    val opacidadLogo = remember { Animatable(0f) }
    val opacidadTexto = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        opacidadLogo.animateTo(1f, tween(450))
        escala.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        opacidadTexto.animateTo(1f, tween(500))
        delay(650)
        onTerminar()
    }

    // Brillo que "respira" detrás del logo
    val infinita = rememberInfiniteTransition(label = "brillo")
    val pulso by infinita.animateFloat(
        initialValue = 0.85f, targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulso"
    )
    val principal = MaterialTheme.colorScheme.primary
    val profundo = LocalTemaApp.current.colorProfundo()

    FondoPatron {
        // Velo para que el logo resalte sobre el patrón
        Box(
            Modifier.fillMaxSize().background(
                Brush.radialGradient(listOf(profundo.copy(alpha = 0.35f), Color.Black.copy(alpha = 0.55f)))
            )
        )
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    Modifier.size(210.dp).scale(pulso).alpha(opacidadLogo.value * 0.6f).clip(CircleShape)
                        .background(Brush.radialGradient(listOf(principal.copy(alpha = 0.7f), Color.Transparent)))
                )
                Image(
                    painter = painterResource(R.drawable.logo_perro),
                    contentDescription = "Veterinaria Asher",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(150.dp)
                        .scale(escala.value)
                        .alpha(opacidadLogo.value)
                        .shadow(24.dp, CircleShape, ambientColor = principal, spotColor = principal)
                        .clip(CircleShape)
                        .border(4.dp, Brush.linearGradient(listOf(principal, Color.White)), CircleShape)
                )
            }
            Spacer(Modifier.height(28.dp))
            Column(Modifier.alpha(opacidadTexto.value), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Veterinaria Asher", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(6.dp))
                Text("Cuidamos a quienes más amas 💙", color = Color.White.copy(alpha = 0.85f), fontSize = 16.sp)
                Spacer(Modifier.height(32.dp))
                HuellasCargando(principal)
            }
        }
    }
}

/** Tres huellitas que se encienden una tras otra. */
@Composable
private fun HuellasCargando(color: Color) {
    val t = rememberInfiniteTransition(label = "huellas")
    val fase by t.animateFloat(0f, 3f, infiniteRepeatable(tween(1200, easing = LinearEasing)), label = "fase")
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        repeat(3) { i ->
            val activa = fase.toInt() == i
            Icon(
                Icons.Rounded.Pets, contentDescription = null,
                tint = if (activa) color else Color.White.copy(alpha = 0.35f),
                modifier = Modifier.size(if (activa) 26.dp else 22.dp)
            )
        }
    }
}
