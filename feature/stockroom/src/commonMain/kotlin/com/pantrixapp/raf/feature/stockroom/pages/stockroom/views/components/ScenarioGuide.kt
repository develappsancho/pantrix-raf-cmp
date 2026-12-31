package com.pantrixapp.raf.feature.stockroom.pages.stockroom.views.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.pantrixapp.raf.domain.Scenario
import com.pantrixapp.raf.feature.stockroom.StockroomWords
import com.pantrixapp.raf.feature.stockroom.stockroomWords

/**
 * What is told of a scenario: what to do, what the SDK sends, and where it is seen in Pantrix Console.
 *
 * @property events The events, by their names in the console.
 * @property page The page of the shop they belong to.
 * @property console The console's pages, and what to look at in each.
 */
internal class ScenarioGuide(
    val steps: List<Note>,
    val events: List<String>,
    val page: String,
    val console: List<Note>
) {
    /** @property isFault Whether this is where the app goes wrong. */
    class Note(val title: String, val words: String, val isFault: Boolean = false)
}

@Composable
@ReadOnlyComposable
internal fun Scenario.Group.title(): String = when (this) {
    Scenario.Group.Network -> stockroomWords.current.network
    Scenario.Group.Fault -> stockroomWords.current.faults
}

@Composable
@ReadOnlyComposable
internal fun Scenario.title(): String = stockroomWords.current.run {
    when (this@title) {
        Scenario.SlowAnswer -> slowAnswer
        Scenario.ServerError -> serverError
        Scenario.ExpiredSignIn -> expired
        Scenario.Crash -> crash
        Scenario.NativeCrash -> native
        Scenario.Freeze -> freeze
        Scenario.DeclinedCard -> declined
    }
}

/** What it does, in one line. */
@Composable
@ReadOnlyComposable
internal fun Scenario.words(): String = stockroomWords.current.run {
    when (this@words) {
        Scenario.SlowAnswer -> slowAnswerWords
        Scenario.ServerError -> serverErrorWords
        Scenario.ExpiredSignIn -> expiredWords
        Scenario.Crash -> crashWords
        Scenario.NativeCrash -> nativeWords
        Scenario.Freeze -> freezeWords
        Scenario.DeclinedCard -> declinedWords
    }
}

/** What is written on the button that sets it and goes where it happens. */
@Composable
@ReadOnlyComposable
internal fun Scenario.playWords(): String = stockroomWords.current.run {
    when (this@playWords) {
        Scenario.SlowAnswer -> playSlowAnswer
        Scenario.ServerError -> playServerError
        Scenario.ExpiredSignIn -> playExpired
        Scenario.Crash -> playCrash
        Scenario.NativeCrash -> playNative
        Scenario.Freeze -> playFreeze
        Scenario.DeclinedCard -> playDeclined
    }
}

/** @param customerId Who is in the shop, by the name to look for in the console, or null for a guest. */
internal fun Scenario.guide(words: StockroomWords, customerId: String?): ScenarioGuide = when (this) {
    Scenario.SlowAnswer -> words.slowAnswer()
    Scenario.ServerError -> words.serverError()
    Scenario.ExpiredSignIn -> words.expiredSignIn()
    Scenario.Crash -> words.crash(customerId)
    Scenario.NativeCrash -> words.nativeCrash()
    Scenario.Freeze -> words.freeze()
    Scenario.DeclinedCard -> words.declinedCard()
}

private typealias Note = ScenarioGuide.Note

private const val REQUEST = "http"
private const val HANDLED = "non_fatal_exception"
private const val CLOSED = "fatal_exception"

private fun StockroomWords.setRed() = Note(setIt, setRed)

private fun StockroomWords.reopenIt() = Note(reopen, reopenWords)

private fun StockroomWords.slowAnswer() = ScenarioGuide(
    steps = listOf(
        Note(setIt, setAmber),
        Note(openKitchen, openKitchenWords),
        Note(goToProduct, goToProductWords)
    ),
    events = listOf(REQUEST),
    page = pageKitchen,
    console = listOf(Note(network, networkTime), Note(sessions, sessionsRequest))
)

private fun StockroomWords.serverError() = ScenarioGuide(
    steps = listOf(setRed(), Note(look, lookWords), Note(again, againWords)),
    events = listOf(REQUEST, HANDLED),
    page = pageSearch,
    console = listOf(Note(network, networkStatus), Note(crashes, crashesAsHandled))
)

private fun StockroomWords.expiredSignIn() = ScenarioGuide(
    steps = listOf(
        Note(setIt, setSignIn),
        Note(waitMinute, waitMinuteWords),
        Note(openAccount, openAccountWords)
    ),
    events = listOf(REQUEST),
    page = pageAccount,
    console = listOf(Note(network, networkRenewal), Note(networkRequest, networkRequestWords))
)

private fun StockroomWords.crash(customerId: String?) = ScenarioGuide(
    steps = listOf(
        setRed(),
        Note(openOrders, openOrdersWords),
        Note(closes, closesWords, isFault = true),
        reopenIt()
    ),
    events = listOf(CLOSED),
    page = pageOrders,
    console = listOf(
        Note(crashes, crashesStack),
        Note(sessions, sessionsCrash),
        Note(users, if (customerId == null) usersByStockroom else usersByName(customerId))
    )
)

private fun StockroomWords.nativeCrash() = ScenarioGuide(
    steps = listOf(
        setRed(),
        Note(openPhoto, openPhotoWords),
        Note(closes, closesNativeWords, isFault = true),
        reopenIt()
    ),
    events = listOf(CLOSED, "SIGSEGV"),
    page = pagePhoto,
    console = listOf(Note(crashes, crashesSignal))
)

private fun StockroomWords.freeze() = ScenarioGuide(
    steps = listOf(
        setRed(),
        Note(reorder, reorderWords, isFault = true),
        Note(touch, touchWords),
        Note(wait, waitWords)
    ),
    events = listOf("anr"),
    page = pageKitchen,
    console = listOf(Note(crashes, crashesFreeze), Note(performance, performanceWords))
)

private fun StockroomWords.declinedCard() = ScenarioGuide(
    steps = listOf(setRed(), Note(pay, payWords), Note(otherCard, otherCardWords)),
    events = listOf(REQUEST, HANDLED, "payment_submitted"),
    page = pageCheckout,
    console = listOf(Note(funnels, funnelsWords), Note(crashes, crashesHandled))
)
