package com.pantrixapp.raf.feature.signin.pages.signin.views

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.sampleOffers
import com.pantrixapp.raf.feature.signin.pages.signin.SignInContract.State

/** Every state the page is drawn in, for its previews and for the pictures its tests keep. */
internal enum class SignInSample(val label: String, val state: State) {
    Choosing("Choosing", choosing),
    Entering("Signing in", choosing.copy(isEntering = true)),
    Failed("Failed", choosing.copy(failure = ShopFailure.Server)),
    Offline("Offline", choosing.copy(failure = ShopFailure.Offline))
}

/** The four customers, the first of them chosen. */
private val choosing get() = State(sampleOffers, chosen = 1)

internal class SignInSamples : PreviewParameterProvider<SignInSample> {
    override val values = SignInSample.entries.asSequence()

    override fun getDisplayName(index: Int): String = SignInSample.entries[index].label
}
