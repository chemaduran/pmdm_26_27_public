package com.pmdm.ud4.arquitectura.ui.notas

import com.pmdm.ud4.arquitectura.data.model.Nota

/*
 * Apartado 1.3. Definición del estado de la UI.
 * El código es el de los apuntes, sin cambios.
 *
 * Al ser una sealed interface, el `when` de la pantalla está OBLIGADO a tratar
 * los tres casos: no se te puede olvidar el indicador de carga ni el error.
 * (Compruébalo: añade aquí "data object Vacio : NotasUiState" y compila.)
 */
sealed interface NotasUiState {
    data object Loading : NotasUiState
    data class Success(val notas: List<Nota>) : NotasUiState
    data class Error(val mensaje: String) : NotasUiState
}
