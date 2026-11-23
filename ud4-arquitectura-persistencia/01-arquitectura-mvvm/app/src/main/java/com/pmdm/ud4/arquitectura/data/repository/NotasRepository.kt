package com.pmdm.ud4.arquitectura.data.repository

import com.pmdm.ud4.arquitectura.data.local.NotasLocalDataSource
import com.pmdm.ud4.arquitectura.data.model.Nota
import com.pmdm.ud4.arquitectura.data.remote.NotaApi
import com.pmdm.ud4.arquitectura.depuracion.Capa
import com.pmdm.ud4.arquitectura.depuracion.RegistroFlujo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart

/*
 * Apartado 1.4. El Repository: punto ÚNICO de acceso a los datos.
 *
 * CAMBIO respecto a los apuntes: allí NotasRepository es directamente una clase.
 * Aquí la hemos separado en una INTERFAZ (lo que se puede hacer) y una
 * IMPLEMENTACIÓN (cómo se hace). Así, en los tests (src/test) usamos un
 * FakeNotasRepository sin tocar el ViewModel: es la ventaja de "Testabilidad"
 * de la tabla del apartado 1.4. Es la forma que recomienda Google.
 */
interface NotasRepository {
    fun obtenerNotas(): Flow<List<Nota>>
    suspend fun insertar(nota: Nota)
    suspend fun eliminar(nota: Nota)
    suspend fun sincronizarConServidor()
    suspend fun borrarDatosLocales()
}

class NotasRepositoryImpl(
    private val local: NotasLocalDataSource,   // fuente local (en los apuntes: notaDao)
    private val remota: NotaApi,               // fuente remota (en los apuntes: notaApiService)
    private val registro: RegistroFlujo
) : NotasRepository {

    /*
     * La UI SIEMPRE lee de la fuente local (offline-first).
     * Si al empezar a observar no hay nada guardado, primero se descarga del
     * servidor. Si la descarga falla, el Flow termina con una excepción
     * que el ViewModel convierte en NotasUiState.Error.
     */
    override fun obtenerNotas(): Flow<List<Nota>> = local.obtenerTodas()
        .onStart {
            registro.registrar(Capa.REPOSITORY, "↓ obtenerNotas(): ¿hay datos locales?")
            if (local.estaVacia()) {
                registro.registrar(Capa.REPOSITORY, "no hay datos locales → se piden al servidor")
                sincronizarConServidor()
            }
        }

    override suspend fun insertar(nota: Nota) {
        registro.registrar(Capa.REPOSITORY, "↓ insertar(nota)")
        local.insertar(nota)
    }

    override suspend fun eliminar(nota: Nota) {
        registro.registrar(Capa.REPOSITORY, "↓ eliminar(nota)")
        local.eliminar(nota)
    }

    override suspend fun sincronizarConServidor() {
        val notasRemotas = remota.obtenerNotas()
        local.insertarTodas(notasRemotas)
    }

    override suspend fun borrarDatosLocales() {
        registro.registrar(Capa.REPOSITORY, "↓ borrarDatosLocales()")
        local.eliminarTodas()
    }
}
