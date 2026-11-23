package com.pmdm.ud4.datastore.ui.pordentro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.pmdm.ud4.datastore.data.local.InspectorDataStore
import com.pmdm.ud4.datastore.data.local.Instantanea
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/*
 * Pestaña "Por dentro": lo que pasa en el disco cuando tocas un ajuste.
 *
 *   - 2.2 / 2.3: dónde está el archivo y qué contiene (es binario: Protocol Buffers).
 *   - 2.4: los nombres de las claves ("tema_oscuro"...) aparecen tal cual en el archivo.
 *   - 2.5: cada cambio provoca una NUEVA emisión de dataStore.data (mira el número).
 *     Una clave que nunca se ha guardado NO aparece: por eso hace falta el ?: en la lectura.
 *   - 2.6: "Edición que falla" demuestra que edit es atómico.
 */
@HiltViewModel
class PorDentroViewModel @Inject constructor(
    private val inspector: InspectorDataStore
) : ViewModel() {

    val instantanea: StateFlow<Instantanea?> = inspector.instantaneas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _resultadoEdicion = MutableStateFlow<String?>(null)
    val resultadoEdicion: StateFlow<String?> = _resultadoEdicion.asStateFlow()

    fun probarEdicionQueFalla() {
        viewModelScope.launch { _resultadoEdicion.value = inspector.edicionQueFalla() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PorDentroScreen(viewModel: PorDentroViewModel = hiltViewModel()) {
    val instantanea by viewModel.instantanea.collectAsStateWithLifecycle()
    val resultadoEdicion by viewModel.resultadoEdicion.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("DataStore por dentro") }) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val datos = instantanea
            if (datos == null) {
                Text("Leyendo…")
                return@Column
            }

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("dataStore.data ha emitido ${datos.numeroEmision} vez/veces", fontWeight = FontWeight.Bold)
                    Text(
                        "Cambia un ajuste en la otra pestaña y vuelve: el número sube con cada edit.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Text("Claves guardadas (${datos.valores.size})", style = MaterialTheme.typography.titleMedium)
            if (datos.valores.isEmpty()) {
                Text(
                    "Ninguna. Todavía no se ha guardado nada: la app está usando los valores por defecto del operador ?:",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            datos.valores.forEach { (clave, valor) ->
                Row(Modifier.fillMaxWidth()) {
                    Text(clave, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f))
                    Text(
                        "$valor  (${valor::class.simpleName})",
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                HorizontalDivider()
            }

            Text("El archivo", style = MaterialTheme.typography.titleMedium)
            Text(datos.rutaArchivo, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
            Text("${datos.tamanoArchivo} bytes", style = MaterialTheme.typography.bodySmall)
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text(
                    datos.contenidoLegible,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Text(
                "Es binario (protobuf): no es un XML como SharedPreferences. Aun así se leen los nombres de las claves y los textos.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text("Escritura transaccional (2.6)", style = MaterialTheme.typography.titleMedium)
            Text(
                "Este botón llama a edit { } que pone tamano_fuente = 99 y cambia el nombre… y después lanza una excepción.",
                style = MaterialTheme.typography.bodyMedium
            )
            Button(onClick = viewModel::probarEdicionQueFalla) { Text("Edición que falla") }
            resultadoEdicion?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
