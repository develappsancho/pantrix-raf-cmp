package com.pantrixapp.raf.device

import com.pantrixapp.raf.core.analytics.MeasuringTarget
import com.pantrixapp.raf.domain.ServerRepository

/**
 * Where what is measured goes: the server that was written in the stockroom, or the one the app was built for.
 *
 * @param builtFor The one it was built for. A build without a key has none, and measures nothing.
 * @param isMeasured Whether Pantrix's SDK measures on this platform.
 */
internal class MeasuringTargets(
    private val builtFor: MeasuringTarget?,
    private val written: ServerRepository,
    private val isMeasured: Boolean = isMeasuredHere
) {
    suspend fun current(): MeasuringTarget? {
        if (!isMeasured) return null
        return written.current()?.let { MeasuringTarget(it.address, it.key) } ?: builtFor
    }
}
