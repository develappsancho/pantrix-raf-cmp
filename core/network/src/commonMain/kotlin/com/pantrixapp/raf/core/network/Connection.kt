package com.pantrixapp.raf.core.network

/** Whether the device is connected to anything. */
fun interface Connection {
    fun isUp(): Boolean
}
