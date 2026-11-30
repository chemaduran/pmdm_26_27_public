package com.pmdm.ud4.room.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/* Apartado 3.7: DAO de la relación N:M (etiquetas y tabla intermedia). */
@Dao
interface EtiquetaDao {

    @Query("SELECT * FROM etiquetas ORDER BY nombre ASC")
    fun obtenerTodas(): Flow<List<Etiqueta>>

    @Insert
    suspend fun insertar(etiqueta: Etiqueta): Long

    @Delete
    suspend fun eliminar(etiqueta: Etiqueta)

    // --- Tabla intermedia: poner / quitar una etiqueta a una nota ---

    @Insert(onConflict = OnConflictStrategy.IGNORE)   // si el par ya existe, no pasa nada
    suspend fun asignar(relacion: NotaEtiquetaCrossRef)

    @Delete
    suspend fun quitar(relacion: NotaEtiquetaCrossRef)

    /** Las filas "en crudo" de nota_etiqueta (para verlas en pantalla). */
    @Query("SELECT * FROM nota_etiqueta ORDER BY notaId, etiquetaId")
    fun obtenerRelaciones(): Flow<List<NotaEtiquetaCrossRef>>

    @Transaction
    @Query("SELECT * FROM notas ORDER BY fechaCreacion DESC")
    fun obtenerNotasConEtiquetas(): Flow<List<NotaConEtiquetas>>
}
