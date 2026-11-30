package com.pmdm.ud4.room.ui.relaciones

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/*
 * Pestaña "Etiquetas". Apartado 3.7, relación N:M (figura 03-relacion-nm.png).
 *
 *  - Arriba, las etiquetas (tabla etiquetas). Puedes crear y borrar.
 *  - En medio, cada nota (NotaConEtiquetas) con un chip por etiqueta: pulsarlo
 *    inserta o borra una fila en la tabla intermedia nota_etiqueta.
 *  - Abajo, las filas "en crudo" de nota_etiqueta: mira cómo cambian.
 *
 * EXPERIMENTO: borra una etiqueta que use alguna nota. Desaparecen sus filas de
 * nota_etiqueta (CASCADE), pero las notas siguen ahí.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EtiquetasScreen(viewModel: EtiquetasViewModel = hiltViewModel()) {
    val etiquetas by viewModel.etiquetas.collectAsStateWithLifecycle()
    val notas by viewModel.notas.collectAsStateWithLifecycle()
    val relaciones by viewModel.relaciones.collectAsStateWithLifecycle()
    var nueva by rememberSaveable { mutableStateOf("") }

    Scaffold(topBar = { TopAppBar(title = { Text("Etiquetas (N:M)") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text("Tabla etiquetas", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = nueva,
                        onValueChange = { nueva = it },
                        label = { Text("Nueva etiqueta") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            viewModel.crearEtiqueta(nueva)
                            nueva = ""
                        },
                        enabled = nueva.isNotBlank(),
                        modifier = Modifier.padding(start = 8.dp)
                    ) { Text("Crear") }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    etiquetas.forEach { etiqueta ->
                        InputChip(
                            selected = false,
                            onClick = { viewModel.eliminarEtiqueta(etiqueta) },
                            label = { Text("#${etiqueta.nombre} (id ${etiqueta.id})") },
                            trailingIcon = { Icon(Icons.Default.Close, contentDescription = "Borrar etiqueta") }
                        )
                    }
                }
            }

            item { Text("Notas y sus etiquetas", style = MaterialTheme.typography.titleMedium) }

            items(notas, key = { it.nota.id }) { notaConEtiquetas ->
                val idsAsignados = notaConEtiquetas.etiquetas.map { it.id }.toSet()
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${notaConEtiquetas.nota.titulo}  (id ${notaConEtiquetas.nota.id})", fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            etiquetas.forEach { etiqueta ->
                                val asignada = etiqueta.id in idsAsignados
                                FilterChip(
                                    selected = asignada,
                                    onClick = { viewModel.cambiarEtiqueta(notaConEtiquetas.nota.id, etiqueta.id, !asignada) },
                                    label = { Text("#${etiqueta.nombre}") }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Tabla intermedia nota_etiqueta (${relaciones.size} filas)", style = MaterialTheme.typography.titleSmall)
                        Text("notaId | etiquetaId", fontFamily = FontFamily.Monospace)
                        relaciones.forEach { r ->
                            Text("${r.notaId.toString().padStart(6)} | ${r.etiquetaId}", fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
    }
}
