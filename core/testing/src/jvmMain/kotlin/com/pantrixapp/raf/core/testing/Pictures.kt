package com.pantrixapp.raf.core.testing

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.RoborazziOptions
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.designsystem.preview.RafPreview
import com.pantrixapp.raf.domain.AppLanguage
import io.github.takahirom.roborazzi.captureRoboImage

/**
 * Keeps a picture of a screen as its previews draw it, with what is open over it, or compares it with the one that is
 * kept. The pictures are in the module's `screenshots`: `./gradlew recordRoborazziJvm` keeps them anew,
 * `verifyRoborazziJvm` compares.
 *
 * @param name The picture's name.
 */
@OptIn(ExperimentalTestApi::class)
fun keepPicture(
    name: String,
    window: BoardWindow = BoardWindow.Phone,
    dark: Boolean = false,
    language: AppLanguage = AppLanguage.English,
    content: @Composable () -> Unit
) = runSkikoComposeUiTest(
    window.surface,
    Density(1f)
) {
    workOnThisThread()
    setContent { RafPreview(window, dark, language, content = content) }
    waitUntilShown()
    captureToImage().captureRoboImage("$name.png", roborazziOptions = options)
}

/** A letter's edge may differ by a hair between two machines. */
private val options = RoborazziOptions(
    compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.0005f)
)
