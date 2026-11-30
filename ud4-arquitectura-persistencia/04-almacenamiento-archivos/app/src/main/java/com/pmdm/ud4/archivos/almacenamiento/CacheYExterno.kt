package com.pmdm.ud4.archivos.almacenamiento

import android.content.Context
import android.os.Environment
import java.io.File

/*
 * Apartado 4.3. CACHÉ interna: /data/data/<paquete>/cache/
 * Como el almacenamiento interno, pero Android puede vaciarla si falta espacio.
 * Úsala para datos temporales y que se puedan regenerar.
 */

fun guardarEnCache(context: Context, nombreArchivo: String, contenido: String) {
    val archivo = File(context.cacheDir, nombreArchivo)
    archivo.writeText(contenido)
}

fun leerDeCache(context: Context, nombreArchivo: String): String? {
    val archivo = File(context.cacheDir, nombreArchivo)
    return if (archivo.exists()) archivo.readText() else null
}

// Limpiar toda la caché
fun limpiarCache(context: Context) {
    context.cacheDir.deleteRecursively()
}

/*
 * Apartado 4.4. EXTERNO ESPECÍFICO de la app: /sdcard/Android/data/<paquete>/files/
 * Sin permisos (API 19+), se borra al desinstalar. Útil para archivos grandes.
 */

fun estaDisponibleAlmacenamientoExterno(): Boolean {
    return Environment.getExternalStorageState() == Environment.MEDIA_MOUNTED
}

fun guardarEnExterno(context: Context, contenido: String) {
    val directorio = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
    val archivo = File(directorio, "mis_datos.txt")
    archivo.writeText(contenido)
}

/** No está en los apuntes: lee el archivo que escribe guardarEnExterno. */
fun leerDeExterno(context: Context): String? {
    val archivo = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "mis_datos.txt")
    return if (archivo.exists()) archivo.readText() else null
}

// ---------- Utilidades para mostrar el contenido de una carpeta ----------

data class InfoArchivo(val ruta: String, val bytes: Long)

/** Todos los archivos de una carpeta (y sus subcarpetas), con su tamaño. */
fun File.listarRecursivo(): List<InfoArchivo> =
    walkTopDown()
        .filter { it.isFile }
        .map { InfoArchivo(it.relativeTo(this).path, it.length()) }
        .sortedBy { it.ruta }
        .toList()
