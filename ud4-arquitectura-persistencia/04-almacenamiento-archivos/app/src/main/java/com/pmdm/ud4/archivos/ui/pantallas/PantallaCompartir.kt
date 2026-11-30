package com.pmdm.ud4.archivos.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pmdm.ud4.archivos.almacenamiento.Nota
import com.pmdm.ud4.archivos.almacenamiento.compartirArchivo
import com.pmdm.ud4.archivos.almacenamiento.exportarNotas
import com.pmdm.ud4.archivos.almacenamiento.uriParaCompartir
import com.pmdm.ud4.archivos.ui.componentes.CajaCodigo
import com.pmdm.ud4.archivos.ui.componentes.PantallaDemo
import com.pmdm.ud4.archivos.ui.componentes.TituloSeccion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/*
 * Apartado 4.6. FileProvider: exportar notas y compartirlas
 * (figuras 04-fileprovider-uri.png y 04-fileprovider-compartir.png).
 *
 * EXPERIMENTOS:
 *   1. "Exportar y compartir": elige Gmail, Drive o "Guardar en Archivos". La otra app
 *      lee un archivo que está en TU almacenamiento privado gracias a la Uri content://.
 *   2. "Compartir un archivo fuera de exportaciones/": el archivo no está en ninguna
 *      carpeta de file_paths.xml y getUriForFile lanza IllegalArgumentException.
 */
private val notasDeEjemplo = listOf(
    Nota("Lista de la compra", "Pan, leche, huevos"),
    Nota("Examen PMDM", "Repasar Room, DataStore y FileProvider"),
    Nota("Idea", "Una app que exporte las notas en Markdown")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantallaCompartir() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var resultado by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    PantallaDemo("Compartir con FileProvider") {
        TituloSeccion("Notas que se exportan")
        CajaCodigo(notasDeEjemplo.joinToString("\n\n") { "# ${it.titulo}\n${it.contenido}" })

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                scope.launch {
                    // 1 y 2: crear y escribir el archivo (disco → IO)
                    val archivo = withContext(Dispatchers.IO) { exportarNotas(context, notasDeEjemplo) }
                    resultado = "Ruta real (privada):\n${archivo.absolutePath}\n\n" +
                        "Uri que recibe la otra app:\n${uriParaCompartir(context, archivo)}" to false
                    // 3: compartir (Intent ACTION_SEND con permiso de lectura temporal)
                    compartirArchivo(context, archivo)
                }
            }) { Text("Exportar y compartir") }

            OutlinedButton(onClick = {
                scope.launch {
                    val archivo = withContext(Dispatchers.IO) {
                        File(context.filesDir, "notas.txt").apply { if (!exists()) writeText("Archivo fuera de exportaciones/") }
                    }
                    resultado = try {
                        compartirArchivo(context, archivo)
                        "Compartido (no debería pasar)" to false
                    } catch (e: IllegalArgumentException) {
                        "IllegalArgumentException: ${e.message}\n\nfilesDir/notas.txt no está en ninguna carpeta de file_paths.xml." to true
                    }
                }
            }) { Text("Compartir un archivo fuera de exportaciones/") }
        }

        resultado?.let { (texto, error) -> CajaCodigo(texto, error) }

        TituloSeccion("¿Qué almacenamiento uso? (4.8)")
        Text(
            "• Ajustes → DataStore\n" +
                "• Datos estructurados → Room\n" +
                "• Archivos privados → filesDir (temporales: cacheDir)\n" +
                "• Archivos grandes privados → getExternalFilesDir\n" +
                "• Fotos/vídeos para la galería → MediaStore\n" +
                "• Documentos que elige el usuario → SAF\n" +
                "• Enviar un archivo a otra app → FileProvider",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
