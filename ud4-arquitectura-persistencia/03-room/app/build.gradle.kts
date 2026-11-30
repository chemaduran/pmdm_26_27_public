plugins {
    alias(libs.plugins.android.application)
    // Plugin del compilador de Compose: transforma las funciones @Composable
    alias(libs.plugins.kotlin.compose)
    // UD4: KSP genera en compilación el código que necesitan Hilt y Room
    alias(libs.plugins.ksp)
    // UD4: plugin de Hilt (prepara la clase Application y las Activities anotadas)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.pmdm.ud4.room"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.pmdm.ud4.room"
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

// Apartado 3.12: con exportSchema = true, Room escribe el esquema de cada versión
// de la base de datos en app/schemas/ (un JSON por versión). Súbelo al repositorio:
// sirve de documentación y es imprescindible para las AutoMigration.
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    // --- Base de cualquier app Compose ---
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)          // ComponentActivity + setContent { }
    implementation(platform(libs.androidx.compose.bom))     // BOM: fija versiones coherentes de Compose
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview) // @Preview
    implementation(libs.androidx.compose.material3)          // Componentes Material 3
    implementation(libs.androidx.compose.material.icons.extended) // Icons.Default.*

    // --- ViewModel + StateFlow en Compose (UD3) ---
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)     // collectAsStateWithLifecycle()

    // --- UD4 · Lección 1: inyección de dependencias con Hilt (como en el proyecto 01) ---
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)                                     // genera el código de Hilt
    implementation(libs.hilt.lifecycle.viewmodel.compose)       // hiltViewModel()

    // --- UD4 · Lección 3: Room ---
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)                               // extensiones para coroutines y Flow
    ksp(libs.room.compiler)                                     // genera AppDatabase_Impl y NotaDao_Impl

    // Herramientas de Preview / Layout Inspector (solo en debug)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
