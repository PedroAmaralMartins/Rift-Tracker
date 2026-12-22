import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
    alias(libs.plugins.navigation.safeargs)
    alias(libs.plugins.ksp)
    // aqui quando for usar Safe Args para passar argumentos entre fragments.
}

// A Riot Developer Key expira a cada 24h. Ela fica em local.properties (fora do
// git) e é exposta ao código via BuildConfig, nunca hardcoded nem commitada.
val localProperties =
    Properties().apply {
        val localPropertiesFile = rootProject.file("local.properties")
        if (localPropertiesFile.exists()) {
            localPropertiesFile.inputStream().use { load(it) }
        }
    }
val riotApiKey: String = localProperties.getProperty("RIOT_API_KEY", "")

android {
    namespace = "com.rifttracker.loltracker"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.rifttracker.loltracker"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "RIOT_API_KEY", "\"$riotApiKey\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = false
        viewBinding = true
        buildConfig = true
    }
}

detekt {
    buildUponDefaultConfig = true
}

ksp {
    // Guarda o schema de cada versão do banco em app/schemas. Isso permite
    // comparar versões e escrever migrações quando a v2 chegar.
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    // Biblioteca de design system criada por Veronezzi (via JitPack).
    // https://github.com/veronezzi/rift-tracker-design-system
    implementation("com.github.veronezzi:rift-tracker-design-system:v1.1.0")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization.converter)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.coil)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.swiperefreshlayout)
    ksp(libs.androidx.room.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(libs.mockk)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
