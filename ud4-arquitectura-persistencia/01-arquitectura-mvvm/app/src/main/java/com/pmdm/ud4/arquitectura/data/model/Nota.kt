package com.pmdm.ud4.arquitectura.data.model

/*
 * Apartado 1.2. Model: las ENTIDADES son clases que representan los datos.
 *
 * En los apuntes (1.7) la Nota lleva @Entity porque se guarda con Room.
 * Room se estudia en la lección 3, así que aquí es una data class normal y
 * los datos se guardan en memoria (NotasLocalDataSource). Lo importante de
 * este proyecto es la ARQUITECTURA: en el proyecto 03 se cambia la fuente
 * de datos por Room y ni la pantalla ni el ViewModel cambian su forma de trabajar.
 */
data class Nota(
    val id: Long = 0,
    val titulo: String,
    val contenido: String,
    val fechaCreacion: Long = System.currentTimeMillis()
)
