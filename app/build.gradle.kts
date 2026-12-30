plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.daniel.homego"
    compileSdk = 34

    // The portfolio launcher and manifest are separate from the preserved online implementation.
    sourceSets.getByName("main") {
        manifest.srcFile("src/portfolio/AndroidManifest.xml")
        java.srcDir("src/portfolio/java")
        res.srcDir("src/portfolio/res")
    }

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        applicationId = "com.daniel.homego.portfolio"
        // Endpoints remain disabled for this offline build. See config/services.properties.example.
        buildConfigField("String", "HOMEGO_CHECKOUT_URL", "\"\"")
        buildConfigField("String", "HOMEGO_NOTIFICATION_URL", "\"\"")
        minSdk = 30
        targetSdk = 34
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    packaging {
        resources {
            excludes += "/META-INF/NOTICE.md"
            excludes += "/META-INF/LICENSE.md"
        }
    }
}


dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.database)
    implementation(libs.play.services.location)
    implementation("com.android.volley:volley:1.2.1")
    implementation ("com.airbnb.android:lottie:6.3.0")

    implementation ("androidx.core:core:1.10.1")

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
