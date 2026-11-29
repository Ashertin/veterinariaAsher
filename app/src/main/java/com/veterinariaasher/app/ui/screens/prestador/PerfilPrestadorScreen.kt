package com.veterinariaasher.app.ui.screens.prestador

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veterinariaasher.app.appContainer
import com.veterinariaasher.app.data.model.CatalogoServicios
import com.veterinariaasher.app.data.remote.PrestadorDto
import com.veterinariaasher.app.data.remote.mensajeAmigable
import com.veterinariaasher.app.ui.components.ContactoPrestador
import com.veterinariaasher.app.ui.components.EstadoCargando
import com.veterinariaasher.app.ui.components.EstadoError

/**
 * Perfil profesional público de un veterinario o cuidador.
 * Muestra título, universidad y tarjeta profesional (veterinarios), servicios, contacto y redes.
 * La cédula nunca se muestra.
 */
@Composable
fun PerfilPrestadorScreen(prestadorId: String, onAgendar: (String) -> Unit) {
    val container = appContainer()
    var perfil by remember { mutableStateOf<PrestadorDto?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var intento by remember { mutableIntStateOf(0) }

    LaunchedEffect(prestadorId, intento) {
        error = null
        container.prestadorRepository.perfil(prestadorId)
            .onSuccess { perfil = it }
            .onFailure { error = it.mensajeAmigable() }
    }

    val p = perfil
    when {
        error != null -> { EstadoError(error!!, onReintentar = { intento++ }); return }
        p == null -> { EstadoCargando("Cargando perfil..."); return }
    }
    p!!

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Encabezado
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(72.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) { Text(if (p.esVeterinario) "🩺" else "🐾", fontSize = 34.sp) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(p.nombre, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text(p.etiqueta, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
        }

        // Formación profesional (veterinarios)
        if (p.esVeterinario && p.id != PrestadorDto.CLINICA_ID) {
            Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("🎓 Formación profesional", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    if (p.tituloProfesional.isNotBlank()) Text(p.tituloProfesional, fontWeight = FontWeight.SemiBold)
                    if (p.universidad.isNotBlank()) Text("🏛️ ${p.universidad}")
                    if (p.tarjetaProfesional.isNotBlank()) Text("🪪 Tarjeta profesional N.° ${p.tarjetaProfesional}")
                    Spacer(Modifier.height(4.dp))
                    val (texto, color) = if (p.verificado)
                        "✅ Título verificado por Veterinaria Asher" to Color(0xFF2E7D32)
                    else "⏳ Verificación en curso: aún no ofrece servicios médicos" to Color(0xFFB26A00)
                    Box(Modifier.clip(RoundedCornerShape(10.dp)).background(color.copy(alpha = 0.15f)).padding(10.dp)) {
                        Text(texto, color = color, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
            }
        }

        if (p.descripcion.isNotBlank()) {
            Text("Sobre mí", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(p.descripcion)
        }

        // Dónde atiende
        val lugar = listOf(p.direccion, p.barrio).filter { it.isNotBlank() }.joinToString(", ")
        if (lugar.isNotBlank() || p.aDomicilio) {
            Text("Dónde atiende", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            if (lugar.isNotBlank()) Text("📍 $lugar, Pereira")
            if (p.aDomicilio) Text("🚗 Atiende a domicilio")
        }
        if (p.atiendeUrgencias && p.verificado) {
            Text("🚨 Urgencias: ${if (p.urgencias24h) "24 horas" else p.horarioUrgencias}", fontWeight = FontWeight.SemiBold)
        }

        // Servicios con botón para agendar
        Text("Servicios", fontWeight = FontWeight.Bold, fontSize = 17.sp)
        CatalogoServicios.servicios.filter { p.puedeOfrecer(it) }.forEach { s ->
            OutlinedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${s.emoji}  ${s.nombre}", modifier = Modifier.weight(1f))
                    TextButton(onClick = { onAgendar(s.nombre) }) { Text("Agendar") }
                }
            }
        }

        // Contacto: celular y redes sociales (la cédula no se muestra)
        if (p.id != PrestadorDto.CLINICA_ID) {
            Text("Contacto", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            ContactoPrestador(p, mensaje = "Hola ${p.nombre}, vi tu perfil en la app Veterinaria Asher y quiero información.")
        }
    }
}
