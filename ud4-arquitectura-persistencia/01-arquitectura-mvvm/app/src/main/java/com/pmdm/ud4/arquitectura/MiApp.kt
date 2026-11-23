package com.pmdm.ud4.arquitectura

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/*
 * Apartado 1.5: paso 3 de la configuración de Hilt.
 *
 * @HiltAndroidApp hace que Hilt genere (con KSP) el contenedor de dependencias
 * de toda la aplicación: el SingletonComponent. Vive lo mismo que el proceso.
 *
 * ¡No olvides declararla en el AndroidManifest.xml con android:name=".MiApp"!
 */
@HiltAndroidApp
class MiApp : Application()
