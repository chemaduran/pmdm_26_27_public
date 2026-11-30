package com.pmdm.ud4.room.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/*
 * Apartado 3.6. La base de datos: clase ABSTRACTA que extiende RoomDatabase.
 *
 *  - entities: TODAS las tablas.
 *  - version: súbela cada vez que cambies el esquema (y añade una migración, 3.9).
 *  - exportSchema = true: genera app/schemas/com.pmdm.ud4.room.data.local.AppDatabase/1.json
 *  - @TypeConverters: los conversores de tipos (3.10).
 *
 * La instancia única (singleton) la crea Hilt en di/DatabaseModule.kt (opción A de los apuntes).
 */
@Database(
    entities = [Nota::class, Categoria::class, Etiqueta::class, NotaEtiquetaCrossRef::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun notaDao(): NotaDao
    abstract fun categoriaDao(): CategoriaDao
    abstract fun etiquetaDao(): EtiquetaDao
}
