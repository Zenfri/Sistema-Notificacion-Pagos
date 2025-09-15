plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlinxSerialization)
    //plugin servicios de google a nivel de app
    id("com.google.gms.google-services")
}

android {
    namespace = "com.zenfrig.notificacionz1"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.zenfrig.notificacionz1"
        minSdk = 33
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)


    //Firebase BoM permite utilizar versiones compatibles de la biblioteca Firebase con nuestra app
    implementation(platform("com.google.firebase:firebase-bom:33.12.0"))

    //Google-analytics permite recolectar y analizar datos de la app
    implementation("com.google.firebase:firebase-analytics")

    //FCM sin versión porque lo hace el Firebase BoM
    implementation("com.google.firebase:firebase-messaging")


    //Firebase functions
    implementation ("com.google.firebase:firebase-functions-ktx")

    //Para comunicarse con el servidor backend usanmos:
    implementation("com.squareup.retrofit2:retrofit:2.9.0") //Retrofit:  maneja peticiones HTTP (GET, POST, PUT, DELETE)
    implementation("com.squareup.retrofit2:converter-moshi:2.9.0") //Moshi: convierte las respuestas JSON del backend en objetos Java/Kotlin y viceversa


    //ML Kit - Barcode Scanner
    implementation("com.google.mlkit:barcode-scanning:17.3.0")

    //CameraX
    implementation("androidx.camera:camera-core:1.4.1")
    implementation("androidx.camera:camera-camera2:1.4.1")
    implementation("androidx.camera:camera-lifecycle:1.4.1")
    implementation("androidx.camera:camera-view:1.2.1")

    // CameraX
    implementation("androidx.camera:camera-camera2:1.3.2")
    implementation("androidx.camera:camera-lifecycle:1.3.2")
    implementation("androidx.camera:camera-view:1.3.2")

    // QR Scanner
    implementation("com.google.mlkit:barcode-scanning:17.2.0")

    // Permissions
    implementation("com.google.accompanist:accompanist-permissions:0.34.0")

}