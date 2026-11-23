package com.pmdm.ud4.datastore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pmdm.ud4.datastore.ui.ajustes.AjustesViewModel
import com.pmdm.ud4.datastore.ui.theme.MiAppTheme
import dagger.hilt.android.AndroidEntryPoint

/*
 * Práctica 4.2, tarea 4.2.9: el tema oscuro (y aquí también el tamaño de fuente)
 * se aplica a TODA la app en tiempo real.
 *
 * En la práctica se lee directamente context.dataStore.data dentro de setContent.
 * Aquí usamos el mismo AjustesViewModel que la pantalla de ajustes: como ambos se
 * piden desde la misma Activity, hiltViewModel() devuelve la MISMA instancia.
 * Así la Activity no accede a la capa de datos (lección 1).
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val ajustesViewModel: AjustesViewModel = hiltViewModel()
            val ajustes by ajustesViewModel.uiState.collectAsStateWithLifecycle()

            MiAppTheme(modoOscuro = ajustes.temaOscuro, tamanoFuente = ajustes.tamanoFuente) {
                AppDataStore()
            }
        }
    }
}
