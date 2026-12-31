package com.pantrixapp.raf.device

import com.pantrixapp.raf.core.analytics.Press
import com.pantrixui.foundation.analytics.PantrixUiEvent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PressesTest {
    private fun event(component: String, action: String, tag: String?, vararg props: Pair<String, String>) =
        PantrixUiEvent(component, action, tag, screen = null, props.toMap()).toPress()

    @Test
    fun `a press is known by its tag and a field that is written in by the keyboard it takes`() {
        val pay = Press(Press.Kind.Click, "checkout.Button_pay", mapOf("component" to "Button", "variant" to "Solid"))
        assertEquals(pay, event("Button", "click", "checkout.Button_pay", "variant" to "Solid"))
        val switch = mapOf("component" to "Switch", "action" to "toggle", "checked" to "true")
        assertEquals(
            Press(Press.Kind.Click, "account.Switch_measuring", switch),
            event("Switch", "toggle", "account.Switch_measuring", "checked" to "true")
        )
        assertEquals(Press.Kind.Focus, event("FilledTextField", "focus", "checkout.FilledTextField_number")?.kind)
    }

    @Test
    fun `what nobody pressed is no press`() {
        assertNull(event("Sheet", "open", "account.Sheet_language"))
        assertNull(event("SnackbarHost", "dismiss", tag = null, "via" to "timeout"))
    }

    @Test
    fun `nothing of a card's number is told`() {
        assertEquals("checkout.ListItem_card", event("ListItem", "click", "checkout.ListItem_card_4242")?.element)
        assertEquals("cards.IconButton_delete", event("IconButton", "click", "cards.IconButton_delete_0002")?.element)
        assertEquals("discover.Card_product_47", event("Card", "click", "discover.Card_product_47")?.element)
    }
}
