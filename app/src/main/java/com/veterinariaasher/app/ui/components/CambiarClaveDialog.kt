package com.veterinariaasher.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.veterinariaasher.app.appContainer
import com.veterinariaasher.app.data.remote.mensajeAmigable
import kotlinx.coroutines.launch

/** Cambiar la contraseña del usuario activo (se actualiza en el servidor y en el teléfono). */
@Composable
fun CambiarClaveDialog(onCerrar: () -> Unit) {
    val container = appContainer()
    val scope = rememberCoroutineScope()
    var actual by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var guardando by remember { mutableStateOf(false) }
    var listo by remember { mutableStateOf(false) }

    fun guardar() {
        if (guardando) return
        error = when {
            actual.isEmpty() -> "Escribe tu contraseña actual"
            nueva.length < 4 -> "La nueva contraseña debe tener al menos 4 caracteres"
            nueva != confirmar -> "Las contraseñas nuevas no coinciden"
            nueva == actual -> "La nueva contraseña debe ser diferente"
            else -> null
        }
        if (error != null) return
        guardando = true
        scope.launch {
            container.usuarioRepository.cambiarClave(actual, nueva)
                .onSuccess { listo = true }
                .onFailure { error = if (it is IllegalArgumentException) it.message else it.mensajeAmigable() }
            guardando = false
        }
    }

    if (listo) {
        AlertDialog(
            onDismissRequest = onCerrar,
            icon = { Text("✅") },
            title = { Text("Contraseña actualizada") },
            text = { Text("Usa tu nueva contraseña para entrar desde cualquier teléfono.") },
            confirmButton = { Button(onClick = onCerrar) { Text("Listo") } }
        )
        return
    }

    AlertDialog(
        onDismissRequest = { if (!guardando) onCerrar() },
        title = { Text("🔑 Cambiar contraseña") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple("Contraseña actual", actual) { v: String -> actual = v },
                    Triple("Nueva contraseña", nueva) { v: String -> nueva = v },
                    Triple("Repite la nueva", confirmar) { v: String -> confirmar = v }
                ).forEach { (etiqueta, valor, cambiar) ->
                    OutlinedTextField(
                        value = valor, onValueChange = { cambiar(it); error = null },
                        label = { Text(etiqueta) }, singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(onClick = ::guardar, enabled = !guardando) {
                if (guardando) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Guardar")
            }
        },
        dismissButton = { TextButton(onClick = onCerrar, enabled = !guardando) { Text("Cancelar") } }
    )
}
