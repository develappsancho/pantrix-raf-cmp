package com.pantrixapp.raf

import androidx.compose.ui.window.ComposeUIViewController
import com.pantrixapp.raf.di.startRaf
import com.pantrixapp.raf.shell.App
import platform.UIKit.UIViewController

/** What the Swift side shows. */
@Suppress("ktlint:standard:function-naming", "FunctionNaming")
fun MainViewController(): UIViewController = ComposeUIViewController { App() }

/** Called once as the iOS app begins, before its first window. */
fun startRafOnIos() = startRaf()
