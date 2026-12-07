import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose)
}

// The version of the app. The packages and BuildConfig read it from here.
val appVersion = "1.1.0"

// The desktop has no Android BuildConfig. This task writes the same object.
val buildConfigDir = layout.buildDirectory.dir("generated/buildconfig")
val generateBuildConfig by tasks.registering {
    val version = appVersion
    val out = buildConfigDir
    inputs.property("version", version)
    outputs.dir(out)
    doLast {
        val file = out.get().file("io/github/stivengjekaj/zettastream/BuildConfig.kt").asFile
        file.parentFile.mkdirs()
        file.writeText(
            """
            |package io.github.stivengjekaj.zettastream
            |
            |object BuildConfig {
            |    const val VERSION_NAME = "$version"
            |    const val SEED_SOURCES = ""
            |}
            |""".trimMargin(),
        )
    }
}

kotlin {
    // Temurin, because Compose does not package with the JDK of Homebrew.
    jvmToolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
        vendor.set(JvmVendorSpec.ADOPTIUM)
    }
    sourceSets.main {
        kotlin.srcDir(generateBuildConfig.map { buildConfigDir.get() })
    }
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation(libs.kotlinx.coroutines.swing)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    // The XMLTV reader uses XmlPullParser. Android has it, and kxml2 gives it on the desktop.
    implementation(libs.kxml2)
    // The player. vlcj drives the libvlc of VLC.
    implementation(libs.vlcj)
    implementation(libs.libtorrent4j)
    // Each package holds the torrent library of its own system only.
    val os = System.getProperty("os.name").lowercase()
    when {
        os.startsWith("mac") -> implementation(libs.libtorrent4j.macos)
        os.startsWith("windows") -> implementation(libs.libtorrent4j.windows)
        else -> implementation(libs.libtorrent4j.linux)
    }

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
}

compose.desktop {
    application {
        mainClass = "io.github.stivengjekaj.zettastream.MainKt"
        // Package with the Temurin JDK of the toolchain, not with the JDK that runs Gradle.
        javaHome = javaToolchains.launcherFor {
            languageVersion.set(JavaLanguageVersion.of(21))
            vendor.set(JvmVendorSpec.ADOPTIUM)
        }.get().metadata.installationPath.asFile.absolutePath
        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb, TargetFormat.AppImage)
            packageName = "ZettaStream"
            packageVersion = appVersion
            vendor = "Stiven Gjekaj"
            description = "Anime, movies, series, and live TV from your Stremio addons and IPTV playlists"
            copyright = "Copyright 2026 Stiven Gjekaj. GPL-3.0-or-later."
            licenseFile.set(rootProject.file("LICENSE"))
            // The HTTP server of the header proxy, and the elliptic curves of TLS.
            modules("java.instrument", "jdk.httpserver", "jdk.unsupported", "jdk.crypto.ec")
            // A package holds the files of resources/common and of resources/<system>, such as a copy of VLC.
            appResourcesRootDir.set(project.layout.projectDirectory.dir("resources"))
            macOS {
                bundleID = "io.github.stivengjekaj.zettastream"
                appCategory = "public.app-category.entertainment"
                iconFile.set(project.file("icons/icon.icns"))
            }
            windows {
                iconFile.set(project.file("icons/icon.ico"))
                menu = true
                shortcut = true
                dirChooser = true
                // Windows finds the installed version by this ID, so that a new version replaces it.
                upgradeUuid = "86389185-4dde-40ac-a88a-96a7e56cd975"
            }
            linux {
                iconFile.set(project.file("icons/icon.png"))
                shortcut = true
                menuGroup = "AudioVideo"
                appCategory = "Video"
            }
        }
    }
}
