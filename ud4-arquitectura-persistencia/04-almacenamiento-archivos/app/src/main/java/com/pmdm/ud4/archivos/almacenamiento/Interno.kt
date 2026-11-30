package com.pmdm.ud4.archivos.almacenamiento

import android.content.Context
import java.io.File

/*
 * Apartado 4.2. Almacenamiento INTERNO: /data/data/<paquete>/files/
 * Privado de la app, sin permisos, se borra al desinstalar.
 *
 * El código es el de los apuntes, sin cambios.
 * ⚠ Son operaciones de disco (bloqueantes): la pantalla las llama con
 *   withContext(Dispatchers.IO) para no congelar la interfaz.
 */

fun guardarTexto(context: Context, nombreArchivo: String, contenido: String) {
    context.openFileOutput(nombreArchivo, Context.MODE_PRIVATE).use { outputStream ->
        outputStream.write(contenido.toByteArray())
    }
}

fun guardarTextoConFile(context: Context, nombreArchivo: String, contenido: String) {
    val archivo = File(context.filesDir, nombreArchivo)
    archivo.writeText(contenido)
}

fun leerTexto(context: Context, nombreArchivo: String): String {
    return context.openFileInput(nombreArchivo).bufferedReader().use {
        it.readText()
    }
}

fun leerTextoConFile(context: Context, nombreArchivo: String): String {
    val archivo = File(context.filesDir, nombreArchivo)
    return if (archivo.exists()) archivo.readText() else ""
}

fun listarArchivos(context: Context): List<String> {
    return context.fileList().toList()
}

fun eliminarArchivo(context: Context, nombreArchivo: String): Boolean {
    return context.deleteFile(nombreArchivo)
}

fun obtenerDirectorioExportaciones(context: Context): File {
    val directorio = File(context.filesDir, "exportaciones")
    if (!directorio.exists()) {
        directorio.mkdirs()
    }
    return directorio
}
