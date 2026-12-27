package com.mahimmazidul.tiringbiring.core.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

@Immutable
data class TiringMotion(
    val instantMillis: Int = 90,
    val fastMillis: Int = 140,
    val baseMillis: Int = 260,
    val slowMillis: Int = 400,
    val ceremonialMillis: Int = 720,
    val staggerStepMillis: Long = 70L,
)

val LocalTiringMotion = staticCompositionLocalOf { TiringMotion() }

/**
 * True when decorative motion should be skipped: the platform animation scale is off, or the
 * caller asked for still frames. Entrance animations read this so a user who disabled
 * animations in system settings is not shown a fade they asked not to see.
 */
val LocalReduceMotion = staticCompositionLocalOf { false }

object TiringEasing {
    /** Settles rather than snaps: fast out of the gate, unhurried into place. */
    val standard = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
    val emphasized = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val decelerate = CubicBezierEasing(0f, 0f, 0.2f, 1f)
    val accelerate = CubicBezierEasing(0.4f, 0f, 1f, 1f)
}

object TiringSprings {
    fun <T> gentle(): SpringSpec<T> = spring(
        dampingRatio = 0.8f,
        stiffness = 320f,
    )

    fun <T> snappy(): SpringSpec<T> = spring(
        dampingRatio = 0.9f,
        stiffness = 900f,
    )

    fun <T> bouncy(): SpringSpec<T> = spring(
        dampingRatio = 0.55f,
        stiffness = 420f,
    )
}

object TiringTween {
    fun <T> standard(durationMillis: Int = MotionDefaults.BASE): FiniteAnimationSpec<T> =
        tween(durationMillis = durationMillis, easing = TiringEasing.standard)

    fun <T> emphasized(durationMillis: Int = MotionDefaults.SLOW): FiniteAnimationSpec<T> =
        tween(durationMillis = durationMillis, easing = TiringEasing.emphasized)

    fun <T> enter(durationMillis: Int = MotionDefaults.BASE): FiniteAnimationSpec<T> =
        tween(durationMillis = durationMillis, easing = TiringEasing.decelerate)

    fun <T> exit(durationMillis: Int = MotionDefaults.FAST): FiniteAnimationSpec<T> =
        tween(durationMillis = durationMillis, easing = TiringEasing.accelerate)
}

object MotionDefaults {
    const val INSTANT = 90
    const val FAST = 140
    const val BASE = 260
    const val SLOW = 400
    const val CEREMONIAL = 720
    const val STAGGER_STEP = 70L
}
