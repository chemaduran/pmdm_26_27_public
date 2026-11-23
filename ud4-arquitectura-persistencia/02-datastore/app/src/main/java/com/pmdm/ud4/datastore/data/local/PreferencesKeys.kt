package com.pmdm.ud4.datastore.data.local

import android.content.Context
// ⚠ Para Preferences DataStore es ESTE SharedPreferencesMigration (paquete .preferences),
// no el de androidx.datastore.migrations, que es para Proto DataStore.
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

/*
 * Apartados 2.3, 2.4 y 2.11.
 *
 * 2.3: la ÚNICA instancia de DataStore, creada con el delegado `by preferencesDataStore`
 *      en un fichero de nivel superior. Se guarda en:
 *      /data/data/com.pmdm.ud4.datastore/files/datastore/ajustes.preferences_pb
 *      (lo puedes ver en la pestaña "Por dentro" o con Device Explorer).
 *
 * 2.11: produceMigrations copia, la primera vez que se lee el DataStore, las claves
 *      del antiguo SharedPreferences "preferencias_antiguas" y después lo borra.
 *      Lo puedes probar en la pestaña "Migración".
 */
const val NOMBRE_PREFERENCIAS_ANTIGUAS = "preferencias_antiguas"

val Context.dataStore by preferencesDataStore(
    name = "ajustes",
    produceMigrations = { context ->
        listOf(SharedPreferencesMigration(context, NOMBRE_PREFERENCIAS_ANTIGUAS))
    }
)

/*
 * 2.4: claves TIPADAS. TEMA_OSCURO solo admite Boolean: intentar guardar un
 * String en ella no compila. El texto ("tema_oscuro") es el nombre en el archivo.
 */
object PreferencesKeys {
    val TEMA_OSCURO = booleanPreferencesKey("tema_oscuro")
    val IDIOMA = stringPreferencesKey("idioma")
    val TAMANO_FUENTE = intPreferencesKey("tamano_fuente")
    val NOTIFICACIONES = booleanPreferencesKey("notificaciones_activas")
    val NOMBRE_USUARIO = stringPreferencesKey("nombre_usuario")
}
