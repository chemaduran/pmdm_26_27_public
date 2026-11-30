package com.pmdm.ud4.room.ui.notas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pmdm.ud4.room.data.local.Categoria
import com.pmdm.ud4.room.data.local.Nota
import com.pmdm.ud4.room.data.local.NotaCompleta
import com.pmdm.ud4.room.ui.componentes.colorDesdeHex
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/*
 * Pestaña "Notas". Práctica 4.1 (tareas 4.1.8 a 4.1.10) y práctica 4.3 (4.3.9 y 4.3.10).
 *
 *   - Contador de notas en la barra superior (Flow<Int> de COUNT(*)).
 *   - Barra de búsqueda (LIKE) + filtro por categoría + solo favoritas.
 *   - Lista REACTIVA: no hay ningún "recargar". Cualquier insert/update/delete
 *     en la tabla hace que Room vuelva a emitir y la lista se recompone sola (3.8).
 *   - Cada nota: color de su categoría, título, contenido (2 líneas), fecha,
 *     etiquetas, estrella de favorita y botón de borrar (con "Deshacer").
 *   - Pulsar una nota la abre para editarla (@Update).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotasScreen(viewModel: NotasViewModel = hiltViewModel()) {
    val notas by viewModel.notas.collectAsStateWithLifecycle()
    val categorias by viewModel.categorias.collectAsStateWithLifecycle()
    val filtro by viewModel.filtro.collectAsStateWithLifecycle()
    val total by viewModel.totalNotas.collectAsStateWithLifecycle()

    // Diálogo: null = cerrado, 0 = nota nueva, otro valor = id de la nota que se edita
    var idEnEdicion by rememberSaveable { mutableStateOf<Long?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Notas ($total)") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            // No se puede crear una nota sin categoría (clave foránea NOT NULL)
            if (categorias.isNotEmpty()) {
                FloatingActionButton(onClick = { idEnEdicion = 0 }) {
                    Icon(Icons.Default.Add, contentDescription = "Añadir nota")
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = filtro.busqueda,
                onValueChange = viewModel::actualizarBusqueda,
                placeholder = { Text("Buscar en título o contenido") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (filtro.busqueda.isNotEmpty()) {
                        IconButton(onClick = { viewModel.actualizarBusqueda("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Borrar búsqueda")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
            FiltrosCategoria(
                categorias = categorias,
                seleccionada = filtro.categoriaId,
                soloFavoritas = filtro.soloFavoritas,
                onSeleccionar = viewModel::seleccionarCategoria,
                onAlternarFavoritas = viewModel::alternarSoloFavoritas
            )

            if (notas.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        if (total == 0) "No hay notas. Pulsa ＋ para crear una." else "Ninguna nota coincide con el filtro.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notas, key = { it.nota.id }) { notaCompleta ->
                        NotaItem(
                            notaCompleta = notaCompleta,
                            onClick = { idEnEdicion = notaCompleta.nota.id },
                            onFavoritaClick = { viewModel.toggleFavorita(notaCompleta.nota) },
                            onEliminarClick = {
                                viewModel.eliminarNota(notaCompleta.nota)
                                scope.launch {
                                    val resultado = snackbarHostState.showSnackbar(
                                        message = "Nota \"${notaCompleta.nota.titulo}\" eliminada",
                                        actionLabel = "Deshacer"
                                    )
                                    if (resultado == SnackbarResult.ActionPerformed) {
                                        viewModel.deshacerEliminar(notaCompleta)
                                    }
                                }
                            },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }

    idEnEdicion?.let { id ->
        val notaOriginal = notas.firstOrNull { it.nota.id == id }?.nota
        DialogoNota(
            notaOriginal = notaOriginal,
            categorias = categorias,
            categoriaPorDefecto = filtro.categoriaId ?: categorias.firstOrNull()?.id ?: 0,
            onConfirmar = { titulo, contenido, categoriaId ->
                viewModel.guardarNota(notaOriginal, titulo, contenido, categoriaId)
                idEnEdicion = null
            },
            onCancelar = { idEnEdicion = null }
        )
    }
}

@Composable
private fun FiltrosCategoria(
    categorias: List<Categoria>,
    seleccionada: Long?,
    soloFavoritas: Boolean,
    onSeleccionar: (Long?) -> Unit,
    onAlternarFavoritas: () -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = soloFavoritas,
                onClick = onAlternarFavoritas,
                label = { Text("Favoritas") },
                leadingIcon = { Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
        }
        item {
            FilterChip(selected = seleccionada == null, onClick = { onSeleccionar(null) }, label = { Text("Todas") })
        }
        items(categorias, key = { it.id }) { categoria ->
            FilterChip(
                selected = seleccionada == categoria.id,
                onClick = { onSeleccionar(categoria.id) },
                label = { Text(categoria.nombre) },
                leadingIcon = { PuntoColor(categoria.color) }
            )
        }
    }
}

@Composable
fun PuntoColor(hex: String, tamano: Int = 12) {
    Box(Modifier.size(tamano.dp).background(colorDesdeHex(hex), CircleShape))
}

private val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotaItem(
    notaCompleta: NotaCompleta,
    onClick: () -> Unit,
    onFavoritaClick: () -> Unit,
    onEliminarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nota = notaCompleta.nota
    Card(modifier = modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            // Franja con el color de la categoría (viene de la @Relation nota → categoría)
            Box(
                Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(colorDesdeHex(notaCompleta.categoria?.color ?: "#9E9E9E"))
            )
            Column(Modifier.weight(1f).padding(start = 12.dp, top = 12.dp, bottom = 12.dp)) {
                Text(nota.titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(nota.contenido, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    buildString {
                        append(notaCompleta.categoria?.nombre ?: "¿?")
                        append(" · ")
                        append(formatoFecha.format(Date(nota.fechaCreacion)))
                        nota.ultimaEdicion?.let { append(" · editada ${formatoFecha.format(it)}") }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (notaCompleta.etiquetas.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        notaCompleta.etiquetas.forEach { etiqueta ->
                            SuggestionChip(onClick = {}, label = { Text("#${etiqueta.nombre}") })
                        }
                    }
                }
            }
            Column {
                IconButton(onClick = onFavoritaClick) {
                    Icon(
                        if (nota.esFavorita) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = if (nota.esFavorita) "Quitar de favoritas" else "Marcar como favorita",
                        tint = if (nota.esFavorita) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onEliminarClick) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar nota")
                }
            }
        }
    }
}

/*
 * Práctica 4.1, tarea 4.1.10: diálogo con título y contenido; Guardar deshabilitado si el título está vacío.
 * Práctica 4.3, tarea 4.3.10: selector de categoría.
 * Sirve para crear (notaOriginal == null) y para editar.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DialogoNota(
    notaOriginal: Nota?,
    categorias: List<Categoria>,
    categoriaPorDefecto: Long,
    onConfirmar: (String, String, Long) -> Unit,
    onCancelar: () -> Unit
) {
    var titulo by rememberSaveable { mutableStateOf(notaOriginal?.titulo ?: "") }
    var contenido by rememberSaveable { mutableStateOf(notaOriginal?.contenido ?: "") }
    var categoriaId by rememberSaveable { mutableLongStateOf(notaOriginal?.categoriaId ?: categoriaPorDefecto) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (notaOriginal == null) "Nueva nota" else "Editar nota") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = titulo, onValueChange = { titulo = it }, label = { Text("Título") }, singleLine = true)
                OutlinedTextField(value = contenido, onValueChange = { contenido = it }, label = { Text("Contenido") }, minLines = 3)
                Text("Categoría", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categorias.forEach { categoria ->
                        FilterChip(
                            selected = categoriaId == categoria.id,
                            onClick = { categoriaId = categoria.id },
                            label = { Text(categoria.nombre) },
                            leadingIcon = { PuntoColor(categoria.color) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirmar(titulo.trim(), contenido.trim(), categoriaId) },
                enabled = titulo.isNotBlank() && categorias.any { it.id == categoriaId }
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}
