package com.pmdm.ud4.arquitectura.ui.notas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pmdm.ud4.arquitectura.data.remote.NotaApi
import com.pmdm.ud4.arquitectura.data.repository.NotasRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/*
 * HERRAMIENTA DIDÁCTICA: el menú ⋮ "laboratorio" de la pantalla de notas.
 *
 * Permite provocar las situaciones de la figura 01-uistate.png
 * (Loading / Success / Error) sin tener que desconectar el móvil de la red.
 *
 * Fíjate en que este ViewModel recibe la MISMA instancia de NotaApi y de
 * NotasRepository que NotasViewModel: Hilt las provee como @Singleton.
 */
@HiltViewModel
class LaboratorioViewModel @Inject constructor(
    private val api: NotaApi,
    private val repository: NotasRepository
) : ViewModel() {

    val simularFallo: StateFlow<Boolean> = api.simularFallo.asStateFlow()

    fun cambiarSimularFallo(fallar: Boolean) {
        api.simularFallo.value = fallar
    }

    fun vaciarDatosLocales() {
        viewModelScope.launch { repository.borrarDatosLocales() }
    }
}
