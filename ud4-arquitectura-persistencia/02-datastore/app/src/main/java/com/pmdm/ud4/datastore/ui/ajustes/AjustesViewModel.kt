package com.pmdm.ud4.datastore.ui.ajustes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pmdm.ud4.datastore.data.repository.AjustesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/*
 * Apartado 2.7. Integración con el ViewModel.
 *
 * Igual que en los apuntes, con el quinto ajuste de la práctica 4.2 (nombreUsuario).
 * combine admite hasta 5 Flow con tipos distintos sin trucos: justo los que tenemos.
 */
data class AjustesUiState(
    val temaOscuro: Boolean = false,
    val idioma: String = "es",
    val tamanoFuente: Int = 16,
    val notificaciones: Boolean = true,
    val nombreUsuario: String = ""
)

@HiltViewModel
class AjustesViewModel @Inject constructor(
    private val ajustesRepository: AjustesRepository
) : ViewModel() {

    val uiState: StateFlow<AjustesUiState> = combine(
        ajustesRepository.temaOscuro,
        ajustesRepository.idioma,
        ajustesRepository.tamanoFuente,
        ajustesRepository.notificaciones,
        ajustesRepository.nombreUsuario
    ) { temaOscuro, idioma, tamanoFuente, notificaciones, nombreUsuario ->
        AjustesUiState(
            temaOscuro = temaOscuro,
            idioma = idioma,
            tamanoFuente = tamanoFuente,
            notificaciones = notificaciones,
            nombreUsuario = nombreUsuario
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AjustesUiState()
    )

    fun cambiarTema(oscuro: Boolean) {
        viewModelScope.launch { ajustesRepository.setTemaOscuro(oscuro) }
    }

    fun cambiarIdioma(idioma: String) {
        viewModelScope.launch { ajustesRepository.setIdioma(idioma) }
    }

    fun cambiarTamanoFuente(tamano: Int) {
        viewModelScope.launch { ajustesRepository.setTamanoFuente(tamano) }
    }

    fun cambiarNotificaciones(activas: Boolean) {
        viewModelScope.launch { ajustesRepository.setNotificaciones(activas) }
    }

    fun cambiarNombreUsuario(nombre: String) {
        viewModelScope.launch { ajustesRepository.setNombreUsuario(nombre.trim()) }
    }

    fun restablecer() {
        viewModelScope.launch { ajustesRepository.limpiarPreferencias() }
    }
}
