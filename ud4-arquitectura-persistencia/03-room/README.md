# Proyecto 03 — Base de datos local con Room

> Apuntes: [3. Base de datos local con Room](../../03-room.md) · Prácticas: [4.1 App de notas con Room](../../practicas/practica-4-1.md) y [4.3 Persistencia con Room y categorías](../../practicas/practica-4-3.md)

La app de notas de la **práctica 4.1** (CRUD, listado reactivo, búsqueda, favoritas) ampliada con lo que pide la **práctica 4.3**: categorías 1:N, filtro por categoría, contador y datos iniciales. También incluye la relación **N:M** con etiquetas. Todo con la arquitectura del proyecto 01: Room ocupa el lugar de la fuente de datos en memoria.

Añade Room (`room-runtime`, `room-ktx`, `room-compiler` con KSP).

## Las cuatro pestañas

| Pestaña | Qué demuestra |
|---------|---------------|
| **Notas** | CRUD completo, lista reactiva (`Flow`), búsqueda `LIKE`, filtro por categoría, solo favoritas, contador `COUNT(*)`, editar (`@Update` + `Date`), borrar con «Deshacer» |
| **Categorías** | Relación **1:N** con `CategoriaConNotas`. Borrar una categoría borra sus notas (**CASCADE**) |
| **Etiquetas** | Relación **N:M** con `NotaConEtiquetas` y las filas de la tabla intermedia `nota_etiqueta` en directo |
| **Laboratorio** | Ejecuta las consultas del DAO de los apuntes y prueba `ABORT` / `IGNORE` / `REPLACE` mostrando el SQL y el resultado |

## Dónde está cada apartado

Todo el código está en `app/src/main/java/com/pmdm/ud4/room/`.

| Apartado | Fichero | Qué contiene |
|----------|---------|--------------|
| 3.3 Configuración | `app/build.gradle.kts`, `gradle/libs.versions.toml` | Plugin KSP, `room-runtime`, `room-ktx`, `ksp(room-compiler)` |
| 3.4 Entidades | `data/local/Entidades.kt` | `Categoria`, `Nota` (FK + índice + `@ColumnInfo(defaultValue)`), `Etiqueta`, `NotaEtiquetaCrossRef` |
| 3.5 DAO | `data/local/NotaDao.kt` | Todas las operaciones de los apuntes + la consulta con filtros opcionales |
| 3.6 Database | `data/local/AppDatabase.kt` | `@Database(entities, version = 1, exportSchema = true)` |
| 3.6 Singleton (opción A) | `di/DatabaseModule.kt` | `Room.databaseBuilder` con `@Provides @Singleton` |
| 3.7 Relaciones | `data/local/Relaciones.kt`, `CategoriaDao.kt`, `EtiquetaDao.kt` | `@Embedded`, `@Relation`, `Junction`, `@Transaction` |
| 3.8 Flow | `ui/notas/NotasViewModel.kt` | `flatMapLatest` + `stateIn(WhileSubscribed(5_000))` |
| 3.9 Migraciones | `data/local/Migraciones.kt` | `MIGRATION_1_2` preparada para el experimento |
| 3.10 TypeConverters | `data/local/Converters.kt` | `Date` ↔ `Long` (columna `ultimaEdicion`) |
| 3.11 Prepoblar | `di/DatabaseModule.kt` | `RoomDatabase.Callback.onCreate` con `execSQL` |
| 3.12 Esquema | `app/schemas/…/1.json` | Generado por `ksp { arg("room.schemaLocation", …) }` |
| Repository | `data/repository/NotasRepository.kt` | Un repositorio con los tres DAO y `withTransaction` para «Deshacer» |

## Cambios respecto a los apuntes

- La tabla intermedia `nota_etiqueta` lleva además `indices = [Index("etiquetaId")]`. Sin él, Room avisa al compilar de que la clave foránea no tiene índice.
- La lista principal usa **una sola consulta con filtros opcionales** (`:categoriaId IS NULL OR …`) en lugar de elegir entre `obtenerTodas()` y `buscar()`.
- La base de datos se distribuye en la **versión 1**. La migración 1 → 2 se hace a mano en el experimento 6.

## Experimentos

1. **Reactividad.** Crea, edita, marca y borra notas. No hay ningún botón «recargar»: cada cambio en la tabla hace que Room vuelva a emitir.
2. **Database Inspector.** *View › Tool Windows › App Inspection › Database Inspector*. Abre `notas`, cambia un título en la app y mira la tabla. Mira la columna `ultimaEdicion` (un número) y `esFavorita` (0/1). Ejecuta `SELECT * FROM notas WHERE esFavorita = 1`.
3. **Error en compilación.** En `NotaDao`, cambia `FROM notas` por `FROM nota` y compila: Room lo detecta **antes** de ejecutar.
4. **CASCADE.** En *Categorías*, borra «Clase». Ve a *Notas*: sus notas han desaparecido. En *Etiquetas* han desaparecido también sus filas de `nota_etiqueta`.
5. **OnConflictStrategy.** En *Laboratorio*, prueba `ABORT`, `IGNORE` y `REPLACE`. Después de `REPLACE` mira *Etiquetas*: la nota ha perdido sus etiquetas porque REPLACE **borra** la fila y la vuelve a insertar.
6. **Migración 1 → 2** (sigue los pasos de `Migraciones.kt`). Primero haz los pasos 2 y 3 **sin** el 4: la app se cierra y Logcat dice *A migration from 1 to 2 was required but not found*. Haz el paso 4: tus notas siguen ahí con `prioridad = 0`. Mira el nuevo `app/schemas/…/2.json`.
7. **Destructiva.** Cambia `.addMigrations(...)` por `.fallbackToDestructiveMigration(true)` y sube a la versión 3. ¿Qué les pasa a los datos?
8. **Datos iniciales.** *Ajustes › Apps › UD4 03 Room › Almacenamiento › Borrar datos* y vuelve a abrir: el `Callback.onCreate` crea de nuevo los datos de ejemplo.

## Relación con las prácticas

| Práctica | Tarea | Aquí |
|----------|-------|------|
| 4.1 | 4.1.3 Entidad `Nota` | `Entidades.kt` (añade `categoriaId` y `ultimaEdicion`) |
| 4.1 | 4.1.4 DAO con CRUD y `buscar` | `NotaDao.kt` |
| 4.1 | 4.1.5 `AppDatabase` | `AppDatabase.kt` + `di/DatabaseModule.kt` (con Hilt en lugar de `companion object`) |
| 4.1 | 4.1.7 ViewModel con `flatMapLatest` | `ui/notas/NotasViewModel.kt` |
| 4.1 | 4.1.8 – 4.1.10 Pantalla, `NotaItem`, diálogo | `ui/notas/NotasScreen.kt` |
| 4.1 | 4.1.13 Database Inspector | Experimento 2 |
| 4.3 | 4.3.2 Entidades con FK e índice | `Entidades.kt` (aquí `CASCADE` y `Long`; la práctica usa `SET_NULL` y `Long?`) |
| 4.3 | 4.3.3 `CategoriaConTareas` / `TareaConCategoria` | `CategoriaConNotas` / `NotaCompleta` en `Relaciones.kt` |
| 4.3 | 4.3.4 / 4.3.5 DAOs | `NotaDao.kt`, `CategoriaDao.kt` |
| 4.3 | 4.3.6 Categorías por defecto | `DatabaseModule.kt` (`Callback.onCreate`) |
| 4.3 | 4.3.9 Contador, filtro por categoría, color | `ui/notas/NotasScreen.kt` |
| 4.3 | 4.3.10 Selector de categoría en el formulario | `DialogoNota` en `NotasScreen.kt` |
| 4.3 | Reto 1: migración de versión | Experimento 6 |
| 4.3 | Reto 4: búsqueda con `LIKE` | `obtenerNotasCompletas` en `NotaDao.kt` |

> ⚠ **Sobre la tarea 4.3.6.** El código de la práctica inserta las categorías en `onCreate` llamando a `getDatabase(context).categoriaDao()` dentro de una coroutine. El apartado 3.11 explica por qué es mejor no usar el DAO dentro del Callback: la base de datos todavía se está construyendo. Aquí se hace como en los apuntes, con `db.execSQL` sobre la conexión que recibe `onCreate`.
