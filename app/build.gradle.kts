import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Firma de release opcional y local: solo se activa si Miguel crea
// keystore.properties en la raíz del proyecto (ignorado por git).
// Sin ese archivo, el build de depuración no cambia y release queda
// sin firmar. La llave y las contraseñas nunca van en el repo.
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
    keystorePropertiesFile.inputStream().use { keystoreProperties.load(it) }
}
val releaseStoreFile = keystoreProperties.getProperty("storeFile")
    ?.takeIf { it.isNotBlank() }
    ?.let { rootProject.file(it) }
val hasReleaseSigning = releaseStoreFile?.exists() == true &&
    listOf("storePassword", "keyAlias", "keyPassword")
        .all { !keystoreProperties.getProperty(it).isNullOrBlank() }

android {
    namespace = "com.fotoventa.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.fotoventa.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = releaseStoreFile
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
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
    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }
    buildFeatures {
        viewBinding = true
    }
    packaging {
        jniLibs {
            // Páginas de 16 KB: las librerías nativas deben ir sin
            // comprimir y alineadas; no usar el empaquetado heredado.
            useLegacyPackaging = false
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
    implementation("androidx.fragment:fragment-ktx:1.6.2")

    // Cámara (CameraX). 1.4.2 trae las librerías nativas alineadas
    // a 16 KB; la 1.3.4 anterior alineaba a 4 KB.
    val cameraxVersion = "1.4.2"
    implementation("androidx.camera:camera-core:$cameraxVersion")
    implementation("androidx.camera:camera-camera2:$cameraxVersion")
    implementation("androidx.camera:camera-lifecycle:$cameraxVersion")
    implementation("androidx.camera:camera-view:$cameraxVersion")
    // ProcessCameraProvider entrega ListenableFuture de Guava. Guava
    // ya llega en runtime vía Ads 25.5 (ads-adservices-java trae
    // 31.1-android), pero no en el classpath de compilación; se
    // declara la misma versión para compilar sin duplicar la clase
    // (listenablefuture queda vacío a propósito cuando Guava existe).
    implementation("com.google.guava:guava:31.1-android")

    // OCR on-device (ML Kit, sin internet). 16.0.1 es la versión
    // agrupada vigente; su librería nativa de OCR alinea a 16 KB.
    implementation("com.google.mlkit:text-recognition:16.0.1")

    // AdMob (IDs de prueba por defecto en AdManager; los reales van en local.properties)
    // 22.x quedó fuera de soporte; 25.5.0 es la línea vigente.
    implementation("com.google.android.gms:play-services-ads:25.5.0")

    // Play Billing (compra única fotoventa_premium_299). Play ya no
    // acepta Billing 7; 9.2.1 es la estable verificada para este slice.
    implementation("com.android.billingclient:billing-ktx:9.2.1")

    // Pruebas automáticas locales (app/src/test). Solo para probar; no va en la app.
    testImplementation("junit:junit:4.13.2")
}
