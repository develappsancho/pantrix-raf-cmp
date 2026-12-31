package com.pantrixapp.raf.feature.orders.pages.orders.views

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.sampleOrdered
import com.pantrixapp.raf.domain.sampleOrders
import com.pantrixapp.raf.domain.sampleTime
import com.pantrixapp.raf.feature.orders.pages.order.views.OrderSample
import com.pantrixapp.raf.feature.orders.pages.order.views.OrderScreen
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersContract.Action
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersContract.Filter
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersContract.State

/** Every state the page is drawn in, for its previews and for the pictures its tests keep. */
internal enum class OrdersSample(val label: String, val state: State) {
    Filled("Filled", filled),
    OnTheWay("On the way", filled.copy(filter = Filter.OnTheWay)),
    NoneOnTheWay("None on the way", filled.copy(now = sampleTime(31), filter = Filter.OnTheWay)),
    NoneDelivered("None delivered", filled.copy(orders = sampleOrders.take(1), filter = Filter.Delivered)),
    Empty("Empty", State(sampleTime(26), orders = emptyList())),
    Loading("Loading", State(sampleTime(26))),
    Failed("Failed", filled.copy(products = LoadState.Failed(ShopFailure.Server)))
}

/** Three orders, looked at on the day the latest was placed. */
private val filled get() = State(sampleTime(26), sampleOrders, LoadState.Loaded(sampleOrdered))

/** The page with the order the app puts beside it. */
@Composable
internal fun DrawnOrders(sample: OrdersSample, chosen: String? = null, onAction: (Action) -> Unit = {}) =
    OrdersScreen(sample.state, onAction, chosen) { id ->
        val one = OrderSample.OnItsWay.state.copy(order = sampleOrders.first { it.id == id })
        OrderScreen(one, {}, isBesideOrders = true)
    }

internal class OrdersSamples : PreviewParameterProvider<OrdersSample> {
    override val values = OrdersSample.entries.asSequence()

    override fun getDisplayName(index: Int): String = OrdersSample.entries[index].label
}
