package com.pantrixapp.raf.feature.account.pages.consent.views

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.sampleShelf
import com.pantrixapp.raf.feature.account.pages.consent.ConsentContract.Sheet
import com.pantrixapp.raf.feature.account.pages.consent.ConsentContract.State

/** Every state the question is drawn in, for its previews and for the pictures its tests keep. */
internal enum class ConsentSample(val label: String, val state: State) {
    Asking("Asking", asking),
    Bare("The shelf not known yet", asking.copy(photos = listOf(null, null, null))),
    Measured("What is measured", asking.copy(sheet = Sheet.Measured)),
    Languages("Choosing a language", asking.copy(sheet = Sheet.Language(AppLanguage.English)))
}

private val asking
    get() = State(photos = listOf(45, 47, 65).map { number -> sampleShelf.first { it.id.number == number }.photo })

internal class ConsentSamples : PreviewParameterProvider<ConsentSample> {
    override val values = ConsentSample.entries.asSequence()

    override fun getDisplayName(index: Int): String = ConsentSample.entries[index].label
}
