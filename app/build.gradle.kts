plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.miashs.fluentlyenglish"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.miashs.fluentlyenglish"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // Room
    implementation("androidx.room:room-runtime:2.6.1")
    annotationProcessor("androidx.room:room-compiler:2.6.1")

    // RecyclerView
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    // ===== Person 5 =====
    // WorkManager (لـ DailyReminderWorker / ReminderWorker)
    implementation("androidx.work:work-runtime:2.9.0")

    // Retrofit + Gson (لـ ChatbotHelper إذا يستخدم Retrofit)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // OkHttp (اختياري، Retrofit يعتمده تلقائياً)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
}

