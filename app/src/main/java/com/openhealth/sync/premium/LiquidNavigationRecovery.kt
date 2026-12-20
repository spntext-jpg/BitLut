package com.openhealth.sync.premium



import androidx.compose.ui.graphics.luminance
import androidx.compose.material3.MaterialTheme
import android.view.View
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import java.util.WeakHashMap
import kotlin.math.roundToInt

internal object DashboardViewportMath {
    const val NoNavigation = Int.MIN_VALUE

    fun availableHeight(
        parentHeight: Int,
        contentTop: Int,
        navigationTop: Int,
        safetyGap: Int,
    ): Int {
        if (parentHeight <= 0) return 0

        if (
            navigationTop == NoNavigation ||
            contentTop == NoNavigation
        ) {
            return parentHeight
        }

        val available = navigationTop.toLong() -
            contentTop.toLong() -
            safetyGap.coerceAtLeast(0).toLong()

        return available.coerceIn(0L, parentHeight.toLong()).toInt()
    }

    fun navigationMargin(
        widthDp: Int,
        fontScale: Float,
    ): Int = when {
        widthDp < 340 || fontScale >= 1.65f -> 5
        widthDp < 380 || fontScale >= 1.30f -> 9
        widthDp < 440 -> 13
        widthDp < 600 -> 18
        else -> 24
    }
}

private class NavigationWindowState {
    var top by mutableIntStateOf(DashboardViewportMath.NoNavigation)
    var owner: Any? = null
}

private object NavigationWindows {
    private val windows = WeakHashMap<View, NavigationWindowState>()

    fun state(view: View): NavigationWindowState =
        synchronized(windows) {
            windows.getOrPut(view) { NavigationWindowState() }
        }
}

/**
 * Measured in window coordinates rather than a hard-coded navbar height.
 *
 * The bound belongs to the content viewport, not to a translated child.
 * A Scaffold that already reserves the navigation height keeps its bounds.
 */
internal fun Modifier.dashboardViewportV61(): Modifier = composed {
    val view = LocalView.current

    val navigation = remember(view) {
        NavigationWindows.state(view)
    }

    var top by remember(view) {
        mutableIntStateOf(DashboardViewportMath.NoNavigation)
    }

    this
        .onGloballyPositioned { coordinates ->
            if (coordinates.isAttached) {
                val current = coordinates
                    .localToWindow(Offset.Zero)
                    .y

                if (current.isFinite()) {
                    val next = current.roundToInt()
                    if (top != next) top = next
                }
            }
        }
        .clipToBounds()
        .layout { measurable, constraints ->
            if (!constraints.hasBoundedHeight) {
                val placeable = measurable.measure(constraints)

                layout(placeable.width, placeable.height) {
                    placeable.placeRelative(0, 0)
                }
            } else {
                val outerHeight = constraints.maxHeight

                val available = DashboardViewportMath.availableHeight(
                    parentHeight = outerHeight,
                    contentTop = top,
                    navigationTop = navigation.top,
                    safetyGap = 8.dp.roundToPx(),
                )

                val childConstraints = constraints.copy(
                    minHeight = minOf(constraints.minHeight, available),
                    maxHeight = available,
                )

                val placeable = measurable.measure(childConstraints)

                val measuredHeight = placeable.height.coerceIn(
                    constraints.minHeight,
                    constraints.maxHeight,
                )

                layout(
                    width = placeable.width,
                    height = measuredHeight,
                ) {
                    placeable.placeRelative(0, 0)
                }
            }
        }
        .clipToBounds()
}

internal object LiquidGlassAppearanceV62 {
    const val DarkThreshold = 0.42f

    fun isDark(surfaceLuminance: Float): Boolean =
        surfaceLuminance.isFinite() &&
            surfaceLuminance.coerceIn(0f, 1f) < DarkThreshold

    fun topAlpha(dark: Boolean, reduced: Boolean): Float =
        when {
            reduced && dark -> 0.60f
            reduced -> 0.55f
            dark -> 0.35f
            else -> 0.30f
        }

    fun bottomAlpha(dark: Boolean, reduced: Boolean): Float =
        when {
            reduced && dark -> 0.69f
            reduced -> 0.64f
            dark -> 0.46f
            else -> 0.41f
        }

    fun edgeAlpha(dark: Boolean): Float =
        if (dark) 0.23f else 0.72f
}

/**
 * Transparent navigation treatment driven by the active application theme.
 *
 * No system-theme lookup, opaque foundation, elevation shadow or duplicate
 * Material surface is used beneath the navigation content.
 */
internal fun Modifier.liquidNavigationV61(): Modifier = composed {
    val view = LocalView.current
    val configuration = LocalConfiguration.current

    val scheme = MaterialTheme.colorScheme
    val background = scheme.background
    val surface = scheme.surface

    val dark = LiquidGlassAppearanceV62.isDark(
        surface.luminance(),
    )

    val lowPower = premiumLowPower()

    val navigation = remember(view) {
        NavigationWindows.state(view)
    }

    val owner = remember { Any() }

    val margin = DashboardViewportMath.navigationMargin(
        widthDp = configuration.screenWidthDp,
        fontScale = configuration.fontScale,
    )

    val capsule = RoundedCornerShape(30.dp)

    DisposableEffect(navigation, owner) {
        navigation.owner = owner

        onDispose {
            if (navigation.owner === owner) {
                navigation.owner = null
                navigation.top = DashboardViewportMath.NoNavigation
            }
        }
    }

    val upperTint = if (dark) {
        androidx.compose.ui.graphics.lerp(
            surface,
            Color.White,
            0.065f,
        )
    } else {
        androidx.compose.ui.graphics.lerp(
            surface,
            Color.White,
            0.56f,
        )
    }

    val lowerTint = if (dark) {
        androidx.compose.ui.graphics.lerp(
            background,
            surface,
            0.42f,
        )
    } else {
        androidx.compose.ui.graphics.lerp(
            background,
            surface,
            0.55f,
        )
    }

    val upperColor = upperTint.copy(
        alpha = LiquidGlassAppearanceV62.topAlpha(
            dark = dark,
            reduced = lowPower,
        ),
    )

    val lowerColor = lowerTint.copy(
        alpha = LiquidGlassAppearanceV62.bottomAlpha(
            dark = dark,
            reduced = lowPower,
        ),
    )

    val topEdge = Color.White.copy(
        alpha = LiquidGlassAppearanceV62.edgeAlpha(dark),
    )

    val lowerEdge = scheme.outlineVariant.copy(
        alpha = if (dark) 0.34f else 0.38f,
    )

    this
        .padding(
            start = margin.dp,
            end = margin.dp,
            top = 5.dp,
            bottom = 7.dp,
        )
        .onGloballyPositioned { coordinates ->
            if (coordinates.isAttached && coordinates.size.height > 0) {
                val measuredTop = coordinates
                    .localToWindow(Offset.Zero)
                    .y

                if (measuredTop.isFinite()) {
                    navigation.owner = owner

                    val next = measuredTop.roundToInt()

                    if (navigation.top != next) {
                        navigation.top = next
                    }
                }
            }
        }
        .clip(capsule)
        .drawWithCache {
            val corner = minOf(
                30.dp.toPx(),
                size.height / 2f,
                size.width / 2f,
            ).coerceAtLeast(0f)

            val radius = CornerRadius(corner, corner)

            val glass = Brush.verticalGradient(
                colors = listOf(
                    upperColor,
                    lowerColor,
                ),
                startY = 0f,
                endY = size.height.coerceAtLeast(1f),
            )

            val rim = Brush.linearGradient(
                colors = listOf(
                    topEdge,
                    topEdge.copy(
                        alpha = if (dark) 0.085f else 0.25f,
                    ),
                    lowerEdge,
                ),
                start = Offset.Zero,
                end = Offset(
                    size.width.coerceAtLeast(1f),
                    size.height.coerceAtLeast(1f),
                ),
            )

            val strokeWidth = 0.85.dp.toPx()
            val half = strokeWidth / 2f

            onDrawWithContent {
                if (size.width > 0f && size.height > 0f) {
                    drawRoundRect(
                        brush = glass,
                        cornerRadius = radius,
                    )
                }

                drawContent()

                if (
                    size.width > strokeWidth &&
                    size.height > strokeWidth
                ) {
                    drawRoundRect(
                        brush = rim,
                        topLeft = Offset(half, half),
                        size = Size(
                            size.width - strokeWidth,
                            size.height - strokeWidth,
                        ),
                        cornerRadius = CornerRadius(
                            (corner - half).coerceAtLeast(0f),
                            (corner - half).coerceAtLeast(0f),
                        ),
                        style = Stroke(width = strokeWidth),
                    )
                }
            }
        }
}
