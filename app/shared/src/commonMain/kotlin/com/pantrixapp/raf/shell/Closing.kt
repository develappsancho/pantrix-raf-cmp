package com.pantrixapp.raf.shell

import com.pantrixapp.raf.feature.stockroom.pages.stockroom.AppClosing

/** How the app closes itself, for what counts from the next opening on. Each platform's entry point says it. */
sealed interface Closing {
    /** @property close Closes the app, whole: nothing of it is left for the next opening. */
    class Closes(val close: () -> Unit) : Closing

    /** @property beginAgain Has the app begin anew at once, as a browser loads its page again. */
    class BeginsAgain(val beginAgain: () -> Unit) : Closing

    /** It has no way to: iOS leaves that to the person. */
    data object LeftToPerson : Closing
}

internal val Closing.told: AppClosing
    get() = when (this) {
        is Closing.Closes -> AppClosing.Closes
        is Closing.BeginsAgain -> AppClosing.BeginsAgain
        Closing.LeftToPerson -> AppClosing.LeftToPerson
    }
