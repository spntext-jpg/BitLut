package com.openhealth.sync

// BITLUT_LIQUID_GLASS_V5

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

/**
 * Shared, local rendering policy for BitLut glass surfaces.
 *
 * No screenshots, backdrop capture, platform blur, bitmap allocations or
 * permanent animation loops. Existing content, semantics and click targets
 * remain owned by the component using the modifier.
 */
private object NeoGlassTokens {
    val cardShape = RoundedCornerShape(22.dp)
    val heroShape = RoundedCornerShape(26.dp)
    val navigationShape = RoundedCornerShape(24.dp)

    const val HOVER_IN_MS = 155
    const val HOVER_OUT_MS = 205
    const val PAGE_ARRIVAL_MS = 245
}

/**
 * A restrained specular rim and a colour wash over the existing surface.
 * The original background remains responsible for text contrast.
 */
internal fun Modifier.bitLutNeoGlass(
    hero: Boolean = false,
    navigation: Boolean = false,
    surfaceShape: Shape? = null,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()

    val hover = animateFloatAsState(
        targetValue = if (hovered) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (hovered) {
                NeoGlassTokens.HOVER_IN_MS
            } else {
                NeoGlassTokens.HOVER_OUT_MS
            },
            easing = FastOutSlowInEasing,
        ),
        label = "BitLut glass hover",
    )

    val scheme = MaterialTheme.colorScheme
    val dark = scheme.surface.luminance() < 0.5f
    val accent = scheme.primary

    val glassShape = surfaceShape ?: when {
        hero -> NeoGlassTokens.heroShape
        navigation -> NeoGlassTokens.navigationShape
        else -> NeoGlassTokens.cardShape
    }

    this
        .hoverable(interactionSource)
        .graphicsLayer {
            val progress = hover.value.coerceIn(0f, 1f)
            shape = glassShape
            clip = false
            translationY = if (navigation) {
                0f
            } else {
                -1.5.dp.toPx() * progress
            }
            val restingElevation = if (dark) 1.dp else 2.dp
            shadowElevation =
                restingElevation.toPx() + 3.dp.toPx() * progress
            ambientShadowColor = Color.Black.copy(
                alpha = if (dark) 0.16f else 0.08f,
            )
            spotShadowColor = Color.Black.copy(
                alpha = if (dark) 0.20f else 0.10f,
            )
        }
        .drawWithCache {
            val outline = glassShape.createOutline(
                size,
                layoutDirection,
                this,
            )

            val topAlpha = when {
                dark && hero -> 0.070f
                dark -> 0.046f
                hero -> 0.085f
                else -> 0.050f
            }

            val wash = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = topAlpha),
                    Color.White.copy(alpha = topAlpha * 0.14f),
                    accent.copy(alpha = if (hero) 0.024f else 0.010f),
                    Color.Transparent,
                ),
            )

            val rim = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (dark) 0.25f else 0.80f),
                    Color.White.copy(alpha = if (dark) 0.08f else 0.30f),
                    accent.copy(alpha = if (dark) 0.12f else 0.09f),
                    Color.Black.copy(alpha = if (dark) 0.03f else 0.055f),
                ),
            )

            val hoverRim = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.65f),
                    accent.copy(alpha = 0.48f),
                    accent.copy(alpha = 0.22f),
                ),
            )

            val edge = Stroke(width = 1.dp.toPx())
            val activeEdge = Stroke(width = 1.5.dp.toPx())

            onDrawWithContent {
                drawContent()

                if (size.width > 0f && size.height > 0f) {
                    drawOutline(
                        outline = outline,
                        brush = wash,
                    )

                    drawOutline(
                        outline = outline,
                        brush = rim,
                        style = edge,
                    )

                    val progress = hover.value.coerceIn(0f, 1f)

                    if (progress > 0f) {
                        drawOutline(
                            outline = outline,
                            brush = hoverRim,
                            alpha = progress * 0.82f,
                            style = activeEdge,
                        )
                    }
                }
            }
        }
}

/**
 * One finite entrance transition per screen composition.
 *
 * Does not recreate screen content, duplicate effects or restart data loads.
 * Compose animation specifications respect Android animation duration scale.
 */
internal fun Modifier.bitLutPageArrival(): Modifier = composed {
    var arrived by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        arrived = true
    }

    val progress = animateFloatAsState(
        targetValue = if (arrived) 1f else 0f,
        animationSpec = tween(
            durationMillis = NeoGlassTokens.PAGE_ARRIVAL_MS,
            easing = FastOutSlowInEasing,
        ),
        label = "BitLut page arrival",
    )

    this
        .bitLutViewport()
        .graphicsLayer {
            val fraction = progress.value.coerceIn(0f, 1f)
            alpha = 0.965f + 0.035f * fraction
            translationY = 4.dp.toPx() * (1f - fraction)
        }
}
