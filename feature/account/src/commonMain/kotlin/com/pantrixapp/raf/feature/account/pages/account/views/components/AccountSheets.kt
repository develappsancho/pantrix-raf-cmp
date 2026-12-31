package com.pantrixapp.raf.feature.account.pages.account.views.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.Answer
import com.pantrixapp.raf.core.designsystem.parts.ChoiceLine
import com.pantrixapp.raf.core.designsystem.parts.ChoiceSheet
import com.pantrixapp.raf.core.designsystem.parts.MainButton
import com.pantrixapp.raf.core.designsystem.parts.MeasuredList
import com.pantrixapp.raf.core.designsystem.parts.RafQuestion
import com.pantrixapp.raf.core.designsystem.parts.measuredTitle
import com.pantrixapp.raf.core.designsystem.parts.rememberLast
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.Appearance
import com.pantrixapp.raf.feature.account.accountWords
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Action
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Question
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Sheet
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.State

/** What opens over the page: the languages, how light the app is, and what is measured of it. */
@Composable
internal fun AccountSheets(state: State, onAction: (Action) -> Unit) {
    val onDismiss = { onAction(Action.CloseSheet) }
    val done: @Composable () -> Unit = {
        MainButton(accountWords.current.done, { onAction(Action.TakeDraft) }, tagKey = "done")
    }
    ChoiceSheet(
        visible = state.sheet is Sheet.Language,
        onDismiss = onDismiss,
        title = accountWords.current.language,
        tagKey = "language",
        foot = done
    ) {
        rememberLast(state.sheet as? Sheet.Language)?.let { sheet ->
            LanguageChoices(sheet.chosen) { onAction(Action.Draft(Sheet.Language(it))) }
        }
    }
    ChoiceSheet(
        visible = state.sheet is Sheet.Look,
        onDismiss = onDismiss,
        title = accountWords.current.appearance,
        tagKey = "appearance",
        foot = done
    ) {
        rememberLast(state.sheet as? Sheet.Look)?.let { sheet ->
            Appearances(sheet.chosen) { onAction(Action.Draft(Sheet.Look(it))) }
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

/** The languages the app speaks, each by its own name. */
@Composable
internal fun LanguageChoices(chosen: AppLanguage, onChoose: (AppLanguage) -> Unit) {
    Column(Modifier.selectableGroup()) {
        AppLanguage.entries.forEach { language ->
            ChoiceLine(
                language.ownName,
                isChosen = language == chosen,
                onClick = { onChoose(language) },
                tagKey = "language_${language.tag}",
                // Its own name says it all where the app speaks it.
                words = language.words().takeIf { it != language.ownName },
                height = LineHeight
            )
        }
    }
}

@Composable
private fun Appearances(chosen: Appearance, onChoose: (Appearance) -> Unit) {
    Column(Modifier.selectableGroup()) {
        Appearance.entries.forEach { appearance ->
            ChoiceLine(
                appearance.title(),
                isChosen = appearance == chosen,
                onClick = { onChoose(appearance) },
                tagKey = "appearance_${appearance.name.lowercase()}",
                words = accountWords.current.asSystemWords.takeIf { appearance == Appearance.System },
                height = LineHeight
            )
        }
    }
}

private val LineHeight = 60.dp

/** What the page asks before it does it. */
@Composable
internal fun AccountQuestions(state: State, onAction: (Action) -> Unit) {
    val onDismiss = { onAction(Action.CloseQuestion) }
    RafQuestion(
        visible = state.question == Question.SignOut,
        onDismiss = onDismiss,
        title = accountWords.current.signOutAsk,
        message = accountWords.current.signOutWords(rememberLast(state.customer)?.firstName.orEmpty()),
        icon = RafIcons.Leave,
        tagKey = "sign_out",
        first = Answer(accountWords.current.signOut, "sign_out_yes") { onAction(Action.Agree) },
        second = Answer(accountWords.current.stay, "sign_out_no", onClick = onDismiss)
    )
    RafQuestion(
        visible = state.question == Question.StopMeasuring,
        onDismiss = onDismiss,
        title = accountWords.current.stopAsk,
        message = accountWords.current.stopWords,
        icon = RafIcons.Hidden,
        tagKey = "stop_measuring",
        first = Answer(accountWords.current.stop, "stop_measuring_yes") { onAction(Action.Agree) },
        second = Answer(accountWords.current.leaveOn, "stop_measuring_no", onClick = onDismiss)
    )
}

/** What its speakers call it, in every language of the app. */
internal val AppLanguage.ownName: String
    get() = when (this) {
        AppLanguage.Turkish -> "Türkçe"
        AppLanguage.English -> "English"
        AppLanguage.Arabic -> "العربية"
    }

/** What it is called in the language the app speaks. */
@Composable
private fun AppLanguage.words(): String = when (this) {
    AppLanguage.Turkish -> accountWords.current.turkish
    AppLanguage.English -> accountWords.current.english
    AppLanguage.Arabic -> accountWords.current.arabic
}

@Composable
internal fun Appearance.title(): String = when (this) {
    Appearance.System -> accountWords.current.asSystem
    Appearance.Light -> accountWords.current.light
    Appearance.Dark -> accountWords.current.dark
}
