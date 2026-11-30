package com.pmdm.ud4.room.ui.relaciones

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pmdm.ud4.room.data.local.CategoriaConNotas
import com.pmdm.ud4.room.ui.componentes.coloresCategoria
import com.pmdm.ud4.room.ui.notas.PuntoColor

/*
 * Pestaña "Categorías". Apartado 3.7, relación 1:N (figura 03-relacion-1n.png).
 *
 * Cada tarjeta es un CategoriaConNotas: la categoría (@Embedded) y la lista de
 * sus notas (@Relation). Room hace las dos consultas por nosotros.
 *
 * EXPERIMENTO: borra una categoría con notas. Por el onDelete = CASCADE de la
 * clave foránea, SQLite borra también sus notas. Vuelve a "Notas": han desaparecido.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriasScreen(viewModel: CategoriasViewModel = hiltViewModel()) {
    val categorias by viewModel.categorias.collectAsStateWithLifecycle()
    var mostrarNueva by rememberSaveable { mutableStateOf(false) }
    var aBorrar by rememberSaveable { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Categorías (1:N)") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarNueva = true }) {
                Icon(Icons.Default.Add, contentDescription = "Nueva categoría")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categorias, key = { it.categoria.id }) { categoriaConNotas ->
                TarjetaCategoria(categoriaConNotas, onEliminar = { aBorrar = categoriaConNotas.categoria.id })
            }
        }
    }

    if (mostrarNueva) {
        DialogoNuevaCategoria(
            onConfirmar = { nombre, color ->
                viewModel.crear(nombre, color)
                mostrarNueva = false
            },
            onCancelar = { mostrarNueva = false }
        )
    }

    aBorrar?.let { id ->
        val seleccionada = categorias.firstOrNull { it.categoria.id == id }
        if (seleccionada == null) {
            aBorrar = null
        } else {
            AlertDialog(
                onDismissRequest = { aBorrar = null },
                title = { Text("¿Borrar \"${seleccionada.categoria.nombre}\"?") },
                text = {
                    Text(
                        "Por la clave foránea con onDelete = CASCADE, también se borrarán sus " +
                            "${seleccionada.notas.size} nota(s)."
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.eliminar(seleccionada.categoria)
                        aBorrar = null
                    }) { Text("Borrar") }
                },
                dismissButton = { TextButton(onClick = { aBorrar = null }) { Text("Cancelar") } }
            )
        }
    }
}

@Composable
private fun TarjetaCategoria(categoriaConNotas: CategoriaConNotas, onEliminar: () -> Unit) {
    val categoria = categoriaConNotas.categoria
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PuntoColor(categoria.color, tamano = 16)
                Text(
                    "${categoria.nombre}  ·  id ${categoria.id}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f).padding(start = 8.dp)
                )
                Text("${categoriaConNotas.notas.size} notas", style = MaterialTheme.typography.labelMedium)
                IconButton(onClick = onEliminar) { Icon(Icons.Default.Delete, contentDescription = "Borrar categoría") }
            }
            if (categoriaConNotas.notas.isEmpty()) {
                Text("(sin notas)", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            categoriaConNotas.notas.forEach { nota ->
                Text(
                    "• ${nota.titulo}   (nota id ${nota.id}, categoriaId ${nota.categoriaId})",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DialogoNuevaCategoria(onConfirmar: (String, String) -> Unit, onCancelar: () -> Unit) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var color by rememberSaveable { mutableStateOf(coloresCategoria.first()) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Nueva categoría") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") }, singleLine = true)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    coloresCategoria.forEach { hex ->
                        val seleccionado = hex == color
                        Row(
                            Modifier
                                .clickable { color = hex }
                                .then(
                                    if (seleccionado) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    else Modifier
                                )
                                .padding(4.dp)
                        ) { PuntoColor(hex, tamano = 28) }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirmar(nombre.trim(), color) }, enabled = nombre.isNotBlank()) { Text("Crear") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}
