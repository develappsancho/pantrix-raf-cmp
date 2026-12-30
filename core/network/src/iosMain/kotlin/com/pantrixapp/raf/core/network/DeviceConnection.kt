package com.pantrixapp.raf.core.network

import platform.Network.nw_path_get_status
import platform.Network.nw_path_monitor_create
import platform.Network.nw_path_monitor_set_queue
import platform.Network.nw_path_monitor_set_update_handler
import platform.Network.nw_path_monitor_start
import platform.Network.nw_path_status_satisfied
import platform.darwin.dispatch_queue_create
import kotlin.concurrent.Volatile

/** The connection as iOS tells of it. It is up until iOS has said otherwise. */
class DeviceConnection : Connection {
    @Volatile
    private var isSatisfied = true

    private val monitor = nw_path_monitor_create()

    init {
        nw_path_monitor_set_queue(monitor, dispatch_queue_create("com.pantrixapp.raf.connection", null))
        nw_path_monitor_set_update_handler(monitor) { path ->
            isSatisfied = nw_path_get_status(path) == nw_path_status_satisfied
        }
        nw_path_monitor_start(monitor)
    }

    override fun isUp(): Boolean = isSatisfied
}
