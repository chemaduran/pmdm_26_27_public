package com.pmdm.ud4.room.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/*
 * Apartado 3.5. El DAO: las OPERACIONES sobre la tabla notas.
 * Room genera la implementación (NotaDao_Impl) al compilar. Si escribes mal el
 * nombre de una tabla o columna en un @Query, el proyecto NO COMPILA. ¡Pruébalo!
 *
 * Regla de los apuntes:
 *   - Flow<...>     → lecturas que se OBSERVAN: Room vuelve a lanzar la consulta cuando cambia la tabla.
 *   - suspend fun   → operaciones puntuales (escrituras o lecturas de una sola vez).
 */
@Dao
interface NotaDao {

    // ── CONSULTAS (3.5, "Operaciones básicas") ─────────────

    @Query("SELECT * FROM notas ORDER BY fechaCreacion DESC")
    fun obtenerTodas(): Flow<List<Nota>>

    @Query("SELECT * FROM notas WHERE id = :id")
    suspend fun obtenerPorId(id: Long): Nota?

    @Query("SELECT * FROM notas WHERE esFavorita = 1 ORDER BY fechaCreacion DESC")
    fun obtenerFavoritas(): Flow<List<Nota>>

    @Query("SELECT COUNT(*) FROM notas")
    suspend fun contarNotas(): Int

    /** Como contarNotas, pero observable: el contador de la barra superior se actualiza solo. */
    @Query("SELECT COUNT(*) FROM notas")
    fun observarNumeroNotas(): Flow<Int>

    // ── INSERCIONES ────────────────────────────────────────

    @Insert   // OnConflictStrategy.ABORT por defecto: si el id ya existe, lanza una excepción
    suspend fun insertar(nota: Nota): Long   // Devuelve el id generado

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(notas: List<Nota>)

    // Las dos siguientes no están en los apuntes: sirven para probar las
    // estrategias de conflicto en la pestaña "Laboratorio" (figura 03-onconflict.png).

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarIgnorando(nota: Nota): Long   // Devuelve -1 si se ignoró

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarReemplazando(nota: Nota): Long

    // ── ACTUALIZACIONES ────────────────────────────────────

    @Update   // busca la fila por la clave primaria (id) y cambia TODAS las columnas
    suspend fun actualizar(nota: Nota)

    @Query("UPDATE notas SET esFavorita = :favorita WHERE id = :id")
    suspend fun actualizarFavorita(id: Long, favorita: Boolean)   // actualización parcial

    // ── BORRADOS ───────────────────────────────────────────

    @Delete
    suspend fun eliminar(nota: Nota)

    @Query("DELETE FROM notas WHERE id = :id")
    suspend fun eliminarPorId(id: Long)

    @Query("DELETE FROM notas")
    suspend fun eliminarTodas()

    // ── CONSULTAS AVANZADAS (3.5) ─────────────────────────

    // Búsqueda por texto: || concatena en SQL → '%texto%'
    @Query("SELECT * FROM notas WHERE titulo LIKE '%' || :busqueda || '%' OR contenido LIKE '%' || :busqueda || '%'")
    fun buscar(busqueda: String): Flow<List<Nota>>

    @Query("SELECT * FROM notas ORDER BY titulo ASC")
    fun obtenerOrdenadasPorTitulo(): Flow<List<Nota>>

    @Query("SELECT * FROM notas ORDER BY fechaCreacion DESC LIMIT :limite")
    fun obtenerRecientes(limite: Int): Flow<List<Nota>>

    @Query("""
        SELECT * FROM notas
        WHERE esFavorita = :soloFavoritas
        AND fechaCreacion > :desdeFecha
        ORDER BY fechaCreacion DESC
    """)
    fun obtenerFiltradas(soloFavoritas: Boolean, desdeFecha: Long): Flow<List<Nota>>

    /*
     * La consulta de la pantalla principal: búsqueda (práctica 4.1) + filtro por
     * categoría (práctica 4.3) + solo favoritas, en UNA consulta.
     *
     * Truco SQL para filtros opcionales: si :categoriaId es NULL, la condición
     * "(:categoriaId IS NULL OR ...)" es cierta para todas las filas.
     * Con :busqueda = '' el LIKE '%%' también deja pasar todas.
     *
     * Devuelve NotaCompleta (con @Relation) → necesita @Transaction.
     */
    @Transaction
    @Query("""
        SELECT * FROM notas
        WHERE (:categoriaId IS NULL OR categoriaId = :categoriaId)
        AND (:soloFavoritas = 0 OR esFavorita = 1)
        AND (titulo LIKE '%' || :busqueda || '%' OR contenido LIKE '%' || :busqueda || '%')
        ORDER BY fechaCreacion DESC
    """)
    fun obtenerNotasCompletas(busqueda: String, categoriaId: Long?, soloFavoritas: Boolean): Flow<List<NotaCompleta>>
}
