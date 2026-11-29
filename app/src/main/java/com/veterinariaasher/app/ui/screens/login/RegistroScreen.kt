package com.veterinariaasher.app.ui.screens.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.veterinariaasher.app.R
import com.veterinariaasher.app.appContainer
import com.veterinariaasher.app.ui.components.BotonVolver

/** Crear una cuenta nueva. Al terminar, la sesión queda iniciada. */
@Composable
fun RegistroScreen(
    onRegistrado: (tipoPrestador: Boolean?) -> Unit,
    onIrALogin: () -> Unit,
    tipoInicial: Boolean? = null
) {
    val container = appContainer()
    val vm: RegistroViewModel = viewModel(factory = viewModelFactory {
        initializer { RegistroViewModel(container.usuarioRepository) }
    })
    var verClave by remember { mutableStateOf(false) }
    // El tipo elegido en la bienvenida llega ya marcado (se puede cambiar)
    LaunchedEffect(Unit) { if (vm.nombre.isEmpty() && vm.usuario.isEmpty()) vm.tipoPrestador = tipoInicial }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BotonVolver(onClick = onIrALogin, modifier = Modifier.align(Alignment.Start))
        Image(
            painter = painterResource(R.drawable.logo_perro),
            contentDescription = "Logo Veterinaria Asher",
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(88.dp).clip(CircleShape)
        )
        Spacer(Modifier.height(12.dp))
        Text("Crea tu cuenta", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
        Text("Registra a tus mascotas y agenda sus citas", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(20.dp))

        // Tipo de cuenta: dueño o prestador de servicios
        Text("¿Cómo usarás la app?", fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        listOf(
            null to "🐶 Tengo mascotas",
            true to "🩺 Soy veterinario",
            false to "✂️ Ofrezco peluquería, paseos, guardería o entrenamiento"
        ).forEach { (tipo, texto) ->
            FilterChip(
                selected = vm.tipoPrestador == tipo,
                onClick = { vm.tipoPrestador = tipo },
                label = { Text(texto) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (vm.tipoPrestador != null) {
            Text(
                "Después de crear tu cuenta completarás tu perfil de prestador. Igual podrás registrar tus mascotas.",
                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = vm.nombre,
            onValueChange = { if (it.length <= 40) vm.nombre = it },
            label = { Text("Tu nombre") },
            leadingIcon = { Text("🙂") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = vm.usuario,
            onValueChange = { if (it.length <= 20) vm.usuario = it.trim() },
            label = { Text("Nombre de usuario") },
            leadingIcon = { Text("👤") },
            singleLine = true,
            isError = vm.errorUsuario != null,
            supportingText = vm.errorUsuario?.let { { Text(it) } },
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = vm.clave,
            onValueChange = { vm.clave = it },
            label = { Text("Contraseña") },
            leadingIcon = { Text("🔒") },
            trailingIcon = {
                TextButton(onClick = { verClave = !verClave }) { Text(if (verClave) "Ocultar" else "Ver") }
            },
            singleLine = true,
            isError = vm.errorClave != null,
            supportingText = vm.errorClave?.let { { Text(it) } },
            visualTransformation = if (verClave) VisualTransformation.None else PasswordVisualTransformation(),
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = vm.confirmar,
            onValueChange = { vm.confirmar = it },
            label = { Text("Repite la contraseña") },
            leadingIcon = { Text("🔒") },
            singleLine = true,
            isError = vm.errorConfirmar != null,
            supportingText = vm.errorConfirmar?.let { { Text(it) } },
            visualTransformation = if (verClave) VisualTransformation.None else PasswordVisualTransformation(),
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { vm.registrar(onRegistrado) }),
            modifier = Modifier.fillMaxWidth()
        )

        vm.error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { vm.registrar(onRegistrado) },
            enabled = !vm.cargando,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            if (vm.cargando) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
            else Text("Crear cuenta", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onIrALogin) {
            Text("¿Ya tienes cuenta? ")
            Text("Inicia sesión", fontWeight = FontWeight.Bold)
        }
    }
}
