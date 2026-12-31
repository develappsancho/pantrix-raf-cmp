package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.read
import com.pantrixapp.raf.core.storage.write
import com.pantrixapp.raf.domain.Appearance
import com.pantrixapp.raf.domain.Preferences
import com.pantrixapp.raf.domain.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.Serializable

/**
 * What the person has set, on the device.
 *
 * @param scope As long as the app: what is set is read once, as the app is opened, and followed from then on.
 */
internal class LivePreferencesRepository(store: DocumentStore, scope: CoroutineScope) : PreferencesRepository {
    private val kept = Kept(
        read = { store.read<KeptPreferences>(NAME)?.toPreferences() ?: Preferences() },
        write = { store.write(NAME, it.toKept()) }
    )

    override val preferences: StateFlow<Preferences?> =
        kept.values.stateIn(scope, SharingStarted.Eagerly, initialValue = null)

    override suspend fun change(change: (Preferences) -> Preferences): Unit = kept.change { change(it) to Unit }

    private companion object {
        const val NAME = "preferences"
    }
}

/** What is set, as the device keeps it. What was kept before there was a question for consent has no answer to it. */
@Serializable
private data class KeptPreferences(
    val appearance: String,
    val allowsMeasuring: Boolean,
    val hasAnswered: Boolean = allowsMeasuring
)

private fun KeptPreferences.toPreferences() = Preferences(
    appearance = Appearance.entries.firstOrNull { it.name == appearance } ?: Appearance.System,
    allowsMeasuring = allowsMeasuring,
    hasAnswered = hasAnswered
)

private fun Preferences.toKept() = KeptPreferences(appearance.name, allowsMeasuring, hasAnswered)
