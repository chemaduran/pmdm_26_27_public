package com.pmdm.ud4.datastore.ui.migracion

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.pmdm.ud4.datastore.data.local.InspectorDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.system.exitProcess

/*
 * Apartado 2.11. Migración desde SharedPreferences, en tres pasos:
 *
 *   1. "Preparar y reiniciar": vacía el DataStore, escribe el XML antiguo
 *      (como haría la versión 1 de la app) y reinicia el proceso.
 *   2. Al arrancar, la primera lectura de dataStore.data ejecuta la
 *      SharedPreferencesMigration declarada en PreferencesKeys.kt.
 *   3. Vuelve a esta pestaña: el XML ya no existe y los ajustes (nombre, tema
 *      oscuro, tamaño 20, francés) están en DataStore. La migración solo ocurre UNA vez.
 */
@HiltViewModel
class MigracionViewModel @Inject constructor(
    private val inspector: InspectorDataStore
) : ViewModel() {

    private val _xmlAntiguo = MutableStateFlow<String?>(null)
    val xmlAntiguo: StateFlow<String?> = _xmlAntiguo.asStateFlow()

    val rutaXml: String = inspector.rutaXmlAntiguo

    fun actualizar() {
        viewModelScope.launch { _xmlAntiguo.value = inspector.leerXmlAntiguo() }
    }

    fun prepararMigracion(alTerminar: () -> Unit) {
        viewModelScope.launch {
            inspector.prepararMigracion()
            alTerminar()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MigracionScreen(viewModel: MigracionViewModel = hiltViewModel()) {
    val xml by viewModel.xmlAntiguo.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) { viewModel.actualizar() }

    Scaffold(topBar = { TopAppBar(title = { Text("Migración desde SharedPreferences") }) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Archivo de SharedPreferences antiguo:", style = MaterialTheme.typography.titleMedium)
            Text(viewModel.rutaXml, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)

            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text(
                    xml ?: "No existe: o nunca se creó o ya se migró a DataStore y se borró.",
                    fontFamily = if (xml != null) FontFamily.Monospace else FontFamily.Default,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
            OutlinedButton(onClick = viewModel::actualizar) { Text("Volver a leer el XML") }

            Text("Pruébalo", style = MaterialTheme.typography.titleMedium)
            Text(
                "1. Pulsa el botón: se borran los ajustes de DataStore, se crea el XML con " +
                    "nombre_usuario, tema_oscuro, tamano_fuente e idioma y la app se reinicia.\n" +
                    "2. Al arrancar, DataStore copia las claves del XML y lo borra.\n" +
                    "3. Comprueba los ajustes y vuelve aquí: el XML ha desaparecido.",
                style = MaterialTheme.typography.bodyMedium
            )
            Button(
                onClick = { viewModel.prepararMigracion { reiniciarApp(context) } },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Preparar migración y reiniciar la app") }
        }
    }
}

/**
 * Cierra el proceso y vuelve a abrir la app. La migración solo se ejecuta cuando
 * se crea el DataStore, es decir, al arrancar un proceso nuevo.
 */
private fun reiniciarApp(context: Context) {
    val intent = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return
    context.startActivity(Intent.makeRestartActivityTask(intent.component))
    exitProcess(0)
}
