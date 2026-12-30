package com.pantrixapp.raf.feature.account.pages.account.views.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixapp.raf.core.designsystem.parts.CustomerMark
import com.pantrixapp.raf.core.designsystem.parts.IconSquare
import com.pantrixapp.raf.core.designsystem.parts.ListCard
import com.pantrixapp.raf.core.designsystem.parts.RowArrow
import com.pantrixapp.raf.core.designsystem.parts.SwitchLine
import com.pantrixapp.raf.core.designsystem.parts.WaitingBar
import com.pantrixapp.raf.core.designsystem.parts.measuredTitle
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.subtitle
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.BayTone
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.feature.account.accountWords
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Action
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Effect
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Pane
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Sheet
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.State
import com.pantrixui.components.data.listitem.ListItemDivider
import com.pantrixui.components.data.listitem.PantrixListItem
import com.pantrixui.components.elements.button.ButtonColors
import com.pantrixui.components.elements.button.ButtonSizeStyle
import com.pantrixui.components.elements.button.ButtonStyle
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * Who is in the shop, and under them what can be set.
 *
 * @param hasPane Whether what a row leads to stands beside the page.
 */
@Composable
internal fun AccountRows(state: State, hasPane: Boolean, onAction: (Action) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier,
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CustomerCard(state, onSignIn = { onAction(Action.Open(Effect.SignIn)) })
        ListCard {
            Consent(state.preferences.allowsMeasuring) { onAction(Action.SetMeasuring(it)) }
            PantrixHorizontalDivider()
            LeadingRow(measuredTitle(), RafIcons.Eye, tagKey = "measured", isLast = true) {
                onAction(if (hasPane) Action.ShowPane(Pane.Measured) else Action.OpenSheet(Sheet.Measured))
            }
        }
        ListCard {
            if (!state.isGuest) {
                LeadingRow(
                    accountWords.current.cards,
                    RafIcons.Card,
                    tagKey = "cards",
                    value = PantrixTheme.strings.number(state.cardCount)
                ) { onAction(if (hasPane) Action.ShowPane(Pane.Cards) else Action.Open(Effect.Cards)) }
            }
            LeadingRow(
                accountWords.current.language,
                RafIcons.Globe,
                tagKey = "language",
                value = state.language.ownName
            ) { onAction(Action.OpenSheet(Sheet.Language(state.language))) }
            LeadingRow(
                accountWords.current.appearance,
                RafIcons.Moon,
                tagKey = "appearance",
                value = state.preferences.appearance.title(),
                isLast = true
            ) { onAction(Action.OpenSheet(Sheet.Look(state.preferences.appearance))) }
        }
        if (!state.isGuest) {
            ListCard {
                PantrixListItem(
                    headline = accountWords.current.signOut,
                    leading = { IconSquare(RafIcons.Leave) },
                    onClick = { onAction(Action.AskToSignOut) },
                    headlineStyle = type.strongBody,
                    tagKey = "sign_out"
                )
            }
        }
        PantrixText(
            accountWords.current.about(state.version),
            Modifier.fillMaxWidth(),
            style = type.footnote.copy(fontSize = 12.sp, lineHeight = 16.sp),
            color = PantrixTheme.colors.textSecondary,
            textAlign = TextAlign.Center
        )
    }
}

/** Who is signed in, or the way to sign in. */
@Composable
private fun CustomerCard(state: State, onSignIn: () -> Unit) {
    val customer = state.customer
    when {
        !state.isKnown -> WaitingBar(Modifier.fillMaxWidth().height(88.dp), PantrixTheme.shapes.xl)
        customer == null -> GuestCard(onSignIn)
        else -> SignedInCard(customer, state.orderCount)
    }
}

@Composable
private fun SignedInCard(customer: Customer, orderCount: Int) {
    val ink = PantrixTheme.raf.onBay
    Row(
        Modifier
            .fillMaxWidth()
            .background(PantrixTheme.raf[BayTone.Sage], PantrixTheme.shapes.xl)
            .padding(PantrixTheme.spacing.lg)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CustomerMark(customer, size = 56.dp, isInked = true)
        Column {
            PantrixText(customer.name, style = type.subtitle, color = ink)
            PantrixText(
                if (orderCount == 0) {
                    accountWords.current.customerNew
                } else {
                    val count = PantrixTheme.strings.number(orderCount)
                    accountWords.current.customer(orderCount, count)
                },
                style = type.footnote,
                color = ink
            )
        }
    }
}

@Composable
private fun GuestCard(onSignIn: () -> Unit) {
    val ink = PantrixTheme.raf.onBay
    Column(
        Modifier
            .fillMaxWidth()
            .background(PantrixTheme.raf[BayTone.Sage], PantrixTheme.shapes.xl)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        PantrixText(
            accountWords.current.guest,
            style = type.subtitle,
            color = ink,
            role = TextRole.Heading(level = 2)
        )
        PantrixText(accountWords.current.guestWords, style = type.footnote, color = ink)
        PantrixButton(
            accountWords.current.signIn,
            onSignIn,
            fullWidth = true,
            style = ButtonStyle(medium = ButtonSizeStyle(height = 46.dp)),
            // The bay's ground is as light in the dark, and so is what stands on it as dark.
            colors = ButtonColors(container = ink, content = Color.White),
            tagKey = "sign_in"
        )
    }
}

/** Whether the app may be measured. */
@Composable
private fun Consent(isOn: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(horizontal = PantrixTheme.spacing.lg),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconSquare(RafIcons.Gauge)
        SwitchLine(
            title = accountWords.current.consent,
            words = if (isOn) accountWords.current.consentOn else accountWords.current.consentOff,
            isOn = isOn,
            onChange = onChange,
            tagKey = "measuring"
        )
    }
}

/** A row that leads somewhere, with what is set there at its end. */
@Composable
private fun LeadingRow(
    title: String,
    icon: ImageVector,
    tagKey: String,
    value: String? = null,
    isLast: Boolean = false,
    onClick: () -> Unit
) = PantrixListItem(
    headline = title,
    trailingText = value,
    leading = { IconSquare(icon) },
    trailing = { RowArrow() },
    onClick = onClick,
    divider = if (isLast) ListItemDivider.None else ListItemDivider.Full,
    headlineStyle = type.strongBody,
    trailingTextStyle = type.body,
    tagKey = tagKey
)
