package com.pmdm.ud4.datastore.data.repository

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.pmdm.ud4.datastore.data.local.PreferencesKeys
import com.pmdm.ud4.datastore.data.local.dataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/*
 * Apartados 2.5, 2.6 y 2.9. El Repository de ajustes.
 *
 * Es el AjustesRepository de los apuntes con dos añadidos:
 *   - @Inject constructor(@ApplicationContext ...): Hilt sabe crearlo y le pasa
 *     el Context de la APLICACIÓN (nunca el de una Activity, que se destruye al girar).
 *   - El nombre de usuario de la práctica 4.2.
 *
 * LECTURA (2.5): Flow que emite cada vez que cambia el archivo.
 * ESCRITURA (2.6): funciones suspend con edit { }.
 */
@Singleton
class AjustesRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) {

    /*
     * 2.9: en los apuntes el .catch se escribe en cada lectura. Aquí lo ponemos
     * UNA vez, en un Flow común, y todas las lecturas parten de él.
     * Si el archivo no se puede leer (IOException) usamos preferencias vacías,
     * así cada clave toma su valor por defecto. Cualquier otro error se relanza.
     * ⚠ El catch va ANTES del map.
     */
    private val preferencias: Flow<Preferences> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    // ---------- LECTURAS (2.5) ----------
    // El operador Elvis (?:) da el valor por defecto mientras la clave no existe.

    val temaOscuro: Flow<Boolean> = preferencias.map { it[PreferencesKeys.TEMA_OSCURO] ?: false }

    val idioma: Flow<String> = preferencias.map { it[PreferencesKeys.IDIOMA] ?: "es" }

    val tamanoFuente: Flow<Int> = preferencias.map { it[PreferencesKeys.TAMANO_FUENTE] ?: 16 }

    val notificaciones: Flow<Boolean> = preferencias.map { it[PreferencesKeys.NOTIFICACIONES] ?: true }

    val nombreUsuario: Flow<String> = preferencias.map { it[PreferencesKeys.NOMBRE_USUARIO] ?: "" }

    // ---------- ESCRITURAS (2.6) ----------
    // edit es suspend: hay que llamarlas desde una coroutine (viewModelScope.launch).

    suspend fun setTemaOscuro(activo: Boolean) {
        context.dataStore.edit { preferences -> preferences[PreferencesKeys.TEMA_OSCURO] = activo }
    }

    suspend fun setIdioma(idioma: String) {
        context.dataStore.edit { preferences -> preferences[PreferencesKeys.IDIOMA] = idioma }
    }

    suspend fun setTamanoFuente(tamano: Int) {
        context.dataStore.edit { preferences -> preferences[PreferencesKeys.TAMANO_FUENTE] = tamano }
    }

    suspend fun setNotificaciones(activas: Boolean) {
        context.dataStore.edit { preferences -> preferences[PreferencesKeys.NOTIFICACIONES] = activas }
    }

    suspend fun setNombreUsuario(nombre: String) {
        context.dataStore.edit { preferences -> preferences[PreferencesKeys.NOMBRE_USUARIO] = nombre }
    }

    suspend fun limpiarPreferencias() {
        context.dataStore.edit { preferences -> preferences.clear() }
    }
}
