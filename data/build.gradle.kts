import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

val authBaseUrl = localProperties.getProperty("AUTH_BASE_URL") ?: "http://104.238.27.74:8080/api/v1/"
val donorBaseUrl = localProperties.getProperty("DONOR_BASE_URL") ?: "https://api2.donorsearch.org/api/"

fun String.asBuildConfigValue(): String = replace("\\", "\\\\").replace("\"", "\\\"")

android {
    namespace = "com.example.data"
    compileSdk = 36

    defaultConfig {
        minSdk = 26

        buildConfigField("String", "AUTH_BASE_URL", "\"${authBaseUrl.asBuildConfigValue()}\"")
        buildConfigField("String", "DONOR_BASE_URL", "\"${donorBaseUrl.asBuildConfigValue()}\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)

    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.gson)

    implementation(libs.okhttp.urlconnection)
    implementation(libs.okhttp.logging.interceptor)

    implementation(libs.jbcrypt)
    implementation(project(":domain"))
}
