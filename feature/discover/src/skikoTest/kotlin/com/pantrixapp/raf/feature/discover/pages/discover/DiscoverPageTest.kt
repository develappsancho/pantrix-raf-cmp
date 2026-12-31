package com.pantrixapp.raf.feature.discover.pages.discover

import androidx.compose.ui.test.ExperimentalTestApi
import com.pantrixapp.raf.core.analytics.CrashReporting
import com.pantrixapp.raf.core.testing.screenTest
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.LoadWeeklyShelf
import com.pantrixapp.raf.domain.Origin
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductRepository
import com.pantrixapp.raf.domain.SessionRepository
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.WatchCustomer
import com.pantrixapp.raf.domain.sampleShelf
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverContract.Notice
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import kotlinx.coroutines.flow.flowOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalTestApi::class)
class DiscoverPageTest {
    private var source: Origin = Origin.Device(ShopFailure.Offline)

    /** Every shelf the server was asked for: a page asks for as many as there are categories in it. */
    private var asked = 0
    private val products = mock<ProductRepository> {
        everySuspend { products(any(), any()) } calls { (_: ProductCategory) ->
            asked++
            Outcome.Success(Fetched(sampleShelf, source))
        }
    }
    private val viewModel = DiscoverViewModel(
        LoadWeeklyShelf(products),
        WatchCustomer(mock<SessionRepository> { every { customers } returns flowOf(null) }),
        mock<CrashReporting> { every { didCrashLastTime } returns false }
    )

    @Test
    fun an_older_shelf_is_asked_for_again_until_the_server_gives_one() = screenTest(
        content = { DiscoverPage(viewModel, onOpen = {}) }
    ) {
        // A second is over by now.
        val once = asked
        assertEquals(Notice.Older(ShopFailure.Offline), viewModel.state.value.notice)
        mainClock.advanceTimeBy(3_000)
        waitForIdle()
        assertEquals(2 * once, asked)
        mainClock.advanceTimeBy(4_000)
        waitForIdle()
        assertEquals(2 * once, asked, "less often since")
        source = Origin.Server
        mainClock.advanceTimeBy(2_500)
        waitForIdle()
        assertEquals(3 * once, asked)
        assertNull(viewModel.state.value.notice)
        mainClock.advanceTimeBy(13_000)
        waitForIdle()
        assertEquals(3 * once, asked, "it is here")
    }
}
