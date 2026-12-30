package com.pantrixapp.raf.feature.checkout.pages.checkout.views

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.Density
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.Drawn
import com.pantrixapp.raf.core.testing.assertNothingFound
import com.pantrixapp.raf.core.testing.eachScreen
import com.pantrixapp.raf.core.testing.screenTest
import com.pantrixapp.raf.domain.AddressDraft
import com.pantrixapp.raf.domain.CardDraft
import com.pantrixapp.raf.domain.TestCard
import com.pantrixapp.raf.domain.sampleCard
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.Action
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.State
import com.pantrixapp.raf.feature.checkout.pages.ordered.views.OrderedSample
import com.pantrixapp.raf.feature.checkout.pages.ordered.views.OrderedScreen
import com.pantrixui.testing.onPantrixNode
import kotlinx.coroutines.test.TestResult
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class CheckoutScreenTest {
    private val actions = mutableListOf<Action>()

    private fun screen(state: State, test: SkikoComposeUiTest.() -> Unit) =
        screenTest(content = { CheckoutScreen(state, actions::add) }, test = test)

    /** The screen over a state that keeps what is written, as its view model does. */
    private fun written(first: State, test: SkikoComposeUiTest.(() -> State) -> Unit): TestResult {
        var state by mutableStateOf(first)
        return screenTest(
            content = {
                CheckoutScreen(
                    state,
                    onAction = { action ->
                        when (action) {
                            is Action.SetCard -> state = state.copy(card = action.draft)
                            is Action.SetAddress -> state = state.copy(address = action.draft)
                            else -> actions += action
                        }
                    }
                )
            },
            test = { test { state } }
        )
    }

    private fun SkikoComposeUiTest.node(component: String, key: String, scope: String = "checkout") =
        onPantrixNode(component, key, scope = scope)

    @Test
    fun the_page_is_laid_out_by_its_window() {
        val expected = mapOf(
            BoardWindow.Phone to CheckoutRoom.Page,
            BoardWindow.PhoneOnItsSide to CheckoutRoom.Wide,
            BoardWindow.DuoClosed to CheckoutRoom.Tight,
            BoardWindow.DuoOpen to CheckoutRoom.Wide,
            BoardWindow.DuoUpright to CheckoutRoom.Page,
            BoardWindow.DuoAsABook to CheckoutRoom.Wide,
            BoardWindow.DuoOnATable to CheckoutRoom.Tabletop,
            BoardWindow.FoldClosed to CheckoutRoom.Tight,
            BoardWindow.FoldOpen to CheckoutRoom.Wide,
            BoardWindow.FoldUpright to CheckoutRoom.Page,
            BoardWindow.FoldAsABook to CheckoutRoom.Wide,
            BoardWindow.FoldOnATable to CheckoutRoom.Tabletop,
            BoardWindow.TabletUpright to CheckoutRoom.Page,
            BoardWindow.TabletOnItsSide to CheckoutRoom.Wide,
            BoardWindow.Desktop to CheckoutRoom.Wide,
            BoardWindow.Web to CheckoutRoom.Wide
        )
        val windows = BoardWindow.entries.associateWith { it.window(Density(1f)) }
        assertEquals(expected, windows.mapValues { CheckoutRoom.of(it.value, isBesideCart = false) })
        windows.values.forEach { assertEquals(CheckoutRoom.Pane, CheckoutRoom.of(it, isBesideCart = true)) }
    }

    @Test
    fun an_address_is_chosen_or_a_new_one_written() = screen(CheckoutSample.Address.state) {
        node("Card", "address_home").assertIsSelected()
        node("Card", "address_work").assertIsNotSelected().performClick()
        node("Button", "new_address").performClick()
        node("Button", "to_card").performClick()
        node("IconButton", "back").performClick()
        val told = listOf(Action.ChooseAddress("work"), Action.WriteNewAddress, Action.ToCard, Action.Back)
        assertEquals(told, actions.toList())
        onNodeWithContentDescription("Step Address, 1 of 3").assertExists()
    }

    @Test
    fun the_first_step_is_a_way_back_from_the_second() = screen(CheckoutSample.Card.state) {
        node("Button", "to_address").performClick()
        node("Button", "pay").performClick()
        assertEquals(listOf(Action.Back, Action.Pay), actions.toList())
    }

    @Test
    fun what_is_typed_reaches_the_address_digits_alone_its_postcode() = written(CheckoutSample.NewAddress.state) {
        node("FilledTextField", "address_name").performTextInput("Summer house")
        node("FilledTextField", "address_street").performTextInput("12 Plane Street")
        node("FilledTextField", "address_city").performTextInput("Sampleton")
        node("FilledTextField", "address_postcode").performTextInput("3a4-1٢٣99")
        waitForIdle()
        assertEquals(AddressDraft("Summer house", "12 Plane Street", "Sampleton", "34123"), it().address)
    }

    @Test
    fun a_cards_number_is_read_whole_and_shown_by_its_last_digits_alone() = written(CheckoutSample.Card.state) {
        val number = node("FilledTextField", "card_number")
        onNodeWithText("•••• •••• •••• 0002").assertExists()
        number.performTextClearance()
        "42424".forEach { digit -> number.performTextInput(digit.toString()) }
        waitForIdle()
        onNodeWithText("•••• 4").assertExists()
        assertEquals("42424", it().card.number)
        number.performTextReplacement("4242 4242 4242 4242")
        node("FilledTextField", "card_expiry").performTextReplacement("0131")
        node("FilledSecureTextField", "card_code").performTextReplacement("1234")
        waitForIdle()
        onNodeWithText("01 / 31").assertExists()
        assertEquals(CardDraft("4242424242424242", "0131", "123"), it().card)
    }

    @Test
    fun what_is_wrong_with_a_card_is_told_where_it_is_and_is_not_paid_with() = screen(CheckoutSample.CardWrong.state) {
        onNodeWithText("It is too short: it has 16 digits").assertExists()
        onNodeWithText("It is over").assertExists()
        onNodeWithText("It has three digits").assertExists()
        node("Button", "pay").assertIsNotEnabled()
    }

    @Test
    fun a_real_card_is_told_what_to_write_instead() = screen(CheckoutSample.RealCard.state) {
        onNodeWithText("Do not write a real card. A test card is 4242 4242 4242 4242").assertExists()
    }

    @Test
    fun what_is_wrong_with_an_address_is_told_where_it_is() = screen(CheckoutSample.NewAddressWrong.state) {
        onNodeWithText("Write the street and the number").assertExists()
        onNodeWithText("It has five digits").assertExists()
        onNodeWithText("Give it a name").assertDoesNotExist()
    }

    @Test
    fun a_saved_card_is_chosen_or_another_one_written() = screen(CheckoutSample.SavedCards.state) {
        node("Card", "card_1200").assertIsSelected()
        onNodeWithContentDescription("•••• 0002, Good until 12 / 30, turned down").performClick()
        node("Button", "another_card").performClick()
        assertEquals("0002", (actions[0] as Action.ChooseCard).card.lastFour)
        assertEquals(Action.WriteCard, actions[1])
    }

    @Test
    fun a_card_that_is_turned_down_leaves_the_other_ways_to_pay() = screen(CheckoutSample.Declined.state) {
        onNodeWithTag("declined").assertIsDisplayed()
        onNodeWithText("The bank turned this card down").assertExists()
        node("ListItem", "saved_card").performScrollTo().performClick()
        node("ListItem", "on_delivery").performScrollTo().performClick()
        node("Button", "pay").assertIsEnabled().performClick()
        node("Button", "to_cart").performClick()
        val told = listOf(Action.ChooseCard(sampleCard), Action.PayOnDelivery, Action.Pay, Action.Leave)
        assertEquals(told, actions.toList())
    }

    @Test
    fun another_number_is_not_the_one_the_bank_said_no_to() =
        screen(CheckoutSample.Declined.state.copy(card = TestCard.Ready.copy(number = "42"))) {
            onNodeWithText("The bank turned this card down").assertDoesNotExist()
        }

    @Test
    fun while_the_bank_is_asked_there_is_nothing_to_press() = screen(CheckoutSample.Paying.state) {
        onNodeWithText("Taking your payment", substring = true).assertIsDisplayed()
        node("IconButton", "back").assertDoesNotExist()
        node("Button", "to_address").assertDoesNotExist()
        node("Button", "pay").assertDoesNotExist()
    }

    @Test
    fun no_answer_from_the_bank_leads_to_the_orders_first() = screen(CheckoutSample.Unanswered.state) {
        node("Button", "to_orders").performClick()
        node("Button", "pay").performClick()
        assertEquals(listOf(Action.ToOrders, Action.Pay), actions.toList())
    }

    @Test
    fun leaving_is_asked_about() = screen(CheckoutSample.Leaving.state) {
        onNodeWithText("Leave the checkout?").assertIsDisplayed()
        node("Button", "stay").performClick()
        node("Button", "leave").performClick()
        assertEquals(listOf(Action.Stay, Action.Leave), actions.toList())
    }

    @Test
    fun the_button_that_pays_is_there_in_every_window() = eachScreen(
        BoardWindow.entries.map { window -> Drawn("Card", window) { InItsPlace(CheckoutSample.Card.state, window) } }
    ) {
        val pay = node("Button", "pay")
        runCatching { pay.performScrollTo() }
        pay.assertIsDisplayed()
    }

    @Test
    fun an_order_that_was_placed_says_when_it_comes_and_leads_on(): TestResult {
        val ways = mutableListOf<String>()
        return screenTest(
            content = { OrderedScreen(OrderedSample.Paid.state, { ways += "follow" }, { ways += "shop" }) },
            test = {
                onNodeWithText("It will be at your door on Wednesday, December 30.").assertExists()
                onNodeWithText("RF-2612-01").assertExists()
                onNodeWithContentDescription("Table lamp, Black mug, Chopping board").assertExists()
                node("Button", "follow", "ordered").performClick()
                node("Button", "shop", "ordered").performClick()
                node("IconButton", "close", "ordered").performClick()
                assertEquals(listOf("follow", "shop", "shop"), ways)
            }
        )
    }

    @Test
    fun pantrix_ui_finds_nothing_wrong_in_any_state() = assertNothingFound(
        CheckoutSample.entries.map { sample -> Drawn(sample.label) { CheckoutScreen(sample.state, {}) } } +
            OrderedSample.entries.map { sample ->
                Drawn("Ordered: ${sample.label}") { OrderedScreen(sample.state, {}, {}) }
            }
    )

    @Test
    fun pantrix_ui_finds_nothing_wrong_in_any_window() = assertNothingFound(
        BoardWindow.entries.flatMap { window ->
            listOf(
                Drawn("Card", window) { InItsPlace(CheckoutSample.Card.state, window) },
                Drawn("Ordered", window) { OrderedScreen(OrderedSample.Paid.state, {}, {}) }
            )
        }
    )
}
