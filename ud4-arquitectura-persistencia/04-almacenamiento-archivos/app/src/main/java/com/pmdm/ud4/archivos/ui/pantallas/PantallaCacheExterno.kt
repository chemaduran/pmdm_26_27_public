package com.pmdm.ud4.archivos.ui.pantallas

import android.os.Environment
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pmdm.ud4.archivos.almacenamiento.InfoArchivo
import com.pmdm.ud4.archivos.almacenamiento.estaDisponibleAlmacenamientoExterno
import com.pmdm.ud4.archivos.almacenamiento.guardarEnCache
import com.pmdm.ud4.archivos.almacenamiento.guardarEnExterno
import com.pmdm.ud4.archivos.almacenamiento.leerDeCache
import com.pmdm.ud4.archivos.almacenamiento.leerDeExterno
import com.pmdm.ud4.archivos.almacenamiento.limpiarCache
import com.pmdm.ud4.archivos.almacenamiento.listarRecursivo
import com.pmdm.ud4.archivos.ui.componentes.CajaCodigo
import com.pmdm.ud4.archivos.ui.componentes.ListaArchivos
import com.pmdm.ud4.archivos.ui.componentes.PantallaDemo
import com.pmdm.ud4.archivos.ui.componentes.TituloSeccion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/*
 * Apartado 4.3. Caché interna (figura 04-cache.png).
 *
 * EXPERIMENTO: crea varios archivos temporales y ejecuta en el terminal
 *     adb shell pm trim-caches 999G
 * (le pide a Android que libere 999 GB de caché: vacía las cachés de todas las apps).
 * Pulsa "Actualizar": los archivos de cacheDir han desaparecido. Los de filesDir
 * (pestaña "Interno") siguen ahí.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantallaCache() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var archivos by remember { mutableStateOf(emptyList<InfoArchivo>()) }
    var resultado by remember { mutableStateOf<String?>(null) }
    var contador by rememberSaveable { mutableIntStateOf(1) }

    fun operacion(bloque: () -> String?) {
        scope.launch {
            resultado = withContext(Dispatchers.IO) { bloque() }
            archivos = withContext(Dispatchers.IO) { context.cacheDir.listarRecursivo() }
        }
    }

    LaunchedEffect(Unit) { operacion { null } }

    PantallaDemo("Caché") {
        TituloSeccion(
            "cacheDir",
            "Para datos temporales y regenerables (miniaturas, descargas…). Android puede vaciarla si falta espacio."
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val nombre = "temporal_$contador.txt"
                contador++
                operacion { guardarEnCache(context, nombre, "Dato temporal generado a las ${System.currentTimeMillis()}"); "Guardado $nombre" }
            }) { Text("Crear archivo temporal") }
            OutlinedButton(onClick = {
                operacion { leerDeCache(context, "temporal_1.txt") ?: "temporal_1.txt no existe → leerDeCache devuelve null" }
            }) { Text("Leer temporal_1.txt") }
            OutlinedButton(onClick = { operacion { limpiarCache(context); "cacheDir.deleteRecursively()" } }) { Text("Limpiar caché") }
            OutlinedButton(onClick = { operacion { null } }) { Text("Actualizar") }
        }
        resultado?.let { CajaCodigo(it) }
        ListaArchivos(context.cacheDir.absolutePath, archivos)
    }
}

/*
 * Apartado 4.4. Almacenamiento externo ESPECÍFICO de la app.
 *
 * EXPERIMENTO: guarda el archivo y búscalo con Device Explorer en
 *   /sdcard/Android/data/com.pmdm.ud4.archivos/files/Documents/mis_datos.txt
 * Después desinstala la app: la carpeta desaparece con ella.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantallaExterno() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var contenido by rememberSaveable { mutableStateOf("Copia de seguridad local de la app") }
    var resultado by remember { mutableStateOf<String?>(null) }
    var archivos by remember { mutableStateOf(emptyList<InfoArchivo>()) }
    val raiz = context.getExternalFilesDir(null)

    fun operacion(bloque: () -> String?) {
        scope.launch {
            resultado = withContext(Dispatchers.IO) { bloque() }
            archivos = withContext(Dispatchers.IO) { raiz?.listarRecursivo().orEmpty() }
        }
    }

    LaunchedEffect(Unit) { operacion { null } }

    PantallaDemo("Externo de la app") {
        TituloSeccion("¿Está disponible?")
        CajaCodigo(
            "Environment.getExternalStorageState() = ${Environment.getExternalStorageState()}\n" +
                "estaDisponibleAlmacenamientoExterno() = ${estaDisponibleAlmacenamientoExterno()}"
        )

        TituloSeccion("Las carpetas de la app", "Sin permisos. Se borran al desinstalar.")
        CajaCodigo(
            "getExternalFilesDir(null)\n  → ${raiz?.absolutePath}\n" +
                "getExternalFilesDir(DIRECTORY_PICTURES)\n  → ${context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)?.absolutePath}\n" +
                "getExternalFilesDir(DIRECTORY_DOCUMENTS)\n  → ${context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)?.absolutePath}"
        )

        OutlinedTextField(contenido, { contenido = it }, label = { Text("Contenido de mis_datos.txt") }, modifier = Modifier.fillMaxWidth())
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { operacion { guardarEnExterno(context, contenido); "Guardado Documents/mis_datos.txt" } }) { Text("Guardar") }
            OutlinedButton(onClick = { operacion { leerDeExterno(context) ?: "Todavía no existe" } }) { Text("Leer") }
        }
        resultado?.let { CajaCodigo(it) }
        ListaArchivos(raiz?.absolutePath ?: "(no disponible)", archivos)
    }
}
