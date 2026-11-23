package com.pmdm.ud4.arquitectura.data.remote

import com.pmdm.ud4.arquitectura.data.model.Nota
import com.pmdm.ud4.arquitectura.depuracion.Capa
import com.pmdm.ud4.arquitectura.depuracion.RegistroFlujo
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.IOException

/*
 * Apartado 1.4. Data Source REMOTO (el "notaApiService" de los apuntes).
 *
 * En una app real sería una interfaz de Retrofit o Ktor (UD5). Aquí simulamos
 * un servidor: tarda 1,5 segundos en responder y, si activas
 * "Simular fallo del servidor" en el menú ⋮, lanza una IOException.
 */
class NotaApi(
    private val registro: RegistroFlujo
) {
    /** Interruptor del laboratorio: si vale true, el "servidor" falla. */
    val simularFallo = MutableStateFlow(false)

    suspend fun obtenerNotas(): List<Nota> {
        registro.registrar(Capa.DATA_SOURCE, "↓ GET /notas (esperando al servidor…)")
        delay(1_500)
        if (simularFallo.value) {
            registro.registrar(Capa.DATA_SOURCE, "✗ el servidor no responde")
            throw IOException("No se ha podido conectar con el servidor")
        }
        val ahora = System.currentTimeMillis()
        registro.registrar(Capa.DATA_SOURCE, "↑ el servidor devuelve 4 notas")
        return listOf(
            Nota(titulo = "Bienvenida", contenido = "Estas notas vienen del servidor (simulado).", fechaCreacion = ahora - 4_000),
            Nota(titulo = "MVVM", contenido = "View, ViewModel y Model: cada uno con una responsabilidad.", fechaCreacion = ahora - 3_000),
            Nota(titulo = "Repository", contenido = "El ViewModel no sabe si los datos vienen de la red o de la base de datos.", fechaCreacion = ahora - 2_000),
            Nota(titulo = "Hilt", contenido = "Nadie crea sus dependencias: las recibe por el constructor.", fechaCreacion = ahora - 1_000)
        )
    }
}
