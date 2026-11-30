package com.pmdm.ud4.room.data.repository

import androidx.room.withTransaction
import com.pmdm.ud4.room.data.local.AppDatabase
import com.pmdm.ud4.room.data.local.Categoria
import com.pmdm.ud4.room.data.local.CategoriaConNotas
import com.pmdm.ud4.room.data.local.CategoriaDao
import com.pmdm.ud4.room.data.local.Etiqueta
import com.pmdm.ud4.room.data.local.EtiquetaDao
import com.pmdm.ud4.room.data.local.Nota
import com.pmdm.ud4.room.data.local.NotaCompleta
import com.pmdm.ud4.room.data.local.NotaConEtiquetas
import com.pmdm.ud4.room.data.local.NotaDao
import com.pmdm.ud4.room.data.local.NotaEtiquetaCrossRef
import kotlinx.coroutines.flow.Flow
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

/*
 * Apartados 1.4 y 3.8. El Repository: el ViewModel solo habla con él.
 *
 * Compáralo con el del proyecto 01: allí los datos estaban en memoria; aquí
 * vienen de Room. Las funciones son casi las mismas y la pantalla ni se entera.
 *
 * Como en las prácticas 4.1 y 4.3, un solo Repository encapsula varios DAO.
 * Con @Inject constructor no hace falta un @Provides: Hilt ya sabe crear los DAO.
 */
@Singleton
class NotasRepository @Inject constructor(
    private val database: AppDatabase,
    private val notaDao: NotaDao,
    private val categoriaDao: CategoriaDao,
    private val etiquetaDao: EtiquetaDao
) {
    // ---------- Notas ----------

    fun obtenerNotas(busqueda: String, categoriaId: Long?, soloFavoritas: Boolean): Flow<List<NotaCompleta>> =
        notaDao.obtenerNotasCompletas(busqueda.trim(), categoriaId, soloFavoritas)

    fun numeroNotas(): Flow<Int> = notaDao.observarNumeroNotas()

    suspend fun insertar(nota: Nota): Long = notaDao.insertar(nota)

    /** Al editar guardamos también la fecha de edición (un Date → TypeConverter). */
    suspend fun actualizar(nota: Nota) = notaDao.actualizar(nota.copy(ultimaEdicion = Date()))

    suspend fun cambiarFavorita(nota: Nota) = notaDao.actualizarFavorita(nota.id, !nota.esFavorita)

    suspend fun eliminar(nota: Nota) = notaDao.eliminar(nota)

    /*
     * "Deshacer" tras borrar: hay que volver a insertar la nota CON SU ID y sus
     * etiquetas (el CASCADE borró sus filas de nota_etiqueta).
     * withTransaction (de room-ktx) hace que todo se guarde junto... o nada.
     */
    suspend fun restaurar(notaCompleta: NotaCompleta) {
        database.withTransaction {
            notaDao.insertar(notaCompleta.nota)
            notaCompleta.etiquetas.forEach { etiqueta ->
                etiquetaDao.asignar(NotaEtiquetaCrossRef(notaCompleta.nota.id, etiqueta.id))
            }
        }
    }

    // ---------- Categorías (1:N) ----------

    fun obtenerCategorias(): Flow<List<Categoria>> = categoriaDao.obtenerTodas()

    fun obtenerCategoriasConNotas(): Flow<List<CategoriaConNotas>> = categoriaDao.obtenerCategoriasConNotas()

    suspend fun insertarCategoria(categoria: Categoria): Long = categoriaDao.insertar(categoria)

    suspend fun eliminarCategoria(categoria: Categoria) = categoriaDao.eliminar(categoria)

    // ---------- Etiquetas (N:M) ----------

    fun obtenerEtiquetas(): Flow<List<Etiqueta>> = etiquetaDao.obtenerTodas()

    fun obtenerNotasConEtiquetas(): Flow<List<NotaConEtiquetas>> = etiquetaDao.obtenerNotasConEtiquetas()

    fun obtenerRelaciones(): Flow<List<NotaEtiquetaCrossRef>> = etiquetaDao.obtenerRelaciones()

    suspend fun insertarEtiqueta(nombre: String): Long = etiquetaDao.insertar(Etiqueta(nombre = nombre))

    suspend fun eliminarEtiqueta(etiqueta: Etiqueta) = etiquetaDao.eliminar(etiqueta)

    suspend fun cambiarEtiqueta(notaId: Long, etiquetaId: Long, asignar: Boolean) {
        val relacion = NotaEtiquetaCrossRef(notaId, etiquetaId)
        if (asignar) etiquetaDao.asignar(relacion) else etiquetaDao.quitar(relacion)
    }
}
