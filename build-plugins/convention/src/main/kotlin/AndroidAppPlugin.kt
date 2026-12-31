import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

/** The Android app: an activity round the shared code. */
class AndroidAppPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        applyFromCatalogue("android-application")
        applyFromCatalogue("compose-compiler")
        applyFromCatalogue("pantrix-gradle")
        pluginManager.apply(QualityPlugin::class.java)

        val libs = catalogue
        extensions.configure<ApplicationExtension> {
            namespace = "$ROOT_PACKAGE.cmp"
            compileSdk {
                version = release(libs.number("android-compileSdk")) {
                    minorApiLevel = libs.number("android-compileSdkMinor")
                }
            }
            defaultConfig {
                minSdk = libs.number("android-minSdk")
                targetSdk = libs.number("android-targetSdk")
            }
            buildFeatures { compose = true }
            compileOptions {
                sourceCompatibility = JavaVersion.toVersion(JAVA)
                targetCompatibility = JavaVersion.toVersion(JAVA)
            }
            packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
        }
        tasks.withType<KotlinJvmCompile>().configureEach {
            compilerOptions.jvmTarget.set(JvmTarget.fromTarget("$JAVA"))
        }
        dependencies {
            implementation(project(":app:shared"))
            implementation(libs.library("androidx-activity-compose"))
        }
    }
}
