package com.pmdm.ud4.arquitectura.ui.sinarquitectura

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pmdm.ud4.arquitectura.data.model.Nota
import kotlinx.coroutines.delay

/*
 * Apartado 1.1. ❌ ANTIEJEMPLO: así NO se hace.
 *
 * Todo está mezclado en un único composable (la "MainActivity que lo hace todo"
 * de la figura 01-sin-con-arquitectura.png):
 *   - la "descarga" de datos se hace dentro de la UI (LaunchedEffect + delay),
 *   - los datos se guardan con remember (estado de la UI, no del ViewModel),
 *   - la lógica de negocio (validar, crear notas, asignar ids) está aquí también.
 *
 * Consecuencias (pruébalas, son los problemas que enumera el apartado 1.1):
 *   1. GIRA LA PANTALLA: se vuelve a descargar todo y las notas que añadiste se pierden.
 *   2. Cambia de pestaña y vuelve: lo mismo.
 *   3. ¿Cómo harías un test de "añadir nota" sin pintar la pantalla? No se puede.
 *
 * Compara el contador de descargas con la pestaña "Notas (MVVM)": allí el
 * ViewModel sobrevive a la rotación y solo se descarga una vez.
 */

// Variable global, para contar cuántas veces se "descarga" mientras vive el proceso
private var descargasRealizadas = 0

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaSinArquitectura() {
    var notas by remember { mutableStateOf<List<Nota>?>(null) }
    var texto by remember { mutableStateOf("") }

    // ❌ Acceso a datos DENTRO de la UI. Se repite cada vez que el composable entra en la composición.
    LaunchedEffect(Unit) {
        delay(1_500)
        descargasRealizadas++
        notas = listOf(
            Nota(1, "Bienvenida", "Datos descargados desde la propia pantalla"),
            Nota(2, "Problema", "Gira el móvil y verás que se descarga otra vez")
        )
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Sin arquitectura ❌") }) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Text(
                    "Descargas realizadas: $descargasRealizadas\n" +
                        "Añade una nota y gira la pantalla (o cambia de pestaña y vuelve).",
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }

            val lista = notas
            if (lista == null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator()
                    Text("  Descargando desde la pantalla…")
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = texto,
                        onValueChange = { texto = it },
                        label = { Text("Nueva nota") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    // ❌ Lógica de negocio en la UI: validar, calcular el id, crear la entidad...
                    Button(
                        onClick = {
                            if (texto.isNotBlank()) {
                                val nuevoId = (lista.maxOfOrNull { it.id } ?: 0) + 1
                                notas = lista + Nota(nuevoId, texto.trim(), "Añadida a mano")
                                texto = ""
                            }
                        },
                        modifier = Modifier.padding(start = 8.dp)
                    ) { Text("Añadir") }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(lista, key = { it.id }) { nota ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text(nota.titulo, fontWeight = FontWeight.Bold)
                                Text(nota.contenido)
                            }
                        }
                    }
                }
            }
        }
    }
}
