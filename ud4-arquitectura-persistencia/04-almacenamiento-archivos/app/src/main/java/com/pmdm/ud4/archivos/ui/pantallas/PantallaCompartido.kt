package com.pmdm.ud4.archivos.ui.pantallas

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.pmdm.ud4.archivos.almacenamiento.ImagenGaleria
import com.pmdm.ud4.archivos.almacenamiento.consultarImagenes
import com.pmdm.ud4.archivos.almacenamiento.generarImagen
import com.pmdm.ud4.archivos.almacenamiento.guardarImagenEnGaleria
import com.pmdm.ud4.archivos.ui.componentes.CajaCodigo
import com.pmdm.ud4.archivos.ui.componentes.PantallaDemo
import com.pmdm.ud4.archivos.ui.componentes.TituloSeccion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/*
 * Apartados 4.5 y 4.7. Almacenamiento externo COMPARTIDO: archivos que ven otras apps.
 *
 *   1. MediaStore: guardar una imagen en la galería (Pictures/MiApp).
 *   2. Permisos: leer las imágenes de la galería, también las de otras apps.
 *   3. SAF: el usuario elige el archivo con el selector del sistema (sin permisos).
 */

// Apartado 4.7: los permisos adecuados según la versión de Android (código de los apuntes)
val permisosLectura = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
    arrayOf(
        Manifest.permission.READ_MEDIA_IMAGES,
        Manifest.permission.READ_MEDIA_VIDEO
    )
} else {
    arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantallaCompartido() {
    PantallaDemo("Compartido: MediaStore y SAF") {
        SeccionMediaStore()
        PantallaConPermisos()
        SeccionSaf()
    }
}

// ---------------------------------------------------------------- 4.5 MediaStore

@Composable
private fun SeccionMediaStore() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var resultado by remember { mutableStateOf<String?>(null) }

    fun guardar() {
        scope.launch {
            resultado = withContext(Dispatchers.IO) {
                val nombre = "ud4_${System.currentTimeMillis()}"
                val uri = guardarImagenEnGaleria(context, generarImagen(), nombre)
                if (uri != null) "Guardada $nombre.jpg\n$uri\nÁbrela en la app Fotos/Galería (álbum MiApp)."
                else "MediaStore no ha devuelto ninguna Uri"
            }
        }
    }

    // Solo Android 9 o anterior: MediaStore necesita WRITE_EXTERNAL_STORAGE para escribir
    val pedirEscritura = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) guardar() else resultado = "Sin permiso de escritura no se puede guardar en Android 9 o anterior"
    }

    TituloSeccion(
        "4.5 · MediaStore",
        "insert con IS_PENDING = 1 → escribir el JPEG → update con IS_PENDING = 0. Sin permisos desde Android 10."
    )
    Button(onClick = {
        val necesitaPermiso = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        if (necesitaPermiso) pedirEscritura.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE) else guardar()
    }) { Text("Generar imagen y guardarla en la galería") }
    resultado?.let { CajaCodigo(it) }
}

// ---------------------------------------------------------------- 4.7 Permisos

/*
 * Es la PantallaConPermisos de los apuntes. Cuando hay permiso, en lugar del texto
 * "Accediendo a archivos..." consulta de verdad la galería.
 *
 * EXPERIMENTO: antes de conceder el permiso pulsa "Consultar sin permiso": solo
 * aparecen las imágenes que ha creado ESTA app. Con el permiso, aparecen todas.
 * Para volver a empezar: Ajustes › Apps › UD4 04 Archivos › Permisos › No permitir.
 */
@Composable
fun PantallaConPermisos() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Si el usuario ya concedió los permisos en otra ocasión, no hace falta volver a pedirlos
    var permisoConcedido by remember {
        mutableStateOf(
            permisosLectura.all {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
        )
    }
    var imagenes by remember { mutableStateOf<List<ImagenGaleria>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    // RequestMultiplePermissions porque permisosLectura puede contener varios permisos
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { resultados ->
        permisoConcedido = resultados.values.all { it }
    }

    fun consultar() {
        scope.launch {
            try {
                imagenes = withContext(Dispatchers.IO) { consultarImagenes(context) }
                error = null
            } catch (e: SecurityException) {
                error = "SecurityException: ${e.message}" // Android 9 o anterior sin permiso
            }
        }
    }

    TituloSeccion(
        "4.7 · Permisos",
        "Permisos que pide esta versión de Android (API ${Build.VERSION.SDK_INT}):\n" +
            permisosLectura.joinToString("\n") { "• " + it.substringAfterLast('.') }
    )

    if (permisoConcedido) {
        Text("Permiso concedido. Accediendo a archivos...", color = MaterialTheme.colorScheme.primary)
        Button(onClick = ::consultar) { Text("Consultar la galería") }
    } else {
        Text(
            "Antes de pedirlo, explica por qué: «Necesitamos leer tus fotos para mostrarlas en la app».",
            style = MaterialTheme.typography.bodySmall
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                launcher.launch(permisosLectura)  // los permisos adecuados para la versión del dispositivo
            }) {
                Text("Solicitar permiso de lectura")
            }
            OutlinedButton(onClick = ::consultar) { Text("Consultar sin permiso") }
        }
    }
    error?.let { CajaCodigo(it, esError = true) }
    imagenes?.let { lista ->
        CajaCodigo(
            "${lista.size} imagen(es) visibles:\n" + lista.joinToString("\n") { "• ${it.nombre}" }.ifEmpty { "(ninguna)" }
        )
    }
}

// ---------------------------------------------------------------- 4.5 SAF

/*
 * Storage Access Framework: el SISTEMA muestra su selector, el usuario elige y
 * la app recibe una Uri. No hace falta ningún permiso.
 *
 * EXPERIMENTO: guarda un documento con "Crear documento" (por ejemplo en Descargas)
 * y después ábrelo con "Abrir documento".
 */
@Composable
private fun SeccionSaf() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var texto by rememberSaveable { mutableStateOf("Contenido del archivo") }
    var resultado by remember { mutableStateOf<String?>(null) }

    // Abrir un documento
    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            scope.launch {
                val contenido = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(it)?.bufferedReader()?.readText()
                }
                resultado = "Leído de $it:\n\n$contenido"
            }
        }
    }

    // Crear un documento
    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri: Uri? ->
        uri?.let {
            scope.launch {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(it)?.use { outputStream ->
                        outputStream.write(texto.toByteArray())
                    }
                }
                resultado = "Guardado en:\n$it"
            }
        }
    }

    TituloSeccion("4.5 · Storage Access Framework (SAF)", "El usuario elige el archivo. Sin permisos.")
    OutlinedTextField(texto, { texto = it }, label = { Text("Texto a guardar") }, modifier = Modifier.fillMaxWidth())
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { createDocumentLauncher.launch("mi_documento.txt") }) { Text("Crear documento") }
        OutlinedButton(onClick = { openDocumentLauncher.launch(arrayOf("text/*")) }) { Text("Abrir documento") }
    }
    resultado?.let { CajaCodigo(it) }
}
