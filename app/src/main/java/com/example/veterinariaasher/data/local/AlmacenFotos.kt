package com.example.veterinariaasher.data.local

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/**
 * Guarda las fotos de las mascotas en el almacenamiento interno (filesDir/fotos).
 * Room solo guarda la ruta del archivo, así la foto sigue disponible al reiniciar.
 */
object AlmacenFotos {
    private fun carpeta(context: Context) = File(context.filesDir, "fotos").apply { mkdirs() }

    fun nuevoArchivo(context: Context): File =
        File(carpeta(context), "mascota_${System.currentTimeMillis()}.jpg")

    fun uriPara(context: Context, archivo: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)

    fun borrar(ruta: String?) {
        if (ruta != null) runCatching { File(ruta).delete() }
    }
}
