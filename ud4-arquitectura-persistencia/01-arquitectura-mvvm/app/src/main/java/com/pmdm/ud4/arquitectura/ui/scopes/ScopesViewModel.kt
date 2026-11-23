package com.pmdm.ud4.arquitectura.ui.scopes

import androidx.lifecycle.ViewModel
import com.pmdm.ud4.arquitectura.di.InstanciaNumerada
import com.pmdm.ud4.arquitectura.di.ServicioRetenido
import com.pmdm.ud4.arquitectura.di.ServicioSingleton
import com.pmdm.ud4.arquitectura.di.ServicioSinScope
import com.pmdm.ud4.arquitectura.di.ServicioViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/*
 * Apartado 1.5. Scopes de Hilt.
 *
 * Este ViewModel pide DOS VECES el servicio @ViewModelScoped y DOS VECES el
 * servicio sin scope. Observa en pantalla:
 *   - los dos @ViewModelScoped son el mismo objeto (mismo número),
 *   - los dos sin scope son objetos distintos (números distintos).
 */
@HiltViewModel
class ScopesViewModel @Inject constructor(
    val singleton: ServicioSingleton,
    val retenido: ServicioRetenido,
    val delViewModelA: ServicioViewModel,
    val delViewModelB: ServicioViewModel,
    val sinScopeA: ServicioSinScope,
    val sinScopeB: ServicioSinScope
) : ViewModel() {

    val numero: Int = siguienteNumero()

    fun instancias(): List<Pair<String, InstanciaNumerada>> = listOf(
        "@Singleton" to singleton,
        "@ActivityRetainedScoped" to retenido,
        "@ViewModelScoped (1ª petición)" to delViewModelA,
        "@ViewModelScoped (2ª petición)" to delViewModelB,
        "sin scope (1ª petición)" to sinScopeA,
        "sin scope (2ª petición)" to sinScopeB
    )

    private companion object {
        private var creados = 0
        fun siguienteNumero() = ++creados
    }
}
