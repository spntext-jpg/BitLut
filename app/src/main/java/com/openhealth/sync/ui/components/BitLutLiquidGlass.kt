package com.openhealth.sync

// BITLUT_LIQUID_GLASS_V5

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp

/**
 * Android-native material inspired by layered translucent glass.
 *
 * The implementation deliberately avoids reading pixels from other windows,
 * bitmap snapshots, RenderEffect blur and continuously running animations.
 */
internal object BitLutLiquidTokens {
    val navigationShape = RoundedCornerShape(30.dp)
    val guidanceShape = RoundedCornerShape(26.dp)
    val guidanceInsetShape = RoundedCornerShape(18.dp)

    const val DARK_NAV_ALPHA = 0.87f
    const val LIGHT_NAV_ALPHA = 0.84f
}

/**
 * Outer clipping boundary. It must precede translated or animated content.
 * It changes neither measurement nor the nested-scroll contract.
 */
internal fun Modifier.bitLutViewport(): Modifier = clipToBounds()

/**
 * Cached, low-contrast reflected light behind the screen contents.
 */
internal fun Modifier.bitLutLiquidBackdrop(): Modifier = composed {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.surface.luminance() < 0.5f
    val primary = scheme.primary
    val tertiary = scheme.tertiary

    this.drawWithCache {
        val width = size.width.coerceAtLeast(1f)
        val height = size.height.coerceAtLeast(1f)

        val upperLight = Brush.radialGradient(
            colors = listOf(
                primary.copy(alpha = if (dark) 0.075f else 0.045f),
                Color.Transparent,
            ),
            center = Offset(width * 0.94f, height * 0.04f),
            radius = width * 0.95f,
        )

        val lowerLight = Brush.radialGradient(
            colors = listOf(
                tertiary.copy(alpha = if (dark) 0.055f else 0.032f),
                Color.Transparent,
            ),
            center = Offset(width * 0.02f, height * 0.88f),
            radius = width * 0.90f,
        )

        onDrawBehind {
            if (size.width > 0f && size.height > 0f) {
                drawRect(brush = upperLight)
                drawRect(brush = lowerLight)
            }
        }
    }
}

@Composable
internal fun bitLutLiquidNavigationColor(): Color {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.surface.luminance() < 0.5f

    return scheme.surface.copy(
        alpha = if (dark) {
            BitLutLiquidTokens.DARK_NAV_ALPHA
        } else {
            BitLutLiquidTokens.LIGHT_NAV_ALPHA
        },
    )
}

/**
 * Floating navigation surrounds its content without altering item semantics.
 * The inset is reduced on narrow screens and with large accessibility fonts.
 */
internal fun Modifier.bitLutFloatingNavigation(): Modifier = composed {
    val configuration = LocalConfiguration.current
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.surface.luminance() < 0.5f
    val capsuleShape = BitLutLiquidTokens.navigationShape
    val navigationSurface = bitLutLiquidNavigationColor()

    val horizontalInset = when {
        configuration.fontScale >= 1.50f -> 4.dp
        configuration.screenWidthDp < 350 -> 6.dp
        configuration.screenWidthDp < 390 -> 10.dp
        configuration.screenWidthDp < 600 -> 14.dp
        else -> 20.dp
    }

    this
        .padding(
            start = horizontalInset,
            end = horizontalInset,
            top = 5.dp,
            bottom = 7.dp,
        )
        .graphicsLayer {
            shape = capsuleShape
            clip = false
            shadowElevation = if (dark) 12.dp.toPx() else 9.dp.toPx()
            ambientShadowColor = Color.Black.copy(
                alpha = if (dark) 0.22f else 0.12f,
            )
            spotShadowColor = Color.Black.copy(
                alpha = if (dark) 0.30f else 0.16f,
            )
        }
        .clip(capsuleShape)
        .background(navigationSurface)
        .drawWithCache {
            val width = size.width.coerceAtLeast(1f)
            val height = size.height.coerceAtLeast(1f)

            val light = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (dark) 0.075f else 0.18f),
                    Color.Transparent,
                    scheme.primary.copy(alpha = 0.022f),
                ),
                start = Offset.Zero,
                end = Offset(width * 0.90f, height),
            )

            val rim = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (dark) 0.30f else 0.90f),
                    Color.White.copy(alpha = if (dark) 0.11f else 0.36f),
                    scheme.primary.copy(alpha = if (dark) 0.16f else 0.12f),
                ),
                start = Offset.Zero,
                end = Offset(width, height),
            )

            val outline = capsuleShape.createOutline(
                size,
                layoutDirection,
                this,
            )
            val edge = Stroke(width = 1.dp.toPx())

            onDrawWithContent {
                drawRect(brush = light)
                drawContent()

                if (size.width > 0f && size.height > 0f) {
                    drawOutline(
                        outline = outline,
                        brush = rim,
                        style = edge,
                    )
                }
            }
        }
}

/**
 * A finite region of reflected light, behind the workout guidance content.
 */
internal fun Modifier.bitLutWorkoutLight(): Modifier = composed {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.surface.luminance() < 0.5f

    this.drawWithCache {
        val width = size.width.coerceAtLeast(1f)
        val height = size.height.coerceAtLeast(1f)

        val reflected = Brush.radialGradient(
            colors = listOf(
                scheme.primary.copy(alpha = if (dark) 0.14f else 0.10f),
                Color.Transparent,
            ),
            center = Offset(width * 0.98f, height * 0.04f),
            radius = width * 0.78f,
        )

        val reflection = Brush.horizontalGradient(
            colors = listOf(
                scheme.tertiary.copy(alpha = if (dark) 0.10f else 0.065f),
                Color.Transparent,
            ),
        )

        onDrawBehind {
            drawRect(brush = reflected)
            drawRect(
                brush = reflection,
                topLeft = Offset.Zero,
                size = Size(width * 0.72f, height),
            )
        }
    }
}
