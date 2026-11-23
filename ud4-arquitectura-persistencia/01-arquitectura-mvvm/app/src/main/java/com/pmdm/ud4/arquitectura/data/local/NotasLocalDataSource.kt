package com.pmdm.ud4.arquitectura.data.local

import com.pmdm.ud4.arquitectura.data.model.Nota
import com.pmdm.ud4.arquitectura.depuracion.Capa
import com.pmdm.ud4.arquitectura.depuracion.RegistroFlujo
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

/*
 * Apartados 1.2 y 1.3. Data Source LOCAL.
 *
 * Hace el papel del NotaDao de los apuntes, con las mismas operaciones
 * (obtenerTodas, insertar, eliminar...), pero guardando en memoria.
 *
 * Igual que un DAO de Room:
 *   - obtenerTodas() devuelve un Flow que VUELVE A EMITIR cada vez que cambian los datos.
 *   - Las escrituras son funciones suspend (simulamos un pequeño retraso de disco).
 *
 * En el proyecto 03 esta clase desaparece y su lugar lo ocupa el NotaDao de Room.
 *
 * ⚠ Al ser memoria, los datos se pierden al cerrar la app. Eso lo resuelven
 *   las lecciones 2 (DataStore) y 3 (Room).
 */
class NotasLocalDataSource(
    private val registro: RegistroFlujo
) {
    // La "tabla": un MutableStateFlow con la lista de notas
    private val tabla = MutableStateFlow<List<Nota>>(emptyList())
    private var siguienteId = 1L

    fun obtenerTodas(): Flow<List<Nota>> = tabla
        .map { notas -> notas.sortedByDescending { it.fechaCreacion } } // ORDER BY fechaCreacion DESC
        .onEach { registro.registrar(Capa.DATA_SOURCE, "↑ el Flow emite ${it.size} notas") }

    fun estaVacia(): Boolean = tabla.value.isEmpty()

    suspend fun insertar(nota: Nota) {
        delay(150) // simula el acceso a disco
        registro.registrar(Capa.DATA_SOURCE, "↓ INSERT \"${nota.titulo}\"")
        // Como @PrimaryKey(autoGenerate = true): el id lo pone la "base de datos"
        tabla.update { it + nota.copy(id = siguienteId++) }
    }

    suspend fun insertarTodas(notas: List<Nota>) {
        delay(150)
        registro.registrar(Capa.DATA_SOURCE, "↓ INSERT de ${notas.size} notas")
        tabla.update { actuales -> actuales + notas.map { it.copy(id = siguienteId++) } }
    }

    suspend fun eliminar(nota: Nota) {
        delay(150)
        registro.registrar(Capa.DATA_SOURCE, "↓ DELETE id=${nota.id}")
        tabla.update { actuales -> actuales.filter { it.id != nota.id } }
    }

    suspend fun eliminarTodas() {
        delay(150)
        registro.registrar(Capa.DATA_SOURCE, "↓ DELETE de todas las notas")
        tabla.value = emptyList()
    }
}
