package com.pmdm.ud4.arquitectura.di

import com.pmdm.ud4.arquitectura.data.local.NotasLocalDataSource
import com.pmdm.ud4.arquitectura.data.remote.NotaApi
import com.pmdm.ud4.arquitectura.data.repository.NotasRepository
import com.pmdm.ud4.arquitectura.data.repository.NotasRepositoryImpl
import com.pmdm.ud4.arquitectura.depuracion.RegistroFlujo
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/*
 * Apartado 1.5. Módulo de Hilt: le explica a Hilt CÓMO se crean las dependencias.
 *
 * Es el AppModule de los apuntes. La diferencia es que allí se provee la base de
 * datos de Room y el DAO; aquí se provee la fuente de datos en memoria
 * (NotasLocalDataSource), que hace el mismo papel. En el proyecto 03 verás el
 * DatabaseModule con Room.
 *
 * Grafo resultante (compáralo con la figura 01-hilt-grafo.png):
 *
 *   RegistroFlujo ─┬─► NotasLocalDataSource ─┐
 *                  ├─► NotaApi ──────────────┼─► NotasRepository ─► NotasViewModel ─► NotasScreen
 *                  └─────────────────────────┘                     (@HiltViewModel)   (hiltViewModel())
 *
 * @InstallIn(SingletonComponent::class): lo que se provee aquí vive en el
 * contenedor de la aplicación. Con @Singleton hay UNA sola instancia para toda la app.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideNotasLocalDataSource(registro: RegistroFlujo): NotasLocalDataSource {
        return NotasLocalDataSource(registro)
    }

    @Provides
    @Singleton
    fun provideNotaApi(registro: RegistroFlujo): NotaApi {
        return NotaApi(registro)
    }

    /*
     * El tipo de retorno es la INTERFAZ NotasRepository: quien la pida recibe
     * la implementación real. En los tests se usa un FakeNotasRepository.
     */
    @Provides
    @Singleton
    fun provideNotasRepository(
        local: NotasLocalDataSource,
        remota: NotaApi,
        registro: RegistroFlujo
    ): NotasRepository {
        return NotasRepositoryImpl(local, remota, registro)
    }
}
