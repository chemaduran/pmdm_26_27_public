package com.pmdm.ud4.room.data.local

import androidx.room.TypeConverter
import java.util.Date

/*
 * Apartado 3.10. TypeConverters: SQLite solo guarda INTEGER, TEXT, REAL y BLOB.
 * Para guardar un Date, Room lo convierte a Long al escribir y de Long a Date al leer.
 * Se registra con @TypeConverters(Converters::class) en AppDatabase.
 *
 * Lo usa la columna Nota.ultimaEdicion. Ábrela en el Database Inspector: verás un número
 * (milisegundos desde 1970), no una fecha.
 */
class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}
