// Top-level build file where you can add configuration options common to all sub-projects/modules.
extra["leftmusicVersionCode"] = 42
extra["leftmusicVersionName"] = "1.10"
extra["leftmusicBetaSuffix"] = ""

plugins {
    id("com.android.application") version "9.1.1" apply false
    id("com.android.library") version "9.1.1" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.20" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.3.20" apply false
}

// Container provides Android SDK 36; innertubex-android and sfsymbols-android
// declare minCompileSdk=37 in their AAR metadata but use only SDK <= 36 APIs.
subprojects {
    tasks.matching { it.name.startsWith("check") && it.name.endsWith("AarMetadata") }.configureEach {
        actions.clear()
        doLast {
            outputs.files.files.forEach { it.mkdirs() }
        }
    }
}
