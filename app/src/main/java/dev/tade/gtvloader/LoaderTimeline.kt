package dev.tade.gtvloader

import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pure timeline for the Google TV loading animation.
 *
 * One color phase lasts [PhaseDurationMs] and walks through:
 * hold → split → full orbit → merge → settle.
 * Orbit direction alternates every phase: clockwise, then counter-clockwise.
 */
object LoaderTimeline {
    const val PhaseDurationMs: Int = 2500
    const val ColorCount: Int = 4
    const val CycleDurationMs: Int = PhaseDurationMs * ColorCount

    const val HoldEnd = 0.08f
    const val SplitEnd = 0.24f
    const val OrbitEnd = 0.70f
    const val MergeEnd = 0.86f
    const val SettleEnd = 0.96f

    fun frameAt(
        timeMs: Float,
        colors: List<Color> = GoogleTvLoaderDefaults.colors,
        companionColor: Color = GoogleTvLoaderDefaults.companion,
    ): LoaderFrame {
        require(colors.size >= 2) { "Need at least two loader colors" }
        val cycleDuration = PhaseDurationMs * colors.size
        val cycle = ((timeMs % cycleDuration) + cycleDuration) % cycleDuration
        val phaseIndex = (cycle / PhaseDurationMs).toInt().coerceIn(0, colors.lastIndex)
        val phaseT = (cycle - phaseIndex * PhaseDurationMs) / PhaseDurationMs
        val outgoing = colors[phaseIndex]
        val incoming = colors[(phaseIndex + 1) % colors.size]
        val clockwise = phaseIndex % 2 == 0
        return phaseFrame(phaseT, outgoing, incoming, companionColor, clockwise)
    }

    internal fun phaseFrame(
        phaseT: Float,
        outgoing: Color,
        incoming: Color,
        companion: Color,
        clockwise: Boolean,
    ): LoaderFrame {
        val t = phaseT.coerceIn(0f, 1f)
        return when {
            t < HoldEnd -> hold(outgoing)
            t < SplitEnd -> split(
                progress = easeInOut((t - HoldEnd) / (SplitEnd - HoldEnd)),
                outgoing = outgoing,
                incoming = incoming,
                companion = companion,
            )
            t < OrbitEnd -> orbit(
                progress = easeInOut((t - SplitEnd) / (OrbitEnd - SplitEnd)),
                incoming = incoming,
                companion = companion,
                clockwise = clockwise,
            )
            t < MergeEnd -> merge(
                progress = easeInOut((t - OrbitEnd) / (MergeEnd - OrbitEnd)),
                incoming = incoming,
                companion = companion,
            )
            t < SettleEnd -> settle(
                progress = (t - MergeEnd) / (SettleEnd - MergeEnd),
                incoming = incoming,
            )
            else -> hold(incoming)
        }
    }

    private fun hold(color: Color) = LoaderFrame(
        blobs = listOf(
            LoaderBlob(x = 0f, y = 0f, rx = RestRadius, ry = RestRadius, color = color),
        ),
    )

    private fun split(
        progress: Float,
        outgoing: Color,
        incoming: Color,
        companion: Color,
    ): LoaderFrame {
        val p = progress.coerceIn(0f, 1f)
        val companionGrow = smoothstep(0.00f, 0.52f, p)
        val companionSlide = smoothstep(0.42f, 1.00f, p)
        val incomingGrow = smoothstep(0.26f, 0.78f, p)
        val outgoingFade = smoothstep(0.74f, 0.98f, p)
        val separation = smoothstep(0.50f, 1.00f, p)

        // Companion starts as an opaque cap that sits on the top edge of the
        // current circle, then slides down into the lower orbit slot. The
        // previous color stays visible as a crescent at the bottom until it fades.
        val companionRadius = lerp(0.072f, OrbitRadius, companionGrow)
        val companionY = lerp(-RestRadius * 0.78f, OrbitOffset, companionSlide)
        val outgoingY = lerp(0.02f, 0.12f, companionSlide)

        val blobs = mutableListOf(
            LoaderBlob(
                x = 0f,
                y = outgoingY,
                rx = RestRadius,
                ry = RestRadius,
                color = outgoing,
                alpha = 1f - outgoingFade,
            ),
            LoaderBlob(
                x = 0f,
                y = companionY,
                rx = companionRadius,
                ry = companionRadius * lerp(0.78f, 1f, companionGrow),
                color = companion,
                alpha = smoothstep(0.00f, 0.10f, p),
            ),
        )

        if (incomingGrow > 0.02f) {
            val incomingRadius = lerp(0.028f, OrbitRadius, incomingGrow)
            blobs += LoaderBlob(
                x = 0f,
                y = lerp(-0.258f, -OrbitOffset, separation),
                rx = incomingRadius,
                ry = incomingRadius * lerp(1.18f, 1f, incomingGrow),
                color = incoming,
                alpha = incomingGrow,
            )
        }

        return LoaderFrame(blobs = blobs, separation = separation)
    }

    private fun orbit(
        progress: Float,
        incoming: Color,
        companion: Color,
        clockwise: Boolean,
    ): LoaderFrame {
        val angle = progress * 2f * PI.toFloat()
        val signed = if (clockwise) angle else -angle
        // Start with the incoming color on top.
        val ix = sin(signed) * OrbitOffset
        val iy = -cos(signed) * OrbitOffset
        return LoaderFrame(
            blobs = listOf(
                LoaderBlob(x = ix, y = iy, rx = OrbitRadius, ry = OrbitRadius, color = incoming),
                LoaderBlob(x = -ix, y = -iy, rx = OrbitRadius, ry = OrbitRadius, color = companion),
            ),
        )
    }

    private fun merge(
        progress: Float,
        incoming: Color,
        companion: Color,
    ): LoaderFrame {
        val p = progress.coerceIn(0f, 1f)
        val approach = smoothstep(0f, 0.62f, p)
        val absorb = smoothstep(0.42f, 0.94f, p)
        val stretch = sin(p * PI.toFloat())

        val offset = OrbitOffset * (1f - approach)
        val companionAlpha = 1f - absorb
        val pillMix = absorb

        val incomingRx = lerp(OrbitRadius * (1f - 0.10f * stretch), RestRadius * 0.90f, pillMix)
        val incomingRy = lerp(OrbitRadius * (1f + 0.48f * stretch), RestRadius * 1.52f, pillMix)

        // Companion sits behind the incoming color so the fused pill keeps a
        // pale rim, matching the TV animation.
        val blobs = mutableListOf<LoaderBlob>()
        if (companionAlpha > 0.02f) {
            blobs += LoaderBlob(
                x = 0f,
                y = offset * (1f - 0.42f * absorb),
                rx = OrbitRadius * (1f + 0.10f * absorb),
                ry = OrbitRadius * (1f + 0.55f * stretch + 0.42f * absorb),
                color = companion,
                alpha = companionAlpha,
            )
        }
        blobs += LoaderBlob(
            x = 0f,
            y = -offset * (1f - 0.28f * absorb),
            rx = incomingRx,
            ry = incomingRy,
            color = incoming,
        )
        return LoaderFrame(blobs = blobs)
    }

    private fun settle(progress: Float, incoming: Color): LoaderFrame {
        val p = progress.coerceIn(0f, 1f)
        val bounce = settleScale(p)
        return LoaderFrame(
            blobs = listOf(
                LoaderBlob(
                    x = 0f,
                    y = 0f,
                    rx = RestRadius / bounce,
                    ry = RestRadius * bounce,
                    color = incoming,
                ),
            ),
        )
    }

    private fun settleScale(p: Float): Float {
        // Vertical pill snaps back with a small expressive overshoot:
        // 1.52 → 0.92 → 1.04 → 1.00
        return when {
            p < 0.45f -> lerp(1.52f, 0.92f, easeOut(p / 0.45f))
            p < 0.75f -> lerp(0.92f, 1.04f, easeInOut((p - 0.45f) / 0.30f))
            else -> lerp(1.04f, 1.00f, easeOut((p - 0.75f) / 0.25f))
        }
    }

    private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t

    private fun easeInOut(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        return x * x * (3f - 2f * x)
    }

    private fun easeOut(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        return 1f - (1f - x) * (1f - x)
    }

    private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
        val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    const val RestRadius = 0.168f
    const val OrbitRadius = 0.148f
    const val OrbitOffset = 0.248f
}

data class LoaderBlob(
    val x: Float,
    val y: Float,
    val rx: Float,
    val ry: Float,
    val color: Color,
    val alpha: Float = 1f,
)

data class LoaderFrame(
    val blobs: List<LoaderBlob>,
    val separation: Float = 1f,
)

object GoogleTvLoaderDefaults {
    val Yellow = Color(0xFFF6D20A)
    val Red = Color(0xFFF25C6C)
    val Blue = Color(0xFF5BA8F0)
    val Green = Color(0xFF4EDC86)
    val companion = Color(0xFFC5C6E0)
    val background = Color(0xFF6F778C)
    val colors = listOf(Yellow, Red, Blue, Green)
}
