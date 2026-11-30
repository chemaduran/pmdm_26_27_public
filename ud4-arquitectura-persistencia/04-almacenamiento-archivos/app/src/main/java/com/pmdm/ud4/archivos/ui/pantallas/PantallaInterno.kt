package com.pmdm.ud4.archivos.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pmdm.ud4.archivos.almacenamiento.InfoArchivo
import com.pmdm.ud4.archivos.almacenamiento.eliminarArchivo
import com.pmdm.ud4.archivos.almacenamiento.guardarTexto
import com.pmdm.ud4.archivos.almacenamiento.guardarTextoConFile
import com.pmdm.ud4.archivos.almacenamiento.leerTexto
import com.pmdm.ud4.archivos.almacenamiento.listarArchivos
import com.pmdm.ud4.archivos.almacenamiento.listarRecursivo
import com.pmdm.ud4.archivos.almacenamiento.obtenerDirectorioExportaciones
import com.pmdm.ud4.archivos.ui.componentes.CajaCodigo
import com.pmdm.ud4.archivos.ui.componentes.ListaArchivos
import com.pmdm.ud4.archivos.ui.componentes.PantallaDemo
import com.pmdm.ud4.archivos.ui.componentes.TituloSeccion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/*
 * Apartado 4.2. Almacenamiento interno (figura 04-api-interno.png).
 *
 * Cada botón llama a una función de almacenamiento/Interno.kt. Las llamadas a
 * disco se hacen en Dispatchers.IO (withContext), nunca en el hilo principal.
 *
 * EXPERIMENTO: abre View › Tool Windows › Device Explorer y navega a
 * /data/data/com.pmdm.ud4.archivos/files/. Verás los mismos archivos.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantallaInterno() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var nombre by rememberSaveable { mutableStateOf("notas.txt") }
    var contenido by rememberSaveable { mutableStateOf("Hola desde el almacenamiento interno") }
    var resultado by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var archivos by remember { mutableStateOf(emptyList<InfoArchivo>()) }
    var nombres by remember { mutableStateOf(emptyList<String>()) }

    // Ejecuta una operación de disco en IO, muestra el resultado y refresca la lista
    fun operacion(bloque: () -> String) {
        scope.launch {
            resultado = withContext(Dispatchers.IO) {
                try {
                    bloque() to false
                } catch (e: Exception) {
                    "${e::class.simpleName}: ${e.message}" to true
                }
            }
            archivos = withContext(Dispatchers.IO) { context.filesDir.listarRecursivo() }
            nombres = withContext(Dispatchers.IO) { listarArchivos(context) }
        }
    }

    LaunchedEffect(Unit) { operacion { "filesDir = ${context.filesDir.absolutePath}" } }

    PantallaDemo("Almacenamiento interno") {
        TituloSeccion("Escribir y leer", "Privado de la app. Sin permisos. Se borra al desinstalar.")
        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre del archivo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(contenido, { contenido = it }, label = { Text("Contenido") }, minLines = 3, modifier = Modifier.fillMaxWidth())

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { operacion { guardarTexto(context, nombre, contenido); "openFileOutput: guardado $nombre" } }) {
                Text("Guardar (openFileOutput)")
            }
            Button(onClick = { operacion { guardarTextoConFile(context, nombre, contenido); "File.writeText: guardado $nombre" } }) {
                Text("Guardar (File)")
            }
            // leerTexto lanza FileNotFoundException si no existe: lo verás en rojo
            OutlinedButton(onClick = { operacion { "Contenido de $nombre:\n" + leerTexto(context, nombre) } }) {
                Text("Leer")
            }
            OutlinedButton(onClick = { operacion { "deleteFile(\"$nombre\") devolvió ${eliminarArchivo(context, nombre)}" } }) {
                Text("Borrar")
            }
            OutlinedButton(onClick = {
                operacion {
                    val dir = obtenerDirectorioExportaciones(context)
                    File(dir, "ejemplo.txt").writeText(contenido)
                    "Creado ${dir.name}/ejemplo.txt (mkdirs)"
                }
            }) { Text("Crear exportaciones/") }
        }

        resultado?.let { (texto, error) -> CajaCodigo(texto, error) }

        TituloSeccion("fileList()", "Solo devuelve los nombres del primer nivel (archivos y carpetas).")
        CajaCodigo(nombres.joinToString("\n").ifEmpty { "(vacío)" })

        TituloSeccion("Contenido completo de filesDir")
        ListaArchivos(context.filesDir.absolutePath, archivos)
    }
}

