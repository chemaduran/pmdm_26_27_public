package com.pmdm.ud4.arquitectura.ui.notas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pmdm.ud4.arquitectura.data.model.Nota
import com.pmdm.ud4.arquitectura.data.repository.NotasRepository
import com.pmdm.ud4.arquitectura.depuracion.Capa
import com.pmdm.ud4.arquitectura.depuracion.EntradaRegistro
import com.pmdm.ud4.arquitectura.depuracion.RegistroFlujo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

/*
 * Apartados 1.2, 1.5 y 1.7. El ViewModel.
 *
 * Es el NotasViewModel de los apuntes (1.2) con las funciones de 1.7:
 *   - Recibe el Repository POR EL CONSTRUCTOR (no lo crea él): inyección de dependencias.
 *   - @HiltViewModel + @Inject constructor: Hilt sabe crearlo; la pantalla lo
 *     obtiene con hiltViewModel().
 *   - Expone un StateFlow<NotasUiState> de solo lectura.
 *   - NO importa nada de Compose ni tiene referencias a la pantalla.
 *
 * Cambios respecto a los apuntes:
 *   - cargarNotas() es pública para poder usarla en el botón "Reintentar".
 *   - Recibe también RegistroFlujo para dibujar el panel del flujo de datos
 *     (herramienta didáctica: en una app real no estaría).
 */
@HiltViewModel
class NotasViewModel @Inject constructor(
    private val repository: NotasRepository,
    private val registroFlujo: RegistroFlujo
) : ViewModel() {

    private val _uiState = MutableStateFlow<NotasUiState>(NotasUiState.Loading)
    val uiState: StateFlow<NotasUiState> = _uiState.asStateFlow()

    /** Entradas del panel "Flujo de datos" (solo para la demostración). */
    val registro: StateFlow<List<EntradaRegistro>> = registroFlujo.entradas

    private var trabajoCarga: Job? = null

    init {
        cargarNotas()
    }

    fun cargarNotas() {
        trabajoCarga?.cancel() // si ya estábamos observando, empezamos de cero
        _uiState.value = NotasUiState.Loading
        registroFlujo.registrar(Capa.VIEWMODEL, "uiState = Loading")
        trabajoCarga = viewModelScope.launch {
            repository.obtenerNotas()
                .catch { e ->
                    _uiState.value = NotasUiState.Error(e.message ?: "Error")
                    registroFlujo.registrar(Capa.VIEWMODEL, "↑ uiState = Error")
                }
                .collect { notas ->
                    _uiState.value = NotasUiState.Success(notas)
                    registroFlujo.registrar(Capa.VIEWMODEL, "↑ uiState = Success(${notas.size} notas)")
                }
        }
    }

    fun agregarNota(titulo: String, contenido: String) {
        registroFlujo.registrar(Capa.VIEWMODEL, "↓ agregarNota(\"$titulo\")")
        viewModelScope.launch {
            repository.insertar(Nota(titulo = titulo, contenido = contenido))
        }
    }

    fun eliminarNota(nota: Nota) {
        registroFlujo.registrar(Capa.VIEWMODEL, "↓ eliminarNota(id=${nota.id})")
        viewModelScope.launch {
            repository.eliminar(nota)
        }
    }

    // --- Solo para el panel didáctico ---

    fun registrarEnVista(mensaje: String) = registroFlujo.registrar(Capa.VISTA, mensaje)

    fun limpiarRegistro() = registroFlujo.limpiar()
}
