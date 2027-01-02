import java.io.File
import java.net.URI
import java.security.MessageDigest
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.seniorenbeheerder"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.seniorenbeheerder"
        minSdk = 23
        targetSdk = 36
        versionCode = 5
        versionName = "1.4"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Telegram API credentials: read from telegram.properties (git-ignored), same format as in the
    // launcher (apiId=..., apiHash=...). Without it the app builds normally and works over SMS only.
    val telegramProps = Properties().apply {
        val f = rootProject.file("telegram.properties")
        if (f.exists()) f.inputStream().use { load(it) }
    }
    defaultConfig {
        buildConfigField("int", "TELEGRAM_API_ID", (telegramProps.getProperty("apiId") ?: "0").trim().ifEmpty { "0" })
        buildConfigField("String", "TELEGRAM_API_HASH", "\"" + (telegramProps.getProperty("apiHash") ?: "").trim() + "\"")
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
    }

    sourceSets.getByName("main").jniLibs.srcDir(File(rootProject.projectDir, "app/build/tdlib/jniLibs"))

    // Compress libtdjson.so inside the APK (much smaller download; extracted at install)
    packaging { jniLibs { useLegacyPackaging = true } }

    signingConfigs {
        create("release") {
            val keystoreFile = file("../keystore/release.keystore")
            if (keystoreFile.exists()) {
                storeFile = keystoreFile
                storePassword = System.getenv("KEYSTORE_PASSWORD") ?: project.findProperty("KEYSTORE_PASSWORD")?.toString()
                keyAlias = System.getenv("KEY_ALIAS") ?: project.findProperty("KEY_ALIAS")?.toString()
                keyPassword = System.getenv("KEY_PASSWORD") ?: project.findProperty("KEY_PASSWORD")?.toString()
            }
        }
    }

    buildTypes {
        // What users get is always this one, never `debug`: a debug build lets a connected computer read the helper
        // PIN and the Telegram session. Without keystore/release.keystore it is signed with this computer's debug
        // key, as versions 1.0-1.2 were: only a build with the same key installs over them. Keep a copy of that key.
        release {
            isMinifyEnabled = false
            isDebuggable = false
            signingConfig = signingConfigs.getByName(if (file("../keystore/release.keystore").exists()) "release" else "debug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            if (file("../keystore/release.keystore").exists()) {
                signingConfig = signingConfigs.getByName("release")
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

    // Screen tests (src/test/.../ui/ScreensFitTest.kt) run the real screens on the computer with Robolectric.
    testOptions {
        unitTests.isIncludeAndroidResources = true
        unitTests.all {
            it.maxHeapSize = "2g"
            it.maxParallelForks = minOf(3, Runtime.getRuntime().availableProcessors() / 2).coerceAtLeast(1)
            it.systemProperty("uiShots", layout.buildDirectory.dir("ui-shots").get().asFile.path)
        }
    }
}

// Downloads the prebuilt TDLib (libtdjson.so) at a pinned version and verifies its SHA-256
// (same version as the launcher).
val tdlibVersion = "v1.8.65"
val tdlibSha256 = "eb777d3e7baedeb02871c691b2090daa1bc51baf9215a81bc55bf54edb76df2b"
val fetchTdlib by tasks.registering {
    val archive = layout.buildDirectory.file("tdlib/jniLibs.tar.gz")
    val outDir = layout.buildDirectory.dir("tdlib/jniLibs")
    outputs.dir(outDir)
    doLast {
        val f = archive.get().asFile
        f.parentFile.mkdirs()
        fun sha(file: File) = MessageDigest.getInstance("SHA-256")
            .digest(file.readBytes()).joinToString("") { "%02x".format(it) }
        if (!f.exists() || sha(f) != tdlibSha256) {
            URI("https://github.com/up9cloud/android-libtdjson/releases/download/$tdlibVersion/jniLibs.tar.gz")
                .toURL().openStream().use { i -> f.outputStream().use { o -> i.copyTo(o) } }
        }
        check(sha(f) == tdlibSha256) { "TDLib archive SHA-256 mismatch" }
        copy {
            from(tarTree(resources.gzip(f))) { include("jniLibs/arm64-v8a/**", "jniLibs/armeabi-v7a/**"); eachFile { relativePath = RelativePath(true, *relativePath.segments.drop(1).toTypedArray()) }; includeEmptyDirs = false }
            into(outDir)
        }
    }
}
tasks.named("preBuild") { dependsOn(fetchTdlib) }

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.adaptive.navigation.suite)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.work.runtime.ktx)
    implementation("org.osmdroid:osmdroid-android:6.1.18")
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}