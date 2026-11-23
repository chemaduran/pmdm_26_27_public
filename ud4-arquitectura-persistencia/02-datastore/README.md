# Proyecto 02 — Preferencias y DataStore

> Apuntes: [2. Preferencias y DataStore](../../02-datastore.md) · Práctica: [4.2 Pantalla de ajustes con DataStore](../../practicas/practica-4-2.md)

La pantalla de ajustes de la **práctica 4.2**, completa: nombre de usuario, modo oscuro, tamaño de fuente con vista previa, idioma y notificaciones. El modo oscuro y el tamaño de letra se aplican **a toda la app en tiempo real** y se conservan al cerrarla.

Añade la dependencia `androidx.datastore:datastore-preferences`. Usa Hilt como el proyecto 01.

## Las tres pestañas

| Pestaña | Qué demuestra |
|---------|---------------|
| **Ajustes** | La pantalla de la práctica 4.2 y el ciclo de la figura `02-pantalla-ajustes.png` |
| **Por dentro** | Las claves guardadas, el archivo `ajustes.preferences_pb` (binario) y cuántas veces ha emitido `dataStore.data`. Botón «Edición que falla» (escritura atómica) |
| **Migración** | Migración real desde un XML de SharedPreferences (apartado 2.11) |

## Dónde está cada apartado

Todo el código está en `app/src/main/java/com/pmdm/ud4/datastore/`.

| Apartado | Fichero | Qué contiene |
|----------|---------|--------------|
| 2.3 Instancia única | `data/local/PreferencesKeys.kt` | `val Context.dataStore by preferencesDataStore(...)` |
| 2.4 Claves tipadas | `data/local/PreferencesKeys.kt` | `object PreferencesKeys` |
| 2.5 Leer (Flow + `?:`) | `data/repository/AjustesRepository.kt` | Un `Flow` por ajuste con su valor por defecto |
| 2.6 Escribir (`edit`) | `data/repository/AjustesRepository.kt` | `setTemaOscuro`, …, `limpiarPreferencias` |
| 2.6 Atomicidad | `data/local/InspectorDataStore.kt` | `edicionQueFalla()` |
| 2.7 ViewModel + `combine` | `ui/ajustes/AjustesViewModel.kt` | `AjustesUiState` con 5 ajustes y `stateIn` |
| 2.8 Pantalla | `ui/ajustes/AjustesScreen.kt` | `Switch`, `Slider`, `ExposedDropdownMenuBox`, campo de nombre |
| 2.9 Errores (`catch`) | `data/repository/AjustesRepository.kt` | `catch { IOException → emptyPreferences() }` antes del `map` |
| 2.11 Migración | `data/local/PreferencesKeys.kt` + `ui/migracion/` | `produceMigrations = { listOf(SharedPreferencesMigration(...)) }` |
| Tema en tiempo real | `MainActivity.kt` + `ui/theme/Theme.kt` | `MiAppTheme(modoOscuro, tamanoFuente)` escala toda la tipografía |

## Cambios respecto a los apuntes

- El `.catch` de 2.9 se escribe **una vez** en un Flow común (`preferencias`) del que parten todas las lecturas, en lugar de repetirlo en cada una.
- El `Slider` guarda al **soltar** (`onValueChangeFinished`), como pide la práctica. Mientras arrastras solo cambia la vista previa. En los apuntes se guarda en cada `onValueChange`.
- `AjustesRepository` recibe el `Context` con `@ApplicationContext`: es el de la **aplicación**, que no se destruye al girar.
- ⚠ El `SharedPreferencesMigration` de Preferences DataStore está en `androidx.datastore.preferences`, no en `androidx.datastore.migrations` (ese es para Proto DataStore).
- **Proto DataStore** (2.10) no se incluye: necesita el plugin de protobuf y los apuntes solo lo presentan.

## Experimentos

1. **Persistencia.** Cambia todos los ajustes, cierra la app desde *Recientes* (o `adb shell am kill com.pmdm.ud4.datastore`) y vuelve a abrirla.
2. **Valores por defecto.** Pulsa *Restablecer* y ve a *Por dentro*: no hay ninguna clave, y aun así la pantalla muestra valores. ¿De dónde salen?
3. **Una emisión por edit.** En *Por dentro*, apunta el número de emisiones. Mueve el slider y suéltalo: sube **una**. Ahora escribe un nombre: no sube hasta pulsar *Guardar*.
4. **Atomicidad.** Pulsa *Edición que falla* y comprueba que ni `tamano_fuente` ni `nombre_usuario` han cambiado.
5. **Claves tipadas.** En `AjustesRepository`, escribe `preferences[PreferencesKeys.TEMA_OSCURO] = "sí"`. ¿Compila?
6. **Instancia única.** Copia la línea `val Context.dataStore by preferencesDataStore(name = "ajustes")` en otro fichero con otro nombre de propiedad, úsala y ejecuta: `IllegalStateException` (figura `02-instancia-unica.png`).
7. **Migración.** En *Migración*, pulsa el botón. Al reiniciar la app estará en modo oscuro, con letra de 20 sp, en francés y con el nombre «Ana». El XML ha desaparecido. Compruébalo también con *Device Explorer* en `/data/data/com.pmdm.ud4.datastore/shared_prefs/`.

## Relación con la práctica 4.2

| Tarea | Aquí |
|-------|------|
| 4.2.3 Claves (`PreferencesKeys.kt`) | `data/local/PreferencesKeys.kt`. Mismas claves; el archivo se llama `ajustes` |
| 4.2.4 Repository con lecturas y escrituras | `data/repository/AjustesRepository.kt` (incluye `nombreUsuario`) |
| 4.2.5 / 4.2.6 `AjustesUiState` y ViewModel con `combine` de 5 Flow | `ui/ajustes/AjustesViewModel.kt`. `combine` admite 5 Flow tipados sin anidar |
| 4.2.7 / 4.2.8 Las 4 secciones de la pantalla | `ui/ajustes/AjustesScreen.kt` |
| 4.2.9 Modo oscuro dinámico | `MainActivity.kt` (y además el tamaño de fuente) |

> La práctica usa `AndroidViewModel` para obtener el `Context` y crear el repositorio. Aquí lo inyecta Hilt. En la tarea 4.2.9, la práctica lee `context.dataStore.data` directamente en `setContent`. Aquí se reutiliza el `AjustesViewModel`, para que la Activity no acceda a la capa de datos.
