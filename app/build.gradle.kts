plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.devtools.ksp")
}

// versionCode обязан расти при каждой сборке, иначе Android не поставит APK поверх старого.
// В CI берём номер запуска workflow, локально — 1.
val buildNumber: Int = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()

android {
    namespace = "com.example.mycycle"
    compileSdk = 34

    defaultConfig {
        // НЕ МЕНЯТЬ: от applicationId зависит, что новый билд ставится поверх старого с данными.
        applicationId = "com.example.mycycle"
        minSdk = 26
        targetSdk = 34
        versionCode = buildNumber
        versionName = "1.0.$buildNumber"
    }

    // Один и тот же ключ для всех сборок. Разные подписи = придётся удалять приложение = потеря данных.
    signingConfigs {
        create("release") {
            val ks = System.getenv("KEYSTORE_PATH")
            if (ks != null) {
                storeFile = file(ks)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    // Два варианта одного приложения:
    //  github  — APK с GitHub, прежний applicationId (обновляется поверх с данными);
    //  rustore — для магазина RuStore, свой applicationId и RuStore SDK (обновления, отзывы, пуши).
    // Для Android это РАЗНЫЕ приложения: данные переносятся файлом резервной копии.
    flavorDimensions += "store"
    productFlavors {
        create("github") {
            dimension = "store"
        }
        create("rustore") {
            dimension = "store"
            // НЕ МЕНЯТЬ после первой публикации в RuStore.
            applicationId = "ru.woomancalendar.app"
            // ID проекта пушей из консоли RuStore (секрет RUSTORE_PUSH_PROJECT_ID). Пусто — пуши выключены, остальное работает.
            manifestPlaceholders["rustorePushProjectId"] = System.getenv("RUSTORE_PUSH_PROJECT_ID") ?: ""
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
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
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.biometric:biometric:1.1.0")
    implementation("androidx.fragment:fragment-ktx:1.8.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.2")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.2")

    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")

    "rustoreImplementation"(platform("ru.rustore.sdk:bom:2026.10.01"))
    "rustoreImplementation"("ru.rustore.sdk:appupdate")
    "rustoreImplementation"("ru.rustore.sdk:review")
    "rustoreImplementation"("ru.rustore.sdk:pushclient:7.6.1")

    testImplementation("junit:junit:4.13.2")
}
