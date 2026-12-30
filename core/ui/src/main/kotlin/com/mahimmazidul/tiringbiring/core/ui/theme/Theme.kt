package com.mahimmazidul.tiringbiring.core.ui.theme

import android.content.Context
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode

@Composable
fun TiringBiringTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    useDynamicColor: Boolean = false,
    monochrome: Boolean = false,
    reduceMotion: Boolean = false,
    section: TiringSection = TiringSection.TODAY,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    val animationsOff = remember(context) { systemAnimationsAreOff(context) }
    val motionReduced = reduceMotion || animationsOff

    // Monochrome is a twin of whichever lightness is on screen, so it works in both — a reader
    // who wants no colour at 2am gets greys, not a different layout.
    val base = when {
        monochrome && darkTheme -> TiringMonoDarkColors
        monochrome -> TiringMonoLightColors
        darkTheme -> TiringDarkColors
        else -> TiringLightColors
    }
    // Borrowing the platform accent would undo a hue-free palette, so the switch is ignored there.
    val dynamicAccent = if (useDynamicColor && !monochrome) rememberDynamicAccent(context) else null
    val colors = base.forSection(section).let { sectioned ->
        if (dynamicAccent == null) {
            sectioned
        } else {
            // A borrowed accent needs its own type colour: the sage's cream vanishes on the pale
            // periwinkle Android picks by default, and the pill's label is where that shows first.
            sectioned.copy(accent = dynamicAccent, onAccent = dynamicAccent.readableInk())
        }
    }

    CompositionLocalProvider(
        LocalTiringColors provides colors,
        LocalTiringSpacing provides TiringSpacing(),
        LocalTiringMotion provides TiringMotion(),
        LocalTiringType provides TiringType.Default,
        LocalReduceMotion provides motionReduced,
    ) {
        MaterialTheme(
            colorScheme = colors.toMaterialScheme(),
            typography = TiringTypography,
            shapes = TiringShapes,
            content = content,
        )
    }
}

/** Swaps only the accent, so a screen can announce its section without re-deriving the palette. */
@Composable
fun TiringSectionTheme(section: TiringSection, content: @Composable () -> Unit) {
    val current = LocalTiringColors.current
    CompositionLocalProvider(
        LocalTiringColors provides current.forSection(section),
        content = content,
    )
}

/**
 * The palette is deliberately closed, so following the system palette is opt-in: when the switch
 * is on, the accent is borrowed from the platform and everything else stays paper and ink.
 */
@Composable
private fun rememberDynamicAccent(context: Context): Color? = remember(context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        runCatching { Color(context.getColor(android.R.color.system_accent1_400)) }.getOrNull()
    } else {
        null
    }
}

/** Honours the platform "remove animations" accessibility setting, which reports a scale of 0. */
private fun systemAnimationsAreOff(context: Context): Boolean = runCatching {
    Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    ) == 0f
}.getOrDefault(false)

object TiringTheme {

    val colors: TiringColors
        @Composable
        @ReadOnlyComposable
        get() = LocalTiringColors.current

    val spacing: TiringSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalTiringSpacing.current

    val motion: TiringMotion
        @Composable
        @ReadOnlyComposable
        get() = LocalTiringMotion.current

    val type: TiringType
        @Composable
        @ReadOnlyComposable
        get() = LocalTiringType.current

    val shapes: Shapes
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.shapes

    val typography: Typography
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.typography
}
