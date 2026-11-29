package com.veterinariaasher.app.ui.screens.prestador

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veterinariaasher.app.appContainer
import com.veterinariaasher.app.data.model.CatalogoServicios
import com.veterinariaasher.app.data.remote.PrestadorDto
import com.veterinariaasher.app.data.remote.mensajeAmigable
import com.veterinariaasher.app.ui.components.EstadoCargando
import com.veterinariaasher.app.ui.components.EstadoError
import com.veterinariaasher.app.ui.components.EstadoVacio

/** "Nuestros profesionales": veterinarios verificados y cuidadores de Pereira. */
@Composable
fun DirectorioScreen(onAbrir: (String) -> Unit) {
    val container = appContainer()
    var lista by remember { mutableStateOf<List<PrestadorDto>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var intento by remember { mutableIntStateOf(0) }
    var filtro by rememberSaveable { mutableIntStateOf(0) } // 0 todos, 1 veterinarios, 2 cuidadores

    LaunchedEffect(intento) {
        error = null
        container.prestadorRepository.directorio()
            .onSuccess { lista = it }
            .onFailure { error = it.mensajeAmigable() }
    }

    val todos = lista
    when {
        error != null && todos == null -> { EstadoError(error!!, onReintentar = { intento++ }); return }
        todos == null -> { EstadoCargando("Buscando profesionales..."); return }
    }
    val visibles = todos!!.filter {
        when (filtro) { 1 -> it.esVeterinario; 2 -> !it.esVeterinario; else -> true }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Nuestros profesionales", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Text("Veterinarios verificados y cuidadores de Pereira", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todos", "🩺 Veterinarios", "🐾 Cuidadores").forEachIndexed { i, t ->
                    FilterChip(selected = filtro == i, onClick = { filtro = i }, label = { Text(t) })
                }
            }
        }
        if (visibles.isEmpty()) item {
            EstadoVacio("🔍", "Todavía no hay profesionales en esta categoría.")
        }
        items(visibles, key = { it.id!! }) { p ->
            Card(onClick = { onAbrir(p.id!!) }, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (p.esVeterinario) "🩺" else "🐾", fontSize = 30.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(p.nombre, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text(p.etiqueta, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                        if (p.esVeterinario && p.universidad.isNotBlank()) {
                            Text("🎓 ${p.universidad}", fontSize = 13.sp)
                        }
                        Text(
                            p.servicios.mapNotNull { CatalogoServicios.porNombre(it)?.emoji }.joinToString(" "),
                            fontSize = 16.sp
                        )
                    }
                    Text("Ver perfil ›", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
