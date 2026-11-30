import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.blooddonorfinder3"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.blooddonorfinder3"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Backend server IP configured via environment variable, project property, or local network IP
        val backendIp = System.getenv("BACKEND_SERVER_IP")
            ?: (project.findProperty("backendServerIp") as? String)
            ?: "172.23.176.207"

        buildConfigField("String", "DEFAULT_BACKEND_IP", "\"$backendIp\"")

        // MapLibre, Carto, and Esri API keys (loaded from local.properties if present)
        val localProps = Properties()
        val localPropsFile = project.rootProject.file("local.properties")
        if (localPropsFile.exists()) {
            localPropsFile.inputStream().use { stream ->
                localProps.load(stream)
            }
        }
        val mapApiKey = System.getenv("MAP_API_KEY")
            ?: (project.findProperty("mapApiKey") as? String)
            ?: localProps.getProperty("MAP_API_KEY", "cb1_5foc_1_7205b705f2539abbc0da030b")
        val esriApiKey = System.getenv("ESRI_API_KEY")
            ?: (project.findProperty("esriApiKey") as? String)
            ?: localProps.getProperty("ESRI_API_KEY", "")
        val cartoApiKey = System.getenv("CARTO_API_KEY")
            ?: (project.findProperty("cartoApiKey") as? String)
            ?: localProps.getProperty("CARTO_API_KEY", mapApiKey)

        buildConfigField("String", "MAP_API_KEY", "\"$mapApiKey\"")
        buildConfigField("String", "ESRI_API_KEY", "\"$esriApiKey\"")
        buildConfigField("String", "CARTO_API_KEY", "\"$cartoApiKey\"")
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        jniLibs {
            useLegacyPackaging = false
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Networking (Retrofit + OkHttp + Gson)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging.interceptor)

    // Geofencing, Location & WorkManager
    implementation(libs.play.services.location)
    implementation(libs.androidx.work.runtime.ktx)

    // OpenStreetMap & MapLibre Native SDK
    implementation(libs.osmdroid.android)
    implementation(libs.maplibre.android)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
