import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.raf.app.desktop)
}

compose.desktop {
    application {
        mainClass = "com.pantrixapp.raf.MainKt"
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
