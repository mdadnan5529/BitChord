package com.music.bitchord.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Classic Google Play Music (Material Design 1.0) palette and surface tokens.
 *
 * Scoped strictly to compact Android phone windows via [LocalGpmPhoneTheme],
 * leaving TV, Wear OS, desktop, and Android tablet/foldable builds untouched.
 */
object GpmTokens {
    /** Classic Google Play Music orange primary accent. */
    val Orange = Color(0xFFEF6C00)
    val OrangeDark = Color(0xFFE65100)
    val OrangeLight = Color(0xFFFF9800)

    /** Solid Material Design 1.0 Light Mode surfaces. */
    val LightBackground = Color(0xFFFAFAFA)
    val LightSurface = Color(0xFFF5F5F5)
    val LightCardSurface = Color(0xFFFFFFFF)
    val LightOnSurface = Color(0xFF212121)
    val LightOnSurfaceVariant = Color(0xFF757575)
    val LightDivider = Color(0xFFE0E0E0)

    /** Solid Material Design 1.0 Dark Mode surfaces. */
    val DarkBackground = Color(0xFF212121)
    val DarkSurface = Color(0xFF212121)
    val DarkCardSurface = Color(0xFF303030)
    val DarkOnSurface = Color(0xFFFFFFFF)
    val DarkOnSurfaceVariant = Color(0xFFBDBDBD)
    val DarkDivider = Color(0xFF424242)

    /** Sharp-cornered Material 1.0 card shape and standard elevations. */
    val CardShape = RoundedCornerShape(2.dp)
    val SharpShape = RoundedCornerShape(0.dp)
    val CardElevation = 2.dp
    val TileElevation = 4.dp
}

/**
 * True only when running on an Android phone compact window (`< 600.dp`).
 *
 * Defaults to `false` so `:tv`, desktop (`jvmMain`), `:wearos`, and Android
 * tablet/foldable windows keep BitChord's original design unchanged.
 */
val LocalGpmPhoneTheme = staticCompositionLocalOf { false }

/**
 * Wraps a media item or tile into a classic elevated rectangular Material 1.0
 * card (`2.dp`–`4.dp` elevation, sharp `2.dp` corners, solid card surface)
 * when [LocalGpmPhoneTheme] is active; returns `this` unchanged otherwise.
 */
@Composable
fun Modifier.gpmMaterialCard(
    elevation: Dp = GpmTokens.CardElevation,
    outerHorizontalPadding: Dp = 0.dp,
    outerVerticalPadding: Dp = 0.dp,
): Modifier {
    if (!LocalGpmPhoneTheme.current) return this
    return this
        .padding(horizontal = outerHorizontalPadding, vertical = outerVerticalPadding)
        .shadow(elevation = elevation, shape = GpmTokens.CardShape, clip = false)
        .clip(GpmTokens.CardShape)
        .background(MaterialTheme.colorScheme.surfaceVariant, GpmTokens.CardShape)
}
