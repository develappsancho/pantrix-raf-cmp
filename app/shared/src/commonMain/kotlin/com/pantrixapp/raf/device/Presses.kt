package com.pantrixapp.raf.device

import com.pantrixapp.raf.core.analytics.Press
import com.pantrixapp.raf.core.analytics.PressTracking
import com.pantrixui.foundation.analytics.PantrixAnalytics
import com.pantrixui.foundation.analytics.PantrixUiEvent

/** Hands every press Pantrix UI tells of to who measures. No button of Raf's is measured by hand. */
internal class Presses(private val presses: PressTracking) : PantrixAnalytics {
    override fun track(event: PantrixUiEvent) {
        val press = event.toPress() ?: return
        presses.track(press)
    }
}

/** The press an event is, or null for what came of one, or by itself: a sheet that opened, a notice that went. */
internal fun PantrixUiEvent.toPress(): Press? {
    val kind = when {
        action in ByItself || props["via"] in ByItself -> return null
        action == "focus" -> Press.Kind.Focus
        else -> Press.Kind.Click
    }
    val told = buildMap {
        put("component", component)
        if (action != "click") put("action", action)
        putAll(props)
    }
    return Press(kind, element = testTag?.replace(LastFour, "") ?: component, told)
}

private val ByItself = setOf("open", "show", "autoRefresh", "auto", "timeout")

/** What a card is known by in the tag of its row: nothing of a card's number is told. */
private val LastFour = Regex("(?<=_card|_delete)_\\d{4}$")
