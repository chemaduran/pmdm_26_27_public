plugins {
    alias(libs.plugins.android.application)
    // Plugin del compilador de Compose: transforma las funciones @Composable
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.pmdm.ud4.archivos"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.pmdm.ud4.archivos"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        // Activa Jetpack Compose en este módulo
        compose = true
    }
}

dependencies {
    // --- Base de cualquier app Compose ---
    // core-ktx incluye FileProvider y ContextCompat (lección 4): no hace falta nada más
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)          // setContent + rememberLauncherForActivityResult
    implementation(platform(libs.androidx.compose.bom))     // BOM: fija versiones coherentes de Compose
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview) // @Preview
    implementation(libs.androidx.compose.material3)          // Componentes Material 3
    implementation(libs.androidx.compose.material.icons.extended) // Icons.Default.*

    // Herramientas de Preview / Layout Inspector (solo en debug)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
