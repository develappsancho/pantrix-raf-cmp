package com.pantrixapp.raf.core.testing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.designsystem.preview.RafPreview
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixui.foundation.diagnostics.LocalPantrixDiagnostics
import com.pantrixui.foundation.diagnostics.PantrixFindings
import com.pantrixui.testing.assertNoFindings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.setMain

/**
 * Draws a screen as its previews do, in one of the boards' windows, and tries it. A test returns what this returns: in
 * a browser it has not run yet.
 *
 * @param test What is done with it, once what opens over it has come in.
 */
@OptIn(ExperimentalTestApi::class)
fun screenTest(
    window: BoardWindow = BoardWindow.Phone,
    language: AppLanguage = AppLanguage.English,
    content: @Composable () -> Unit,
    test: SkikoComposeUiTest.() -> Unit
): TestResult = runSkikoComposeUiTest(window.surface, Density(1f)) {
    workOnThisThread()
    setContent { RafPreview(window, language = language, content = content) }
    waitUntilShown()
    test()
}

/**
 * Has the view models do their work on the test's own thread: what a press starts has run by the time it returns. The
 * desktop has no main dispatcher in a test at all. It is not taken back: what is drawn still needs it as it goes, after
 * the test, and the next test brings its own.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun workOnThisThread() = Dispatchers.setMain(UnconfinedTestDispatcher())

/** Waits until a sheet, or whatever else opens over a screen, has come in. */
@OptIn(ExperimentalTestApi::class)
fun SkikoComposeUiTest.waitUntilShown() {
    waitForIdle()
    mainClock.advanceTimeBy(SHOWN_MILLIS)
    waitForIdle()
}

/** A screen in one of its states, in a window. */
class Drawn(
    val name: String,
    val window: BoardWindow = BoardWindow.Phone,
    val content: @Composable () -> Unit
)

/**
 * Draws screens one after another, and tries each: a test in a browser has one composition.
 *
 * @param test What is done with each, once what opens over it has come in.
 */
@OptIn(ExperimentalTestApi::class)
fun eachScreen(screens: List<Drawn>, test: SkikoComposeUiTest.(Drawn) -> Unit): TestResult =
    runSkikoComposeUiTest(LargestSurface, Density(1f)) {
        workOnThisThread()
        var shown by mutableStateOf(0)
        setContent { key(shown) { screens[shown].run { RafPreview(window, content = content) } } }
        screens.forEachIndexed { place, screen ->
            shown = place
            waitUntilShown()
            try {
                test(screen)
            } catch (found: AssertionError) {
                throw AssertionError("${screen.name}, ${screen.window.label}: ${found.message}", found)
            }
        }
    }

/**
 * Draws screens one after another, light and dark, and has Pantrix UI's own diagnostics look at each: names, contrast,
 * touch targets, tags.
 */
@OptIn(ExperimentalTestApi::class)
fun assertNothingFound(screens: List<Drawn>): TestResult = runSkikoComposeUiTest(LargestSurface, Density(1f)) {
    val drawings = screens.flatMap { screen -> listOf(false, true).map { dark -> screen to dark } }
    val findings = drawings.map { PantrixFindings() }
    var shown by mutableStateOf(0)
    setContent {
        val (screen, dark) = drawings[shown]
        key(shown) {
            RafPreview(screen.window, dark) {
                CompositionLocalProvider(LocalPantrixDiagnostics provides findings[shown], content = screen.content)
            }
        }
    }
    drawings.forEachIndexed { place, (screen, dark) ->
        shown = place
        waitForIdle()
        try {
            assertNoFindings(findings[place])
        } catch (found: AssertionError) {
            val how = if (dark) "dark" else "light"
            throw AssertionError("${screen.name}, ${screen.window.label}, $how: ${found.message}", found)
        }
    }
}

/** As large as the window: one pixel to each dp. */
internal val BoardWindow.surface: Size get() = Size(size.width.value, size.height.value)

private val LargestSurface =
    Size(BoardWindow.entries.maxOf { it.surface.width }, BoardWindow.entries.maxOf { it.surface.height })
private const val SHOWN_MILLIS = 1_000L
