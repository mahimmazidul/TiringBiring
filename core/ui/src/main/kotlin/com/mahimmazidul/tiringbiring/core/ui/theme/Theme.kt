package com.mahimmazidul.tiringbiring.core.ui.theme

import android.content.Context
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode

@Composable
fun TiringBiringTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    useDynamicColor: Boolean = false,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    val dynamicAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val animationsOff = remember(context) { systemAnimationsAreOff(context) }
    val motionReduced = reduceMotion || animationsOff

    val scheme = when {
        useDynamicColor && dynamicAvailable ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)

        darkTheme -> TiringDarkScheme
        else -> TiringLightScheme
    }

    val baseColors = if (darkTheme) TiringDarkColors else TiringLightColors
    val colors = if (useDynamicColor && dynamicAvailable) {
        remember(scheme, baseColors) { baseColors.tintedWith(scheme) }
    } else {
        baseColors
    }

    CompositionLocalProvider(
        LocalTiringColors provides colors,
        LocalTiringSpacing provides TiringSpacing(),
        LocalTiringMotion provides TiringMotion(),
        LocalReduceMotion provides motionReduced,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = TiringTypography,
            shapes = TiringShapes,
            content = content,
        )
    }
}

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

    val typography: Typography
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.typography
}

/** Honours the platform "remove animations" accessibility setting, which reports a scale of 0. */
private fun systemAnimationsAreOff(context: Context): Boolean = runCatching {
    Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    ) == 0f
}.getOrDefault(false)

private fun TiringColors.tintedWith(scheme: ColorScheme): TiringColors = copy(
    ink = scheme.onBackground,
    mist = scheme.onSurfaceVariant,
    background = scheme.background,
    surface = scheme.surface,
    surfaceElevated = scheme.surfaceContainer,
    outline = scheme.outline,
    accent = scheme.primary,
    accentDeep = scheme.primaryContainer,
    onAmber = scheme.onPrimary,
    danger = scheme.error,
    gradientStart = scheme.surfaceContainerLow,
    gradientEnd = scheme.background,
)
