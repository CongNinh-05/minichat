plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("org.jetbrains.kotlin.plugin.compose")
    alias(libs.plugins.google.services)
    id("kotlin-kapt") // Tạm thời giữ kapt đồng bộ với hilt, mai tính tiếp
    alias(libs.plugins.hilt.android)
}

kapt {
    correctErrorTypes = true
}

android {
    namespace = "com.example.minichat"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.minichat"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21 // ĐỔI TỪ 11 LÊN 17
        targetCompatibility = JavaVersion.VERSION_21 // ĐỔI TỪ 11 LÊN 17
    }
    kotlinOptions {
        jvmTarget = "21" // ĐỔI TỪ 11 LÊN 17
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    // 1. AndroidX Core & Activity (Sửa lỗi ComponentActivity, setContent)
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.appcompat:appcompat:1.7.0")

    // 2. Jetpack Compose (Sửa lỗi fillMaxSize, Modifier, Surface, MaterialTheme)
    val composeVersion = "1.7.5"
    implementation("androidx.compose.ui:ui:$composeVersion")
    implementation("androidx.compose.ui:ui-graphics:$composeVersion")
    implementation("androidx.compose.ui:ui-tooling-preview:$composeVersion")
    implementation("androidx.compose.material3:material3:1.3.1")
    implementation("androidx.compose.material:material-icons-extended:$composeVersion")

    // 3. Lifecycle & Navigation
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.navigation:navigation-compose:2.8.4")

    // 4. Dagger Hilt (Sửa lỗi AndroidEntryPoint)
    implementation("com.google.dagger:hilt-android:2.52")
    kapt("com.google.dagger:hilt-android-compiler:2.52")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    // 5. Firebase (Cho app Chat Realtime của mày)
    implementation(platform("com.google.firebase:firebase-bom:33.5.1"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-database-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-storage-ktx")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")

    // 6. Coil & Gson (Tải ảnh và xử lý dữ liệu)
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("com.google.code.gson:gson:2.11.0")

    // Testing
    testImplementation("junit:junit:4.13.2")
    debugImplementation("androidx.compose.ui:ui-tooling:$composeVersion")
}