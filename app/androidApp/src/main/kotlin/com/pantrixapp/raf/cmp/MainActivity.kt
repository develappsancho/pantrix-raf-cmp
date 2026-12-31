package com.pantrixapp.raf.cmp

import android.content.pm.ApplicationInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pantrixapp.raf.shell.App
import com.pantrixapp.raf.shell.Closing
import kotlin.system.exitProcess

class MainActivity : ComponentActivity() {
    private var isClosing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val isDebug = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        setContent { App(closing = Closing.Closes(::close), isDeveloped = isDebug) }
    }

    /** What is set as the app starts, as the server its events go to, is set anew as it is opened again. */
    private fun close() {
        isClosing = true
        finishAndRemoveTask()
    }

    override fun onDestroy() {
        super.onDestroy()
        // Android would keep the app in memory, and open it as it was.
        if (isClosing) exitProcess(0)
    }
}
