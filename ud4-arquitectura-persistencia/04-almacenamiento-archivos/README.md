# Proyecto 04 — Almacenamiento de archivos

> Apuntes: [4. Almacenamiento de archivos](../../04-almacenamiento-archivos.md) · Práctica: reto 2 de la [4.3](../../practicas/practica-4-3.md) (exportar tareas con FileProvider)

Una pestaña por cada tipo de almacenamiento del mapa de la figura `04-mapa-almacenamiento.png`. Cada botón llama a una función de los apuntes y muestra la ruta, el contenido o el error que devuelve.

No necesita librerías nuevas: `FileProvider` y `ContextCompat` vienen en `core-ktx`, y `rememberLauncherForActivityResult` en `activity-compose`. Tampoco usa Hilt: el código de la lección son funciones que reciben un `Context`.

## Las cinco pestañas

| Pestaña | Apartado | Qué demuestra |
|---------|----------|---------------|
| **Interno** | 4.2 | Escribir/leer con `openFileOutput` y con `File`, `fileList()`, `deleteFile()`, subcarpeta `exportaciones/` |
| **Caché** | 4.3 | Archivos temporales en `cacheDir`, leer, limpiar, tamaño total |
| **Externo** | 4.4 | Estado del almacenamiento externo y carpetas `getExternalFilesDir(...)` |
| **Compartido** | 4.5 y 4.7 | Guardar una imagen en la galería con **MediaStore**, **permisos** en tiempo de ejecución para leer la galería y **SAF** (crear y abrir documentos) |
| **Compartir** | 4.6 y 4.8 | Exportar notas y compartirlas con **FileProvider**, el error al compartir fuera de `file_paths.xml` y la tabla «¿qué almacenamiento uso?» |

## Dónde está cada apartado

Todo el código está en `app/src/main/java/com/pmdm/ud4/archivos/`.

| Apartado | Fichero | Qué contiene |
|----------|---------|--------------|
| 4.2 | `almacenamiento/Interno.kt` | Las funciones de los apuntes, sin cambios |
| 4.3 / 4.4 | `almacenamiento/CacheYExterno.kt` | `guardarEnCache`, `limpiarCache`, `guardarEnExterno`, `estaDisponibleAlmacenamientoExterno` |
| 4.5 MediaStore | `almacenamiento/Compartido.kt` | `guardarImagenEnGaleria` (con `IS_PENDING`) y una consulta a la galería |
| 4.5 SAF | `ui/pantallas/PantallaCompartido.kt` | `OpenDocument` y `CreateDocument` |
| 4.6 | `almacenamiento/Compartir.kt`, `AndroidManifest.xml`, `res/xml/file_paths.xml` | `<provider>`, rutas compartibles, `getUriForFile`, `ACTION_SEND` |
| 4.7 | `AndroidManifest.xml`, `ui/pantallas/PantallaCompartido.kt` | Permisos con `maxSdkVersion`, `permisosLectura` según versión, `PantallaConPermisos` |
| 4.8 | `ui/pantallas/PantallaCompartir.kt` | Resumen de la tabla comparativa |

## Cambios respecto a los apuntes

- Todas las operaciones de disco se lanzan con `withContext(Dispatchers.IO)`. Las funciones de los apuntes son **bloqueantes** y no deben ejecutarse en el hilo principal (recuerda el problema de SharedPreferences en la lección 2).
- `guardarImagenEnGaleria` devuelve la `Uri` creada para mostrarla en pantalla.
- `exportarNotas` solo crea el archivo y lo devuelve. Después se llama a `compartirArchivo` desde la pantalla. Así el disco se usa en IO y `startActivity` se llama en el hilo principal.
- El manifiesto añade `WRITE_EXTERNAL_STORAGE` con `maxSdkVersion="28"`: con `minSdk 26`, MediaStore lo necesita para escribir en Android 8 y 9.

## Experimentos

1. **Device Explorer.** En *Interno*, guarda `notas.txt` y crea `exportaciones/`. Abre *View › Tool Windows › Device Explorer* y navega a `/data/data/com.pmdm.ud4.archivos/files/`.
2. **Leer lo que no existe.** Escribe un nombre que no exista y pulsa *Leer*: `openFileInput` lanza `FileNotFoundException`. ¿Qué haría `leerTextoConFile`?
3. **La caché se puede vaciar.** Crea varios archivos en *Caché* y ejecuta `adb shell pm trim-caches 999G`. Pulsa *Actualizar*: han desaparecido. Los de *Interno* siguen ahí.
4. **Se borra al desinstalar.** Guarda algo en *Externo*, desinstala la app y busca `/sdcard/Android/data/com.pmdm.ud4.archivos/` con Device Explorer.
5. **MediaStore.** Guarda una imagen y ábrela en la app *Fotos* (álbum *MiApp*). Desinstala la app de ejemplo: la imagen **sigue** en la galería.
6. **Permisos.** Antes de conceder el permiso, pulsa *Consultar sin permiso*: solo aparecen las imágenes que ha creado esta app. Concede el permiso y consulta otra vez. Luego retíralo en *Ajustes › Apps › UD4 04 Archivos › Permisos*.
7. **SAF.** Crea un documento en *Descargas* y ábrelo después. La app nunca ha pedido permiso: el usuario eligió el archivo.
8. **FileProvider.** *Exportar y compartir* muestra la ruta real (privada) y la `content://` que recibe la otra app. Prueba también el botón que comparte un archivo fuera de `exportaciones/` y explica el error con `file_paths.xml`.

## Relación con las prácticas

El **reto 2 de la práctica 4.3** («Exportar tareas a `.txt` o `.csv` usando el almacenamiento interno y FileProvider») es justo `exportarNotas` + `compartirArchivo`. Copia la configuración del `<provider>`, el `file_paths.xml` y las dos funciones de `almacenamiento/Compartir.kt`, y cambia `Nota` por `Tarea`. Para un CSV usa `type = "text/csv"`.
