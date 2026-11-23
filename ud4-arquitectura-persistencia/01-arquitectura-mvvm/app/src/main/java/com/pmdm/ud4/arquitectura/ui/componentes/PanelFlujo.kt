package com.pmdm.ud4.arquitectura.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.pmdm.ud4.arquitectura.depuracion.Capa
import com.pmdm.ud4.arquitectura.depuracion.EntradaRegistro
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/*
 * Panel plegable que muestra, en directo, lo que hace cada capa (RegistroFlujo).
 * La entrada más reciente está ARRIBA: para seguir un flujo completo, léelo de abajo arriba.
 * Cada color es una capa, como en la figura 01-udf.png.
 */
private val formatoHora = SimpleDateFormat("mm:ss.SSS", Locale.getDefault())

private fun colorDeCapa(capa: Capa): Color = when (capa) {
    Capa.VISTA -> Color(0xFF1E88E5)
    Capa.VIEWMODEL -> Color(0xFF8E24AA)
    Capa.REPOSITORY -> Color(0xFF43A047)
    Capa.DATA_SOURCE -> Color(0xFFF4511E)
}

@Composable
fun PanelFlujo(entradas: List<EntradaRegistro>, onLimpiar: () -> Unit) {
    var expandido by rememberSaveable { mutableStateOf(true) }

    Surface(tonalElevation = 3.dp) {
        Column {
            HorizontalDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandido = !expandido }
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(if (expandido) Icons.Default.ExpandMore else Icons.Default.ExpandLess, contentDescription = null)
                Text(
                    "Flujo de datos (UDF) · más reciente arriba",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f).padding(start = 8.dp)
                )
                TextButton(onClick = onLimpiar) { Text("Limpiar") }
            }
            if (expandido) {
                // Las entradas nuevas se insertan ARRIBA. Una LazyColumn mantiene a la vista el
                // elemento que ya se veía, así que sin esto las nuevas quedarían ocultas por encima.
                val estadoLista = rememberLazyListState()
                LaunchedEffect(entradas.lastOrNull()?.id) { estadoLista.scrollToItem(0) }
                LazyColumn(
                    state = estadoLista,
                    modifier = Modifier.fillMaxWidth().height(190.dp).padding(horizontal = 12.dp)
                ) {
                    items(entradas.asReversed(), key = { it.id }) { entrada ->
                        LineaRegistro(entrada)
                    }
                }
            }
        }
    }
}

@Composable
private fun LineaRegistro(entrada: EntradaRegistro) {
    Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            formatoHora.format(Date(entrada.instante)),
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            entrada.capa.etiqueta,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier
                .padding(horizontal = 6.dp)
                .width(78.dp)
                .background(colorDeCapa(entrada.capa), RoundedCornerShape(4.dp))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        )
        Text(entrada.mensaje, style = MaterialTheme.typography.bodySmall)
    }
}
