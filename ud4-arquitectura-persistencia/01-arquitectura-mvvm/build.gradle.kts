// Fichero de build de nivel superior: solo declara los plugins (sin aplicarlos).
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false   // UD4: generador de código (Hilt y Room)
    alias(libs.plugins.hilt) apply false  // UD4: inyección de dependencias
}
