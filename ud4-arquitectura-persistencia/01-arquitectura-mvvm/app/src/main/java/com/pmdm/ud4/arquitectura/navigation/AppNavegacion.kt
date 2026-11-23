package com.pmdm.ud4.arquitectura.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Warning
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
import com.pmdm.ud4.arquitectura.di.ServicioActividad
import com.pmdm.ud4.arquitectura.ui.notas.NotasScreen
import com.pmdm.ud4.arquitectura.ui.scopes.ScopesScreen
import com.pmdm.ud4.arquitectura.ui.sinarquitectura.PantallaSinArquitectura

/*
 * Apartado 1.6. El paquete navigation/ guarda la navegación de la app.
 *
 * Aquí es sencilla (una barra inferior con tres pestañas), como en los
 * proyectos de la UD3. En una app grande sería el NavHost de Navigation Compose.
 */
private enum class Pestana(val titulo: String, val icono: ImageVector) {
    NOTAS("Notas MVVM", Icons.Default.Layers),
    SIN_ARQUITECTURA("Sin arquitectura", Icons.Default.Warning),
    SCOPES("Scopes", Icons.Default.AccountTree)
}

@Composable
fun AppNavegacion(servicioActividad: ServicioActividad) {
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
                Pestana.SIN_ARQUITECTURA -> PantallaSinArquitectura()
                Pestana.SCOPES -> ScopesScreen(servicioActividad)
            }
        }
    }
}
