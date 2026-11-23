package com.pmdm.ud4.arquitectura.di

import dagger.hilt.android.scopes.ActivityRetainedScoped
import dagger.hilt.android.scopes.ActivityScoped
import dagger.hilt.android.scopes.ViewModelScoped
import javax.inject.Inject
import javax.inject.Singleton

/*
 * Apartado 1.5. Scopes de Hilt (tabla y figura 01-hilt-scopes.png).
 *
 * Cada clase numera sus instancias: la primera que se crea es la nº 1, la
 * siguiente la nº 2... Así, en la pestaña "Scopes", ves CUÁNDO Hilt crea un
 * objeto nuevo y cuándo reutiliza el que ya tenía.
 *
 * Ninguna necesita @Provides: con "@Inject constructor()" Hilt sabe crearlas.
 * La anotación de scope decide CUÁNTO VIVE cada instancia.
 */
abstract class InstanciaNumerada(val nombre: String) {
    val numero: Int = siguienteNumero(nombre)

    private companion object {
        private val contadores = mutableMapOf<String, Int>()

        @Synchronized
        fun siguienteNumero(nombre: String): Int {
            val n = (contadores[nombre] ?: 0) + 1
            contadores[nombre] = n
            return n
        }
    }
}

/** Una instancia para toda la app (hasta que se cierra el proceso). */
@Singleton
class ServicioSingleton @Inject constructor() : InstanciaNumerada("ServicioSingleton")

/** Sobrevive a la rotación: vive lo mismo que los ViewModel de la Activity. */
@ActivityRetainedScoped
class ServicioRetenido @Inject constructor() : InstanciaNumerada("ServicioRetenido")

/** Una instancia por ViewModel: todos los que la pidan DENTRO del mismo ViewModel comparten la misma. */
@ViewModelScoped
class ServicioViewModel @Inject constructor() : InstanciaNumerada("ServicioViewModel")

/** Una instancia por Activity: al girar la pantalla la Activity se recrea… y esto también. */
@ActivityScoped
class ServicioActividad @Inject constructor() : InstanciaNumerada("ServicioActividad")

/** Sin scope: Hilt crea un objeto NUEVO cada vez que alguien lo pide. */
class ServicioSinScope @Inject constructor() : InstanciaNumerada("ServicioSinScope")
