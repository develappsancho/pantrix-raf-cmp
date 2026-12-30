package com.pantrixapp.raf.feature.checkout.pages.ordered.views

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.designsystem.preview.BoardWindows
import com.pantrixapp.raf.core.designsystem.preview.PhonePreviews
import com.pantrixapp.raf.core.designsystem.preview.RafPreview
import com.pantrixapp.raf.core.designsystem.preview.WindowPreviews
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.sampleBought
import com.pantrixapp.raf.domain.sampleOrder
import com.pantrixapp.raf.feature.checkout.pages.ordered.OrderedContract.State

/** Every state the page is drawn in, for its previews and for the pictures its tests keep. */
internal enum class OrderedSample(val label: String, val state: State) {
    Paid("Paid with a card", State(sampleOrder, LoadState.Loaded(sampleBought))),
    AtTheDoor(
        "To pay at the door",
        State(sampleOrder.copy(payment = Order.Payment.OnDelivery), LoadState.Loaded(sampleBought))
    ),
    Loading("The products on their way", State(sampleOrder)),
    WithoutProducts("Without the products", State(sampleOrder, LoadState.Failed(ShopFailure.Offline)))
}

internal class OrderedSamples : PreviewParameterProvider<OrderedSample> {
    override val values = OrderedSample.entries.asSequence()

    override fun getDisplayName(index: Int): String = OrderedSample.entries[index].label
}

@WindowPreviews
@Composable
private fun Windows(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
    RafPreview(window) { OrderedScreen(OrderedSample.Paid.state, {}, {}) }

@PhonePreviews
@Composable
private fun States(@PreviewParameter(OrderedSamples::class) sample: OrderedSample) =
    RafPreview { OrderedScreen(sample.state, {}, {}) }

@PhonePreviews
@Composable
private fun DarkStates(@PreviewParameter(OrderedSamples::class) sample: OrderedSample) =
    RafPreview(dark = true) { OrderedScreen(sample.state, {}, {}) }

@PhonePreviews
@Composable
private fun Turkish() = RafPreview(language = AppLanguage.Turkish) { OrderedScreen(OrderedSample.Paid.state, {}, {}) }

@PhonePreviews
@Composable
private fun Arabic() = RafPreview(language = AppLanguage.Arabic) { OrderedScreen(OrderedSample.Paid.state, {}, {}) }
