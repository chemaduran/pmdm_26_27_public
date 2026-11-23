package com.pmdm.ud4.arquitectura.ui.scopes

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.pmdm.ud4.arquitectura.di.InstanciaNumerada
import com.pmdm.ud4.arquitectura.di.ServicioActividad

/*
 * Apartado 1.5. Scopes de Hilt en directo (figura 01-hilt-scopes.png).
 *
 * EXPERIMENTOS:
 *   1. Gira la pantalla. ¿Qué números cambian? Solo el de @ActivityScoped:
 *      la Activity se destruye y se recrea; el resto sobrevive.
 *   2. Pulsa "Crear otro ViewModel". Cambian el ViewModel, los @ViewModelScoped
 *      y los sin scope. @Singleton y @ActivityRetainedScoped siguen igual.
 *   3. Cierra la app desde "Recientes" y vuelve a abrirla: todo vuelve a la nº 1,
 *      porque el proceso es nuevo (ni siquiera @Singleton sobrevive a eso).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScopesScreen(servicioActividad: ServicioActividad) {
    // Cada valor de "clave" es un ViewModel distinto (hiltViewModel con key)
    var clave by rememberSaveable { mutableIntStateOf(1) }
    val viewModel: ScopesViewModel = hiltViewModel(key = "scopes-$clave")

    Scaffold(topBar = { TopAppBar(title = { Text("Scopes de Hilt") }) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Cada objeto muestra su número de instancia: si el número cambia, Hilt ha creado uno nuevo.",
                style = MaterialTheme.typography.bodyMedium
            )

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("Inyectado en MainActivity", style = MaterialTheme.typography.titleSmall)
                    FilaInstancia("@ActivityScoped", servicioActividad)
                }
            }

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(
                        "Inyectado en ScopesViewModel nº ${viewModel.numero}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    viewModel.instancias().forEach { (scope, instancia) ->
                        HorizontalDivider(Modifier.padding(vertical = 4.dp))
                        FilaInstancia(scope, instancia)
                    }
                }
            }

            Button(onClick = { clave++ }, modifier = Modifier.fillMaxWidth()) {
                Text("Crear otro ViewModel")
            }

            Text(
                "Prueba también a girar la pantalla: la Activity se recrea, pero los ViewModel no.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FilaInstancia(scope: String, instancia: InstanciaNumerada) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(scope, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(
            "${instancia.nombre} nº ${instancia.numero}",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
