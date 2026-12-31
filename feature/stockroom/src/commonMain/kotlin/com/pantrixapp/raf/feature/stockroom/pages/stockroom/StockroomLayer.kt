package com.pantrixapp.raf.feature.stockroom.pages.stockroom

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.common.mvi.MviScreen
import com.pantrixapp.raf.core.common.mvi.OnWayBack
import com.pantrixapp.raf.core.designsystem.theme.LocalCountsTo24Hours
import com.pantrixapp.raf.core.designsystem.theme.RafTheme
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.Scenario
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.Action
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.Effect
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.Page
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.views.StockroomScreen
import com.pantrixapp.raf.feature.stockroom.stockroomWords
import com.pantrixui.components.overlay.sheet.PantrixSheet
import com.pantrixui.components.overlay.sheet.SheetColors
import com.pantrixui.components.overlay.sheet.SheetEdge
import com.pantrixui.components.overlay.sheet.SheetStyle
import com.pantrixui.foundation.adaptive.isNarrow
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.shape.ShapeSpec
import com.pantrixui.foundation.token.typography.LocalPantrixTypography

/**
 * The stockroom over the shop: over the whole of a window as narrow as a phone, and at the side of a wider one, with
 * the shop beside it. It is always dark, so that it is never taken for the shop.
 *
 * @param viewModel What stands behind it. The page and the panel are one stockroom: what is open in it, and what was
 *   written, stay as a folding phone is opened.
 * @param isOpen Whether it is open.
 * @param closing How the app is closed from within.
 * @param onClose Called to close it.
 * @param onPlay Called to close it and go where a scenario happens, that was set to be seen at once.
 * @param onCloseApp Called to close the app, for another server to count as it is opened again; or the stockroom alone,
 *   where the app cannot close itself.
 */
@Composable
fun StockroomLayer(
    viewModel: StockroomViewModel,
    isOpen: Boolean,
    closing: AppClosing,
    onClose: () -> Unit,
    onPlay: (Scenario) -> Unit,
    onCloseApp: () -> Unit
) {
    val isPage = PantrixTheme.window.isNarrow
    InTheDark {
        StockroomSheet(isOpen, isPage, onDismiss = { viewModel.onAction(Action.Close) }) {
            MviScreen(
                viewModel,
                onEffect = { effect ->
                    when (effect) {
                        Effect.Close -> onClose()
                        is Effect.Play -> onPlay(effect.scenario)
                        Effect.CloseApp -> onCloseApp()
                    }
                }
            ) { state, onAction ->
                // The platform's own way back leads out of a page of the stockroom first.
                OnWayBack(isHeard = state.page != Page.Scenarios) { onAction(Action.Back) }
                StockroomScreen(state, onAction, closing, isAtTheSide = !isPage)
            }
        }
    }
}

/** The shop's theme as it is, but dark. */
@Composable
internal fun InTheDark(content: @Composable () -> Unit) = RafTheme(
    darkTheme = true,
    locale = PantrixTheme.locale,
    countsTo24Hours = LocalCountsTo24Hours.current,
    content = content
)

/**
 * @param isPage Whether it covers the window. At the window's side it has the panel's own head, with its name and its
 *   cross.
 */
@Composable
internal fun StockroomSheet(isOpen: Boolean, isPage: Boolean, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val ground = PantrixTheme.colors.background
    val line = PantrixTheme.colors.border
    val typography = PantrixTheme.typography
    // The name of the panel is as large as a page's, and what stands under it has the theme's own type.
    CompositionLocalProvider(LocalPantrixTypography provides typography.copy(title = type.headline)) {
        PantrixSheet(
            visible = isOpen,
            onDismissRequest = onDismiss,
            modifier = if (isPage) Modifier else Modifier.border(1.dp, line),
            title = if (isPage) null else stockroomWords.current.stockroom,
            edge = if (isPage) SheetEdge.Bottom else SheetEdge.End,
            fullScreen = true,
            coverStatusBar = true,
            // It is a page, whose cross closes it: a drag on what it holds only scrolls.
            overscrollMovesSheet = false,
            scrollContent = false,
            style = SheetStyle(
                shape = ShapeSpec.Fixed(RoundedCornerShape(0.dp)),
                sideWidth = 420.dp,
                handleHeight = 0.dp,
                handlePadding = 0.dp
            ),
            colors = SheetColors(
                container = ground,
                handle = ground,
                closeIcon = PantrixTheme.colors.textPrimary,
                closeContainer = PantrixTheme.colors.surface,
                closeBorder = line
            ),
            tagKey = "stockroom"
        ) {
            CompositionLocalProvider(LocalPantrixTypography provides typography, content = content)
        }
    }
}
