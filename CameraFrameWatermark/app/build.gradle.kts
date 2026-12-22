plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

import java.util.Base64

// Logo and launcher-icon images are stored in ../encoded-assets as Base64 text
// files named "<res-folder>__<file-name>.b64" (e.g. drawable-nodpi__logo_nikon.png.b64).
// This task decodes them into a generated res directory before resources are processed.
val encodedAssetsDir = layout.projectDirectory.dir("../encoded-assets")
val generatedResDir = layout.buildDirectory.dir("generated/encodedRes")
val decodeEncodedAssets by tasks.registering {
    inputs.dir(encodedAssetsDir)
    outputs.dir(generatedResDir)
    doLast {
        val outRoot = generatedResDir.get().asFile
        outRoot.deleteRecursively()
        outRoot.mkdirs()
        encodedAssetsDir.asFile.listFiles { file -> file.name.endsWith(".b64") }
            ?.sortedBy { it.name }
            ?.forEach { file ->
                val parts = file.name.removeSuffix(".b64").split("__", limit = 2)
                require(parts.size == 2) { "Bad encoded asset name: ${file.name}" }
                val target = File(outRoot, "${parts[0]}/${parts[1]}")
                target.parentFile.mkdirs()
                target.writeBytes(Base64.getMimeDecoder().decode(file.readText()))
            }
    }
}

android {
    namespace = "com.kris.cameraframe"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.kris.cameraframe"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "1.1.0"
    }
    sourceSets {
        getByName("main") {
            res.srcDir(generatedResDir)
        }
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

// Make sure the encoded images are decoded before any resource processing runs.
tasks.matching { task ->
    task.name == "preBuild" ||
        (task.name.startsWith("merge") && task.name.endsWith("Resources")) ||
        (task.name.startsWith("process") && task.name.endsWith("Resources")) ||
        (task.name.startsWith("package") && task.name.endsWith("Resources")) ||
        task.name.startsWith("generate") && task.name.endsWith("RFile")
}.configureEach {
    dependsOn(decodeEncodedAssets)
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.exifinterface:exifinterface:1.3.7")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
