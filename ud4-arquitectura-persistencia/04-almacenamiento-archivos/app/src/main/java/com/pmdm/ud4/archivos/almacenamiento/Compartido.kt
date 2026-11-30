package com.pmdm.ud4.archivos.almacenamiento

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/*
 * Apartado 4.5. MediaStore: guardar una imagen en la GALERÍA (Pictures/MiApp).
 *
 * El código es el de los apuntes, con un único cambio: devuelve la Uri para
 * poder mostrarla en pantalla.
 *   1. insert con IS_PENDING = 1 → reserva la entrada y devuelve una Uri content://
 *   2. openOutputStream → escribimos el JPEG
 *   3. update con IS_PENDING = 0 → ya es visible para la galería y otras apps
 */
fun guardarImagenEnGaleria(context: Context, bitmap: Bitmap, nombre: String): Uri? {
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, "$nombre.jpg")
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/MiApp")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
    }

    val uri = context.contentResolver.insert(
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        values
    )

    uri?.let {
        context.contentResolver.openOutputStream(it)?.use { outputStream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, outputStream)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            context.contentResolver.update(it, values, null, null)
        }
    }
    return uri
}

/** Dibuja una imagen sencilla (degradado + fecha) para tener algo que guardar en la galería. */
fun generarImagen(): Bitmap {
    val bitmap = Bitmap.createBitmap(800, 800, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val fondo = Paint().apply {
        shader = LinearGradient(0f, 0f, 800f, 800f, 0xFF3F51B5.toInt(), 0xFFFF5722.toInt(), Shader.TileMode.CLAMP)
    }
    canvas.drawRect(0f, 0f, 800f, 800f, fondo)
    val texto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        textSize = 64f
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("UD4 · MediaStore", 400f, 380f, texto)
    texto.textSize = 44f
    canvas.drawText(SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date()), 400f, 460f, texto)
    return bitmap
}

/*
 * Apartado 4.7. Leer las imágenes de la galería (también las de OTRAS apps).
 * Para ver las de otras apps hace falta el permiso READ_MEDIA_IMAGES
 * (o READ_EXTERNAL_STORAGE en Android 12 o anterior). Sin él, la consulta
 * solo devuelve las imágenes que ha creado esta app.
 */
data class ImagenGaleria(val uri: Uri, val nombre: String)

fun consultarImagenes(context: Context, maximo: Int = 30): List<ImagenGaleria> {
    val proyeccion = arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.DISPLAY_NAME)
    val imagenes = mutableListOf<ImagenGaleria>()
    context.contentResolver.query(
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        proyeccion,
        null,
        null,
        "${MediaStore.Images.Media.DATE_ADDED} DESC"
    )?.use { cursor ->
        val columnaId = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
        val columnaNombre = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
        while (cursor.moveToNext() && imagenes.size < maximo) {
            val uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cursor.getLong(columnaId))
            imagenes += ImagenGaleria(uri, cursor.getString(columnaNombre) ?: "?")
        }
    }
    return imagenes
}
