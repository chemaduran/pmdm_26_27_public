package com.pmdm.ud4.room.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/*
 * Apartado 3.9. Migraciones.
 *
 * La app se distribuye con la versión 1 de la base de datos. Esta migración
 * (la de los apuntes) está PREPARADA pero NO REGISTRADA: el experimento del
 * README te pide hacer la migración 1 → 2 paso a paso, con datos reales en el
 * móvil, para comprobar que no se pierden:
 *
 *   1. Ejecuta la app con la versión 1 y crea alguna nota.
 *   2. En Nota (Entidades.kt) añade:      val prioridad: Int = 0
 *   3. En AppDatabase cambia:             version = 2
 *   4. En DatabaseModule añade:           .addMigrations(MIGRATION_1_2)
 *   5. Ejecuta de nuevo: tus notas siguen ahí y tienen la columna prioridad = 0.
 *
 * ¿Qué pasa si haces los pasos 2 y 3 pero NO el 4? La app se cierra al abrir la base de
 * datos con "A migration from 1 to 2 was required but not found". Míralo en Logcat.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE notas ADD COLUMN prioridad INTEGER NOT NULL DEFAULT 0")
    }
}
