package com.pmdm.ud4.datastore.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle

/**
 * Tema de la app (el "MiAppTheme" de los apuntes), controlado por los AJUSTES GUARDADOS:
 *
 *  - modoOscuro: la preferencia "tema_oscuro" (en lugar de isSystemInDarkTheme()).
 *  - tamanoFuente: la preferencia "tamano_fuente". 16 sp es el tamaño normal;
 *    todos los estilos de texto de Material 3 se escalan en la misma proporción.
 */
@Composable
fun MiAppTheme(
    modoOscuro: Boolean = false,
    tamanoFuente: Int = 16,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (modoOscuro) darkColorScheme() else lightColorScheme(),
        typography = tipografiaEscalada(tamanoFuente / 16f),
        content = content
    )
}

private fun TextStyle.escalar(factor: Float) =
    copy(fontSize = fontSize * factor, lineHeight = lineHeight * factor)

private fun tipografiaEscalada(factor: Float): Typography {
    val base = Typography()
    if (factor == 1f) return base
    return Typography(
        displayLarge = base.displayLarge.escalar(factor),
        displayMedium = base.displayMedium.escalar(factor),
        displaySmall = base.displaySmall.escalar(factor),
        headlineLarge = base.headlineLarge.escalar(factor),
        headlineMedium = base.headlineMedium.escalar(factor),
        headlineSmall = base.headlineSmall.escalar(factor),
        titleLarge = base.titleLarge.escalar(factor),
        titleMedium = base.titleMedium.escalar(factor),
        titleSmall = base.titleSmall.escalar(factor),
        bodyLarge = base.bodyLarge.escalar(factor),
        bodyMedium = base.bodyMedium.escalar(factor),
        bodySmall = base.bodySmall.escalar(factor),
        labelLarge = base.labelLarge.escalar(factor),
        labelMedium = base.labelMedium.escalar(factor),
        labelSmall = base.labelSmall.escalar(factor)
    )
}
