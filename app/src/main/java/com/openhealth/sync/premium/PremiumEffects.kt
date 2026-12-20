package com.openhealth.sync.premium

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collect
import java.util.function.Consumer

@Composable
internal fun premiumHaptic(): () -> Unit {
    val feedback = LocalHapticFeedback.current

    return remember(feedback) {
        {
            feedback.performHapticFeedback(
                HapticFeedbackType.TextHandleMove,
            )
        }
    }
}

@Composable
internal fun premiumLowPower(): Boolean {
    val context = LocalContext.current
    val dark = isSystemInDarkTheme()

    return remember(context, dark) {
        val activityManager = context.getSystemService(
            Context.ACTIVITY_SERVICE,
        ) as? ActivityManager

        val powerManager = context.getSystemService(
            Context.POWER_SERVICE,
        ) as? android.os.PowerManager

        val memory = ActivityManager.MemoryInfo()

        activityManager?.getMemoryInfo(memory)

        Build.VERSION.SDK_INT < 31 ||
            activityManager?.isLowRamDevice == true ||
            memory.lowMemory ||
            memory.totalMem in 1L..(3L * 1024L * 1024L * 1024L) ||
            powerManager?.isPowerSaveMode == true
    }
}

@Composable
internal fun premiumSurfaceAlpha(
    normal: Float,
    reduced: Float = 0.97f,
): Float = if (premiumLowPower()) reduced else normal

@Composable
internal fun PremiumWindowBlur(): Boolean {
    val view = LocalView.current
    val context = LocalContext.current
    val lowPower = premiumLowPower()

    var enabled by remember(view) { mutableStateOf(false) }

    DisposableEffect(view, lowPower) {
        if (Build.VERSION.SDK_INT >= 31 && !lowPower) {
            val provider = view.parent as? DialogWindowProvider
            val window = provider?.window

            val manager = context.getSystemService(
                WindowManager::class.java,
            )

            if (window != null && manager != null) {
                val originalDim = window.attributes.dimAmount

                val listener = Consumer<Boolean> { available ->
                    enabled = available

                    if (available) {
                        window.addFlags(
                            WindowManager.LayoutParams.FLAG_BLUR_BEHIND,
                        )

                        window.attributes = window.attributes.apply {
                            blurBehindRadius = 36
                            dimAmount = 0.12f
                        }

                        window.setBackgroundBlurRadius(48)
                    } else {
                        window.clearFlags(
                            WindowManager.LayoutParams.FLAG_BLUR_BEHIND,
                        )

                        window.setBackgroundBlurRadius(0)
                        window.setDimAmount(0.32f)
                    }
                }

                manager.addCrossWindowBlurEnabledListener(listener)

                onDispose {
                    manager.removeCrossWindowBlurEnabledListener(listener)
                    window.clearFlags(
                        WindowManager.LayoutParams.FLAG_BLUR_BEHIND,
                    )
                    window.setBackgroundBlurRadius(0)
                    window.setDimAmount(originalDim)
                }
            } else {
                onDispose { }
            }
        } else {
            onDispose { }
        }
    }

    return enabled
}

@Composable
internal fun PremiumPredictiveFrame(
    enabled: Boolean,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    val progress = remember { Animatable(0f) }

    PredictiveBackHandler(enabled = enabled) { events ->
        try {
            events.collect { event ->
                progress.snapTo(event.progress.coerceIn(0f, 1f))
            }

            progress.snapTo(0f)
            onBack()
        } catch (cancelled: CancellationException) {
            progress.snapTo(0f)
            throw cancelled
        } finally {
            if (progress.value != 0f) {
                progress.snapTo(0f)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .graphicsLayer {
                val fraction = progress.value
                translationX = size.width * 0.08f * fraction
                scaleX = 1f - 0.055f * fraction
                scaleY = 1f - 0.055f * fraction
                alpha = 1f - 0.12f * fraction
                clip = true
            },
    ) {
        content()
    }
}
