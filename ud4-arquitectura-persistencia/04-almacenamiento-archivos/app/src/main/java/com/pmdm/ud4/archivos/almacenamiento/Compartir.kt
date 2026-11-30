package com.pmdm.ud4.archivos.almacenamiento

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/*
 * Apartado 4.6. FileProvider: compartir un archivo PRIVADO con otras apps.
 *
 * getUriForFile convierte  /data/data/com.pmdm.ud4.archivos/files/exportaciones/notas.txt
 * en                       content://com.pmdm.ud4.archivos.fileprovider/mis_archivos/notas.txt
 * La app que lo recibe solo puede leerlo gracias a FLAG_GRANT_READ_URI_PERMISSION,
 * y solo mientras lo necesita.
 */

/** La Nota de la lección (aquí basta con título y contenido). */
data class Nota(val titulo: String, val contenido: String)

fun uriParaCompartir(context: Context, archivo: File): Uri =
    FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",   // igual que android:authorities del manifiesto
        archivo
    )

fun compartirArchivo(context: Context, archivo: File) {
    val uri = uriParaCompartir(context, archivo)

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"  // o el MIME type adecuado
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    context.startActivity(Intent.createChooser(intent, "Compartir archivo"))
}

/*
 * Ejemplo práctico de los apuntes: exportar notas.
 * CAMBIO: lo separamos en dos funciones. exportarNotas solo crea el archivo
 * (trabajo de disco, en Dispatchers.IO) y devuelve el File; después la pantalla
 * llama a compartirArchivo en el hilo principal (startActivity).
 */
fun exportarNotas(context: Context, notas: List<Nota>): File {
    // 1. Crear el archivo
    val directorio = File(context.filesDir, "exportaciones")
    directorio.mkdirs()
    val archivo = File(directorio, "notas_export_${System.currentTimeMillis()}.txt")

    // 2. Escribir el contenido
    archivo.writeText(
        notas.joinToString("\n\n") { nota ->
            "# ${nota.titulo}\n${nota.contenido}"
        }
    )
    return archivo
}
