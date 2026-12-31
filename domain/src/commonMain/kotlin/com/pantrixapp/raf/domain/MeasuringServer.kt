package com.pantrixapp.raf.domain

/**
 * The Pantrix server the app's events go to in place of the demo's.
 *
 * It is no data class: one writes all it holds as it is put into words.
 *
 * @property key The project's SDK key.
 */
class MeasuringServer(val address: String, val key: String) {
    /** The server's name in its address: `pantrix.example`. */
    val host: String get() = WebAddress.of(address)?.host ?: address
}

/** A server while it is written. */
data class ServerDraft(val address: String = "", val key: String = "") {
    enum class Fault {
        AddressIsNone,

        /** It begins with `http`, and the key would go open. */
        AddressIsOpen,
        KeyIsNone,

        /** The key uploads from a CI, and is never to be in an app. */
        KeyIsForCI
    }

    val isEmpty: Boolean get() = address.isEmpty() && key.isEmpty()

    /** The key is no one's to read where this is put into words. */
    override fun toString(): String = "ServerDraft($address)"

    /** The server it comes to, or null where something is wrong with it. */
    val server: MeasuringServer?
        get() = if (faults.isEmpty()) MeasuringServer(address.trim(), key.trim()) else null

    val faults: Set<Fault> get() = setOfNotNull(addressFault(), keyFault())

    private fun addressFault(): Fault? = when (WebAddress.of(address.trim())?.scheme) {
        "https" -> null
        "http" -> Fault.AddressIsOpen
        else -> Fault.AddressIsNone
    }

    private fun keyFault(): Fault? {
        val key = key.trim()
        return when {
            key.startsWith("pxu_") -> Fault.KeyIsForCI
            !key.startsWith("px_") || key.length < LEAST_KEY -> Fault.KeyIsNone
            else -> null
        }
    }

    private companion object {
        /** Shorter than this nothing stands after `px_` that could be a key. */
        const val LEAST_KEY = 8
    }
}

/** What an address on the web begins with. */
private class WebAddress(val scheme: String, val host: String) {
    companion object {
        private val Shape =
            Regex("""([a-z][a-z0-9+.-]*)://([^\s/:?#@]+)(:\d{1,5})?([/?#]\S*)?""", RegexOption.IGNORE_CASE)

        /** The address a text is, or null where it is none. */
        fun of(text: String): WebAddress? =
            Shape.matchEntire(text)?.destructured?.let { (scheme, host) -> WebAddress(scheme.lowercase(), host) }
    }
}

/** The server that was written in the stockroom. It counts from the next opening on. */
interface ServerRepository {
    /** The server, or null for the demo's. */
    suspend fun current(): MeasuringServer?

    /** @param server Null goes back to the demo's. */
    suspend fun set(server: MeasuringServer?)
}
