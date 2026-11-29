package com.veterinariaasher.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veterinariaasher.app.ui.theme.LocalTemaApp
import com.veterinariaasher.app.ui.theme.colorProfundo

private val Pildora = RoundedCornerShape(50)

/** Degradado de la marca: color principal hacia el tono profundo del tema (azul o rosa). */
@Composable
fun degradadoMarca(): Brush {
    val principal = MaterialTheme.colorScheme.primary
    val profundo = LocalTemaApp.current.colorProfundo()
    return Brush.linearGradient(listOf(principal, lerpColor(principal, profundo, 0.55f)))
}

private fun lerpColor(a: Color, b: Color, t: Float) = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = 1f
)

/**
 * Botón principal "futurista": degradado, forma de píldora, brillo del color del tema
 * y una leve reducción de tamaño al presionarlo.
 */
@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    enabled: Boolean = true,
    cargando: Boolean = false,
    alto: Dp = 56.dp,
    degradado: Brush = degradadoMarca()
) {
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()
    val escala by animateFloatAsState(if (presionado) 0.96f else 1f, label = "escala")
    val activo = enabled && !cargando
    val brillo = MaterialTheme.colorScheme.primary

    Box(
        modifier
            .scale(escala)
            .heightIn(min = alto)
            .shadow(if (activo) 14.dp else 0.dp, Pildora, ambientColor = brillo, spotColor = brillo)
            .clip(Pildora)
            .background(degradado)
            .alpha(if (activo || cargando) 1f else 0.5f)
            .clickable(
                interactionSource = interaccion,
                indication = ripple(color = Color.White),
                enabled = activo,
                onClick = onClick
            )
            .padding(horizontal = 22.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        if (cargando) {
            CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.5.dp, color = Color.White)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icono != null) {
                    Icon(icono, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                }
                Text(
                    texto, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                    letterSpacing = 0.5.sp, textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** Botón secundario: fondo translúcido con borde en degradado del tema. */
@Composable
fun BotonSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    enabled: Boolean = true,
    alto: Dp = 52.dp
) {
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()
    val escala by animateFloatAsState(if (presionado) 0.96f else 1f, label = "escala")
    val color = MaterialTheme.colorScheme.primary

    Box(
        modifier
            .scale(escala)
            .heightIn(min = alto)
            .clip(Pildora)
            .background(color.copy(alpha = 0.08f))
            .border(1.5.dp, degradadoMarca(), Pildora)
            .alpha(if (enabled) 1f else 0.5f)
            .clickable(interactionSource = interaccion, indication = ripple(color = color), enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icono != null) {
                Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(texto, color = color, fontWeight = FontWeight.Bold, fontSize = 15.sp, textAlign = TextAlign.Center)
        }
    }
}
