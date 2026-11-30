package com.pmdm.ud4.room.ui.relaciones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pmdm.ud4.room.data.local.Categoria
import com.pmdm.ud4.room.data.local.CategoriaConNotas
import com.pmdm.ud4.room.data.local.Etiqueta
import com.pmdm.ud4.room.data.local.NotaConEtiquetas
import com.pmdm.ud4.room.data.local.NotaEtiquetaCrossRef
import com.pmdm.ud4.room.data.repository.NotasRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/* Apartado 3.7, relación 1:N: categorías con sus notas. */
@HiltViewModel
class CategoriasViewModel @Inject constructor(
    private val repository: NotasRepository
) : ViewModel() {

    val categorias: StateFlow<List<CategoriaConNotas>> = repository.obtenerCategoriasConNotas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun crear(nombre: String, color: String) {
        viewModelScope.launch { repository.insertarCategoria(Categoria(nombre = nombre, color = color)) }
    }

    fun eliminar(categoria: Categoria) {
        viewModelScope.launch { repository.eliminarCategoria(categoria) }
    }
}

/* Apartado 3.7, relación N:M: notas, etiquetas y la tabla intermedia. */
@HiltViewModel
class EtiquetasViewModel @Inject constructor(
    private val repository: NotasRepository
) : ViewModel() {

    val etiquetas: StateFlow<List<Etiqueta>> = repository.obtenerEtiquetas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val notas: StateFlow<List<NotaConEtiquetas>> = repository.obtenerNotasConEtiquetas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val relaciones: StateFlow<List<NotaEtiquetaCrossRef>> = repository.obtenerRelaciones()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun crearEtiqueta(nombre: String) {
        viewModelScope.launch { repository.insertarEtiqueta(nombre.trim().lowercase()) }
    }

    fun eliminarEtiqueta(etiqueta: Etiqueta) {
        viewModelScope.launch { repository.eliminarEtiqueta(etiqueta) }
    }

    fun cambiarEtiqueta(notaId: Long, etiquetaId: Long, asignar: Boolean) {
        viewModelScope.launch { repository.cambiarEtiqueta(notaId, etiquetaId, asignar) }
    }
}
