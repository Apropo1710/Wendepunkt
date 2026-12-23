plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "de.wendepunkt.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "de.wendepunkt.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 4
        versionName = "1.0.3"
    }

    signingConfigs {
        // Der private Schlüssel liegt nie im Git: CI liest ihn aus den WENDEPUNKT_*-Secrets nach RUNNER_TEMP.
        create("release") {
            storeFile = file(System.getenv("WENDEPUNKT_KEYSTORE_PATH") ?: "release.keystore")
            storePassword = System.getenv("WENDEPUNKT_STORE_PASSWORD")
            keyAlias = System.getenv("WENDEPUNKT_KEY_ALIAS")
            keyPassword = System.getenv("WENDEPUNKT_KEY_PASSWORD")
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

// Jede Version braucht einen Eintrag in assets/changelog.md (wird in den Einstellungen angezeigt).
val changelogFile = file("src/main/assets/changelog.md")
val changelogVersion = android.defaultConfig.versionName ?: error("versionName fehlt")
val checkChangelog by tasks.registering {
    inputs.file(changelogFile)
    inputs.property("version", changelogVersion)
    doLast {
        val heading = Regex("^## " + Regex.escape(changelogVersion) + "( |$)", RegexOption.MULTILINE)
        if (!heading.containsMatchIn(changelogFile.readText())) {
            throw GradleException("Kein Changelog-Eintrag für Version " + changelogVersion + " in app/src/main/assets/changelog.md")
        }
    }
}
tasks.named("preBuild") { dependsOn(checkChangelog) }

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.09.03"))
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    testImplementation("junit:junit:4.13.2")
}
