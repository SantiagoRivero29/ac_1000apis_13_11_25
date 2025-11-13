plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.a1000apis"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.a1000apis"
        minSdk = 24
        targetSdk = 36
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
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // RETROFIT (Librería principal para peticiones HTTP)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    // Convertidor de JSON (Gson) para Retrofit
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("androidx.room:room-runtime:2.6.1")
    // Glide para carga de imágenes
    implementation("com.github.bumptech.glide:glide:4.16.0")
    // Usamos KSP en lugar de annotationProcessor o kapt para el compilador

}