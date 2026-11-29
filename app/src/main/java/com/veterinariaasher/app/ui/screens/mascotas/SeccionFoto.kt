package com.veterinariaasher.app.ui.screens.mascotas

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.veterinariaasher.app.data.local.AlmacenFotos
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Foto de la mascota en su formulario. */
@Composable
fun SeccionFoto(vm: MascotaFormViewModel) {
    CapturaFoto(
        fotoRuta = vm.fotoRuta,
        motivo = "la foto de tu mascota",
        onFoto = vm::ponerFoto,
        onQuitar = vm::quitarFoto
    ) { FotoMascota(vm.fotoRuta, vm.especie, Modifier.size(160.dp)) }
}

/**
 * Captura de una foto reutilizable (mascota, título profesional...): pide el permiso de cámara,
 * abre la cámara del teléfono y guarda la imagen en el almacenamiento interno de la app.
 * Con [permitirGaleria] también deja elegir una foto que ya esté en el teléfono.
 */
@Composable
fun CapturaFoto(
    fotoRuta: String?,
    motivo: String,
    onFoto: (String) -> Unit,
    onQuitar: () -> Unit,
    permitirGaleria: Boolean = false,
    vista: @Composable () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Ruta del archivo que la cámara está llenando (sobrevive a la rotación de pantalla)
    var rutaPendiente by rememberSaveable { mutableStateOf<String?>(null) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var permisoBloqueado by remember { mutableStateOf(false) }

    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val ruta = rutaPendiente
        rutaPendiente = null
        if (ok && ruta != null && File(ruta).length() > 0) {
            onFoto(ruta)
            mensaje = null
        } else {
            AlmacenFotos.borrar(ruta) // el usuario canceló: no dejamos archivos vacíos
            mensaje = "No se tomó la foto"
        }
    }

    fun abrirCamara() {
        val archivo = AlmacenFotos.nuevoArchivo(context)
        rutaPendiente = archivo.absolutePath
        try {
            camara.launch(AlmacenFotos.uriPara(context, archivo))
        } catch (e: ActivityNotFoundException) {
            rutaPendiente = null
            archivo.delete()
            mensaje = "Este dispositivo no tiene una app de cámara disponible"
        }
    }

    val permiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) {
            permisoBloqueado = false
            abrirCamara()
        } else {
            // Si Android ya no muestra el diálogo, el usuario debe activarlo en Ajustes
            val actividad = context.buscarActividad()
            permisoBloqueado = actividad != null &&
                !ActivityCompat.shouldShowRequestPermissionRationale(actividad, Manifest.permission.CAMERA)
            mensaje = "Sin permiso de cámara no podemos tomar $motivo"
        }
    }

    // Galería: no necesita permisos (selector de fotos del sistema). Se copia al almacenamiento de la app.
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val ruta = withContext(Dispatchers.IO) {
                runCatching {
                    val destino = AlmacenFotos.nuevoArchivo(context)
                    context.contentResolver.openInputStream(uri)!!.use { entrada ->
                        destino.outputStream().use { entrada.copyTo(it) }
                    }
                    destino.absolutePath
                }.getOrNull()
            }
            if (ruta != null) { onFoto(ruta); mensaje = null } else mensaje = "No se pudo leer esa imagen"
        }
    }

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        vista()
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = {
                val tienePermiso = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
                if (tienePermiso) abrirCamara() else permiso.launch(Manifest.permission.CAMERA)
            }) {
                Text(if (fotoRuta == null) "📷 Tomar foto" else "📷 Cambiar foto")
            }
            if (permitirGaleria) {
                OutlinedButton(onClick = {
                    galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text("🖼️ Galería") }
            }
            if (fotoRuta != null) {
                TextButton(onClick = onQuitar) { Text("Quitar") }
            }
        }
        mensaje?.let {
            Text(it, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
        }
        if (permisoBloqueado) {
            TextButton(onClick = {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                )
            }) { Text("Abrir ajustes para dar el permiso") }
        }
    }
}

private tailrec fun Context.buscarActividad(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.buscarActividad()
    else -> null
}
