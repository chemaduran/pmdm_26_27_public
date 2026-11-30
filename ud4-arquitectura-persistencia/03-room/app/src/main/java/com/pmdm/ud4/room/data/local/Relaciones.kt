package com.pmdm.ud4.room.data.local

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

/*
 * Apartado 3.7. Clases de RELACIÓN: no son tablas (no llevan @Entity).
 * Room las rellena haciendo varias consultas; por eso los métodos del DAO que
 * las devuelven llevan @Transaction (para que todas las consultas vean los mismos datos).
 */

/** 1:N. Una categoría con TODAS sus notas (la de los apuntes). */
data class CategoriaConNotas(
    @Embedded val categoria: Categoria,
    @Relation(
        parentColumn = "id",          // categorias.id
        entityColumn = "categoriaId"  // notas.categoriaId
    )
    val notas: List<Nota>
)

/** N:M. Una nota con sus etiquetas, pasando por la tabla intermedia (la de los apuntes). */
data class NotaConEtiquetas(
    @Embedded val nota: Nota,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            NotaEtiquetaCrossRef::class,
            parentColumn = "notaId",
            entityColumn = "etiquetaId"
        )
    )
    val etiquetas: List<Etiqueta>
)

/*
 * Las dos relaciones a la vez: es lo que necesita la lista de notas para pintar
 * el color de la categoría y las etiquetas de cada nota.
 *
 * La relación "nota → su categoría" es la inversa de CategoriaConNotas (es la
 * TareaConCategoria de la práctica 4.3). Devuelve UNA categoría, no una lista.
 * Room la declara nullable por si la fila no existe.
 */
data class NotaCompleta(
    @Embedded val nota: Nota,
    @Relation(parentColumn = "categoriaId", entityColumn = "id")
    val categoria: Categoria?,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(NotaEtiquetaCrossRef::class, parentColumn = "notaId", entityColumn = "etiquetaId")
    )
    val etiquetas: List<Etiqueta>
)
