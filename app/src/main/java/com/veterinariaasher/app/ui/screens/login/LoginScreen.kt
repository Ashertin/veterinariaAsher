package com.veterinariaasher.app.ui.screens.login

import com.veterinariaasher.app.ui.components.BotonPrincipal
import com.veterinariaasher.app.ui.components.BotonSecundario
import com.veterinariaasher.app.ui.theme.LocalTemaApp
import com.veterinariaasher.app.ui.theme.colorProfundo
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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

@Composable
fun LoginScreen(
    onLoginExitoso: () -> Unit,
    onRegistrarse: () -> Unit,
    onVolver: () -> Unit,
    /** null = dueño de mascota, true = veterinario, false = otro prestador */
    tipoPrestador: Boolean? = null
) {
    val container = appContainer()
    val vm: LoginViewModel = viewModel(factory = viewModelFactory {
        initializer { LoginViewModel(container.usuarioRepository) }
    })
    var verClave by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Encabezado con la foto de la veterinaria y el logo
        Box(Modifier.fillMaxWidth().height(230.dp)) {
            Image(
                painter = painterResource(R.drawable.perro_veterinaria),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                    .background(LocalTemaApp.current.colorProfundo().let { c -> Brush.verticalGradient(listOf(c.copy(alpha = 0.2f), c.copy(alpha = 0.67f))) })
            )
            Image(
                painter = painterResource(R.drawable.logo_perro),
                contentDescription = "Logo Veterinaria Asher",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 48.dp)
                    .size(96.dp)
                    .clip(CircleShape)
                    .border(4.dp, MaterialTheme.colorScheme.background, CircleShape)
            )
            BotonVolver(onClick = onVolver, sobreFoto = true, modifier = Modifier.padding(12.dp))
        }

        Column(
            Modifier.padding(horizontal = 24.dp).padding(top = 60.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("¡Hola de nuevo!", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
            Text(
                when (tipoPrestador) {
                    true -> "Ingresa como veterinario para ver tu agenda"
                    false -> "Ingresa como prestador para ver tu agenda"
                    null -> "Ingresa para ver tus mascotas y citas"
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(28.dp))

            OutlinedTextField(
                value = vm.usuario,
                onValueChange = vm::cambiarUsuario,
                label = { Text("Usuario") },
                leadingIcon = { Text("👤") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = vm.clave,
                onValueChange = vm::cambiarClave,
                label = { Text("Contraseña") },
                leadingIcon = { Text("🔒") },
                trailingIcon = {
                    TextButton(onClick = { verClave = !verClave }) { Text(if (verClave) "Ocultar" else "Ver") }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                visualTransformation = if (verClave) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { vm.iniciarSesion(onLoginExitoso) }),
                modifier = Modifier.fillMaxWidth()
            )
            vm.error?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(24.dp))
            BotonPrincipal("Ingresar", onClick = { vm.iniciarSesion(onLoginExitoso) }, cargando = vm.cargando, icono = Icons.AutoMirrored.Rounded.Login, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
            BotonSecundario(
                when (tipoPrestador) {
                    true -> "¿Eres nuevo? Regístrate como veterinario"
                    false -> "¿Eres nuevo? Regístrate como prestador"
                    null -> "¿Eres nuevo? Regístrate"
                },
                onClick = onRegistrarse, enabled = !vm.cargando, icono = Icons.Rounded.PersonAdd, modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
