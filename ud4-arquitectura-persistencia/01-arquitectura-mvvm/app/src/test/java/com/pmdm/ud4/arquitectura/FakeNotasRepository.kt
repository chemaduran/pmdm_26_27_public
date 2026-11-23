package com.pmdm.ud4.arquitectura

import com.pmdm.ud4.arquitectura.data.model.Nota
import com.pmdm.ud4.arquitectura.data.repository.NotasRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import java.io.IOException

/*
 * Apartados 1.4 y 1.5. El "FakeNotasRepository" de las figuras 01-repository.png
 * y 01-inyeccion-dependencias.png.
 *
 * Implementa la misma interfaz que el repositorio real, pero sin red, sin
 * retrasos y sin Android. Como el ViewModel recibe el repositorio por el
 * constructor, en el test le pasamos ESTE en lugar del real.
 */
class FakeNotasRepository(
    notasIniciales: List<Nota> = emptyList(),
    private val fallar: Boolean = false
) : NotasRepository {

    private val notas = MutableStateFlow(notasIniciales)
    private var siguienteId = (notasIniciales.maxOfOrNull { it.id } ?: 0) + 1

    override fun obtenerNotas(): Flow<List<Nota>> =
        if (fallar) flow { throw IOException("Fallo simulado") } else notas

    override suspend fun insertar(nota: Nota) {
        notas.update { it + nota.copy(id = siguienteId++) }
    }

    override suspend fun eliminar(nota: Nota) {
        notas.update { lista -> lista.filter { it.id != nota.id } }
    }

    override suspend fun sincronizarConServidor() = Unit

    override suspend fun borrarDatosLocales() {
        notas.value = emptyList()
    }
}
