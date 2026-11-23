package com.pmdm.ud4.arquitectura

import com.pmdm.ud4.arquitectura.data.model.Nota
import com.pmdm.ud4.arquitectura.depuracion.RegistroFlujo
import com.pmdm.ud4.arquitectura.ui.notas.NotasUiState
import com.pmdm.ud4.arquitectura.ui.notas.NotasViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/*
 * Test unitario del ViewModel (se ejecuta en el ordenador, sin móvil ni emulador).
 *
 * Es posible gracias a la arquitectura:
 *   - el ViewModel no conoce la pantalla → no hace falta dibujar nada,
 *   - recibe el repositorio por el constructor → le pasamos un FakeNotasRepository.
 *
 * Para ejecutarlo: clic derecho en la clase › Run 'NotasViewModelTest'
 * (o ./gradlew test desde el terminal).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class NotasViewModelTest {

    // viewModelScope usa Dispatchers.Main, que no existe fuera de Android: lo sustituimos
    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun alCrearse_muestraLasNotasDelRepositorio() = runTest {
        val repositorio = FakeNotasRepository(listOf(Nota(1, "Hola", "Mundo")))

        val viewModel = NotasViewModel(repositorio, RegistroFlujo())

        val estado = viewModel.uiState.value
        assertTrue(estado is NotasUiState.Success)
        assertEquals("Hola", (estado as NotasUiState.Success).notas.single().titulo)
    }

    @Test
    fun agregarNota_apareceEnElEstado() = runTest {
        val viewModel = NotasViewModel(FakeNotasRepository(), RegistroFlujo())

        viewModel.agregarNota("Nueva", "Contenido")

        val notas = (viewModel.uiState.value as NotasUiState.Success).notas
        assertEquals(listOf("Nueva"), notas.map { it.titulo })
    }

    @Test
    fun eliminarNota_desapareceDelEstado() = runTest {
        val nota = Nota(1, "Borrar", "")
        val viewModel = NotasViewModel(FakeNotasRepository(listOf(nota)), RegistroFlujo())

        viewModel.eliminarNota(nota)

        assertTrue((viewModel.uiState.value as NotasUiState.Success).notas.isEmpty())
    }

    @Test
    fun siElRepositorioFalla_elEstadoEsError() = runTest {
        val viewModel = NotasViewModel(FakeNotasRepository(fallar = true), RegistroFlujo())

        assertTrue(viewModel.uiState.value is NotasUiState.Error)
    }
}
