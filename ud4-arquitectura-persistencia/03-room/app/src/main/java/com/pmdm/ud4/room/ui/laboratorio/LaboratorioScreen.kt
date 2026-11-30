package com.pmdm.ud4.room.ui.laboratorio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/*
 * Pestaña "Laboratorio": prueba las consultas del DAO y las estrategias de
 * conflicto, y mira el resultado (y el SQL) sin escribir más código.
 *
 * Ábrelo a la vez que el Database Inspector (View › Tool Windows › App Inspection)
 * para ver cómo cambian las tablas en directo (3.12).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LaboratorioScreen(viewModel: LaboratorioViewModel = hiltViewModel()) {
    val resultado by viewModel.resultado.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("Laboratorio") }) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // El resultado, arriba, para verlo sin hacer scroll
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (resultado?.esError == true) MaterialTheme.colorScheme.errorContainer
                    else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val r = resultado
                    if (r == null) {
                        Text("Pulsa un botón para ejecutar una operación.")
                    } else {
                        Text(r.titulo, fontWeight = FontWeight.Bold)
                        Text(r.sql, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                        Text(r.resultado, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Seccion("Consultas del DAO (3.5)") {
                Boton("contarNotas()", viewModel::contarNotas)
                Boton("obtenerPorId(1)", viewModel::obtenerPorId)
                Boton("obtenerRecientes(3)", viewModel::obtenerRecientes)
                Boton("ordenadas por título", viewModel::obtenerOrdenadasPorTitulo)
                Boton("obtenerFavoritas()", viewModel::obtenerFavoritas)
                Boton("obtenerFiltradas(...)", viewModel::obtenerFiltradas)
            }

            Seccion("OnConflictStrategy: insertar una nota con un id que ya existe") {
                Estrategia.entries.forEach { estrategia ->
                    Boton(estrategia.name) { viewModel.probarConflicto(estrategia) }
                }
            }

            Seccion("Operaciones masivas") {
                Boton("Insertar 50 notas", viewModel::insertar50)
                Boton("Borrar todas las notas", viewModel::eliminarTodas)
                Boton("Información de la BD", viewModel::informacion)
            }

            Text(
                "Truco: para volver a los datos iniciales (Callback onCreate), borra el almacenamiento " +
                    "de la app en Ajustes › Apps, o desinstálala.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Seccion(titulo: String, botones: @Composable () -> Unit) {
    Text(titulo, style = MaterialTheme.typography.titleMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { botones() }
}

@Composable
private fun Boton(texto: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick) { Text(texto) }
}
