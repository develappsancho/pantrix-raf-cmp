package com.pantrixapp.raf.device

import androidx.compose.ui.test.ExperimentalTestApi
import com.pantrixapp.raf.core.testing.screenTest
import kotlinx.coroutines.test.TestResult
import kotlin.test.Test
import kotlin.test.assertNotNull

@OptIn(ExperimentalTestApi::class)
class DeviceTest {
    @Test
    fun the_device_says_how_it_counts_the_hours_of_a_day(): TestResult {
        var isBy24: Boolean? = null
        return screenTest(content = { isBy24 = countsTo24Hours() }) { assertNotNull(isBy24) }
    }
}
