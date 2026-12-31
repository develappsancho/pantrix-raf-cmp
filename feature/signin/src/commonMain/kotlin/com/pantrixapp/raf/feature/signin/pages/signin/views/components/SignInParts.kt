package com.pantrixapp.raf.feature.signin.pages.signin.views.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.ChoiceRow
import com.pantrixapp.raf.core.designsystem.parts.CustomerMark
import com.pantrixapp.raf.core.designsystem.parts.MainButton
import com.pantrixapp.raf.core.designsystem.parts.WarningCard
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.CustomerOffer
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.feature.signin.pages.signin.SignInContract.Action
import com.pantrixapp.raf.feature.signin.pages.signin.SignInContract.State
import com.pantrixapp.raf.feature.signin.signInWords
import com.pantrixui.components.container.alert.AlertTone
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.theme.PantrixTheme

/** The customers one can be, and under them why no password is asked for, or why the last try did not succeed. */
@Composable
internal fun Customers(state: State, onAction: (Action) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)) {
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
            state.offers.forEach { offer ->
                val customer = offer.customer
                ChoiceRow(
                    title = customer.name,
                    words = offer.words(),
                    isChosen = customer.id == state.chosen,
                    onClick = { onAction(Action.Choose(customer.id)) },
                    tagKey = "customer_${customer.id}",
                    height = 76.dp
                ) { CustomerMark(customer) }
            }
        }
        if (state.failure == null) PasswordNote() else Failure(isOffline = state.failure == ShopFailure.Offline)
    }
}

@Composable
private fun PasswordNote() {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = PantrixTheme.spacing.xs).semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixIcon(
            RafIcons.Lock,
            contentDescription = null,
            size = 18.dp,
            tint = PantrixTheme.colors.textSecondary
        )
        PantrixText(
            signInWords.current.password,
            style = type.footnote,
            color = PantrixTheme.colors.textSecondary
        )
    }
}

@Composable
private fun Failure(isOffline: Boolean) = WarningCard(
    title = if (isOffline) signInWords.current.offline else signInWords.current.failed,
    words = if (isOffline) signInWords.current.offlineWords else signInWords.current.failedWords,
    icon = if (isOffline) RafIcons.CloudOff else RafIcons.Close,
    tagKey = "failed",
    tone = AlertTone.Danger
)

/** What tells the customer from the others. */
@Composable
internal fun CustomerOffer.words(): String {
    val count = PantrixTheme.strings.number(orderCount)
    return when (customer.kind) {
        Customer.Kind.Frequent -> signInWords.current.frequent(orderCount, count)

        Customer.Kind.New -> if (orderCount == 0) {
            signInWords.current.new
        } else {
            signInWords.current.newOrders(orderCount, count)
        }

        Customer.Kind.Leaver -> signInWords.current.leaver

        Customer.Kind.Away -> signInWords.current.away
    }
}

/** Comes in as the chosen customer. */
@Composable
internal fun EnterButton(state: State, onAction: (Action) -> Unit, modifier: Modifier = Modifier) {
    val words = when {
        state.isEntering -> signInWords.current.entering
        state.failure != null -> signInWords.current.retry
        else -> signInWords.current.enter(state.customer?.firstName.orEmpty())
    }
    MainButton(
        words,
        onClick = { onAction(Action.Enter) },
        tagKey = "enter",
        modifier = modifier,
        enabled = state.customer != null,
        isLoading = state.isEntering
    )
}
