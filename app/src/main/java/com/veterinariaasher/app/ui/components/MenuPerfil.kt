package com.veterinariaasher.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veterinariaasher.app.ui.theme.TemaApp

/** Círculo con la inicial del usuario que abre su menú: tema, contraseña y cerrar sesión. */
@Composable
fun MenuPerfil(
    nombre: String,
    usuario: String,
    rol: String,
    temaActual: TemaApp,
    onTema: (TemaApp) -> Unit,
    onCambiarClave: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        Box(
            Modifier
                .padding(end = 8.dp)
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.22f))
                .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                .clickable { abierto = true },
            contentAlignment = Alignment.Center
        ) {
            Text(nombre.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("@$usuario · $rol", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider()
            Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Text("Tema", modifier = Modifier.weight(1f))
                SelectorTema(temaActual, onTema)
            }
            DropdownMenuItem(
                text = { Text("Cambiar contraseña") },
                leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null) },
                onClick = { abierto = false; onCambiarClave() }
            )
            DropdownMenuItem(
                text = { Text("Cerrar sesión", color = MaterialTheme.colorScheme.error) },
                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                onClick = { abierto = false; onCerrarSesion() }
            )
        }
    }
}

/** Círculos de color para elegir el tema (Azul o Rosa). */
@Composable
fun SelectorTema(actual: TemaApp, onTema: (TemaApp) -> Unit, tamano: Int = 30) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TemaApp.entries.forEach { t ->
            val elegido = t == actual
            Box(
                Modifier
                    .size(tamano.dp)
                    .clip(CircleShape)
                    .background(t.muestra)
                    .border(if (elegido) 3.dp else 1.dp, if (elegido) Color.White else Color.White.copy(alpha = 0.4f), CircleShape)
                    .clickable { onTema(t) },
                contentAlignment = Alignment.Center
            ) {
                if (elegido) Icon(Icons.Rounded.Check, contentDescription = "Tema ${t.nombre}", tint = Color.White, modifier = Modifier.size((tamano * 0.6).dp))
            }
        }
    }
}
