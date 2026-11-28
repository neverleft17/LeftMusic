plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.music.bitchord.shared"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    sourceSets {
        getByName("main") {
            kotlin.directories.addAll(listOf("src/commonMain/kotlin", "src/jvmSharedMain/kotlin"))
        }
        getByName("test") {
            kotlin.directories.addAll(listOf("src/commonTest/kotlin", "src/jvmTest/kotlin"))
        }
    }
}

dependencies {
    compileOnly("com.microsoft.onnxruntime:onnxruntime:1.20.0")
    api("io.ktor:ktor-client-core:3.5.2")
    api("io.ktor:ktor-client-okhttp:3.5.2")
    api("io.ktor:ktor-client-websockets:3.5.2")
    api("io.ktor:ktor-client-content-negotiation:3.5.2")
    api("io.ktor:ktor-serialization-kotlinx-json:3.5.2")
    api("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
    api("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
    api("org.jsoup:jsoup:1.22.2")
    api("com.github.MetrolistGroup.innertubex:innertubex:v0.7.0")
    compileOnly("com.github.TeamNewPipe:NewPipeExtractor:v0.26.3")

    testImplementation("junit:junit:4.13.2")
    testImplementation("com.squareup.okhttp3:mockwebserver:5.3.2")
}
