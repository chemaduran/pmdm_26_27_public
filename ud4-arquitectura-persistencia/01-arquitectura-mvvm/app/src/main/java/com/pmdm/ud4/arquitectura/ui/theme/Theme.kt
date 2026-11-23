package com.pmdm.ud4.arquitectura.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/**
 * Tema de la app (el "MiAppTheme" que aparece en los apuntes).
 *
 * Usamos las paletas por defecto de Material 3: en esta unidad lo
 * importante son los datos. (Cómo personalizar colores, tipografía y
 * formas se vio en la UD3, lección 5.)
 */
@Composable
fun MiAppTheme(
    modoOscuro: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (modoOscuro) darkColorScheme() else lightColorScheme(),
        content = content
    )
}
