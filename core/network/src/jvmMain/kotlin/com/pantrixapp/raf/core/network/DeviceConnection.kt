package com.pantrixapp.raf.core.network

import java.net.NetworkInterface
import java.net.SocketException

/** The connection of a computer: whether any of its networks has given it an address others can reach. */
class DeviceConnection : Connection {
    override fun isUp(): Boolean = try {
        NetworkInterface.networkInterfaces().anyMatch { network ->
            network.isUp &&
                !network.isLoopback &&
                network.inetAddresses().anyMatch { !it.isLinkLocalAddress && !it.isLoopbackAddress }
        }
    } catch (_: SocketException) {
        // The networks cannot be looked at: the server is what is away.
        true
    }
}
