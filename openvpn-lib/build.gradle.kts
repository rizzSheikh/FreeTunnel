// Builds the ics-openvpn submodule (openvpn/) as a library, without editing it.
// Only its "skeleton" flavour: the OpenVPN 2 engine with no UI and no OpenVPN 3 (so no SWIG).
plugins {
    alias(libs.plugins.android.library)
}

val upstream = "../openvpn/main"

// Upstream's CMakeLists skips OpenVPN 3 only if the native output path matches
// "build/intermediates/cmake/.*skeleton.*/", which AGP's default layout no longer does.
layout.buildDirectory = file("build/intermediates/cmake/skeleton")

android {
    namespace = "de.blinkt.openvpn"
    compileSdk {
        version = release(37)
    }
    ndkVersion = "30.0.14904198" // the one upstream builds with

    defaultConfig {
        minSdk = 26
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
            java.directories.addAll(listOf("$upstream/src/main/java", "$upstream/src/skeleton/java"))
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
    implementation(libs.androidx.core.ktx)
}

// build/ovpnassets is filled by the native build, so package the assets only after it has run.
tasks.configureEach {
    Regex("merge(Skeleton(?:Debug|Release))Assets").matchEntire(name)?.let {
        dependsOn("externalNativeBuild${it.groupValues[1]}")
    }
}
