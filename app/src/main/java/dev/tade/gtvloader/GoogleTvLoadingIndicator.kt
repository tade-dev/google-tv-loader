package dev.tade.gtvloader

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.min

/**
 * Google TV style loading indicator, rebuilt in Jetpack Compose.
 *
 * A colored circle splits, a periwinkle companion appears, the pair orbits a
 * full turn, then they merge into a vertical pill that snaps back to a circle
 * in the next Google color. Orbit direction alternates every phase.
 */
@Composable
fun GoogleTvLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 128.dp,
    colors: List<Color> = GoogleTvLoaderDefaults.colors,
    companionColor: Color = GoogleTvLoaderDefaults.companion,
    cycleDurationMillis: Int = LoaderTimeline.CycleDurationMs,
    contentDescription: String = "Loading",
) {
    var timeMs by remember { mutableFloatStateOf(0f) }
    val nativeCycleMs = LoaderTimeline.PhaseDurationMs * colors.size.coerceAtLeast(1)
    val speed = nativeCycleMs / cycleDurationMillis.toFloat()

    LaunchedEffect(speed) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val deltaMs = (now - lastNanos) / 1_000_000f
                    timeMs += deltaMs * speed
                }
                lastNanos = now
            }
        }
    }

    val frame = LoaderTimeline.frameAt(timeMs, colors, companionColor)

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { this.contentDescription = contentDescription },
    ) {
        drawLoaderFrame(frame)
    }
}

private fun DrawScope.drawLoaderFrame(frame: LoaderFrame) {
    val unit = min(size.width, size.height)
    val origin = Offset(size.width / 2f, size.height / 2f)

    frame.blobs.forEach { blob ->
        if (blob.alpha <= 0.01f) return@forEach
        val canvasBlob = blob.toCanvas(origin, unit)
        drawOval(
            color = blob.color.copy(alpha = blob.alpha),
            topLeft = Offset(canvasBlob.cx - canvasBlob.rx, canvasBlob.cy - canvasBlob.ry),
            size = Size(canvasBlob.rx * 2f, canvasBlob.ry * 2f),
        )
    }
}

private data class CanvasBlob(
    val cx: Float,
    val cy: Float,
    val rx: Float,
    val ry: Float,
)

private fun LoaderBlob.toCanvas(origin: Offset, unit: Float) = CanvasBlob(
    cx = origin.x + x * unit,
    cy = origin.y + y * unit,
    rx = rx * unit,
    ry = ry * unit,
)

