package com.pmdm.ud4.room.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.pmdm.ud4.room.data.local.AppDatabase
import com.pmdm.ud4.room.data.local.CategoriaDao
import com.pmdm.ud4.room.data.local.EtiquetaDao
import com.pmdm.ud4.room.data.local.NotaDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/*
 * Apartado 3.6, opción A (recomendada): la base de datos la crea Hilt.
 * @Singleton garantiza UNA sola instancia (una sola conexión) para toda la app.
 *
 * (La opción B, con companion object y @Volatile, es la que usan las prácticas 4.1 y 4.3.
 * Hacen lo mismo; aquí Hilt se encarga del "solo una instancia".)
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "app_database"
        )
            .addCallback(datosIniciales)
            // .addMigrations(MIGRATION_1_2)   ← experimento del apartado 3.9 (ver Migraciones.kt)
            .build()
    }

    @Provides
    fun provideNotaDao(database: AppDatabase): NotaDao = database.notaDao()

    @Provides
    fun provideCategoriaDao(database: AppDatabase): CategoriaDao = database.categoriaDao()

    @Provides
    fun provideEtiquetaDao(database: AppDatabase): EtiquetaDao = database.etiquetaDao()

    /*
     * Apartado 3.11. Prepoblar la base de datos con un Callback.
     *
     * onCreate se ejecuta UNA sola vez: cuando se crea el archivo app_database.
     * (Para volver a verlo: Ajustes › Apps › UD4 03 Room › Borrar almacenamiento.)
     *
     * Dentro de onCreate todavía no existe AppDatabase (se está construyendo),
     * así que NO se pueden usar los DAO: se inserta con SQL sobre `db`.
     * Hay que dar valor a todas las columnas NOT NULL, porque los valores por
     * defecto de la data class solo existen en Kotlin.
     * Orden: primero las categorías (padre) y luego las notas (hijo), o la clave foránea falla.
     */
    private val datosIniciales = object : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            val categoria = "INSERT INTO categorias (id, nombre, color) VALUES (?, ?, ?)"
            db.execSQL(categoria, arrayOf<Any>(1, "General", "#607D8B"))
            db.execSQL(categoria, arrayOf<Any>(2, "Clase", "#3F51B5"))
            db.execSQL(categoria, arrayOf<Any>(3, "Personal", "#4CAF50"))

            val nota = "INSERT INTO notas (id, titulo, contenido, categoriaId, fechaCreacion, esFavorita) VALUES (?, ?, ?, ?, ?, ?)"
            val ahora = System.currentTimeMillis()
            db.execSQL(nota, arrayOf<Any>(1, "Bienvenida", "Esta es tu primera nota. La ha creado el Callback onCreate.", 1, ahora - 50_000, 1))
            db.execSQL(nota, arrayOf<Any>(2, "Ejemplo", "Puedes editar o borrar esta nota.", 1, ahora - 40_000, 0))
            db.execSQL(nota, arrayOf<Any>(3, "Repasar Room", "Entity, DAO y Database: los tres componentes.", 2, ahora - 30_000, 0))
            db.execSQL(nota, arrayOf<Any>(4, "Práctica 4.1", "App de notas con CRUD, listado reactivo y búsqueda.", 2, ahora - 20_000, 1))
            db.execSQL(nota, arrayOf<Any>(5, "Comprar pan", "Integral, en la panadería de la esquina.", 3, ahora - 10_000, 0))

            val etiqueta = "INSERT INTO etiquetas (id, nombre) VALUES (?, ?)"
            db.execSQL(etiqueta, arrayOf<Any>(1, "urgente"))
            db.execSQL(etiqueta, arrayOf<Any>(2, "idea"))
            db.execSQL(etiqueta, arrayOf<Any>(3, "examen"))

            val relacion = "INSERT INTO nota_etiqueta (notaId, etiquetaId) VALUES (?, ?)"
            db.execSQL(relacion, arrayOf<Any>(3, 3))
            db.execSQL(relacion, arrayOf<Any>(4, 1))
            db.execSQL(relacion, arrayOf<Any>(4, 3))
            db.execSQL(relacion, arrayOf<Any>(5, 2))
        }
    }
}
