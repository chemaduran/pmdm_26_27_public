package com.pmdm.ud4.archivos.ui.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.pmdm.ud4.archivos.almacenamiento.InfoArchivo

/** Plantilla de las pantallas: Scaffold + TopAppBar + columna con scroll (como en la UD3). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDemo(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text(titulo) }) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = contenido
        )
    }
}

@Composable
fun TituloSeccion(titulo: String, explicacion: String? = null) {
    Column(Modifier.padding(top = 12.dp)) {
        Text(titulo, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        if (explicacion != null) {
            Text(explicacion, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Texto en monoespaciada sobre fondo gris: rutas, contenidos de archivo, URIs... */
@Composable
fun CajaCodigo(texto: String, esError: Boolean = false) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (esError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Text(texto, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
    }
}

/** Lista de archivos de una carpeta con su tamaño. */
@Composable
fun ListaArchivos(carpeta: String, archivos: List<InfoArchivo>) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(carpeta, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall)
            if (archivos.isEmpty()) Text("(vacía)", color = MaterialTheme.colorScheme.onSurfaceVariant)
            archivos.forEach { archivo ->
                Row(Modifier.fillMaxWidth()) {
                    Text("📄 ${archivo.ruta}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Text("${archivo.bytes} B", style = MaterialTheme.typography.bodySmall)
                }
            }
            if (archivos.isNotEmpty()) {
                Text(
                    "Total: ${archivos.sumOf { it.bytes }} bytes",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
