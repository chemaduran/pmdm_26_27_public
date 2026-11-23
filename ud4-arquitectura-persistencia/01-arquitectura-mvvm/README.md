# Proyecto 01 — Arquitectura de aplicaciones Android

> Apuntes: [1. Arquitectura de aplicaciones Android](../../01-arquitectura-mvvm.md)

Una app de notas construida **por capas**, como en el ejemplo completo del apartado 1.7. Para centrarnos en la arquitectura, las notas se guardan **en memoria** y el servidor es simulado. En el proyecto 03 se cambia la fuente de datos por Room sin tocar la forma de trabajar de la pantalla ni del ViewModel.

Este proyecto añade **Hilt** y **KSP**, y un test unitario en `src/test`.

## Las tres pestañas

| Pestaña | Qué demuestra |
|---------|---------------|
| **Notas MVVM** | La arquitectura buena. En la parte inferior, el panel **«Flujo de datos (UDF)»** muestra en directo lo que hace cada capa: los eventos ↓ y los datos ↑ |
| **Sin arquitectura** | ❌ El antiejemplo del apartado 1.1: todo en un composable. Gira el móvil y verás el problema |
| **Scopes** | Cuántas instancias crea Hilt según el scope (`@Singleton`, `@ActivityRetainedScoped`, `@ViewModelScoped`, `@ActivityScoped`, sin scope) |

## Dónde está cada apartado

Todo el código está en `app/src/main/java/com/pmdm/ud4/arquitectura/`. Los paquetes siguen la estructura del apartado 1.6:

```
arquitectura/
├── data/
│   ├── model/Nota.kt                  1.2 Model: la entidad
│   ├── local/NotasLocalDataSource.kt  1.3 Data Source local (hace de NotaDao)
│   ├── remote/NotaApi.kt              1.4 Data Source remoto (servidor simulado)
│   └── repository/NotasRepository.kt  1.4 Repository (interfaz + implementación)
├── di/
│   ├── AppModule.kt                   1.5 Módulo de Hilt (@Module, @Provides, @Singleton)
│   └── EjemplosScopes.kt              1.5 Scopes de Hilt
├── ui/
│   ├── notas/                         1.2 / 1.3 / 1.7 View + ViewModel + UiState
│   ├── sinarquitectura/               1.1 El antiejemplo
│   ├── scopes/                        1.5 Pantalla de scopes
│   ├── componentes/PanelFlujo.kt      (didáctico) panel del UDF
│   └── theme/
├── navigation/AppNavegacion.kt        1.6 Navegación
├── depuracion/RegistroFlujo.kt        (didáctico) registro que alimenta el panel
├── MiApp.kt                           1.5 @HiltAndroidApp
└── MainActivity.kt                    1.5 @AndroidEntryPoint
src/test/…/FakeNotasRepository.kt      1.4 / 1.5 el repositorio falso de las figuras
src/test/…/NotasViewModelTest.kt       Tests del ViewModel
```

| Apartado | Fichero | Qué contiene |
|----------|---------|--------------|
| 1.1 | `ui/sinarquitectura/PantallaSinArquitectura.kt` | Descarga en la UI, datos en `remember`, lógica en el botón. Contador de descargas |
| 1.2 View | `ui/notas/NotasScreen.kt` | `NotasScreen` con `when (uiState)`, `hiltViewModel()` y composables *stateless* con preview |
| 1.2 ViewModel | `ui/notas/NotasViewModel.kt` | El de los apuntes: `MutableStateFlow` privado, `StateFlow` público, `viewModelScope`, `catch`/`collect` |
| 1.3 UDF y UiState | `ui/notas/NotasUiState.kt` + panel | `sealed interface` Loading / Success / Error |
| 1.4 Repository | `data/repository/NotasRepository.kt` | Lee siempre de local; si está vacío, sincroniza con el servidor |
| 1.5 Hilt | `MiApp.kt`, `MainActivity.kt`, `di/AppModule.kt` | Los 4 pasos de configuración y el grafo de dependencias |
| 1.5 Scopes | `di/EjemplosScopes.kt`, `ui/scopes/` | Una clase por scope que numera sus instancias |
| 1.6 Paquetes | todo el proyecto | `data/`, `ui/<feature>/`, `di/`, `navigation/` |

## Cambios respecto a los apuntes

- `NotasRepository` es una **interfaz** con una implementación (`NotasRepositoryImpl`). Así el test usa `FakeNotasRepository` sin tocar el ViewModel.
- En la View, `when (uiState)` + `uiState.notas` no compila porque `uiState` es una propiedad delegada (`by`) y Kotlin no hace *smart cast*. Se usa `when (val estado = uiState)`.
- `hiltViewModel()` se importa de `androidx.hilt.lifecycle.viewmodel.compose` (librería `hilt-lifecycle-viewmodel-compose`).
- `RegistroFlujo` y `LaboratorioViewModel` son herramientas **didácticas**: en una app real no existirían.

## Experimentos

1. **El flujo UDF.** Borra una nota y lee el panel de abajo arriba: `Vista ↓ ViewModel ↓ Repository ↓ Data Source`, y después `Data Source ↑ ViewModel ↑ Vista`. Compáralo con la figura `01-udf.png`.
2. **Los tres estados.** Menú ⋮ › *Simular fallo del servidor* y luego ⋮ › *Vaciar datos locales* › *Descargar del servidor*: Loading → Error. Desactiva el fallo y pulsa *Reintentar*.
3. **sealed.** Añade `data object Vacio : NotasUiState` en `NotasUiState.kt` y compila. ¿Qué te obliga a hacer el compilador?
4. **Rotación.** En *Notas MVVM*, añade una nota y gira el móvil: sigue ahí y **no** se vuelve a descargar. Haz lo mismo en *Sin arquitectura* y mira el contador de descargas.
5. **Scopes.** En *Scopes*, gira el móvil: solo cambia `@ActivityScoped`. Pulsa *Crear otro ViewModel*: cambian `@ViewModelScoped` y sin scope. Explica cada caso con la figura `01-hilt-scopes.png`.
6. **Sin Hilt.** Quita `@AndroidEntryPoint` de `MainActivity` y ejecuta. ¿Qué error aparece en Logcat? Quita `@Singleton` de `provideNotasRepository`: ¿siguen sincronizadas *Notas* y el menú ⋮?
7. **Tests.** Clic derecho en `src/test` › *Run 'Tests in…'*. Los 4 tests pasan **sin emulador**. Escribe un quinto: «al agregar dos notas hay dos notas en el estado».

## Relación con las prácticas

Todas las prácticas de la UD4 piden «seguir la arquitectura MVVM con Repository y ViewModel» y la estructura de paquetes de la tarea 4.1.2. Este proyecto es el modelo:

| Práctica pide | Aquí |
|---------------|------|
| `data/local`, `data/repository`, `ui/<feature>` (tarea 4.1.2) | Estructura de paquetes del proyecto |
| Repository que envuelve el DAO (4.1.6) | `NotasRepository.kt` (con la fuente local en lugar del DAO) |
| ViewModel con `StateFlow` y `viewModelScope.launch` (4.1.7) | `NotasViewModel.kt` |
| `DialogoNuevaNota` con Guardar deshabilitado si el título está vacío (4.1.10) | `NotasScreen.kt` |

> Las prácticas crean el ViewModel con `AndroidViewModel` y obtienen la base de datos con `AppDatabase.getDatabase(application)`. Es la alternativa **sin Hilt**: funciona igual, pero el ViewModel crea sus dependencias (lo que el apartado 1.5 llama «acoplamiento fuerte»).
