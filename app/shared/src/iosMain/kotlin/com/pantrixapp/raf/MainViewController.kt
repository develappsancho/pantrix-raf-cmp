package com.pantrixapp.raf

import androidx.compose.ui.window.ComposeUIViewController
import com.pantrixapp.raf.core.analytics.MeasuringTarget
import com.pantrixapp.raf.di.startRaf
import com.pantrixapp.raf.shell.App
import platform.Foundation.NSBundle
import platform.UIKit.UIViewController

/** What the Swift side shows. */
@Suppress("ktlint:standard:function-naming", "FunctionNaming")
fun MainViewController(): UIViewController = ComposeUIViewController { App() }

/** Called once as the iOS app begins, before its first window. */
fun startRafOnIos() = startRaf(builtFor())

/** The Pantrix server and the key of `Configuration/Local.xcconfig`, which Xcode writes into `Info.plist`. */
private fun builtFor(): MeasuringTarget? {
    val address = told("RafPantrixURL") ?: return null
    val key = told("RafPantrixKey") ?: return null
    return MeasuringTarget(address, key)
}

private fun told(name: String): String? =
    (NSBundle.mainBundle.objectForInfoDictionaryKey(name) as? String)?.ifBlank { null }
