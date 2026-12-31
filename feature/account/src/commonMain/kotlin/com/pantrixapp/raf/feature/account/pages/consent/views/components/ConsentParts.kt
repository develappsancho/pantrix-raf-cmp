package com.pantrixapp.raf.feature.account.pages.consent.views.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.ChoiceSheet
import com.pantrixapp.raf.core.designsystem.parts.IconSquare
import com.pantrixapp.raf.core.designsystem.parts.MainButton
import com.pantrixapp.raf.core.designsystem.parts.MeasuredList
import com.pantrixapp.raf.core.designsystem.parts.measuredTitle
import com.pantrixapp.raf.core.designsystem.parts.quietButtonColors
import com.pantrixapp.raf.core.designsystem.parts.rememberLast
import com.pantrixapp.raf.core.designsystem.shelf.ShownBay
import com.pantrixapp.raf.core.designsystem.shelf.ShownShelf
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.line
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.BayTone
import com.pantrixapp.raf.domain.ProductPhoto
import com.pantrixapp.raf.feature.account.accountWords
import com.pantrixapp.raf.feature.account.pages.account.views.components.LanguageChoices
import com.pantrixapp.raf.feature.account.pages.consent.ConsentContract.Action
import com.pantrixapp.raf.feature.account.pages.consent.ConsentContract.Sheet
import com.pantrixapp.raf.feature.account.pages.consent.ConsentContract.State
import com.pantrixui.components.data.listitem.ListItemSizeStyle
import com.pantrixui.components.data.listitem.ListItemStyle
import com.pantrixui.components.data.listitem.PantrixListItem
import com.pantrixui.components.elements.button.ButtonVariant
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.shape.ShapeSpec

/** A plant, a lamp and a lunch box, as high beside one another as the board has them. */
@Composable
internal fun QuestionShelf(photos: List<ProductPhoto?>, modifier: Modifier = Modifier) = ShownShelf(
    listOf(
        ShownBay(photos[0], BayTone.Sky, height = 0.875f, width = 1.15f),
        ShownBay(photos[1], BayTone.Butter, height = 0.866f),
        ShownBay(photos[2], BayTone.Lilac, height = 0.76f)
    ),
    modifier
)

/** What is asked, and why. */
@Composable
internal fun Question(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixText(accountWords.current.ask, style = type.headline, role = TextRole.Heading(level = 1))
        PantrixText(accountWords.current.askWords, style = type.line, color = PantrixTheme.colors.textSecondary)
    }
}

/**
 * What is measured, what is not, and where the answer is changed. The first two open the whole list: a board has it
 * over this page, and none draws the way to it.
 */
@Composable
internal fun WhatItIsAbout(onAction: (Action) -> Unit, modifier: Modifier = Modifier) {
    val words = accountWords.current
    val onList = { onAction(Action.OpenSheet(Sheet.Measured)) }
    Column(modifier.fillMaxWidth()) {
        About(RafIcons.Gauge, words.askMeasured, words.askMeasuredWords, "measured", onList)
        About(RafIcons.Hidden, words.askUnmeasured, words.askUnmeasuredWords, "unmeasured", onList)
        About(RafIcons.Sliders, words.askLater, words.askLaterWords, "later")
    }
}

@Composable
private fun About(icon: ImageVector, title: String, words: String, tagKey: String, onClick: (() -> Unit)? = null) =
    PantrixListItem(
        headline = title,
        supportingText = words,
        leading = { IconSquare(icon) },
        onClick = onClick,
        style = ListItemStyle(
            horizontalPadding = 0.dp,
            verticalPadding = 0.dp,
            shape = ShapeSpec.Fixed(RoundedCornerShape(12.dp)),
            medium = ListItemSizeStyle(twoLineHeight = 54.dp)
        ),
        headlineStyle = type.strongBody,
        supportingTextStyle = type.footnote,
        tagKey = tagKey
    )

/** A no and a yes, one as large as the other. */
@Composable
internal fun Answers(onAction: (Action) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        PantrixButton(
            accountWords.current.deny,
            { onAction(Action.Answer(isAllowed = false)) },
            Modifier.weight(1f),
            variant = ButtonVariant.Outline,
            fullWidth = true,
            colors = quietButtonColors(),
            tagKey = "deny"
        )
        MainButton(
            accountWords.current.allow,
            { onAction(Action.Answer(isAllowed = true)) },
            tagKey = "allow",
            Modifier.weight(1f)
        )
    }
}

/** What opens over the question: the languages, and what is measured. */
@Composable
internal fun ConsentSheets(state: State, onAction: (Action) -> Unit) {
    val onDismiss = { onAction(Action.CloseSheet) }
    ChoiceSheet(
        visible = state.sheet is Sheet.Language,
        onDismiss = onDismiss,
        title = accountWords.current.language,
        tagKey = "language",
        foot = { MainButton(accountWords.current.done, { onAction(Action.TakeLanguage) }, tagKey = "done") }
    ) {
        rememberLast(state.sheet as? Sheet.Language)?.let { sheet ->
            LanguageChoices(sheet.chosen) { onAction(Action.ChooseLanguage(it)) }
        }
    }
    ChoiceSheet(
        visible = state.sheet == Sheet.Measured,
        onDismiss = onDismiss,
        title = measuredTitle(),
        tagKey = "measured",
        foot = { MainButton(accountWords.current.understood, onDismiss, tagKey = "done") }
    ) { MeasuredList(isCarded = false) }
}
