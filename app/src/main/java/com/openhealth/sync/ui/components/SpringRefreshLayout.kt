package com.openhealth.sync



import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SpringRefreshLayout(refreshing: Boolean, onRefresh: () -> Unit, content: @Composable () -> Unit) {
    val state = rememberPullToRefreshState()
    val fraction = state.distanceFraction.coerceIn(0f, 1.5f)
    val displacement = 64.dp * (if (refreshing) maxOf(1f, fraction) else fraction)
    val accent = MaterialTheme.colorScheme.primary
    val label = stringResource(if (refreshing) R.string.sync_status_updating else R.string.dashboard_pull_refresh)
    // BITLUT_REFRESH_VIEWPORT_V6
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds(),
    ) {
        PullToRefreshBox(
        isRefreshing = refreshing, onRefresh = onRefresh, state = state,
        modifier = Modifier.fillMaxSize().clipToBounds(),
        indicator = {
            if (refreshing || fraction > 0f) {
                Box(Modifier.align(Alignment.TopCenter).height(displacement).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (refreshing) {
                        CircularProgressIndicator(Modifier.size(24.dp).semantics { contentDescription = label }, color = accent, strokeWidth = 2.5.dp)
                    } else {
                        Canvas(Modifier.size(width = 36.dp, height = minOf(44.dp, displacement)).semantics { contentDescription = label }) {
                            val x = size.width / 2f
                            val top = size.height * 0.17f
                            val bottom = size.height * 0.83f
                            val head = minOf(size.width * 0.23f, (bottom - top) / 2f)
                            val stroke = 2.dp.toPx()
                            // The stem stretches with pull distance; the arrow turns upward at the threshold.
                            val tip = if (fraction >= 1f) top else bottom
                            val direction = if (fraction >= 1f) 1f else -1f
                            drawLine(accent, Offset(x, top), Offset(x, bottom), stroke, StrokeCap.Round)
                            drawLine(accent, Offset(x - head, tip + direction * head), Offset(x, tip), stroke, StrokeCap.Round)
                            drawLine(accent, Offset(x + head, tip + direction * head), Offset(x, tip), stroke, StrokeCap.Round)
                        }
                    }
                }
            }
        }
    ) {
        Box(Modifier.fillMaxSize().offset(y = displacement)) { content() }
    }
    }
}
