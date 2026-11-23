package com.pmdm.ud4.datastore.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.withIndex
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/*
 * HERRAMIENTA DIDÁCTICA para las pestañas "Por dentro" y "Migración".
 * Deja ver lo que normalmente no se ve: el archivo, cada emisión de `data`,
 * la escritura transaccional y el XML de SharedPreferences.
 */
data class Instantanea(
    val numeroEmision: Int,
    val valores: List<Pair<String, Any>>,
    val rutaArchivo: String,
    val tamanoArchivo: Long,
    val contenidoLegible: String
)

@Singleton
class InspectorDataStore @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val archivo = File(context.filesDir, "datastore/ajustes.preferences_pb")
    private val archivoAntiguo = File(context.dataDir, "shared_prefs/$NOMBRE_PREFERENCIAS_ANTIGUAS.xml")

    /*
     * Apartado 2.5: dataStore.data emite un Preferences completo CADA VEZ que
     * cambia algo. withIndex() numera las emisiones para que lo veas.
     */
    val instantaneas: Flow<Instantanea> = context.dataStore.data
        .withIndex()
        .map { (indice, preferencias) ->
            Instantanea(
                numeroEmision = indice + 1,
                valores = preferencias.asMap().map { (clave, valor) -> clave.name to valor }.sortedBy { it.first },
                rutaArchivo = archivo.absolutePath,
                tamanoArchivo = if (archivo.exists()) archivo.length() else 0,
                contenidoLegible = if (archivo.exists()) legible(archivo.readBytes()) else "(el archivo aún no existe)"
            )
        }
        .flowOn(Dispatchers.IO) // leer el archivo es trabajo de disco: fuera del hilo principal

    /** El archivo es binario (Protocol Buffers): mostramos los caracteres imprimibles y un · para el resto. */
    private fun legible(bytes: ByteArray): String =
        bytes.joinToString("") { b -> val c = b.toInt() and 0xFF; if (c in 32..126) c.toChar().toString() else "·" }

    /*
     * Apartado 2.6: la escritura es ATÓMICA. Si el bloque de edit lanza una
     * excepción a mitad, NO se guarda nada (ni siquiera lo que se cambió antes).
     */
    suspend fun edicionQueFalla(): String = try {
        context.dataStore.edit { preferencias ->
            preferencias[PreferencesKeys.TAMANO_FUENTE] = 99
            preferencias[PreferencesKeys.NOMBRE_USUARIO] = "NO DEBERÍA GUARDARSE"
            error("Fallo a mitad de la edición")
        }
        "Se guardó (no debería pasar)"
    } catch (e: IllegalStateException) {
        "edit lanzó: \"${e.message}\". Comprueba que tamano_fuente y nombre_usuario no han cambiado."
    }

    // ---------- Apartado 2.11: migración desde SharedPreferences ----------

    suspend fun leerXmlAntiguo(): String? = withContext(Dispatchers.IO) {
        if (archivoAntiguo.exists()) archivoAntiguo.readText() else null
    }

    val rutaXmlAntiguo: String get() = archivoAntiguo.absolutePath

    /**
     * Simula una app "versión 1" que guardaba los ajustes con SharedPreferences:
     * vacía el DataStore y escribe el XML antiguo. Al reiniciar la app, la
     * SharedPreferencesMigration copiará estas claves al DataStore y borrará el XML.
     */
    suspend fun prepararMigracion() {
        context.dataStore.edit { it.clear() }
        withContext(Dispatchers.IO) {
            context.getSharedPreferences(NOMBRE_PREFERENCIAS_ANTIGUAS, Context.MODE_PRIVATE)
                .edit()
                .putString("nombre_usuario", "Ana (de SharedPreferences)")
                .putBoolean("tema_oscuro", true)
                .putInt("tamano_fuente", 20)
                .putString("idioma", "fr")
                .commit() // commit() es síncrono: nos aseguramos de que el XML está escrito antes de reiniciar
        }
    }
}
