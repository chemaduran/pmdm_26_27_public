package com.pmdm.ud4.archivos

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cached
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Share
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
import com.pmdm.ud4.archivos.ui.pantallas.PantallaCache
import com.pmdm.ud4.archivos.ui.pantallas.PantallaCompartido
import com.pmdm.ud4.archivos.ui.pantallas.PantallaCompartir
import com.pmdm.ud4.archivos.ui.pantallas.PantallaExterno
import com.pmdm.ud4.archivos.ui.pantallas.PantallaInterno

/** Una pestaña por cada tipo de almacenamiento de la figura 04-mapa-almacenamiento.png. */
private enum class Pestana(val titulo: String, val icono: ImageVector) {
    INTERNO("Interno", Icons.Default.Folder),
    CACHE("Caché", Icons.Default.Cached),
    EXTERNO("Externo", Icons.Default.SdStorage),
    COMPARTIDO("Compartido", Icons.Default.PhotoLibrary),
    COMPARTIR("Compartir", Icons.Default.Share)
}

@Composable
fun AppArchivos() {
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
                Pestana.INTERNO -> PantallaInterno()
                Pestana.CACHE -> PantallaCache()
                Pestana.EXTERNO -> PantallaExterno()
                Pestana.COMPARTIDO -> PantallaCompartido()
                Pestana.COMPARTIR -> PantallaCompartir()
            }
        }
    }
}
