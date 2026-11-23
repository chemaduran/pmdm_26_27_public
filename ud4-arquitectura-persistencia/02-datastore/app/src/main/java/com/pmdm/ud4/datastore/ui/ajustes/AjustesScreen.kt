package com.pmdm.ud4.datastore.ui.ajustes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pmdm.ud4.datastore.ui.theme.MiAppTheme
import kotlin.math.roundToInt

/*
 * Apartado 2.8 + Práctica 4.2 (tareas 4.2.7 y 4.2.8). Pantalla de ajustes.
 *
 * El ciclo completo de la figura 02-pantalla-ajustes.png:
 *   tocar el Switch → viewModel.cambiarTema() → repository.setTemaOscuro() → edit { }
 *   → dataStore.data emite → combine → uiState cambia → la pantalla (¡y el tema!) se recompone.
 *
 * Como en la UD3, separamos la pantalla con estado (AjustesScreen, que habla con el
 * ViewModel) del contenido sin estado (AjustesContenido), que se puede previsualizar.
 */
@Composable
fun AjustesScreen(viewModel: AjustesViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AjustesContenido(
        uiState = uiState,
        onNombreGuardado = viewModel::cambiarNombreUsuario,
        onTemaOscuroCambiado = viewModel::cambiarTema,
        onTamanoFuenteCambiado = viewModel::cambiarTamanoFuente,
        onIdiomaCambiado = viewModel::cambiarIdioma,
        onNotificacionesCambiadas = viewModel::cambiarNotificaciones,
        onRestablecer = viewModel::restablecer
    )
}

private val idiomas = listOf("es" to "Español", "en" to "English", "fr" to "Français")

private fun saludo(idioma: String) = when (idioma) {
    "en" -> "Hello"
    "fr" -> "Bonjour"
    else -> "Hola"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AjustesContenido(
    uiState: AjustesUiState,
    onNombreGuardado: (String) -> Unit,
    onTemaOscuroCambiado: (Boolean) -> Unit,
    onTamanoFuenteCambiado: (Int) -> Unit,
    onIdiomaCambiado: (String) -> Unit,
    onNotificacionesCambiadas: (Boolean) -> Unit,
    onRestablecer: () -> Unit
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Ajustes") }) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // ---------- Sección 1: Perfil ----------
            SeccionTitulo("Perfil")
            CampoNombre(nombreGuardado = uiState.nombreUsuario, onGuardar = onNombreGuardado)

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            // ---------- Sección 2: Apariencia ----------
            SeccionTitulo("Apariencia")
            FilaInterruptor(
                texto = "Modo oscuro",
                activo = uiState.temaOscuro,
                onCambio = onTemaOscuroCambiado
            )
            SelectorTamanoFuente(
                tamanoGuardado = uiState.tamanoFuente,
                nombre = uiState.nombreUsuario,
                idioma = uiState.idioma,
                onGuardar = onTamanoFuenteCambiado
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            // ---------- Sección 3: Idioma ----------
            SeccionTitulo("Idioma")
            SelectorIdioma(idioma = uiState.idioma, onCambio = onIdiomaCambiado)

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            // ---------- Sección 4: Notificaciones ----------
            SeccionTitulo("Notificaciones")
            FilaInterruptor(
                texto = "Recibir notificaciones",
                activo = uiState.notificaciones,
                onCambio = onNotificacionesCambiadas
            )
            Text(
                if (uiState.notificaciones) "Te avisaremos cuando haya novedades."
                else "No recibirás ningún aviso.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            // limpiarPreferencias(): edit { clear() } → todas las claves vuelven a su valor por defecto
            OutlinedButton(onClick = onRestablecer, modifier = Modifier.fillMaxWidth()) {
                Text("Restablecer valores por defecto")
            }
        }
    }
}

@Composable
fun SeccionTitulo(titulo: String) {
    Text(
        text = titulo,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

@Composable
private fun FilaInterruptor(texto: String, activo: Boolean, onCambio: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(texto)
        Switch(checked = activo, onCheckedChange = onCambio)
    }
}

/*
 * Práctica 4.2, sección Perfil: el nombre se guarda al pulsar "Guardar" o la
 * tecla Hecho del teclado, NO en cada letra (escribir en disco con cada tecla
 * sería un desperdicio).
 *
 * El texto que se está escribiendo es estado de la UI (rememberSaveable).
 * La clave `nombreGuardado` hace que, si cambia el valor guardado (por ejemplo,
 * al restablecer), el campo se reinicie con él.
 */
@Composable
private fun CampoNombre(nombreGuardado: String, onGuardar: (String) -> Unit) {
    var nombre by rememberSaveable(nombreGuardado) { mutableStateOf(nombreGuardado) }
    val focusManager = LocalFocusManager.current
    val guardar = {
        onGuardar(nombre)
        focusManager.clearFocus()
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre de usuario") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { guardar() }),
            modifier = Modifier.weight(1f)
        )
        Button(
            onClick = guardar,
            enabled = nombre.trim() != nombreGuardado,
            modifier = Modifier.padding(start = 8.dp)
        ) { Text("Guardar") }
    }
}

/*
 * Práctica 4.2: "el Slider actualiza la preferencia cuando el usuario DEJA DE ARRASTRAR"
 * y "el texto de previsualización cambia en tiempo real".
 *
 * Por eso mientras arrastras se usa un estado local (valorArrastre) y solo en
 * onValueChangeFinished se guarda en DataStore. Fíjate: la vista previa cambia
 * al momento, pero el resto de la app (que usa el valor GUARDADO en el tema)
 * cambia al soltar.
 *
 * (En los apuntes, 2.8, se guarda en cada onValueChange: también funciona, pero
 * escribe en disco muchas veces por segundo mientras arrastras.)
 */
@Composable
private fun SelectorTamanoFuente(
    tamanoGuardado: Int,
    nombre: String,
    idioma: String,
    onGuardar: (Int) -> Unit
) {
    var valorArrastre by remember(tamanoGuardado) { mutableFloatStateOf(tamanoGuardado.toFloat()) }

    Text("Tamaño de fuente: ${valorArrastre.roundToInt()} sp (guardado: $tamanoGuardado sp)")
    Slider(
        value = valorArrastre,
        onValueChange = { valorArrastre = it },
        onValueChangeFinished = { onGuardar(valorArrastre.roundToInt()) },
        valueRange = 12f..24f,
        steps = 5
    )
    Card(modifier = Modifier.fillMaxWidth()) {
        Text(
            "${saludo(idioma)}, ${nombre.ifBlank { "usuario" }}. Este texto es la vista previa.",
            fontSize = valorArrastre.sp,
            lineHeight = (valorArrastre * 1.3f).sp,
            modifier = Modifier.padding(12.dp)
        )
    }
}

/** Práctica 4.2, sección Idioma: ExposedDropdownMenuBox. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorIdioma(idioma: String, onCambio: (String) -> Unit) {
    var expandido by remember { mutableStateOf(false) }
    val nombreIdioma = idiomas.firstOrNull { it.first == idioma }?.second ?: idioma

    ExposedDropdownMenuBox(expanded = expandido, onExpandedChange = { expandido = it }) {
        OutlinedTextField(
            value = nombreIdioma,
            onValueChange = {},
            readOnly = true,
            label = { Text("Idioma de la app") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            idiomas.forEach { (codigo, nombre) ->
                DropdownMenuItem(
                    text = { Text(nombre) },
                    onClick = {
                        onCambio(codigo)
                        expandido = false
                    }
                )
            }
        }
    }
    Text(
        "Se guarda el código (\"$idioma\"). Cambiar de verdad el idioma de la app se hace con las per-app language preferences de Android 13+ y queda fuera de esta lección.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun AjustesPreview() {
    MiAppTheme {
        AjustesContenido(
            uiState = AjustesUiState(nombreUsuario = "Ana", tamanoFuente = 18),
            onNombreGuardado = {}, onTemaOscuroCambiado = {}, onTamanoFuenteCambiado = {},
            onIdiomaCambiado = {}, onNotificacionesCambiadas = {}, onRestablecer = {}
        )
    }
}
