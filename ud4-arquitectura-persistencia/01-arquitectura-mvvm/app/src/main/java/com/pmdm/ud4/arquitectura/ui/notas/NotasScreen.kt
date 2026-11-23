package com.pmdm.ud4.arquitectura.ui.notas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pmdm.ud4.arquitectura.data.model.Nota
import com.pmdm.ud4.arquitectura.ui.componentes.PanelFlujo
import com.pmdm.ud4.arquitectura.ui.theme.MiAppTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/*
 * Apartados 1.2 (View) y 1.7 (Pantalla). La VISTA.
 *
 * Su única responsabilidad: MOSTRAR el estado y RECOGER las acciones del usuario.
 * No sabe de dónde vienen las notas ni cómo se guardan: solo llama a funciones
 * del ViewModel (eventos ↓) y observa su uiState (datos ↑).
 *
 * hiltViewModel() en lugar de viewModel(): así Hilt crea el ViewModel con
 * todas sus dependencias. (Usamos la librería androidx.hilt:hilt-lifecycle-viewmodel-compose,
 * que es donde está ahora hiltViewModel(); en los apuntes aparece la antigua,
 * hilt-navigation-compose, que hace lo mismo.)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotasScreen(viewModel: NotasViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val registro by viewModel.registro.collectAsStateWithLifecycle()
    var mostrarDialogo by rememberSaveable { mutableStateOf(false) }

    // Solo para el panel: anotamos cada vez que la vista recibe un estado nuevo
    LaunchedEffect(uiState) {
        val descripcion = when (val estado = uiState) {
            NotasUiState.Loading -> "indicador de carga"
            is NotasUiState.Success -> "${estado.notas.size} notas"
            is NotasUiState.Error -> "mensaje de error"
        }
        viewModel.registrarEnVista("↑ se recompone: $descripcion")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notas (MVVM)") },
                actions = { MenuLaboratorio() }
            )
        },
        floatingActionButton = {
            if (uiState is NotasUiState.Success) {
                FloatingActionButton(onClick = {
                    viewModel.registrarEnVista("↓ evento: pulsar ＋")
                    mostrarDialogo = true
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Añadir nota")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                /*
                 * ⚠ CAMBIO respecto a los apuntes: allí se escribe `when (uiState)` y
                 * luego `uiState.notas`. Como uiState es una propiedad delegada (by),
                 * Kotlin NO puede hacer smart cast y no compila.
                 * Solución: guardarlo en una variable local con `when (val estado = uiState)`.
                 */
                when (val estado = uiState) {
                    is NotasUiState.Loading -> Cargando()
                    is NotasUiState.Success -> {
                        if (estado.notas.isEmpty()) {
                            SinNotas(onDescargar = {
                                viewModel.registrarEnVista("↓ evento: pulsar Descargar")
                                viewModel.cargarNotas()
                            })
                        } else {
                            ListaNotas(
                                notas = estado.notas,
                                onEliminar = { nota ->
                                    viewModel.registrarEnVista("↓ evento: pulsar 🗑 en \"${nota.titulo}\"")
                                    viewModel.eliminarNota(nota)
                                }
                            )
                        }
                    }
                    is NotasUiState.Error -> TextoError(
                        mensaje = estado.mensaje,
                        onReintentar = {
                            viewModel.registrarEnVista("↓ evento: pulsar Reintentar")
                            viewModel.cargarNotas()
                        }
                    )
                }
            }
            PanelFlujo(entradas = registro, onLimpiar = viewModel::limpiarRegistro)
        }
    }

    if (mostrarDialogo) {
        DialogoNuevaNota(
            onConfirmar = { titulo, contenido ->
                viewModel.registrarEnVista("↓ evento: pulsar Guardar")
                viewModel.agregarNota(titulo, contenido)
                mostrarDialogo = false
            },
            onCancelar = { mostrarDialogo = false }
        )
    }
}

/** Menú ⋮ con los controles del laboratorio (ver LaboratorioViewModel). */
@Composable
private fun MenuLaboratorio(viewModel: LaboratorioViewModel = hiltViewModel()) {
    val simularFallo by viewModel.simularFallo.collectAsStateWithLifecycle()
    var abierto by remember { mutableStateOf(false) }

    IconButton(onClick = { abierto = true }) {
        Icon(Icons.Default.MoreVert, contentDescription = "Laboratorio")
    }
    DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
        DropdownMenuItem(
            text = { Text("Simular fallo del servidor") },
            leadingIcon = { Checkbox(checked = simularFallo, onCheckedChange = null) },
            onClick = { viewModel.cambiarSimularFallo(!simularFallo) }
        )
        DropdownMenuItem(
            text = { Text("Vaciar datos locales") },
            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
            onClick = {
                viewModel.vaciarDatosLocales()
                abierto = false
            }
        )
    }
}

// ---------- Composables "tontos" (stateless): reciben datos y lambdas ----------

@Composable
private fun Cargando() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text("Descargando notas del servidor…")
    }
}

@Composable
private fun SinNotas(onDescargar: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("No hay notas guardadas", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onDescargar) {
            Icon(Icons.Default.CloudDownload, contentDescription = null)
            Spacer(Modifier.padding(4.dp))
            Text("Descargar del servidor")
        }
    }
}

@Composable
fun TextoError(mensaje: String, onReintentar: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.CloudOff, contentDescription = null, tint = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(8.dp))
        Text(mensaje, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onReintentar) { Text("Reintentar") }
    }
}

@Composable
fun ListaNotas(notas: List<Nota>, onEliminar: (Nota) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // key = id: Compose sabe qué fila es cuál aunque cambie el orden
        items(notas, key = { it.id }) { nota ->
            NotaItem(nota = nota, onEliminar = { onEliminar(nota) })
        }
    }
}

private val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

@Composable
fun NotaItem(nota: Nota, onEliminar: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(nota.titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(nota.contenido, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    "id ${nota.id} · ${formatoFecha.format(Date(nota.fechaCreacion))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEliminar) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar nota")
            }
        }
    }
}

@Composable
fun DialogoNuevaNota(onConfirmar: (String, String) -> Unit, onCancelar: () -> Unit) {
    var titulo by rememberSaveable { mutableStateOf("") }
    var contenido by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Nueva nota") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = titulo, onValueChange = { titulo = it }, label = { Text("Título") }, singleLine = true)
                OutlinedTextField(value = contenido, onValueChange = { contenido = it }, label = { Text("Contenido") }, minLines = 3)
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirmar(titulo.trim(), contenido.trim()) }, enabled = titulo.isNotBlank()) {
                Text("Guardar")
            }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}

// Las previews funcionan porque ListaNotas, NotaItem y TextoError no dependen del ViewModel
@Preview(showBackground = true)
@Composable
private fun ListaNotasPreview() {
    MiAppTheme {
        ListaNotas(
            notas = listOf(
                Nota(1, "Comprar pan", "Integral, en la panadería de la esquina"),
                Nota(2, "Examen PMDM", "Repasar MVVM, Repository y Hilt")
            ),
            onEliminar = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TextoErrorPreview() {
    MiAppTheme { TextoError("No se ha podido conectar con el servidor", onReintentar = {}) }
}
