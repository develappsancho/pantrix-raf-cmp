package com.pantrixapp.raf.feature.product.pages.reviews.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.core.designsystem.parts.PageHead
import com.pantrixapp.raf.core.designsystem.parts.WaitingBar
import com.pantrixapp.raf.core.designsystem.parts.insideBars
import com.pantrixapp.raf.feature.product.pages.product.views.NotFetched
import com.pantrixapp.raf.feature.product.pages.reviews.ReviewsContract.Action
import com.pantrixapp.raf.feature.product.pages.reviews.ReviewsContract.State
import com.pantrixapp.raf.feature.product.productWords
import com.pantrixui.foundation.testing.TestScope
import com.pantrixui.foundation.theme.PantrixTheme

/** What the page draws of a state. */
@Composable
internal fun ReviewsScreen(state: State, onAction: (Action) -> Unit, onBack: () -> Unit) {
    val margin = PantrixTheme.layout.margin
    TestScope("reviews") {
        Column(Modifier.fillMaxSize()) {
            PageHead(
                state.product.valueOrNull?.name ?: productWords.current.product,
                onBack,
                Modifier.padding(insideBars(horizontal = margin, reachesBottom = false))
            )
            Box(
                Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        insideBars(
                            horizontal = margin,
                            top = PantrixTheme.spacing.md,
                            bottom = PantrixTheme.spacing.md,
                            reachesTop = false
                        )
                    ),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)
                ) {
                    when (val product = state.product) {
                        LoadState.Loading -> Waiting()

                        is LoadState.Failed -> NotFetched(onRetry = { onAction(Action.Retry) })

                        is LoadState.Loaded -> {
                            ReviewsList(product.value)
                            FactsList(product.value.facts)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Waiting() {
    val waiting = productWords.current.loading
    Column(
        Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = waiting },
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)
    ) {
        repeat(2) { WaitingBar(Modifier.fillMaxWidth().height(320.dp), PantrixTheme.shapes.xl) }
    }
}
