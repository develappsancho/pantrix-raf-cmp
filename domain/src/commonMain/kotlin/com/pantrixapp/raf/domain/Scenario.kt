package com.pantrixapp.raf.domain

import kotlinx.coroutines.flow.StateFlow

/**
 * Something that is set in the stockroom and goes wrong in the shop, in its own place.
 *
 * @property key The name it is kept and found by, the same in Raf's three projects.
 * @property isSlowness Whether it only takes time. Anything else goes wrong.
 */
enum class Scenario(val key: String, val group: Group, val isSlowness: Boolean = false) {
    /** The kitchen's list takes three seconds. */
    SlowAnswer("slow_answer", Group.Network, isSlowness = true),

    /** A search is answered with a 500. */
    ServerError("server_error", Group.Network),

    /** A sign-in holds for one minute. */
    ExpiredSignIn("expired_sign_in", Group.Network, isSlowness = true),

    /** The app closes as the orders are opened. */
    Crash("crash", Group.Fault),

    /** It closes as a product's photo is looked at up close, in C code. */
    NativeCrash("native_crash", Group.Fault),

    /** A list that is put in another order holds the app for six seconds. */
    Freeze("freeze", Group.Fault),

    /** The bank turns every card down. */
    DeclinedCard("declined_card", Group.Fault);

    enum class Group { Network, Fault }
}

/** What is set in the stockroom. */
interface ScenarioRepository {
    /** What is set, or null for the moment until it is read as the app is opened. */
    val scenarios: StateFlow<Set<Scenario>?>

    suspend fun set(scenario: Scenario, isOn: Boolean)

    suspend fun clear()
}

/** Where in the shop something may happen that no request brings. */
enum class StageMark { OrdersOpened, PhotoOpened, ListReordered }

/** Hears that the shop has come to a mark, and has happen there what the stockroom has set. */
fun interface Stage {
    /** It is told on the main thread, where the page is. */
    fun reach(mark: StageMark)

    companion object {
        /** A stage where nothing happens. */
        val Quiet = Stage {}
    }
}
