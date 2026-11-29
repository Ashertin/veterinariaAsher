package com.veterinariaasher.app.ui.screens.prestador

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil3.compose.AsyncImage
import com.veterinariaasher.app.appContainer
import com.veterinariaasher.app.data.model.RedSocial
import com.veterinariaasher.app.data.remote.PrestadorDto
import com.veterinariaasher.app.ui.components.EstadoCargando
import com.veterinariaasher.app.ui.components.EstadoError
import com.veterinariaasher.app.ui.components.abrirEnlace
import com.veterinariaasher.app.ui.screens.mascotas.CapturaFoto
import java.io.File

/**
 * Registro del perfil de un veterinario o cuidador.
 * [veterinarioInicial] preselecciona el tipo cuando viene desde el registro de cuenta.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrestadorFormScreen(veterinarioInicial: Boolean?, onListo: () -> Unit) {
    val container = appContainer()
    val usuario by container.usuarioRepository.usuarioActivo.collectAsStateWithLifecycle(initialValue = null)
    val nombreUsuario = usuario?.usuario ?: run { EstadoCargando(); return }
    val vm: PrestadorFormViewModel = viewModel(
        key = "prestador_$nombreUsuario",
        factory = viewModelFactory {
            initializer { PrestadorFormViewModel(container.prestadorRepository, container.tituloLocal, nombreUsuario) }
        }
    )
    // Preselección del tipo una sola vez, solo para perfiles nuevos
    LaunchedEffect(vm.cargando) {
        if (!vm.cargando && vm.esNuevo && veterinarioInicial != null) vm.elegirTipo(veterinarioInicial)
    }

    when {
        vm.cargando -> { EstadoCargando("Buscando tu perfil..."); return }
        vm.errorCarga != null -> { EstadoError(vm.errorCarga!!, onReintentar = vm::cargar); return }
    }

    val context = LocalContext.current
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            if (vm.esNuevo) "Ofrece tus servicios" else "Mi perfil de prestador",
            fontSize = 24.sp, fontWeight = FontWeight.ExtraBold
        )
        Text(
            "Los dueños de mascotas de Pereira podrán encontrarte y agendar contigo.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Tipo de prestador
        Text("¿Qué eres?", fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = vm.esVeterinario, onClick = { vm.elegirTipo(true) },
                label = { Text("🩺 Veterinario") })
            FilterChip(selected = !vm.esVeterinario, onClick = { vm.elegirTipo(false) },
                label = { Text("✂️ Peluquero, paseador o cuidador") })
        }
        Text(
            if (vm.esVeterinario)
                "Para ofrecer servicios médicos debes adjuntar tu título y tarjeta profesional. Tu perfil quedará en revisión hasta que la Veterinaria Asher lo verifique."
            else
                "No necesitas título para peluquería, paseos, guardería o entrenamiento. Puedes atender en un local o a domicilio.",
            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = vm.nombre, onValueChange = { if (it.length <= 50) vm.nombre = it },
            label = { Text(if (vm.esVeterinario) "Nombre del veterinario o consultorio *" else "Tu nombre o el de tu negocio *") },
            singleLine = true, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
        )
        OutlinedTextField(
            value = vm.whatsapp,
            onValueChange = { n -> if (n.length <= 10 && n.all(Char::isDigit)) vm.whatsapp = n },
            label = { Text("WhatsApp *") }, prefix = { Text("+57 ") },
            placeholder = { Text("3001234567") }, singleLine = true,
            isError = vm.errorWhatsapp != null, supportingText = vm.errorWhatsapp?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Servicios que ofreces *", fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            vm.serviciosDisponibles.forEach { s ->
                FilterChip(
                    selected = s.nombre in vm.servicios,
                    onClick = { vm.alternarServicio(s.nombre) },
                    label = { Text("${s.emoji} ${s.nombre}") }
                )
            }
        }

        OutlinedTextField(
            value = vm.descripcion, onValueChange = { if (it.length <= 300) vm.descripcion = it },
            label = { Text("Cuéntale a los clientes sobre ti") },
            supportingText = { Text("${vm.descripcion.length}/300") }, minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(checked = vm.aDomicilio, onCheckedChange = { vm.aDomicilio = it })
            Spacer(Modifier.width(10.dp))
            Text("Atiendo a domicilio (voy a la casa del cliente)")
        }
        OutlinedTextField(
            value = vm.direccion, onValueChange = { if (it.length <= 80) vm.direccion = it },
            label = { Text(if (vm.esVeterinario) "Dirección del consultorio *" else if (vm.aDomicilio) "Dirección (opcional)" else "Dirección del local *") },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = vm.barrio, onValueChange = { if (it.length <= 40) vm.barrio = it },
            label = { Text("Barrio") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
        )

        if (vm.esVeterinario) SeccionVeterinario(vm)
        else {
            OutlinedTextField(
                value = vm.cedula,
                onValueChange = { n -> if (n.length <= 10 && n.all(Char::isDigit)) vm.cedula = n },
                label = { Text("Número de cédula *") },
                leadingIcon = { Text("🪪") },
                singleLine = true,
                isError = vm.errorCedula != null,
                supportingText = {
                    Text(vm.errorCedula ?: "Para que los clientes sepan que eres una persona identificada. No se muestra a nadie.")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Redes sociales donde muestra su trabajo
        Text("Redes sociales (opcional)", fontWeight = FontWeight.SemiBold)
        Text("Muestra fotos y videos de tu trabajo para generar confianza.",
            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        RedSocial.entries.forEach { red ->
            val texto = vm.redes[red].orEmpty()
            val error = vm.errorRed(red)
            OutlinedTextField(
                value = texto,
                onValueChange = { if (it.length <= 200) vm.redes[red] = it.trim() },
                label = { Text(red.nombre) },
                placeholder = { Text(red.ejemplo) },
                leadingIcon = { Text(red.emoji, fontSize = 18.sp) },
                trailingIcon = {
                    val url = red.normalizar(texto).getOrNull()
                    if (!url.isNullOrEmpty()) TextButton(onClick = { abrirEnlace(context, url) }) { Text("Ver") }
                },
                singleLine = true, isError = error != null,
                supportingText = error?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth()
            )
        }

        vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold) }

        Button(
            onClick = vm::guardar,
            enabled = !vm.guardando,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            if (vm.guardando) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
            else Text(if (vm.esNuevo) "Publicar mi perfil" else "Guardar cambios", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    }

    // Confirmación al guardar
    vm.guardado?.let { p ->
        AlertDialog(
            onDismissRequest = { vm.mensajeLeido(); onListo() },
            icon = { Text(if (p.estado == PrestadorDto.ESTADO_PENDIENTE) "⏳" else "✅", fontSize = 40.sp) },
            title = { Text(if (p.estado == PrestadorDto.ESTADO_PENDIENTE) "Perfil enviado a revisión" else "¡Tu perfil está publicado!") },
            text = {
                Text(
                    if (p.estado == PrestadorDto.ESTADO_PENDIENTE)
                        "La Veterinaria Asher revisará tu tarjeta profesional. Cuando te verifiquen, los clientes podrán agendar tus servicios médicos" +
                            (if (p.atiendeUrgencias) " y aparecerás en Emergencias." else ".") +
                            (if (p.servicios.any { s -> s == "Peluquería Canina" }) " La peluquería ya está disponible." else "")
                    else "Los dueños de mascotas ya pueden agendar contigo. Revisa tus citas en Mi negocio."
                )
            },
            confirmButton = { Button(onClick = { vm.mensajeLeido(); onListo() }) { Text("Ir a Mi negocio") } }
        )
    }
}

@Composable
private fun SeccionVeterinario(vm: PrestadorFormViewModel) {
    Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("🎓 Verificación profesional", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text("El título y la universidad aparecen en tu perfil público.",
                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(
                value = vm.tituloProfesional, onValueChange = { if (it.length <= 60) vm.tituloProfesional = it },
                label = { Text("Título obtenido *") },
                placeholder = { Text("Médico Veterinario Zootecnista") },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            )
            OutlinedTextField(
                value = vm.universidad, onValueChange = { if (it.length <= 80) vm.universidad = it },
                label = { Text("Universidad *") },
                placeholder = { Text("Ej. Universidad de Caldas") },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            )
            OutlinedTextField(
                value = vm.tarjeta,
                onValueChange = { t -> if (t.length <= 20 && t.all { it.isLetterOrDigit() || it == '-' }) vm.tarjeta = t.uppercase() },
                label = { Text("Número de tarjeta profesional *") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Text("Foto del título o de la tarjeta profesional *", fontWeight = FontWeight.SemiBold)
            CapturaFoto(
                fotoRuta = vm.fotoTitulo,
                motivo = "la foto de tu título",
                onFoto = vm::ponerTitulo,
                onQuitar = vm::quitarTitulo,
                permitirGaleria = true
            ) {
                val archivo = remember(vm.fotoTitulo) { vm.fotoTitulo?.let(::File)?.takeIf { it.exists() } }
                Box(
                    Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    if (archivo != null) {
                        AsyncImage(model = archivo, contentDescription = "Título profesional",
                            contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                    } else Text("🎓 Sin foto del título", color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Text(
                "La foto se guarda solo en tu teléfono. La Veterinaria Asher verifica tu número de tarjeta profesional.",
                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = vm.atiendeUrgencias, onCheckedChange = { vm.atiendeUrgencias = it })
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("🚨 Atiendo urgencias", fontWeight = FontWeight.SemiBold)
                    Text("Tu WhatsApp aparecerá en la pantalla de Emergencia cuando estés verificado.",
                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (vm.atiendeUrgencias) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = vm.urgencias24h, onCheckedChange = { vm.urgencias24h = it })
                    Text("Atiendo urgencias las 24 horas")
                }
                if (!vm.urgencias24h) {
                    OutlinedTextField(
                        value = vm.horarioUrgencias, onValueChange = { if (it.length <= 60) vm.horarioUrgencias = it },
                        label = { Text("Horario de urgencias *") },
                        placeholder = { Text("Lunes a sábado, 6 p. m. a 10 p. m.") },
                        singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
