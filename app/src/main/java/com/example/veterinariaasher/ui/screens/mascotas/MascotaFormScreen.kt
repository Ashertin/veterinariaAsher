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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.veterinariaasher.appContainer
import com.example.veterinariaasher.data.model.UnidadEdad
import com.example.veterinariaasher.ui.components.EstadoCargando
import com.example.veterinariaasher.ui.components.EstadoVacio

@OptIn(ExperimentalMaterial3Api::class)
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
        Text("Especie", fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Perro", "Gato", "Otro").forEach { op ->
                FilterChip(
                    selected = vm.especie == op,
                    onClick = { vm.elegirEspecie(op) },
                    label = { Text("${emojiEspecie(op)} $op") }
                )
            }
        }

        if (vm.especie == "Otro") {
            OutlinedTextField(
                value = vm.otroAnimal,
                onValueChange = { if (it.length <= 30) vm.otroAnimal = it },
                label = { Text("¿Qué animal es? *") },
                placeholder = { Text("Conejo, hámster, loro, tortuga...") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            ListaRazas(vm)
        }

        if (vm.escribeRaza) {
            OutlinedTextField(
                value = vm.razaEscrita,
                onValueChange = { if (it.length <= 40) vm.razaEscrita = it },
                label = { Text(if (vm.especie == "Otro") "Raza o tipo (opcional)" else "Escribe la raza *") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Text("Edad", fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = vm.edad,
                onValueChange = { nuevo -> if (nuevo.length <= 2 && nuevo.all(Char::isDigit)) vm.edad = nuevo },
                label = { Text("Edad *") },
                singleLine = true,
                isError = vm.errorEdad != null,
                supportingText = vm.errorEdad?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.width(110.dp)
            )
            SingleChoiceSegmentedButtonRow(Modifier.weight(1f).padding(top = 8.dp)) {
                UnidadEdad.todas.forEachIndexed { i, unidad ->
                    SegmentedButton(
                        selected = vm.unidadEdad == unidad,
                        onClick = { vm.elegirUnidad(unidad) },
                        shape = SegmentedButtonDefaults.itemShape(i, UnidadEdad.todas.size)
                    ) { Text(unidad) }
                }
            }
        }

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

/** Botón que despliega la lista de razas según la especie elegida. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListaRazas(vm: MascotaFormViewModel) {
    var abierta by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = abierta, onExpandedChange = { abierta = it }) {
        OutlinedTextField(
            value = vm.raza,
            onValueChange = {},
            readOnly = true,
            label = { Text("Raza de ${vm.especie.lowercase()} *") },
            placeholder = { Text("Toca para elegir") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = abierta) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = abierta, onDismissRequest = { abierta = false }) {
            vm.opcionesRaza.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        vm.raza = opcion
                        abierta = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}
