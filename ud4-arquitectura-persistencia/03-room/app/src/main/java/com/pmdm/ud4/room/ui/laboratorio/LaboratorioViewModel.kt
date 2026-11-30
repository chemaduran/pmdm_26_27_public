package com.pmdm.ud4.room.ui.laboratorio

import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pmdm.ud4.room.data.local.AppDatabase
import com.pmdm.ud4.room.data.local.Categoria
import com.pmdm.ud4.room.data.local.CategoriaDao
import com.pmdm.ud4.room.data.local.Nota
import com.pmdm.ud4.room.data.local.NotaDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/*
 * HERRAMIENTA DIDÁCTICA: pestaña "Laboratorio".
 *
 * Ejecuta, una a una, las consultas del DAO de los apuntes (3.5) y las
 * estrategias de conflicto (figura 03-onconflict.png), y muestra el SQL y el resultado.
 *
 * ⚠ Por ser un laboratorio, este ViewModel usa los DAO directamente. En el resto
 *   de la app (y en tus prácticas) el ViewModel solo habla con el Repository.
 */
data class ResultadoLab(val titulo: String, val sql: String, val resultado: String, val esError: Boolean = false)

enum class Estrategia { ABORT, IGNORE, REPLACE }

@HiltViewModel
class LaboratorioViewModel @Inject constructor(
    private val database: AppDatabase,
    private val notaDao: NotaDao,
    private val categoriaDao: CategoriaDao
) : ViewModel() {

    private val _resultado = MutableStateFlow<ResultadoLab?>(null)
    val resultado: StateFlow<ResultadoLab?> = _resultado.asStateFlow()

    private fun ejecutar(titulo: String, sql: String, bloque: suspend () -> String) {
        viewModelScope.launch {
            _resultado.value = try {
                ResultadoLab(titulo, sql, bloque())
            } catch (e: Exception) {
                ResultadoLab(titulo, sql, "${e::class.simpleName}: ${e.message}", esError = true)
            }
        }
    }

    private fun List<Nota>.describir() =
        if (isEmpty()) "(ninguna fila)" else joinToString("\n") { "id=${it.id}  ${it.titulo}${if (it.esFavorita) "  ★" else ""}" }

    // ---------- Consultas del DAO ----------

    fun contarNotas() = ejecutar("contarNotas()", "SELECT COUNT(*) FROM notas") {
        "${notaDao.contarNotas()} notas"
    }

    fun obtenerPorId() = ejecutar("obtenerPorId(1)", "SELECT * FROM notas WHERE id = :id") {
        notaDao.obtenerPorId(1)?.let { "id=${it.id}  ${it.titulo}\n${it.contenido}" }
            ?: "null → no existe ninguna nota con id 1 (por eso devuelve Nota?)"
    }

    // Con .first() tomamos solo la primera emisión del Flow
    fun obtenerRecientes() = ejecutar("obtenerRecientes(3)", "SELECT * FROM notas ORDER BY fechaCreacion DESC LIMIT :limite") {
        notaDao.obtenerRecientes(3).first().describir()
    }

    fun obtenerOrdenadasPorTitulo() = ejecutar("obtenerOrdenadasPorTitulo()", "SELECT * FROM notas ORDER BY titulo ASC") {
        notaDao.obtenerOrdenadasPorTitulo().first().describir()
    }

    fun obtenerFavoritas() = ejecutar("obtenerFavoritas()", "SELECT * FROM notas WHERE esFavorita = 1 ORDER BY fechaCreacion DESC") {
        notaDao.obtenerFavoritas().first().describir()
    }

    fun obtenerFiltradas() = ejecutar(
        "obtenerFiltradas(soloFavoritas = false, desdeFecha = hace 1 hora)",
        "SELECT * FROM notas WHERE esFavorita = :soloFavoritas AND fechaCreacion > :desdeFecha ORDER BY fechaCreacion DESC"
    ) {
        notaDao.obtenerFiltradas(false, System.currentTimeMillis() - 3_600_000).first().describir()
    }

    // ---------- OnConflictStrategy ----------

    /*
     * Insertamos una nota con el MISMO id que la nota más reciente.
     *   ABORT   → SQLiteConstraintException (UNIQUE constraint failed)
     *   IGNORE  → no hace nada y devuelve -1
     *   REPLACE → BORRA la fila antigua e inserta la nueva. ¡Ojo! Al borrarla, el
     *             CASCADE de nota_etiqueta le quita también sus etiquetas.
     */
    fun probarConflicto(estrategia: Estrategia) {
        val anotacion = if (estrategia == Estrategia.ABORT) "@Insert" else "@Insert(onConflict = OnConflictStrategy.$estrategia)"
        ejecutar("Conflicto: $estrategia", "$anotacion\nINSERT INTO notas (id, ...) VALUES (<id que ya existe>, ...)") {
            val existente = notaDao.obtenerTodas().first().firstOrNull()
                ?: return@ejecutar "No hay notas: crea alguna primero."
            val copia = existente.copy(titulo = "${existente.titulo} (copia $estrategia)")
            when (estrategia) {
                Estrategia.ABORT -> try {
                    notaDao.insertar(copia)
                    "Insertada (no debería pasar)"
                } catch (e: SQLiteConstraintException) {
                    throw IllegalStateException("ABORT: ya existe una nota con id=${existente.id}. ${e.message}")
                }
                Estrategia.IGNORE -> {
                    val id = notaDao.insertarIgnorando(copia)
                    "IGNORE devolvió $id. La nota id=${existente.id} sigue como estaba: \"${existente.titulo}\""
                }
                Estrategia.REPLACE -> {
                    notaDao.insertarReemplazando(copia)
                    "REPLACE: la nota id=${existente.id} ahora se llama \"${copia.titulo}\".\n" +
                        "Mira la pestaña Etiquetas: ha perdido sus etiquetas (borrado + inserción → CASCADE)."
                }
            }
        }
    }

    // ---------- Operaciones masivas ----------

    fun insertar50() = ejecutar("insertarTodas(50 notas)", "@Insert(onConflict = REPLACE) suspend fun insertarTodas(notas: List<Nota>)") {
        val categoriaId = categoriaDao.obtenerTodas().first().firstOrNull()?.id
            ?: categoriaDao.insertar(Categoria(nombre = "General"))
        val ahora = System.currentTimeMillis()
        notaDao.insertarTodas(List(50) { i ->
            Nota(titulo = "Nota de prueba ${i + 1}", contenido = "Generada en el laboratorio", categoriaId = categoriaId, fechaCreacion = ahora - i)
        })
        "50 notas insertadas en una sola operación. Ahora hay ${notaDao.contarNotas()}."
    }

    fun eliminarTodas() = ejecutar("eliminarTodas()", "DELETE FROM notas") {
        notaDao.eliminarTodas()
        "Tabla notas vacía. (Las categorías y etiquetas siguen ahí.)"
    }

    fun informacion() = ejecutar("Información de la base de datos", "PRAGMA user_version") {
        withContext(Dispatchers.IO) {
            val db = database.openHelper.readableDatabase
            "Archivo: ${db.path}\nVersión del esquema: ${db.version}\nNotas: ${notaDao.contarNotas()}"
        }
    }
}
