package com.pmdm.ud4.room.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/* Apartado 3.7: DAO de la relación 1:N (es el CategoriaDao de la práctica 4.3). */
@Dao
interface CategoriaDao {

    @Query("SELECT * FROM categorias ORDER BY nombre ASC")
    fun obtenerTodas(): Flow<List<Categoria>>

    // ⚠ Las consultas con @Relation deben llevar @Transaction
    @Transaction
    @Query("SELECT * FROM categorias ORDER BY nombre ASC")
    fun obtenerCategoriasConNotas(): Flow<List<CategoriaConNotas>>

    @Transaction
    @Query("SELECT * FROM categorias WHERE id = :id")
    suspend fun obtenerCategoriaConNotas(id: Long): CategoriaConNotas?

    @Insert
    suspend fun insertar(categoria: Categoria): Long

    /** Al borrar una categoría, la clave foránea con CASCADE borra también sus notas. */
    @Delete
    suspend fun eliminar(categoria: Categoria)
}
