package com.openhealth.sync.premium

import android.view.View
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.graphics.graphicsLayer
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

/**
 * Single translucent navigation shell.
 *
 * No opaque Material navigation surface may be drawn above this layer.
 * The colored edge is rendered independently from the content.
 */
internal fun Modifier.liquidNavigationV61(): Modifier = composed {
    val view = LocalView.current
    val configuration = LocalConfiguration.current
    val dark = isSystemInDarkTheme()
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

    val topColor = if (dark) {
        Color(0xFF283448).copy(
            alpha = if (lowPower) 0.89f else 0.66f,
        )
    } else {
        Color.White.copy(
            alpha = if (lowPower) 0.90f else 0.63f,
        )
    }

    val bottomColor = if (dark) {
        Color(0xFF111B2B).copy(
            alpha = if (lowPower) 0.93f else 0.78f,
        )
    } else {
        Color(0xFFF0F6FF).copy(
            alpha = if (lowPower) 0.94f else 0.76f,
        )
    }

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
        .graphicsLayer {
            shape = capsule
            clip = false

            shadowElevation = if (lowPower) {
                4.dp.toPx()
            } else {
                10.dp.toPx()
            }

            ambientShadowColor = if (dark) {
                Color.Black.copy(alpha = 0.20f)
            } else {
                Color(0xFF263D6A).copy(alpha = 0.10f)
            }

            spotShadowColor = if (dark) {
                Color.Black.copy(alpha = 0.31f)
            } else {
                Color(0xFF254978).copy(alpha = 0.16f)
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

            val body = Brush.verticalGradient(
                colors = listOf(topColor, bottomColor),
            )

            val edge = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(
                        alpha = if (dark) 0.26f else 0.84f,
                    ),
                    Color.White.copy(
                        alpha = if (dark) 0.06f else 0.28f,
                    ),
                    if (dark) {
                        Color(0xFF99B6F7).copy(alpha = 0.20f)
                    } else {
                        Color(0xFF7A9BD0).copy(alpha = 0.26f)
                    },
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            )

            val reflection = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(
                        alpha = if (dark) 0.075f else 0.16f,
                    ),
                    Color.Transparent,
                ),
                endY = size.height.coerceAtLeast(1f) * 0.60f,
            )

            val borderWidth = 1.dp.toPx()
            val half = borderWidth / 2f

            onDrawWithContent {
                if (size.width > 0f && size.height > 0f) {
                    drawRoundRect(
                        brush = body,
                        cornerRadius = radius,
                    )

                    if (!lowPower) {
                        drawRoundRect(
                            brush = reflection,
                            cornerRadius = radius,
                        )
                    }
                }

                drawContent()

                if (
                    size.width > borderWidth &&
                    size.height > borderWidth
                ) {
                    drawRoundRect(
                        brush = edge,
                        topLeft = Offset(half, half),
                        size = Size(
                            size.width - borderWidth,
                            size.height - borderWidth,
                        ),
                        cornerRadius = CornerRadius(
                            (corner - half).coerceAtLeast(0f),
                        ),
                        style = Stroke(width = borderWidth),
                    )
                }
            }
        }
}
