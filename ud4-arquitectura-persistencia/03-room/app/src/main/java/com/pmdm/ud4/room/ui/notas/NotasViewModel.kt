package com.pmdm.ud4.room.ui.notas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pmdm.ud4.room.data.local.Categoria
import com.pmdm.ud4.room.data.local.Nota
import com.pmdm.ud4.room.data.local.NotaCompleta
import com.pmdm.ud4.room.data.repository.NotasRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/*
 * Apartado 3.8 + Prácticas 4.1 (tarea 4.1.7) y 4.3 (tarea 4.3.8).
 *
 * Los filtros (texto de búsqueda, categoría, solo favoritas) son estado del
 * ViewModel. Cada vez que cambian, flatMapLatest CANCELA la consulta anterior
 * y se suscribe a la nueva: así la lista siempre corresponde al último filtro.
 * (Es la pregunta a) de la tarea 4.1.7.)
 *
 * stateIn(WhileSubscribed(5_000)): convierte el Flow de Room en un StateFlow.
 * La consulta sigue viva 5 s sin observadores (al girar la pantalla no se relanza).
 */
data class FiltroNotas(
    val busqueda: String = "",
    val categoriaId: Long? = null,
    val soloFavoritas: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class NotasViewModel @Inject constructor(
    private val repository: NotasRepository
) : ViewModel() {

    private val _filtro = MutableStateFlow(FiltroNotas())
    val filtro: StateFlow<FiltroNotas> = _filtro.asStateFlow()

    val notas: StateFlow<List<NotaCompleta>> = _filtro
        .flatMapLatest { f -> repository.obtenerNotas(f.busqueda, f.categoriaId, f.soloFavoritas) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val categorias: StateFlow<List<Categoria>> = repository.obtenerCategorias()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val totalNotas: StateFlow<Int> = repository.numeroNotas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    // ---------- Filtros ----------

    fun actualizarBusqueda(texto: String) = _filtro.update { it.copy(busqueda = texto) }

    fun seleccionarCategoria(id: Long?) = _filtro.update { it.copy(categoriaId = id) }

    fun alternarSoloFavoritas() = _filtro.update { it.copy(soloFavoritas = !it.soloFavoritas) }

    // ---------- CRUD ----------

    /** Crear (notaOriginal == null) o editar una nota. */
    fun guardarNota(notaOriginal: Nota?, titulo: String, contenido: String, categoriaId: Long) {
        viewModelScope.launch {
            if (notaOriginal == null) {
                repository.insertar(Nota(titulo = titulo, contenido = contenido, categoriaId = categoriaId))
            } else {
                repository.actualizar(notaOriginal.copy(titulo = titulo, contenido = contenido, categoriaId = categoriaId))
            }
        }
    }

    fun toggleFavorita(nota: Nota) {
        viewModelScope.launch { repository.cambiarFavorita(nota) }
    }

    fun eliminarNota(nota: Nota) {
        viewModelScope.launch { repository.eliminar(nota) }
    }

    fun deshacerEliminar(notaCompleta: NotaCompleta) {
        viewModelScope.launch { repository.restaurar(notaCompleta) }
    }
}
