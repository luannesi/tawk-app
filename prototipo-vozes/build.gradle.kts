import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose)
}

// App separado do Tawk, só para medir tempo e acerto no celular. Não vai para a loja nem para a main.
android {
    namespace = "br.luan.vozes"
    compileSdk =
        libs.versions.compileSdk
            .get()
            .toInt()
    compileSdkMinor =
        libs.versions.compileSdkMinor
            .get()
            .toInt()

    defaultConfig {
        applicationId = "br.luan.vozes.teste"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        ndk { abiFilters += "arm64-v8a" }
    }
    signingConfigs {
        create("teste") {
            storeFile = rootProject.file("familia/chave-de-teste/chave-teste.jks")
            storePassword = "***"
            keyAlias = "t"
            keyPassword = "***"
        }
    }
    buildTypes {
        release { signingConfig = signingConfigs.getByName("teste") }
    }
    // Os modelos são lidos direto do pacote.
    androidResources { noCompress += "onnx" }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true }
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    implementation(project(":familia"))
    implementation(files("libs/sherpa-onnx.aar"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    testImplementation(libs.junit4)
}
