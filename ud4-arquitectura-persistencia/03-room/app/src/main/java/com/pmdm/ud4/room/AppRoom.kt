package com.pmdm.ud4.room

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.pmdm.ud4.room.ui.laboratorio.LaboratorioScreen
import com.pmdm.ud4.room.ui.notas.NotasScreen
import com.pmdm.ud4.room.ui.relaciones.CategoriasScreen
import com.pmdm.ud4.room.ui.relaciones.EtiquetasScreen

private enum class Pestana(val titulo: String, val icono: ImageVector) {
    NOTAS("Notas", Icons.AutoMirrored.Filled.Notes),
    CATEGORIAS("Categorías", Icons.Default.Category),
    ETIQUETAS("Etiquetas", Icons.AutoMirrored.Filled.Label),
    LABORATORIO("Laboratorio", Icons.Default.Science)
}

/*
 * Las cuatro pestañas leen la MISMA base de datos. Cambia algo en una y ve a
 * otra: todo está actualizado, porque cada pantalla observa un Flow de Room (3.8).
 */
@Composable
fun AppRoom() {
    var pestanaActual by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Pestana.entries.forEachIndexed { indice, pestana ->
                    NavigationBarItem(
                        icon = { Icon(pestana.icono, contentDescription = null) },
                        label = { Text(pestana.titulo) },
                        selected = pestanaActual == indice,
                        onClick = { pestanaActual = indice }
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
        ) {
            when (Pestana.entries[pestanaActual]) {
                Pestana.NOTAS -> NotasScreen()
                Pestana.CATEGORIAS -> CategoriasScreen()
                Pestana.ETIQUETAS -> EtiquetasScreen()
                Pestana.LABORATORIO -> LaboratorioScreen()
            }
        }
    }
}
