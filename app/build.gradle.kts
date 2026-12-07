import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// Configuracion de URLs por entorno (buena practica: debug lee local.properties sin ensuciar Git;
// release exige URL HTTPS configurable para produccion).
val localProperties = Properties().apply {
    val localFile = rootProject.file("local.properties")
    if (localFile.exists()) {
        localFile.inputStream().use { load(it) }
    }
}

fun normalizeBaseUrl(raw: String): String {
    val trimmed = raw.trim()
    return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
}

val debugApiBaseUrl: String = normalizeBaseUrl(
    localProperties.getProperty("api.base.url")?.takeIf { it.isNotBlank() }
        ?: providers.gradleProperty("apiBaseUrl").orNull?.takeIf { it.isNotBlank() }
        ?: "http://10.0.2.2:8080/"
)

val releaseApiBaseUrl: String = normalizeBaseUrl(
    localProperties.getProperty("api.base.url.release")?.takeIf { it.isNotBlank() }
        ?: providers.gradleProperty("apiBaseUrlRelease").orNull?.takeIf { it.isNotBlank() }
        ?: "https://api.ranchcount.com/"
)

android {
    namespace = "com.zeba.rancho"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.zeba.rancho"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        manifestPlaceholders["usesCleartextTraffic"] = "false"
    }

    buildTypes {
        debug {
            // Permite HTTP local en pruebas (Wi-Fi LAN o emulador) usando la URL de local.properties/gradle.properties.
            buildConfigField("String", "API_BASE_URL", "\"$debugApiBaseUrl\"")
            manifestPlaceholders["usesCleartextTraffic"] = "true"
        }
        release {
            // En produccion exige HTTPS y apunta al dominio real configurado en apiBaseUrlRelease / api.base.url.release.
            buildConfigField("String", "API_BASE_URL", "\"$releaseApiBaseUrl\"")
            manifestPlaceholders["usesCleartextTraffic"] = "false"
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":feature_operaciones"))
    implementation(project(":feature_gestion"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    debugImplementation(libs.androidx.compose.ui.tooling)
}
