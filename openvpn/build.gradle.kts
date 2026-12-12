// Everything OpenVPN: the ics-openvpn submodule (upstream/, built as is) and the app's adapter (src/).
// Only its "skeleton" flavour: the OpenVPN 2 engine with no UI and no OpenVPN 3 (so no SWIG).
plugins {
    alias(libs.plugins.android.library)
}

val upstream = "upstream/main"

// Upstream's CMakeLists skips OpenVPN 3 only if the native output path matches
// "build/intermediates/cmake/.*skeleton.*/", which AGP's default layout no longer does.
layout.buildDirectory = file("build/intermediates/cmake/skeleton")

// The one change to the engine: it lets the app build the notification (see NotificationHook).
// Applied to a copy, so the submodule stays untouched. Fails the build if upstream code moves.
abstract class PatchEngine : DefaultTask() {
    @get:InputFile
    abstract val source: RegularFileProperty

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun patch() {
        var code = source.get().asFile.readText()
        fun replace(old: String, new: String) {
            check(code.split(old).size == 2) { "Engine patch no longer applies: $old" }
            code = code.replace(old, new)
        }
        replace(
            "mNotificationManager.notify(notificationId, notification);\n\n        startForeground(",
            "if (NotificationHook.INSTALLED[0] != null)\n" +
                "            notification = NotificationHook.INSTALLED[0].build(\n" +
                "                    this, status, mProfile == null ? null : mProfile.mName, notification);\n\n" +
                "        mNotificationManager.notify(notificationId, notification);\n\n        startForeground(",
        )
        // The app may be showing its own notification, so always go to the foreground.
        replace("|| (!foregroundNotificationVisible())", "|| true")
        val file = output.file("de/blinkt/openvpn/core/OpenVPNService.java").get().asFile
        file.parentFile.mkdirs()
        file.writeText("// Modified by FreeTunnel at build time, see openvpn/build.gradle.kts.\n$code")
    }
}

val engineService = file("$upstream/src/main/java/de/blinkt/openvpn/core/OpenVPNService.java")
val patchEngine = tasks.register<PatchEngine>("patchEngine") {
    source = engineService
    output = layout.buildDirectory.dir("patched-engine")
}
androidComponents {
    onVariants { it.sources.java?.addGeneratedSourceDirectory(patchEngine, PatchEngine::output) }
}
tasks.withType<JavaCompile>().configureEach {
    val replaced = engineService // a local: the configuration cache can't store the script
    exclude { it.file == replaced }
}

android {
    namespace = "de.blinkt.openvpn"
    compileSdk {
        version = release(37)
    }
    ndkVersion = "30.0.14904198" // the one upstream builds with

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("consumer-rules.keep")
    }

    // Upstream code checks BuildConfig.FLAVOR for "skeleton".
    flavorDimensions += "implementation"
    productFlavors {
        create("skeleton") {
            dimension = "implementation"
            buildConfigField("boolean", "openvpn3", "false")
        }
    }

    sourceSets {
        getByName("main") {
            java.directories.addAll(listOf("$upstream/src/main/java", "$upstream/src/skeleton/java", "src/main/java"))
            kotlin.directories.addAll(listOf("$upstream/src/main/java", "$upstream/src/skeleton/java"))
            aidl.directories.add("$upstream/src/main/aidl")
            res.directories.addAll(listOf("$upstream/src/main/res", "$upstream/src/skeleton/res"))
            // build/ovpnassets holds binaries that the CMake build copies there (used below Android 9).
            assets.directories.addAll(listOf("$upstream/src/main/assets", "$upstream/build/ovpnassets"))
        }
    }

    externalNativeBuild {
        cmake {
            path = file("$upstream/src/main/cpp/CMakeLists.txt")
        }
    }

    buildFeatures {
        aidl = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        abortOnError = false
    }
}

dependencies {
    api(project(":vpn-provider")) // VpnController exposes Server
    api(libs.kotlinx.coroutines.android) // and StateFlow
    implementation(libs.androidx.core.ktx)
    testImplementation(libs.junit)
}

// build/ovpnassets is filled by the native build, so package the assets only after it has run.
tasks.configureEach {
    Regex("merge(Skeleton(?:Debug|Release))Assets").matchEntire(name)?.let {
        dependsOn("externalNativeBuild${it.groupValues[1]}")
    }
}
