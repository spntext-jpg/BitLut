package com.openhealth.sync.premium

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import java.util.WeakHashMap
import kotlin.math.roundToInt

internal object CompactGlassMetrics108 {
    const val Height = 52
    const val TouchTarget = 48
    const val BottomGap = 6
    const val ContentGap = 10
    const val LightTopAlpha = 0.115f
    const val LightBottomAlpha = 0.175f
    const val DarkTopAlpha = 0.145f
    const val DarkBottomAlpha = 0.215f

    fun dark(luminance: Float): Boolean = luminance < 0.42f

    fun margin(width: Int): Int = when {
        width <= 320 -> 10
        width <= 360 -> 14
        width <= 411 -> 18
        else -> 22
    }

    fun overlap(
        listBottom: Int,
        navigationTop: Int,
        gap: Int,
        maximum: Int,
    ): Int {
        if (navigationTop == Int.MIN_VALUE || listBottom <= 0) return 0
        return (listBottom.toLong() - navigationTop.toLong() + gap)
            .coerceIn(0L, maximum.coerceAtLeast(0).toLong())
            .toInt()
    }

    fun section(name: String, fallback: Int): Int {
        val key = name.lowercase()
        return when {
            "workout" in key || "exercise" in key || "training" in key -> 1
            "nutrition" in key || "food" in key || "meal" in key -> 2
            "setting" in key || "preference" in key || "more" in key -> 3
            "summary" in key || "today" in key || "dashboard" in key ||
                "home" in key || "overview" in key -> 0
            else -> fallback.coerceIn(0, 3)
        }
    }
}

@Stable
private class GlassWindow108 {
    var top by mutableIntStateOf(Int.MIN_VALUE)
    var owner: Any? = null
}

private object GlassWindows108 {
    private val values = WeakHashMap<android.view.View, GlassWindow108>()

    fun state(view: android.view.View): GlassWindow108 =
        synchronized(values) {
            values.getOrPut(view) { GlassWindow108() }
        }
}

@Stable
internal class GlassListEdge108 internal constructor(
    private val top: () -> Int,
    private val gapPx: Int,
    private val maxPx: Int,
    private val density: Float,
) {
    private var bottom by mutableIntStateOf(0)

    val modifier: Modifier = Modifier.onGloballyPositioned { coordinates ->
        val next = (
            coordinates.positionInWindow().y + coordinates.size.height
        ).roundToInt()
        if (next != bottom) bottom = next
    }

    fun padding(original: PaddingValues): PaddingValues {
        val requested = CompactGlassMetrics108.overlap(
            listBottom = bottom,
            navigationTop = top(),
            gap = gapPx,
            maximum = maxPx,
        )

        if (requested <= 0) return original

        val required = (requested / density).dp
        val originalBottom = original.calculateBottomPadding()

        return object : PaddingValues {
            override fun calculateLeftPadding(
                layoutDirection: LayoutDirection,
            ): Dp = original.calculateLeftPadding(layoutDirection)

            override fun calculateTopPadding(): Dp =
                original.calculateTopPadding()

            override fun calculateRightPadding(
                layoutDirection: LayoutDirection,
            ): Dp = original.calculateRightPadding(layoutDirection)

            override fun calculateBottomPadding(): Dp =
                maxOf(originalBottom, required)
        }
    }
}

@Composable
internal fun rememberGlassListEdge108(): GlassListEdge108 {
    val view = LocalView.current
    val state = remember(view) { GlassWindows108.state(view) }
    val density = LocalDensity.current

    return remember(state, density) {
        GlassListEdge108(
            top = { state.top },
            gapPx = with(density) {
                CompactGlassMetrics108.ContentGap.dp.roundToPx()
            },
            maxPx = with(density) { 180.dp.roundToPx() },
            density = density.density,
        )
    }
}

internal fun PaddingValues.glassOverlayPadding108(
    enabled: Boolean,
): PaddingValues {
    if (!enabled) return this

    val original = this

    return object : PaddingValues {
        override fun calculateLeftPadding(
            layoutDirection: LayoutDirection,
        ): Dp = original.calculateLeftPadding(layoutDirection)

        override fun calculateTopPadding(): Dp =
            original.calculateTopPadding()

        override fun calculateRightPadding(
            layoutDirection: LayoutDirection,
        ): Dp = original.calculateRightPadding(layoutDirection)

        override fun calculateBottomPadding(): Dp = 0.dp
    }
}


@Composable
internal fun CompactGlassNavigation108(
    modifier: Modifier = Modifier,
    includeSystemInset: Boolean = true,
    content: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val dark = CompactGlassMetrics108.dark(scheme.surface.luminance())
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val view = LocalView.current

    val state = remember(view) { GlassWindows108.state(view) }
    val owner = remember { Any() }

    DisposableEffect(state, owner) {
        state.owner = owner

        onDispose {
            if (state.owner === owner) {
                state.owner = null
                state.top = Int.MIN_VALUE
            }
        }
    }

    val systemBottom = if (includeSystemInset) {
        with(density) {
            WindowInsets.navigationBars.getBottom(this).toDp()
        }
    } else {
        0.dp
    }

    val margin = CompactGlassMetrics108.margin(
        configuration.screenWidthDp,
    ).dp

    val tint = scheme.surface
        val upperAlpha = if (dark) {
            CompactGlassMetrics108.DarkTopAlpha
        } else {
            CompactGlassMetrics108.LightTopAlpha
        }
        val lowerAlpha = if (dark) {
            CompactGlassMetrics108.DarkBottomAlpha
        } else {
            CompactGlassMetrics108.LightBottomAlpha
        }

        val rimTop = if (dark) {
            Color.White.copy(alpha = 0.31f)
        } else {
            scheme.onSurface.copy(alpha = 0.19f)
        }

        val rimBottom = scheme.onSurface.copy(
            alpha = if (dark) 0.13f else 0.10f,
        )

    val capsule = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = margin,
                end = margin,
                bottom = systemBottom + CompactGlassMetrics108.BottomGap.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(CompactGlassMetrics108.Height.dp)
                .onGloballyPositioned { coordinates ->
                    val next = coordinates.positionInWindow().y.roundToInt()

                    if (state.owner === owner && state.top != next) {
                        state.top = next
                    }
                }
                .drawWithCache {
                                    val radius = size.height / 2f
                                    val glass = Brush.verticalGradient(
                                        colors = listOf(
                                            tint.copy(alpha = upperAlpha),
                                            tint.copy(alpha = lowerAlpha),
                                        ),
                                    )
                                    val rim = Brush.verticalGradient(
                                        colors = listOf(rimTop, rimBottom),
                                    )
                                    val stroke = 0.85.dp.toPx()
                                    val inset = stroke / 2f

                                    onDrawBehind {
                                        drawRoundRect(
                                            brush = glass,
                                            cornerRadius = CornerRadius(radius, radius),
                                        )
                                        drawRoundRect(
                                            brush = rim,
                                            topLeft = Offset(inset, inset),
                                            size = Size(
                                                (size.width - stroke).coerceAtLeast(0f),
                                                (size.height - stroke).coerceAtLeast(0f),
                                            ),
                                            cornerRadius = CornerRadius(
                                                (radius - inset).coerceAtLeast(0f),
                                            ),
                                            style = Stroke(stroke),
                                        )
                                    }
                                }
                .clip(capsule),
            contentAlignment = Alignment.Center,
            propagateMinConstraints = true,
        ) {
            content()
        }
    }
}
