package com.openhealth.sync

// BITLUT_HEALTH_RECOVERY_V3

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import com.openhealth.sync.ui.theme.AugustElevation
import com.openhealth.sync.ui.theme.AugustRadius
import com.openhealth.sync.ui.theme.AugustSpace

/**
 * Canonical BitLut card surface.
 *
 * 2026 minimalist pass: cards are borderless, separated from the
 * background by a soft ambient shadow instead of a 1dp stroke (Apple
 * Health / iOS card convention). No interaction animation unless the
 * caller itself is clickable. Hero cards keep their own, stronger shadow
 * to preserve hierarchy.
 */
@Composable
internal fun SoftCard(
    palette: BitPalette,
    modifier: Modifier = Modifier.fillMaxWidth(),
    hero: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = remember(hero) {
        RoundedCornerShape(if (hero) AugustRadius.Hero else AugustRadius.Card)
    }
    val background = palette.card
    val shadowElevation = if (hero) 3.dp else 1.dp
    val shadowColor = if (hero) AugustElevation.HeroShadowColor else AugustElevation.CardShadowColor
    val shadowAlpha = if (hero) AugustElevation.HeroShadowAlpha else AugustElevation.CardShadowAlpha

    Column(
        modifier = modifier.bitLutNeoGlass()
            .shadow(
                elevation = shadowElevation,
                shape = shape,
                ambientColor = shadowColor.copy(alpha = shadowAlpha),
                spotColor = shadowColor.copy(alpha = shadowAlpha)
            )
            .clip(shape)
            .background(background)
            .border(0.5.dp, palette.stroke.copy(alpha = if (palette.dark) 0.16f else 0.07f), shape)
            .padding(if (hero) AugustSpace.s20 else AugustSpace.s16),
        content = content
    )
}
