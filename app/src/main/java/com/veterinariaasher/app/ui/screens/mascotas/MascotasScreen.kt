package com.veterinariaasher.app.ui.screens.mascotas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.veterinariaasher.app.appContainer
import com.veterinariaasher.app.ui.components.EncabezadoLista
import com.veterinariaasher.app.data.local.MascotaEntity
import com.veterinariaasher.app.data.model.UnidadEdad
import com.veterinariaasher.app.ui.components.BotonesRedes
import com.veterinariaasher.app.ui.components.EstadoCargando
import com.veterinariaasher.app.ui.components.EstadoVacio

@Composable
fun MascotasScreen(
    onNueva: () -> Unit,
    onAbrir: (Int) -> Unit
) {
    val container = appContainer()
    val vm: MascotasViewModel = viewModel(factory = viewModelFactory {
        initializer { MascotasViewModel(container.mascotaRepository) }
    })
    val mascotas by vm.mascotas.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onNueva) { Text("＋ Agregar mascota") }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            val lista = mascotas
            when {
                lista == null -> EstadoCargando("Cargando tus mascotas...")
                lista.isEmpty() -> EstadoVacio("🐶", "Aún no tienes mascotas registradas.\nAgrega la primera para agendar sus citas.")
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        EncabezadoLista(
                            titulo = "Tu familia peluda",
                            detalle = if (lista.size == 1) "1 mascota registrada" else "${lista.size} mascotas registradas"
                        )
                    }
                    items(lista, key = { it.id }) { mascota ->
                        TarjetaMascota(mascota, onClick = { onAbrir(mascota.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaMascota(mascota: MascotaEntity, onClick: () -> Unit) {
    Card(onClick = onClick, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            FotoMascota(mascota.fotoRuta, mascota.especie, Modifier.size(64.dp))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(mascota.nombre, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("${mascota.especie} · ${mascota.raza.ifBlank { "Sin raza" }}")
                Text(
                    UnidadEdad.texto(mascota.edad, mascota.unidadEdad),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                BotonesRedes(mascota)
            }
            Text("›", fontSize = 28.sp)
        }
    }
}
