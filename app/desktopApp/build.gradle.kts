import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.raf.app.desktop)
    alias(libs.plugins.desktop.e2e)
}

compose.desktop {
    application {
        mainClass = "com.pantrixapp.raf.MainKt"
        // The Pantrix server and the key of `local.properties`. `Main.kt` reads them.
        jvmArgs("-Draf.pantrix.url=${pantrixUrlHere.get()}", "-Draf.pantrix.key=${pantrixKey.get()}")
        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "Raf CMP"
            packageVersion = "1.0.0"
            // What the packaged Java has to bring along: Ktor's client is the JDK's own.
            modules("java.net.http", "jdk.unsupported")
            macOS { bundleID = "com.pantrixapp.raf.cmp" }
        }
    }
}

// ./gradlew :app:desktopApp:desktopE2e takes the app through the flows in app/maestro, which Maestro runs on the phones.
desktopE2e {
    env.put("APP_ID", "com.pantrixapp.raf.cmp")
    parallel = 3
}
