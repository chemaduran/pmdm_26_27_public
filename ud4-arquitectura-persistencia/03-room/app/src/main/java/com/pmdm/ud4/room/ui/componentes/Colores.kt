package com.pmdm.ud4.room.ui.componentes

import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt

/** Convierte el color guardado en la tabla ("#FF5722") en un Color de Compose. */
fun colorDesdeHex(hex: String): Color =
    runCatching { Color(hex.toColorInt()) }.getOrDefault(Color.Gray)

/** Colores disponibles al crear una categoría. */
val coloresCategoria = listOf("#F44336", "#FF9800", "#FFC107", "#4CAF50", "#009688", "#2196F3", "#3F51B5", "#9C27B0", "#607D8B")
