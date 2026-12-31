package com.pantrixapp.raf.feature.stockroom.pages.stockroom.views.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixapp.raf.core.designsystem.parts.ListCard
import com.pantrixapp.raf.core.designsystem.parts.RafSwitch
import com.pantrixapp.raf.core.designsystem.parts.RowArrow
import com.pantrixapp.raf.core.designsystem.parts.laidOutAt
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.Scenario
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.Action
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.Page
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.State
import com.pantrixapp.raf.feature.stockroom.stockroomWords
import com.pantrixui.components.data.listitem.ListItemSizeStyle
import com.pantrixui.components.data.listitem.ListItemStyle
import com.pantrixui.components.data.listitem.PantrixListItem
import com.pantrixui.components.elements.button.ButtonColors
import com.pantrixui.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.components.elements.iconbutton.IconButtonSizeStyle
import com.pantrixui.components.elements.iconbutton.IconButtonStyle
import com.pantrixui.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.platform.rememberPantrixClipboard
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.iconsize.IconSizeSpec
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

/** What is measured and where it goes, and under it what can be set. */
@Composable
internal fun ScenarioList(state: State, onAction: (Action) -> Unit) {
    ListCard {
        MeasuringRow(state, onClick = { onAction(Action.Open(Page.Server)) })
        PantrixHorizontalDivider()
        CustomerRow(state.customerId)
    }
    Scenario.Group.entries.forEach { group ->
        Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
            SectionTitle(group.title())
            ListCard {
                Scenario.entries.filter { it.group == group }.forEachIndexed { place, scenario ->
                    if (place > 0) PantrixHorizontalDivider()
                    ScenarioRow(scenario, isOn = scenario in state.scenarios, onAction)
                }
            }
        }
    }
}

@Composable
private fun MeasuringRow(state: State, onClick: () -> Unit) = PantrixListItem(
    headline = stockroomWords.current.run { if (state.isMeasured) measured else notMeasured },
    trailingText = state.host ?: stockroomWords.current.demoServer,
    leading = { Lamp(PantrixTheme.raf.lampWell, state.isMeasured) },
    trailing = { RowArrow() },
    onClick = onClick,
    style = ListItemStyle(medium = ListItemSizeStyle(oneLineHeight = 52.dp)),
    headlineStyle = type.strongBody,
    trailingTextStyle = type.footnote,
    tagKey = "server"
)

/** What to look for in the console, and a button that copies it. */
@Composable
private fun CustomerRow(id: String?) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = PantrixTheme.spacing.lg),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixText(
            stockroomWords.current.lookFor,
            Modifier.weight(1f),
            style = type.body,
            color = PantrixTheme.colors.textSecondary
        )
        if (id == null) {
            PantrixText(stockroomWords.current.guest, style = type.body)
        } else {
            PantrixText(id, style = type.code.copy(fontSize = 14.sp), tagKey = "customer")
            CopyButton(id)
        }
    }
}

/** Copies a text, and says so for a moment where it was. */
@Composable
private fun CopyButton(text: String) {
    val clipboard = rememberPantrixClipboard()
    val label = stockroomWords.current.lookFor
    var copies by remember { mutableIntStateOf(0) }
    var isTold by remember { mutableStateOf(false) }
    LaunchedEffect(copies) {
        if (copies == 0) return@LaunchedEffect
        isTold = clipboard.copyText(text, label)
        delay(Told)
        isTold = false
    }
    PantrixIconButton(
        if (isTold) RafIcons.Check else RafIcons.Copy,
        contentDescription = stockroomWords.current.copy,
        onClick = { copies++ },
        modifier = Modifier.laidOutAt(18.dp),
        colors = ButtonColors(container = Color.Transparent, content = PantrixTheme.colors.textPrimary),
        style = IconButtonStyle(medium = IconButtonSizeStyle(size = 28.dp, iconSize = IconSizeSpec.Fixed(18.dp))),
        tagKey = "copy"
    )
}

/** How long it says that it was copied. */
private val Told = 2.seconds

/** A scenario: a press on its words tells what it does, and the switch sets it. */
@Composable
private fun ScenarioRow(scenario: Scenario, isOn: Boolean, onAction: (Action) -> Unit) {
    val title = scenario.title()
    val lamp = if (scenario.isSlowness) PantrixTheme.raf.lampSlow else PantrixTheme.raf.lampWrong
    Row(Modifier.padding(end = PantrixTheme.spacing.lg), verticalAlignment = Alignment.CenterVertically) {
        PantrixListItem(
            headline = title,
            modifier = Modifier.weight(1f),
            supportingText = scenario.words(),
            leading = { Lamp(lamp, isOn) },
            onClick = { onAction(Action.Open(Page.One(scenario))) },
            headlineStyle = type.strongBody,
            supportingTextStyle = type.footnote,
            tagKey = "scenario_${scenario.key}"
        )
        RafSwitch(isOn, { onAction(Action.Set(scenario, it)) }, title, tagKey = "set_${scenario.key}")
    }
}

/** A small light: whether something is on. */
@Composable
private fun Lamp(color: Color, isOn: Boolean) = Box(
    Modifier
        .size(12.dp)
        .drawBehind { if (isOn) drawCircle(color.copy(alpha = 0.25f), radius = size.width / 2 + 4.dp.toPx()) }
        .background(if (isOn) color else PantrixTheme.raf.lampOff, CircleShape)
)
