package com.pmdm.ud4.datastore

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MoveUp
import androidx.compose.material.icons.filled.Settings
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
import com.pmdm.ud4.datastore.ui.ajustes.AjustesScreen
import com.pmdm.ud4.datastore.ui.migracion.MigracionScreen
import com.pmdm.ud4.datastore.ui.pordentro.PorDentroScreen

private enum class Pestana(val titulo: String, val icono: ImageVector) {
    AJUSTES("Ajustes", Icons.Default.Settings),
    POR_DENTRO("Por dentro", Icons.Default.Description),
    MIGRACION("Migración", Icons.Default.MoveUp)
}

@Composable
fun AppDataStore() {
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
                Pestana.AJUSTES -> AjustesScreen()
                Pestana.POR_DENTRO -> PorDentroScreen()
                Pestana.MIGRACION -> MigracionScreen()
            }
        }
    }
}
