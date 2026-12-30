package com.pantrixapp.raf.feature.account.pages.account.views

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.Appearance
import com.pantrixapp.raf.domain.Preferences
import com.pantrixapp.raf.domain.sampleCustomer
import com.pantrixapp.raf.domain.sampleNewcomer
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Action
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Pane
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Question
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Sheet
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.State
import com.pantrixapp.raf.feature.account.pages.cards.views.CardsSample
import com.pantrixapp.raf.feature.account.pages.cards.views.CardsScreen

/** Every state the page is drawn in, for its previews and for the pictures its tests keep. */
internal enum class AccountSample(val label: String, val state: State) {
    SignedIn("Signed in", emily),
    Newcomer("No orders yet", emily.copy(customer = sampleNewcomer, orderCount = 0)),
    Guest("A guest", emily.copy(customer = null)),
    Waiting("Not known yet", emily.copy(customer = null, isKnown = false)),
    NotMeasured("Not measured", emily.copy(preferences = Preferences(Appearance.Light))),
    Languages("Choosing a language", emily.copy(sheet = Sheet.Language(AppLanguage.English))),
    Looks("Choosing how light it is", emily.copy(sheet = Sheet.Look(Appearance.Light))),
    Measured("What is measured", emily.copy(sheet = Sheet.Measured)),
    SigningOut("Asked before signing out", emily.copy(question = Question.SignOut)),
    Stopping("Asked before the measuring stops", emily.copy(question = Question.StopMeasuring)),
    Cards("The cards chosen", emily.copy(pane = Pane.Cards))
}

/** Emily's account, measured and light. */
private val emily
    get() = State(
        customer = sampleCustomer,
        isKnown = true,
        orderCount = 3,
        cardCount = 2,
        preferences = Preferences(Appearance.Light, allowsMeasuring = true),
        version = "1.0.0"
    )

/** The page with the cards the app puts beside it. */
@Composable
internal fun DrawnAccount(sample: AccountSample, onAction: (Action) -> Unit = {}) =
    AccountScreen(sample.state, onAction) { CardsScreen(CardsSample.Known.state, {}, isBesideAccount = true) }

internal class AccountSamples : PreviewParameterProvider<AccountSample> {
    override val values = AccountSample.entries.asSequence()

    override fun getDisplayName(index: Int): String = AccountSample.entries[index].label
}
