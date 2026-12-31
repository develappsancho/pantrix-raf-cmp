package com.pantrixapp.raf.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixui.components.container.card.CardStyle
import com.pantrixui.components.data.listitem.ListItemSizeStyle
import com.pantrixui.components.data.listitem.ListItemStyle
import com.pantrixui.components.elements.badge.BadgeStyle
import com.pantrixui.components.elements.button.ButtonSizeStyle
import com.pantrixui.components.elements.button.ButtonStyle
import com.pantrixui.components.elements.chip.ChipStyle
import com.pantrixui.components.elements.iconbutton.IconButtonSizeStyle
import com.pantrixui.components.elements.iconbutton.IconButtonStyle
import com.pantrixui.components.elements.switchbutton.SwitchStyle
import com.pantrixui.components.inputs.filledtextfield.FilledTextFieldStyle
import com.pantrixui.components.navigation.common.NavigationIndicator
import com.pantrixui.components.navigation.navigationbar.NavigationBarStyle
import com.pantrixui.components.navigation.navigationrail.NavigationRailStyle
import com.pantrixui.components.navigation.sidebar.SidebarStyle
import com.pantrixui.components.overlay.dialog.DialogStyle
import com.pantrixui.components.overlay.sheet.SheetStyle
import com.pantrixui.components.overlay.snackbar.SnackbarStyle
import com.pantrixui.foundation.adaptive.PantrixLayout
import com.pantrixui.foundation.adaptive.PantrixLayouts
import com.pantrixui.foundation.analytics.LocalPantrixAnalytics
import com.pantrixui.foundation.analytics.PantrixAnalytics
import com.pantrixui.foundation.diagnostics.LocalPantrixDiagnostics
import com.pantrixui.foundation.diagnostics.PantrixDiagnostics
import com.pantrixui.foundation.l10n.PantrixLocale
import com.pantrixui.foundation.platform.systemPantrixLocale
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.color.rememberPantrixColors
import com.pantrixui.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.foundation.token.shape.ShapeRole
import com.pantrixui.foundation.token.shape.ShapeSpec
import com.pantrixui.foundation.token.spacing.PantrixSpacing
import com.pantrixui.foundation.token.style.PantrixStyles
import com.pantrixui.foundation.token.style.pantrixStyles
import com.pantrixui.foundation.token.typography.TypeRole

/**
 * Raf's theme, once round everything a window shows.
 *
 * @param darkTheme Whether it is dark: the device's choice unless it is said.
 * @param locale The language and the ways of writing of the person: the device's unless it is said. The app speaks
 *   English where it has no words in it, and its numbers are written as in English then: a number beside a word is
 *   written in the word's language.
 * @param countsTo24Hours Whether the hours of a day are counted to 24: as the language has it unless it is said.
 * @param analytics Who hears of each press.
 * @param diagnostics Who hears of what a running screen shows wrong.
 */
@Composable
fun RafTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    locale: PantrixLocale = systemPantrixLocale(),
    countsTo24Hours: Boolean = AppLanguage.of(locale.languageTag) == AppLanguage.Turkish,
    analytics: PantrixAnalytics = LocalPantrixAnalytics.current,
    diagnostics: PantrixDiagnostics = LocalPantrixDiagnostics.current,
    content: @Composable () -> Unit
) {
    val spoken = remember(locale) {
        val language = AppLanguage.of(locale.languageTag)
        val isSpoken = locale.languageTag.startsWith(language.tag, ignoreCase = true)
        if (isSpoken) locale else PantrixLocale.forLanguageTag(language.tag)
    }
    val preset = remember(spoken) { RafPreset(AppLanguage.of(spoken.languageTag)) }
    val platform = PantrixTheme.platform
    PantrixTheme(
        preset = preset,
        colors = rememberPantrixColors(preset, darkTheme),
        spacing = Spacing,
        // The ring round what the keyboard has is drawn 3 thick and 3 away. The library's is as far away as it is
        // thick.
        platform = remember(platform) { platform.copy(focusRingWidth = 3.dp) },
        layouts = Layouts,
        styles = Styles,
        locale = spoken,
        analytics = analytics,
        diagnostics = diagnostics
    ) { CompositionLocalProvider(LocalCountsTo24Hours provides countsTo24Hours, content = content) }
}

/** Whether the hours of a day are counted to 24. It is the device's to say, and no language's. */
val LocalCountsTo24Hours: ProvidableCompositionLocal<Boolean> = staticCompositionLocalOf { true }

private val Spacing = PantrixSpacing(xl = 20.dp, xxl = 24.dp)

private val Layouts = PantrixLayouts(
    compact = PantrixLayout(margin = 20.dp, gutter = 12.dp, columns = 4),
    medium = PantrixLayout(margin = 24.dp, gutter = 14.dp, columns = 8),
    expanded = PantrixLayout(margin = 24.dp, gutter = 14.dp, columns = 12),
    large = PantrixLayout(margin = 36.dp, gutter = 36.dp, columns = 12)
)

private val Styles: PantrixStyles = pantrixStyles(
    BadgeStyle.override(BadgeStyle(height = 18.dp, minWidth = 18.dp, horizontalPadding = 5.dp)),
    ButtonStyle.override(
        ButtonStyle(
            shape = ShapeRole.Large,
            medium = ButtonSizeStyle(
                height = 54.dp,
                horizontalPadding = 28.dp,
                iconSize = IconSizeSpec.Fixed(20.dp),
                labelRole = TypeRole.Callout,
                labelWeight = FontWeight.Bold
            )
        )
    ),
    IconButtonStyle.override(
        IconButtonStyle(medium = IconButtonSizeStyle(size = 44.dp, iconSize = IconSizeSpec.Fixed(22.dp)))
    ),
    CardStyle.override(CardStyle(shape = ShapeRole.ExtraLarge)),
    NavigationBarStyle.override(
        NavigationBarStyle(
            height = 56.dp,
            iconSize = IconSizeSpec.Fixed(23.dp),
            labelGap = 4.dp,
            indicator = NavigationIndicator.None
        )
    ),
    NavigationRailStyle.override(
        NavigationRailStyle(
            width = 84.dp,
            indicatorWidth = 72.dp,
            indicatorHeight = 60.dp,
            iconSize = IconSizeSpec.Fixed(23.dp),
            labelGap = 4.dp,
            itemMinHeight = 60.dp,
            itemSpacing = 6.dp,
            headerGap = 20.dp,
            verticalPadding = 22.dp,
            indicatorShape = ShapeRole.Large,
            indicatorHoldsLabel = true
        )
    ),
    SidebarStyle.override(
        SidebarStyle(
            width = 236.dp,
            rowHeight = 48.dp,
            shape = ShapeRole.Medium,
            // Drawn 16 from the edge to a row's ground and 14 from there to its icon. One number stands for both:
            // Pantrix UI finding 7.
            horizontalPadding = 15.dp,
            iconSize = IconSizeSpec.Fixed(22.dp),
            iconGap = 14.dp,
            headerDivider = false
        )
    ),
    ListItemStyle.override(
        ListItemStyle(
            horizontalPadding = 16.dp,
            gap = 12.dp,
            chevronSize = IconSizeSpec.Fixed(18.dp),
            medium = ListItemSizeStyle(oneLineHeight = 56.dp, twoLineHeight = 56.dp)
        )
    ),
    SheetStyle.override(
        SheetStyle(
            shape = ShapeSpec.Fixed(RoundedCornerShape(28.dp)),
            maxWidth = 520.dp,
            handleWidth = 40.dp,
            handleHeight = 4.dp,
            horizontalPadding = 20.dp,
            closeButtonShape = ShapeRole.Medium
        )
    ),
    ChipStyle.override(
        ChipStyle(
            shape = ShapeRole.Small,
            height = 38.dp,
            horizontalPadding = 14.dp,
            iconPadding = 8.dp,
            iconSize = IconSizeSpec.Fixed(16.dp),
            labelRole = TypeRole.Label,
            labelWeight = FontWeight.SemiBold,
            // As high in its row as it is drawn: a finger still finds it round its edges.
            reservesTouchTarget = false
        )
    ),
    SwitchStyle.override(
        SwitchStyle(
            trackWidth = 50.dp,
            trackHeight = 30.dp,
            thumbSizeOff = 22.dp,
            thumbSizeOn = 22.dp,
            thumbSizePressed = 24.dp,
            strokeWidth = 0.dp,
            thumbAlwaysLight = false
        )
    ),
    FilledTextFieldStyle.override(
        FilledTextFieldStyle(
            shape = ShapeRole.Large,
            height = 60.dp,
            horizontalPadding = 16.dp,
            textRole = TypeRole.Callout,
            textWeight = FontWeight.SemiBold,
            placeholderWeight = FontWeight.Medium,
            keepsLabelRaised = true
        )
    ),
    DialogStyle.override(
        DialogStyle(
            shape = ShapeSpec.Fixed(RoundedCornerShape(26.dp)),
            maxWidth = 400.dp,
            iconSize = IconSizeSpec.Fixed(26.dp),
            iconContainerSize = 52.dp,
            iconShape = ShapeRole.Large,
            headerAlignment = Alignment.Start
        )
    ),
    SnackbarStyle.override(
        SnackbarStyle(shape = ShapeRole.Large, minHeight = 56.dp, margin = 16.dp, elevation = 0.dp)
    )
)
