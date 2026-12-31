package com.pantrixapp.raf.data

import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.Scenario
import com.pantrixapp.raf.domain.StageMark
import io.ktor.client.request.HttpRequestBuilder
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.time.TimeSource

/** What a scenario has happen in the shop while it is set. A new one is a new class here, and no other changes. */
internal interface StagedScenario {
    val scenario: Scenario

    /** The status a search is answered with before it is made, for one that is a failure. */
    val searchDetour: Int? get() = null

    /** How long a sign-in holds, in minutes, or null for as long as it always does. */
    val signInLife: Int? get() = null

    /** Changes what the server is asked in place of a question of the shop's. */
    fun stage(request: HttpRequestBuilder) = Unit

    /** What happens as the shop comes to a mark. */
    fun reach(mark: StageMark) = Unit
}

/** The kitchen's list, held back by the server itself. */
internal data object SlowKitchen : StagedScenario {
    override val scenario = Scenario.SlowAnswer

    override fun stage(request: HttpRequestBuilder) {
        if (request.url.pathSegments.last() == ProductCategory.Kitchen.key) {
            request.url.parameters.append("delay", "3000")
        }
    }
}

internal data object FailingSearch : StagedScenario {
    override val scenario = Scenario.ServerError
    override val searchDetour = 500
}

internal data object ShortSignIn : StagedScenario {
    override val scenario = Scenario.ExpiredSignIn
    override val signInLife = 1
}

/** The bank's address that says yes is changed for the one that says no. */
internal data object DecliningBank : StagedScenario {
    override val scenario = Scenario.DeclinedCard

    override fun stage(request: HttpRequestBuilder) {
        val path = request.url.pathSegments
        if (path.takeLast(2) == listOf("http", "${LivePaymentRepository.ACCEPTED}")) {
            request.url.pathSegments = path.dropLast(1) + "${LivePaymentRepository.DECLINED}"
        }
    }
}

/**
 * An order whose date cannot be read closes the app as the orders are opened.
 *
 * @param act What happens. A test gives one of its own, to live on.
 */
internal class BrokenOrder(private val act: () -> Unit) : StagedScenario {
    override val scenario = Scenario.Crash

    override fun reach(mark: StageMark) {
        if (mark == StageMark.OrdersOpened) act()
    }

    companion object {
        fun readBrokenDate() {
            Instant.parse("2026-13-45T00:00:00Z")
        }
    }
}

/**
 * C code writes to a photo it was not given.
 *
 * @param act The same as in [BrokenOrder].
 */
internal class BrokenPhoto(private val act: () -> Unit) : StagedScenario {
    override val scenario = Scenario.NativeCrash

    override fun reach(mark: StageMark) {
        if (mark == StageMark.PhotoOpened) act()
    }
}

/** The main thread puts a list in order, and does nothing else meanwhile. */
internal class HeldOrdering(private val act: () -> Unit = ::holdThread) : StagedScenario {
    override val scenario = Scenario.Freeze

    override fun reach(mark: StageMark) {
        if (mark == StageMark.ListReordered) act()
    }

    private companion object {
        /** Longer than the five seconds after which Android asks whether to close the app. */
        private val Held = 6.seconds

        /** It is kept at work: a browser has no way to put its one thread to sleep. */
        fun holdThread() {
            val began = TimeSource.Monotonic.markNow()
            while (began.elapsedNow() < Held) Unit
        }
    }
}
