package com.pantrixapp.raf.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/** The connection as Android knows it. */
class DeviceConnection(context: Context) : Connection {
    private val manager = context.getSystemService(ConnectivityManager::class.java)

    override fun isUp(): Boolean {
        val manager = manager ?: return true
        val capabilities = manager.getNetworkCapabilities(manager.activeNetwork)
        return capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    }
}
