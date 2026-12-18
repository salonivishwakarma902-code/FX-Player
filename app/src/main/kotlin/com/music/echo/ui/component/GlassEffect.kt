/** vivimusic Project (C) 2026 Licensed under GPL-3.0 | See git history for contributors */
package echo.music.iad1tya.ui.component

import android.os.Build
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import echo.music.iad1tya.ui.component.backdrop.Backdrop
import echo.music.iad1tya.ui.component.backdrop.drawBackdrop
import echo.music.iad1tya.ui.component.backdrop.effects.blur
import echo.music.iad1tya.ui.component.backdrop.effects.colorControls
import echo.music.iad1tya.ui.component.backdrop.effects.lens
import echo.music.iad1tya.ui.component.backdrop.highlight.Highlight
import echo.music.iad1tya.ui.component.backdrop.shadow.Shadow

/**
 * User-configurable parameters of the liquid glass effect, sourced from DataStore preferences in
 * [echo.music.iad1tya.MainActivity] and distributed through [LocalGlassEffectConfig].
 */
@Stable
data class GlassEffectConfig(
  val globalEnabled: Boolean = false,
  val vibrancy: Float = 1.20f,
  /** 0dp blur keeps the center crystal clear while the lens shader refracts edges (Boss screenshot preset). */
  val blurRadius: Float = 0f,
  /** 0..1, mapped to 0..[LENS_MAX_DP] dp of lens refraction height. 0.50 matches screenshot preset. */
  val lensHeight: Float = 0.50f,
  /** 0..1, mapped to 0..[LENS_MAX_DP] dp of lens refraction amount. 0.80 matches screenshot preset. */
  val lensAmount: Float = 0.80f,
  val chromaticAberration: Boolean = true,
  val depthEffect: Boolean = true,
  /** [Color.Unspecified] means adaptive: light glass on light theme, dark on dark. */
  val surfaceTintColor: Color = Color.Unspecified,
  val surfaceOpacity: Float = 0.18f,
  val textColor: Color = Color.Unspecified,
  val playerEnabled: Boolean = true,
  val miniPlayerEnabled: Boolean = true,
  val navBarEnabled: Boolean = true,
  val cardGlassEnabled: Boolean = true,
  val performanceMode: FxPerformanceMode = FxPerformanceMode.AUTO,
  val is4GbLowRamDevice: Boolean = false,
  val globalCornerRadiusDp: Float = 18f,
  val smoothAnimationsEnabled: Boolean = true,
  val rgbBeatSyncEnabled: Boolean = true,
  val rgbBeatIntensity: Float = 1.0f,
  val startupSoundEnabled: Boolean = true,
) {
  /** Resolved runtime optimization tier: AUTO keeps optical Liquid Glass active even on 4GB RAM. */
  val effectivePerformanceMode: FxPerformanceMode
    get() =
      when (performanceMode) {
        FxPerformanceMode.AUTO -> FxPerformanceMode.BALANCED
        else -> performanceMode
      }

  /**
   * Whether the glass effect should be rendered for [component], taking the master switch and the
   * per-component switch into account.
   */
  fun isEnabledFor(component: GlassComponent): Boolean =
    globalEnabled &&
      when (component) {
        GlassComponent.PLAYER -> playerEnabled
        GlassComponent.MINI_PLAYER -> miniPlayerEnabled
        GlassComponent.NAV_BAR -> navBarEnabled
      }
}

/** UI surfaces that can individually opt in or out of the liquid glass effect. */
enum class GlassComponent {
  PLAYER,
  MINI_PLAYER,
  NAV_BAR,
}

/**
 * Maximum lens refraction in dp when the 0..1 preference sliders are at 1. The defaults (0.5) land
 * on the 24dp height/amount used by the library author's Apple-matched LiquidBottomTabs recipe.
 */
internal const val LENS_MAX_DP = 48f

/**
 * The full screen player uses a much heavier blur than the glass pills, matching Apple Music where
 * the now playing background is a deep-blurred material while only the small controls are clear
 * liquid glass.
 */
internal const val PLAYER_BLUR_MULTIPLIER = 4f

/** Lowest resolution fraction glass surfaces are rendered at (heavy blur hides it). */
internal const val MIN_GLASS_RESOLUTION_SCALE = 0.33f
internal const val MAX_GLASS_RESOLUTION_SCALE = 0.5f

/** Blur radius (dp) at or above which the minimum resolution scale is safe to use. */
internal const val FULL_QUALITY_BLUR_DP = 8f

/**
 * Resolution fraction at which a glass surface records and processes its backdrop.
 * Capped at [MAX_GLASS_RESOLUTION_SCALE] (0.5x = 25% pixel fill) per Echo 1.4.12 optimization
 * so Liquid Glass runs at silky 60fps across 4GB-16GB RAM devices on Android 13-17.
 */
fun glassResolutionScale(blurRadiusDp: Float): Float {
  val t = (blurRadiusDp / FULL_QUALITY_BLUR_DP).coerceIn(0f, 1f)
  return MAX_GLASS_RESOLUTION_SCALE - t * (MAX_GLASS_RESOLUTION_SCALE - MIN_GLASS_RESOLUTION_SCALE)
}

/**
 * The backdrop blur pipeline requires [android.graphics.RenderEffect] on a
 * [android.graphics.RenderNode], which is available from Android 12 (API 31).
 */
fun isGlassSupported(sdkInt: Int = Build.VERSION.SDK_INT): Boolean = sdkInt >= Build.VERSION_CODES.S

/**
 * Maps the user-facing vibrancy preference (0..2, default 1) to a saturation multiplier. A value of
 * 1 matches the library's built-in vibrancy effect (saturation x1.5), 0 leaves colors untouched and
 * 2 doubles the saturation.
 */
fun glassSaturation(vibrancy: Float): Float = 1f + 0.5f * vibrancy.coerceIn(0f, 2f)

val LocalGlassEffectConfig = staticCompositionLocalOf { GlassEffectConfig() }

/** The backdrop content (app UI) that glass surfaces sample from. */
val LocalAppBackdrop = staticCompositionLocalOf<Backdrop> { error("No AppBackdrop provided") }

/**
 * Dedicated background-only backdrop (wallpaper / ambient mesh) so cards, buttons, chips, and
 * list items rendered inside [LocalAppBackdrop] can run the exact same curved Liquid Glass lens
 * without triggering self-recursive layer recording.
 */
val LocalBackgroundBackdrop = staticCompositionLocalOf<Backdrop?> { null }

/** Set true inside Popup / ModalBottomSheet windows so cards avoid cross-window backdrop reads. */
val LocalInPopupWindow = staticCompositionLocalOf { false }

/**
 * Renders this composable as a liquid glass surface sampling [LocalAppBackdrop] (or
 * [LocalBackgroundBackdrop] when [useBackgroundBackdrop] is true for in-scroll elements).
 *
 * Automatically chooses:
 * - Native Kyant AGSL optical `lens()` + `Highlight` + `Shadow` on Android 13+ (API 33+)
 * - [legacyGlLiquidGlass] OpenGL ES 2.0 (EGL14 + GLSL ES 1.00) curved refraction + chromatic
 *   dispersion shader on Android 8–12 (API 26–32), e.g., Redmi Note 7 Pro & Realme Narzo 20.
 */
@Composable
fun Modifier.liquidGlass(
  config: GlassEffectConfig,
  shape: CornerBasedShape = RoundedCornerShape(0.dp),
  applyEdgeEffects: Boolean = true,
  blurRadiusDp: Float = config.blurRadius,
  useBackgroundBackdrop: Boolean = false,
): Modifier {
  val effectiveMode = config.effectivePerformanceMode
  if (
    !config.globalEnabled ||
      effectiveMode == FxPerformanceMode.TURBO_4GB ||
      LocalInPopupWindow.current ||
      Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
  ) {
    // Always keep futuristic transparent frosted glass + specular rim (never revert to solid black)
    // and avoid heavy OpenGL glReadPixels() stalls on Android 8-12 or when Liquid Glass is OFF.
    return this.fxGlassCard(
      shape = shape,
      enabled = true,
      tintColor = config.surfaceTintColor,
      surfaceAlpha =
        if (!config.globalEnabled) 0.22f
        else config.surfaceOpacity.coerceIn(0.16f, 0.42f),
      borderAlpha = if (applyEdgeEffects) 0.40f else 0.16f,
    )
  }
  val backdrop =
    if (useBackgroundBackdrop) (LocalBackgroundBackdrop.current ?: LocalAppBackdrop.current)
    else LocalAppBackdrop.current

  val density = LocalDensity.current
  val baseScale = glassResolutionScale(blurRadiusDp)
  val resolutionScale =
    when {
      effectiveMode == FxPerformanceMode.ULTRA -> baseScale.coerceAtLeast(0.55f)
      config.is4GbLowRamDevice -> (baseScale * 0.85f).coerceAtLeast(0.28f)
      else -> baseScale
    }
  // Pixel-sized effect parameters operate on the downscaled backdrop layer, so
  // they are pre-multiplied by the resolution scale to keep the same visual size.
  val blurPx = with(density) { blurRadiusDp.dp.toPx() } * resolutionScale
  val saturation = glassSaturation(config.vibrancy)
  val useLensShader = applyEdgeEffects
  val lensHeightPx = with(density) { (config.lensHeight * LENS_MAX_DP).dp.toPx() } * resolutionScale
  val lensAmountPx = with(density) { (config.lensAmount * LENS_MAX_DP).dp.toPx() } * resolutionScale
  // Apple's glass is a light material on light content and dark on dark; honor an
  // explicit user color, otherwise follow the theme.
  val surfaceTintColor =
    if (config.surfaceTintColor.isSpecified) {
      config.surfaceTintColor
    } else if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) {
      Color(0xFFFAFAFA)
    } else {
      Color(0xFF121212)
    }

  return drawBackdrop(
    backdrop = backdrop,
    shape = { shape },
    effects = {
      if (saturation != 1f) {
        colorControls(saturation = saturation)
      }
      if (blurPx > 0f) {
        blur(blurPx)
      }
      if (
        useLensShader &&
          (lensHeightPx > 0f || lensAmountPx > 0f)
      ) {
        lens(
          refractionHeight = lensHeightPx,
          refractionAmount = lensAmountPx,
          depthEffect = config.depthEffect,
          chromaticAberration = config.chromaticAberration,
        )
      }
    },
    highlight = if (applyEdgeEffects) ({ Highlight.Default }) else null,
    shadow = if (applyEdgeEffects) ({ Shadow.Default }) else null,
    onDrawSurface = {
      if (config.surfaceOpacity > 0f) {
        drawRect(
          color = surfaceTintColor.copy(alpha = config.surfaceOpacity),
          size = size,
        )
      }
    },
    backdropScale = resolutionScale,
  )
}
