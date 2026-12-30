package com.pantrixapp.raf.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixui.foundation.theme.preset.DesignPreset
import com.pantrixui.foundation.token.color.Dark
import com.pantrixui.foundation.token.color.Light
import com.pantrixui.foundation.token.color.PantrixColor
import com.pantrixui.foundation.token.color.PantrixColors
import com.pantrixui.foundation.token.shape.PantrixShapes
import com.pantrixui.foundation.token.typography.PantrixTypography

/**
 * Raf's look: its colours, its type and its corners, given to Pantrix UI as one preset.
 *
 * @property language The app's language, which chooses the typeface: Arabic has one of its own.
 */
@Immutable
data class RafPreset(private val language: AppLanguage) : DesignPreset {
    override val name: String = "Raf"

    override fun colors(dark: Boolean): PantrixColors {
        val raf = RafColors(dark)
        return (if (dark) PantrixColors.Dark else PantrixColors.Light).copy(
            primary = PantrixColor(raf.pine, raf.onPine, raf.positiveSoft, raf.positive),
            success = PantrixColor(raf.positive, raf.onPine, raf.positiveSoft, raf.positive),
            warning = PantrixColor(raf.warning, raf.onWarning, raf.warningSoft, raf.ink),
            danger = PantrixColor(raf.negative, raf.onNegative, raf.negativeSoft, raf.ink),
            neutral = PantrixColor(raf.ink, raf.ground, raf.sunk, raf.ink),
            background = raf.ground,
            surface = raf.card,
            onSurface = raf.ink,
            disabledContainer = raf.sunk,
            disabledContent = raf.faded,
            textPrimary = raf.ink,
            textSecondary = raf.muted,
            textDisabled = raf.faded,
            textInverse = raf.ground,
            border = raf.line,
            borderHover = raf.faded,
            borderStrong = raf.muted,
            divider = raf.line,
            focusRing = raf.pine,
            scrim = Color(0x8F050B08)
        )
    }

    @Composable
    override fun typography(): PantrixTypography = rememberRafTypography(language)

    @Composable
    override fun shapes(): PantrixShapes = remember {
        PantrixShapes(
            xs = RoundedCornerShape(8.dp),
            sm = RoundedCornerShape(12.dp),
            md = RoundedCornerShape(14.dp),
            lg = RoundedCornerShape(16.dp),
            xl = RoundedCornerShape(20.dp)
        )
    }
}
