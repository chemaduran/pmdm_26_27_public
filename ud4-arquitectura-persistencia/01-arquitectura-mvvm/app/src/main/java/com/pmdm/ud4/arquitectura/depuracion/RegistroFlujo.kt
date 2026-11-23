package com.pmdm.ud4.arquitectura.depuracion

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/*
 * HERRAMIENTA DIDÁCTICA (no forma parte de la arquitectura de una app real).
 *
 * Cada capa apunta aquí lo que hace. La pantalla de notas lo muestra en el
 * panel "Flujo de datos" para que veas el UDF (apartado 1.3) en directo:
 *   ↓ los EVENTOS bajan: Vista → ViewModel → Repository → Data Source
 *   ↑ los DATOS suben:   Data Source → Repository → ViewModel → Vista
 *
 * Fíjate en cómo se crea: no hay ningún @Provides para esta clase.
 * Basta con "@Inject constructor()" para que Hilt sepa construirla, y
 * @Singleton para que todas las capas compartan LA MISMA instancia.
 */
enum class Capa(val etiqueta: String) {
    VISTA("Vista"),
    VIEWMODEL("ViewModel"),
    REPOSITORY("Repository"),
    DATA_SOURCE("Data Source")
}

data class EntradaRegistro(
    val id: Long,
    val instante: Long,
    val capa: Capa,
    val mensaje: String
)

@Singleton
class RegistroFlujo @Inject constructor() {

    private val _entradas = MutableStateFlow<List<EntradaRegistro>>(emptyList())
    val entradas: StateFlow<List<EntradaRegistro>> = _entradas.asStateFlow()

    private var siguienteId = 0L

    fun registrar(capa: Capa, mensaje: String) {
        _entradas.update { lista ->
            // Solo guardamos las 60 últimas entradas
            (lista + EntradaRegistro(siguienteId++, System.currentTimeMillis(), capa, mensaje)).takeLast(60)
        }
    }

    fun limpiar() {
        _entradas.value = emptyList()
    }
}
