package com.pmdm.ud4.arquitectura

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pmdm.ud4.arquitectura.di.ServicioActividad
import com.pmdm.ud4.arquitectura.navigation.AppNavegacion
import com.pmdm.ud4.arquitectura.ui.theme.MiAppTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/*
 * Apartado 1.5: paso 4 de la configuración de Hilt.
 *
 * @AndroidEntryPoint: Hilt puede inyectar dependencias en esta Activity y en los
 * ViewModel que se creen desde ella con hiltViewModel().
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    /*
     * Inyección en un campo (field injection): Hilt rellena esta propiedad
     * dentro de super.onCreate(). Solo se usa en la pestaña "Scopes" para ver
     * que un objeto @ActivityScoped se crea de nuevo cada vez que se recrea
     * la Activity (por ejemplo, al girar la pantalla).
     */
    @Inject
    lateinit var servicioActividad: ServicioActividad

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MiAppTheme {
                AppNavegacion(servicioActividad = servicioActividad)
            }
        }
    }
}
