package com.pmdm.ud4.room.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

/*
 * Apartados 3.4 y 3.7. ENTIDADES: cada data class con @Entity es una TABLA,
 * cada propiedad una COLUMNA y cada objeto una FILA.
 *
 * Esquema de la base de datos (mira también el JSON en app/schemas/):
 *
 *   categorias 1 ──────< N notas N >────── nota_etiqueta ──────< N etiquetas
 *                (categoriaId, CASCADE)    (notaId, etiquetaId)
 */

/** Apartado 3.7: el lado "1" de la relación 1:N. */
@Entity(tableName = "categorias")
data class Categoria(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombre: String,
    val color: String = "#FF5722"
)

/*
 * La Nota de los apuntes (3.4) con la clave foránea de 3.7:
 *
 *  - foreignKeys: categoriaId debe ser el id de una categoría que exista.
 *    onDelete = CASCADE → si se borra la categoría, se borran sus notas.
 *    (La práctica 4.3 usa SET_NULL con un categoriaId nullable: compáralo.)
 *  - indices: un índice en la columna de la clave foránea acelera las consultas
 *    "notas de la categoría X" (y Room avisa al compilar si falta).
 *  - ultimaEdicion es un Date: SQLite no sabe guardar fechas, así que hace falta
 *    el TypeConverter de Converters.kt (3.10). Es nullable: una nota nueva no se ha editado.
 *  - @ColumnInfo(defaultValue = "0"): valor por defecto EN LA TABLA (3.4). El "= false"
 *    de Kotlin solo existe en Kotlin; el defaultValue lo ve también SQLite.
 */
@Entity(
    tableName = "notas",
    foreignKeys = [
        ForeignKey(
            entity = Categoria::class,
            parentColumns = ["id"],
            childColumns = ["categoriaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("categoriaId")]
)
data class Nota(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val titulo: String,
    val contenido: String,
    val categoriaId: Long,
    val fechaCreacion: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "0")
    val esFavorita: Boolean = false,
    val ultimaEdicion: Date? = null
)

/** Apartado 3.7: relación N:M. Una nota tiene muchas etiquetas y una etiqueta está en muchas notas. */
@Entity(tableName = "etiquetas")
data class Etiqueta(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombre: String
)

/*
 * Tabla intermedia (junction / cross-reference): cada fila es un par (nota, etiqueta).
 * La clave primaria es la PAREJA: no se puede poner dos veces la misma etiqueta a la misma nota.
 *
 * CAMBIO respecto a los apuntes: añadimos un índice en etiquetaId. notaId ya está
 * indexado por ser la primera columna de la clave primaria; sin este índice Room
 * muestra un aviso al compilar.
 */
@Entity(
    tableName = "nota_etiqueta",
    primaryKeys = ["notaId", "etiquetaId"],
    foreignKeys = [
        ForeignKey(entity = Nota::class, parentColumns = ["id"], childColumns = ["notaId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Etiqueta::class, parentColumns = ["id"], childColumns = ["etiquetaId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("etiquetaId")]
)
data class NotaEtiquetaCrossRef(
    val notaId: Long,
    val etiquetaId: Long
)
