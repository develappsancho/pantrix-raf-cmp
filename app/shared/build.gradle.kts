plugins {
    alias(libs.plugins.raf.app.shared)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.domain)
            implementation(projects.data)
            implementation(projects.core.analytics)
            implementation(projects.core.common)
            implementation(projects.core.designsystem)
            implementation(projects.core.navigation)
            implementation(projects.core.network)
            implementation(projects.core.photo)
            implementation(projects.core.storage)
            implementation(projects.feature.account)
            implementation(projects.feature.cart)
            implementation(projects.feature.catalog)
            implementation(projects.feature.checkout)
            implementation(projects.feature.discover)
            implementation(projects.feature.orders)
            implementation(projects.feature.product)
            implementation(projects.feature.search)
            implementation(projects.feature.signin)
            implementation(projects.feature.stockroom)

            api(libs.koin.core)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.androidx.lifecycle.viewmodel.compose)
            implementation(libs.androidx.lifecycle.viewmodel.navigation3)
            implementation(libs.androidx.navigation3.ui)
            implementation(libs.androidx.navigationevent.compose)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)
            implementation(libs.koin.compose.viewmodel)
        }
        webMain.dependencies {
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.navigation3.browser)
        }
        commonTest.dependencies {
            implementation(projects.core.testing)
            implementation(libs.koin.test)
        }
    }
}
