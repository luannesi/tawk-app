import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.snowflakes.notes"
    compileSdk =
        libs.versions.compileSdk
            .get()
            .toInt()
    compileSdkMinor =
        libs.versions.compileSdkMinor
            .get()
            .toInt()

    defaultConfig {
        applicationId = "com.snowflakes.notes"
        minSdk = 26
        targetSdk = 36
        versionCode = 16
        versionName = "0.12.3"
    }

    // Chave fixa das versões publicadas, vinda do ambiente (docs/assinatura-apk.md).
    val storeFromEnv = System.getenv("SIGNING_STORE_FILE")
    signingConfigs {
        create("teste") {
            storeFile = rootProject.file("familia/chave-de-teste/chave-teste.jks")
            storePassword = "***"
            keyAlias = "t"
            keyPassword = "***"
        }
        if (storeFromEnv != null) {
            create("release") {
                storeFile = file(storeFromEnv)
                storePassword = System.getenv("SIGNING_STORE_PASSWORD")
                keyAlias = System.getenv("SIGNING_KEY_ALIAS")
                keyPassword = System.getenv("SIGNING_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        // Igual à publicada, mas instala ao lado dela, com identificador e chave de teste (docs/adr/familia/0008).
        create("previa") {
            initWith(getByName("release"))
            applicationIdSuffix = ".teste"
            signingConfig = signingConfigs.getByName("teste")
            matchingFallbacks += "release"
        }
    }

    // As telas são abertas e fotografadas nos testes (app/build/screenshots).
    testOptions {
        unitTests.isIncludeAndroidResources = true
        unitTests.all { it.testLogging.exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes +=
                setOf(
                    "/META-INF/{AL2.0,LGPL2.1}",
                    "/META-INF/INDEX.LIST",
                    "/META-INF/DEPENDENCIES",
                    "/META-INF/LICENSE*",
                    "/META-INF/NOTICE*",
                    "/META-INF/versions/9/OSGI-INF/MANIFEST.MF",
                )
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(project(":familia"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.service)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.kotlinx.coroutines.android)

    // SDK oficial da Anthropic (Java, funciona em Kotlin)
    implementation(libs.anthropic.java)

    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
