package com.example.veterinariaasher.ui.screens.mascotas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.veterinariaasher.appContainer
import com.example.veterinariaasher.ui.components.EstadoCargando
import com.example.veterinariaasher.ui.components.EstadoVacio

@Composable
fun MascotaFormScreen(mascotaId: Int, onListo: () -> Unit) {
    val container = appContainer()
    val vm: MascotaFormViewModel = viewModel(
        key = "mascota_$mascotaId",
        factory = viewModelFactory {
            initializer { MascotaFormViewModel(container.mascotaRepository, mascotaId) }
        }
    )
    var confirmarBorrado by remember { mutableStateOf(false) }

    when {
        vm.cargando -> { EstadoCargando(); return }
        vm.noEncontrada -> { EstadoVacio("🔍", "Esta mascota no existe o pertenece a otro usuario"); return }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            if (vm.esNueva) "Nueva mascota" else "Editar ${vm.nombre}",
            fontSize = 22.sp, fontWeight = FontWeight.Bold
        )

        SeccionFoto(vm)

        OutlinedTextField(
            value = vm.nombre, onValueChange = { vm.nombre = it },
            label = { Text("Nombre *") }, singleLine = true,
            isError = vm.errorNombre != null,
            supportingText = vm.errorNombre?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )
        Text("Especie")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Perro", "Gato", "Otro").forEach { op ->
                FilterChip(
                    selected = vm.especie == op,
                    onClick = { vm.especie = op },
                    label = { Text("${emojiEspecie(op)} $op") }
                )
            }
        }
        OutlinedTextField(
            value = vm.raza, onValueChange = { vm.raza = it },
            label = { Text("Raza") }, singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = vm.edad,
            onValueChange = { nuevo -> if (nuevo.length <= 2 && nuevo.all(Char::isDigit)) vm.edad = nuevo },
            label = { Text("Edad (años) *") }, singleLine = true,
            isError = vm.errorEdad != null,
            supportingText = vm.errorEdad?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Button(
            onClick = { vm.guardar(onListo) },
            enabled = !vm.guardando,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            if (vm.guardando) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
            else Text(if (vm.esNueva) "Guardar mascota" else "Guardar cambios")
        }
        if (!vm.esNueva) {
            OutlinedButton(
                onClick = { confirmarBorrado = true },
                enabled = !vm.guardando,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Eliminar mascota") }
        }
    }

    if (confirmarBorrado) {
        AlertDialog(
            onDismissRequest = { confirmarBorrado = false },
            title = { Text("¿Eliminar a ${vm.nombre}?") },
            text = { Text("Se borrará de tu lista de mascotas.") },
            confirmButton = {
                TextButton(onClick = { confirmarBorrado = false; vm.eliminar(onListo) }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { confirmarBorrado = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun SeccionFoto(vm: MascotaFormViewModel) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        FotoMascota(vm.fotoRuta, vm.especie, Modifier.size(140.dp))
    }
}
