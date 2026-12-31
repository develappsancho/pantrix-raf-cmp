package com.pantrixapp.raf.feature.orders.pages.order.views

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.domain.Bill
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.sampleOrdered
import com.pantrixapp.raf.domain.sampleOrders
import com.pantrixapp.raf.domain.sampleTime
import com.pantrixapp.raf.feature.orders.pages.order.OrderContract.Action
import com.pantrixapp.raf.feature.orders.pages.order.OrderContract.State

/** Every state the page is drawn in, for its previews and for the pictures its tests keep. */
internal enum class OrderSample(val label: String, val state: State) {
    OnItsWay("On its way", onItsWay),
    OutToday("Out to be delivered", onItsWay.copy(now = sampleTime(30, 9))),
    Delivered("Delivered, paid at the door", onItsWay.copy(order = sampleOrders[2])),
    ToPay("To pay at the door, with shipping", onItsWay.copy(order = small)),
    Gone("One of them has left the shelf", onItsWay.copy(products = LoadState.Loaded(sampleOrdered - ProductId(49)))),
    Loading("Loading", onItsWay.copy(products = LoadState.Loading)),
    Failed("Failed", onItsWay.copy(products = LoadState.Failed(ShopFailure.Server)))
}

/** An order that has left the shelf. */
private val onItsWay
    get() = State(sampleTime(26), sampleOrders.first(), LoadState.Loaded(sampleOrdered))

/** Too little for bringing it to be free. */
private val small
    get() = sampleOrders.first().run {
        val cart = Cart(lines.takeLast(1))
        copy(lines = cart.lines, bill = Bill(cart), payment = Order.Payment.OnDelivery)
    }

@Composable
internal fun DrawnOrder(sample: OrderSample, onAction: (Action) -> Unit = {}) = OrderScreen(sample.state, onAction)

internal class OrderSamples : PreviewParameterProvider<OrderSample> {
    override val values = OrderSample.entries.asSequence()

    override fun getDisplayName(index: Int): String = OrderSample.entries[index].label
}
