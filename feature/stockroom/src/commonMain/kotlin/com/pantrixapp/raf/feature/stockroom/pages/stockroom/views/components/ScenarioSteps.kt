package com.pantrixapp.raf.feature.stockroom.pages.stockroom.views.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixapp.raf.core.designsystem.parts.ListCard
import com.pantrixapp.raf.core.designsystem.parts.NamedRow
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.strongFootnote
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.Scenario
import com.pantrixapp.raf.feature.stockroom.stockroomWords
import com.pantrixui.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.theme.PantrixTheme

/** What a scenario does step by step, what the SDK sends of it, and where it is seen in Pantrix Console. */
@Composable
internal fun ScenarioSteps(scenario: Scenario, customerId: String?) {
    val words = stockroomWords.current
    val guide = scenario.guide(words, customerId)
    Column {
        guide.steps.forEachIndexed { place, step -> Step(step, place + 1, isLast = place == guide.steps.lastIndex) }
    }
    Section(words.sends) {
        guide.events.forEach { event ->
            EventRow(event)
            PantrixHorizontalDivider()
        }
        NamedRow(words.belongsTo, guide.page, height = 52.dp)
    }
    Section(words.inConsole) {
        guide.console.forEachIndexed { place, note ->
            if (place > 0) PantrixHorizontalDivider()
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .padding(horizontal = PantrixTheme.spacing.lg)
                    .semantics(mergeDescendants = true) {},
                verticalArrangement = Arrangement.Center
            ) { Words(note) }
        }
    }
}

@Composable
private fun Section(title: String, rows: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        SectionTitle(title)
        ListCard(rows = rows)
    }
}

/** What the rows under it are. */
@Composable
internal fun SectionTitle(words: String) = PantrixText(
    words,
    style = type.strongFootnote,
    color = PantrixTheme.colors.textSecondary,
    role = TextRole.Heading(level = 2)
)

@Composable
private fun Words(note: ScenarioGuide.Note) {
    PantrixText(note.title, style = type.strongBody)
    PantrixText(note.words, style = type.footnote, color = PantrixTheme.colors.textSecondary)
}

/** An event's name in the console, and where it is so. */
@Composable
private fun EventRow(event: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .padding(horizontal = PantrixTheme.spacing.lg)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixText(event, Modifier.weight(1f), style = type.code.copy(fontSize = 14.sp))
        PantrixIcon(RafIcons.Android, contentDescription = "Android", size = 24.dp, tint = PantrixTheme.raf.android)
        PantrixIcon(RafIcons.Apple, contentDescription = "iOS", size = 18.dp, tint = PantrixTheme.colors.textPrimary)
    }
}

/** A step by its number, and the line on to the next one, whose mark covers the line's end. */
@Composable
private fun Step(step: ScenarioGuide.Note, number: Int, isLast: Boolean) {
    val line = PantrixTheme.raf.lampOff
    Row(
        Modifier.height(IntrinsicSize.Min).semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)
    ) {
        Box(
            Modifier.width(MarkSize).fillMaxHeight().drawBehind {
                if (isLast) return@drawBehind
                val wide = 4.dp.toPx()
                val start = Offset((size.width - wide) / 2, MarkSize.toPx() / 2)
                drawRect(line, start, Size(wide, size.height))
            }
        ) {
            Box(
                Modifier
                    .size(MarkSize)
                    .background(if (step.isFault) PantrixTheme.raf.lampWrong else PantrixTheme.raf.mark, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                PantrixText(
                    PantrixTheme.strings.number(number),
                    style = type.label.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                    color = PantrixTheme.raf.onMark
                )
            }
        }
        Column(Modifier.padding(top = 3.dp, bottom = if (isLast) 0.dp else 14.dp)) { Words(step) }
    }
}

private val MarkSize = 28.dp
