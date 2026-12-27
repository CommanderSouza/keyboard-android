package org.futo.inputmethod.latin.uix.theme

import android.content.Context
import android.content.res.Configuration
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import local.escale.theme.EscaleTheme
import org.futo.inputmethod.latin.uix.ExtraColors
import org.futo.inputmethod.latin.uix.KeyboardColorScheme

/** The keyboard's only theme: Escale's palette and roundness, or the device's colours without Escale. */
fun keyboardColors(context: Context): KeyboardColorScheme {
    val night = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
    return keyboardColors(context, dark = night == Configuration.UI_MODE_NIGHT_YES)
}

fun keyboardColors(context: Context, dark: Boolean): KeyboardColorScheme =
    keyboardColors(EscaleTheme.colorScheme(context, dark), dark, roundness = (EscaleTheme.corner?.value ?: 12f) / 12f)

/** The keys are cards on the launcher's background; [roundness] 1 gives FUTO's own key corners, 0 square ones. */
internal fun keyboardColors(scheme: ColorScheme, dark: Boolean, roundness: Float) = KeyboardColorScheme(
    scheme,
    ExtraColors(
        keyboardSurface = scheme.surfaceContainer,
        keyboardSurfaceDim = scheme.surfaceContainer,
        keyboardContainer = scheme.surfaceBright,
        keyboardContainerVariant = if (dark) scheme.surfaceContainerHigh else scheme.surfaceContainerHighest,
        onKeyboardContainer = scheme.onSurface,
        keyboardPress = scheme.inversePrimary,
        keyboardBackgroundGradient = null,
        primaryTransparent = scheme.primary.copy(alpha = 0.3f),
        onSurfaceTransparent = scheme.onSurface.copy(alpha = 0.1f),
        keyboardContainerPressed = scheme.outline.copy(alpha = 0.33f),
        onKeyboardContainerPressed = Color.Transparent,
        hintColor = null,
        advancedThemeOptions = AdvancedThemeOptions(keyRoundness = roundness, textSizeMultiplier = 0.9f, hintSizeMultiplier = 0.9f),
    ),
)
