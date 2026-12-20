package com.openhealth.sync

// BITLUT_HEALTH_RECOVERY_V3
import androidx.compose.material3.MaterialTheme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openhealth.sync.ui.theme.AugustColor
import com.openhealth.sync.ui.theme.AugustMotion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

private const val SECRET_TAP_COUNT = 5
private const val SECRET_TAP_WINDOW_MS = 2000L
// Four destinations share a compact reference-style dock. Insets stay owned by Scaffold.
private val NAV_BAR_OUTER_HORIZONTAL_MARGIN = 12.dp
private val NAV_BAR_OUTER_VERTICAL_MARGIN = 6.dp
private val NAV_BAR_CONTROL_HEIGHT = 56.dp
private val NAV_GLYPH_SIZE = 24.dp
private const val NAV_GLYPH_FLASH_HOLD_MS = 120L

/** Compact four-destination dock: Today, Workouts, Nutrition, Settings. Sync lives on the Today screen. */
@Composable
internal fun AugustBottomNav(
    selected: MainTab,
    onSelected: (MainTab) -> Unit,
    onSecretLogViewerTriggered: () -> Unit = {}
) {
    var secretTapCount by remember { mutableIntStateOf(0) }
    var lastSecretTapAtMs by remember { mutableLongStateOf(0L) }
    val shellShape = remember { RoundedCornerShape(32.dp) }

    fun onSettingsTabTapped() {
        val now = System.currentTimeMillis()
        secretTapCount = if (now - lastSecretTapAtMs <= SECRET_TAP_WINDOW_MS) secretTapCount + 1 else 1
        lastSecretTapAtMs = now
        if (secretTapCount >= SECRET_TAP_COUNT) {
            secretTapCount = 0
            onSecretLogViewerTriggered()
        }
    }

    Box(
        modifier = Modifier.bitLutNeoGlass(navigation = true)
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = NAV_BAR_OUTER_HORIZONTAL_MARGIN, vertical = NAV_BAR_OUTER_VERTICAL_MARGIN),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .shadow(
                    elevation = 3.dp,
                    shape = shellShape,
                    ambientColor = AugustColor.Navy.copy(alpha = 0.08f),
                    spotColor = AugustColor.Navy.copy(alpha = 0.08f)
                )
                .clip(shellShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AugustDestination(
                modifier = Modifier.weight(1f),
                tab = MainTab.Today,
                selected = selected == MainTab.Today,
                onClick = { onSelected(MainTab.Today) }
            )
            AugustDestination(
                modifier = Modifier.weight(1f),
                tab = MainTab.Workouts,
                selected = selected == MainTab.Workouts,
                onClick = { onSelected(MainTab.Workouts) }
            )
            AugustDestination(
                modifier = Modifier.weight(1f),
                tab = MainTab.Nutrition,
                selected = selected == MainTab.Nutrition,
                onClick = { onSelected(MainTab.Nutrition) }
            )
            AugustDestination(
                modifier = Modifier.weight(1f),
                tab = MainTab.Settings,
                selected = selected == MainTab.Settings,
                onClick = {
                    onSettingsTabTapped()
                    onSelected(MainTab.Settings)
                }
            )
        }
    }
}

@Composable
private fun AugustDestination(
    modifier: Modifier,
    tab: MainTab,
    selected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val shape = remember { RoundedCornerShape(22.dp) }
    var tapFlash by remember { mutableStateOf(false) }
    LaunchedEffect(pressed) {
        if (pressed) {
            tapFlash = true
        } else {
            delay(NAV_GLYPH_FLASH_HOLD_MS)
            tapFlash = false
        }
    }
    val highlighted = pressed || tapFlash
    val label = when (tab) {
        MainTab.Today -> stringResource(R.string.tab_today)
        MainTab.Workouts -> stringResource(R.string.tab_workouts)
        MainTab.Nutrition -> stringResource(R.string.tab_nutrition)
        MainTab.Settings -> stringResource(R.string.tab_settings)
    }

    // Selected surface and glyph both follow the current Material theme.
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(AugustMotion.DefaultMs, easing = AugustMotion.StandardEasing),
        label = "destinationContent"
    )
    // A small press depth + asymmetric tilt gives the dock a tactile glass feel.
    // The under-damped return is intentional: it creates one restrained release tremor,
    // while the low amplitude keeps August calm rather than cartoon-like.
    // BITLUT_FINAL_UI_SPRINT_2026_09_11
    val scale by animateFloatAsState(
        targetValue = if (pressed) AugustMotion.DestinationPressScale else 1f,
        animationSpec = tween(AugustMotion.FastMs, easing = AugustMotion.StandardEasing),
        label = "destinationPressScale"
    )
    val pressDepth by animateDpAsState(
        targetValue = if (pressed) AugustMotion.PressTranslationDp.dp else 0.dp,
        animationSpec = tween(AugustMotion.FastMs, easing = AugustMotion.StandardEasing),
        label = "destinationPressDepth"
    )
    val pressTilt by animateFloatAsState(
        targetValue = if (pressed) {
            if (tab == MainTab.Today || tab == MainTab.Workouts) -AugustMotion.DestinationPressTiltDegrees
            else AugustMotion.DestinationPressTiltDegrees
        } else 0f,
        animationSpec = tween(AugustMotion.FastMs, easing = AugustMotion.StandardEasing),
        label = "destinationPressTilt"
    )

    Column(
        modifier = modifier
            .heightIn(min = NAV_BAR_CONTROL_HEIGHT)
            .fillMaxHeight()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationY = pressDepth.toPx()
                rotationZ = pressTilt
            }
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.11f) else Color.Transparent)
            .border(
                width = if (focused) 2.dp else 0.dp,
                color = if (focused) AugustColor.Purple else Color.Transparent,
                shape = shape
            )
            .semantics { this.selected = selected }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(horizontal = 4.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AugustNavGlyph(tab = tab, selected = selected, highlighted = highlighted)
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            color = contentColor,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            autoSize = TextAutoSize.StepBased(
                minFontSize = 10.sp,
                maxFontSize = 12.sp,
                stepSize = 0.5.sp
            ),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 2,
            softWrap = true,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Crisp vector glyphs with restrained, theme-aware selection motion. */
@Composable
private fun AugustNavGlyph(
    tab: MainTab,
    selected: Boolean,
    highlighted: Boolean
) {
    val color by animateColorAsState(
        targetValue = when {
            highlighted -> MaterialTheme.colorScheme.primary
            selected -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(AugustMotion.FastMs, easing = AugustMotion.StandardEasing),
        label = "navGlyphColor"
    )
    val selectProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(AugustMotion.DefaultMs, easing = AugustMotion.StandardEasing),
        label = "navGlyphSelect"
    )
    val pressProgress by animateFloatAsState(
        targetValue = if (highlighted) 1f else 0f,
        animationSpec = tween(AugustMotion.FastMs, easing = AugustMotion.StandardEasing),
        label = "navGlyphPress"
    )

    Canvas(modifier = Modifier.size(NAV_GLYPH_SIZE)) {
        val unit = size.minDimension / 24f
        // Stroke eases from 1.7 to 2.2 grid units on selection (clamped so the
        // spring overshoot never makes the line balloon).
        val stroke = Stroke(
            width = (1.7f + 0.5f * selectProgress.coerceIn(0f, 1f)) * unit,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        when (tab) {
            MainTab.Today -> drawTodayGlyph(color, stroke, unit, selectProgress, pressProgress)
            MainTab.Workouts -> drawWorkoutsGlyph(color, stroke, unit, selectProgress, pressProgress)
            MainTab.Nutrition -> drawNutritionGlyph(color, stroke, unit, selectProgress, pressProgress)
            MainTab.Settings -> drawSettingsGlyph(color, stroke, unit, selectProgress, pressProgress)
        }
    }
}

/** Calendar page with binder rings and a "today" dot. */
private fun DrawScope.drawTodayGlyph(
    color: Color,
    stroke: Stroke,
    unit: Float,
    select: Float,
    press: Float
) {
    drawRoundRect(
        color = color,
        topLeft = Offset(3.5f * unit, 5f * unit),
        size = Size(17f * unit, 15.5f * unit),
        cornerRadius = CornerRadius(4f * unit, 4f * unit),
        style = stroke
    )
    drawLine(
        color = color,
        start = Offset(4f * unit, 10f * unit),
        end = Offset(20f * unit, 10f * unit),
        strokeWidth = stroke.width,
        cap = StrokeCap.Round
    )
    // Binder rings lift slightly while pressed.
    val lift = 1.2f * press * unit
    drawLine(
        color = color,
        start = Offset(8f * unit, 2.8f * unit - lift),
        end = Offset(8f * unit, 6.8f * unit - lift),
        strokeWidth = stroke.width,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = Offset(16f * unit, 2.8f * unit - lift),
        end = Offset(16f * unit, 6.8f * unit - lift),
        strokeWidth = stroke.width,
        cap = StrokeCap.Round
    )
    // "Today" dot: grows on selection (spring overshoot = pop), squeezes on press.
    val dotRadius = (1.5f + 0.9f * select - 0.35f * press) * unit
    drawCircle(
        color = color,
        radius = dotRadius.coerceAtLeast(0f),
        center = Offset(12f * unit, 15.25f * unit)
    )
}

/** Eight-tooth gear with a centre hole. */
private fun DrawScope.drawSettingsGlyph(
    color: Color,
    stroke: Stroke,
    unit: Float,
    select: Float,
    press: Float
) {
    val centre = Offset(12f * unit, 12f * unit)
    val gear = Path()
    for (tooth in 0 until GEAR_TEETH) {
        val mid = tooth * (360f / GEAR_TEETH)
        val rootStart = polar(centre, GEAR_ROOT_RADIUS * unit, mid - GEAR_ROOT_HALF_ANGLE)
        val tipStart = polar(centre, GEAR_TIP_RADIUS * unit, mid - GEAR_TIP_HALF_ANGLE)
        val tipEnd = polar(centre, GEAR_TIP_RADIUS * unit, mid + GEAR_TIP_HALF_ANGLE)
        val rootEnd = polar(centre, GEAR_ROOT_RADIUS * unit, mid + GEAR_ROOT_HALF_ANGLE)
        if (tooth == 0) gear.moveTo(rootStart.x, rootStart.y) else gear.lineTo(rootStart.x, rootStart.y)
        gear.lineTo(tipStart.x, tipStart.y)
        gear.lineTo(tipEnd.x, tipEnd.y)
        gear.lineTo(rootEnd.x, rootEnd.y)
    }
    gear.close()
    // One full tooth step (45 degrees) on selection, an extra kick while pressed.
    rotate(45f * select + 35f * press, centre) {
        drawPath(path = gear, color = color, style = stroke)
        drawCircle(color = color, radius = 2.9f * unit, center = centre, style = stroke)
    }
}

/** Dumbbell: two plates joined by a bar, with a short end cap on each side. */
private fun DrawScope.drawWorkoutsGlyph(
    color: Color,
    stroke: Stroke,
    unit: Float,
    select: Float,
    press: Float
) {
    val centre = Offset(12f * unit, 12f * unit)
    // Plates grow a little taller on selection (spring overshoot = pop).
    val grow = 1f * select
    // The whole dumbbell tips while pressed.
    rotate(-12f * press, centre) {
        for (plateLeft in floatArrayOf(5f, 15.6f)) {
            drawRoundRect(
                color = color,
                topLeft = Offset(plateLeft * unit, (6.2f - grow / 2f) * unit),
                size = Size(3.4f * unit, (11.6f + grow) * unit),
                cornerRadius = CornerRadius(1.4f * unit, 1.4f * unit),
                style = stroke
            )
        }
        drawLine(
            color = color,
            start = Offset(8.4f * unit, 12f * unit),
            end = Offset(15.6f * unit, 12f * unit),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round
        )
        for (capX in floatArrayOf(2.2f, 21.8f)) {
            drawLine(
                color = color,
                start = Offset(capX * unit, 9.7f * unit),
                end = Offset(capX * unit, 14.3f * unit),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
    }
}

/** Fork (three tines) and knife, drawn as outlines like the other glyphs. */
private fun DrawScope.drawNutritionGlyph(
    color: Color,
    stroke: Stroke,
    unit: Float,
    select: Float,
    press: Float
) {
    val centre = Offset(12f * unit, 12f * unit)
    // Cutlery tips rise a little on selection (spring overshoot = pop).
    val top = (3.2f - 0.8f * select) * unit
    // The whole glyph tips while pressed.
    rotate(8f * press, centre) {
        val fork = Path().apply {
            moveTo(5.2f * unit, top)
            lineTo(5.2f * unit, 7.6f * unit)
            cubicTo(5.2f * unit, 9.9f * unit, 6.4f * unit, 10.8f * unit, 8f * unit, 10.8f * unit)
            cubicTo(9.6f * unit, 10.8f * unit, 10.8f * unit, 9.9f * unit, 10.8f * unit, 7.6f * unit)
            lineTo(10.8f * unit, top)
        }
        drawPath(path = fork, color = color, style = stroke)
        // Fork centre tine + handle, and the knife spine, are one line each.
        for (lineX in floatArrayOf(8f, 17f)) {
            drawLine(
                color = color,
                start = Offset(lineX * unit, top),
                end = Offset(lineX * unit, 20.8f * unit),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        val blade = Path().apply {
            moveTo(17f * unit, top)
            cubicTo(20.8f * unit, 4.4f * unit, 21.4f * unit, 10.4f * unit, 17f * unit, 12.6f * unit)
        }
        drawPath(path = blade, color = color, style = stroke)
    }
}

private const val GEAR_TEETH = 8
private const val GEAR_TIP_RADIUS = 9.4f
private const val GEAR_ROOT_RADIUS = 7.2f
private const val GEAR_TIP_HALF_ANGLE = 8f
private const val GEAR_ROOT_HALF_ANGLE = 13f

private fun polar(centre: Offset, radius: Float, degrees: Float): Offset {
    val radians = (degrees * PI / 180.0).toFloat()
    return Offset(centre.x + radius * cos(radians), centre.y + radius * sin(radians))
}
