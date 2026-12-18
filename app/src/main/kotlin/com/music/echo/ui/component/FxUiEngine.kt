package echo.music.iad1tya.ui.component

import android.app.ActivityManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 4GB RAM & GPU optimization tiers for FX Player Liquid Glass UI.
 */
enum class FxPerformanceMode(
  val key: String,
  val label: String,
  val subtitle: String,
) {
  AUTO(
    key = "AUTO",
    label = "Auto (Crystal Lens + 4GB Guard)",
    subtitle = "Runs real optical Liquid Glass Lens with smart GPU scaling on 4GB RAM",
  ),
  TURBO_4GB(
    key = "TURBO_4GB",
    label = "4GB RAM Ultra-Light (Flat Glass)",
    subtitle = "Disables heavy optical lens refraction for maximum battery & lowest GPU load",
  ),
  BALANCED(
    key = "BALANCED",
    label = "Balanced Liquid Lens",
    subtitle = "Full crystal lens refraction on Nav Dock & MiniPlayer with fast GPU cards",
  ),
  ULTRA(
    key = "ULTRA",
    label = "Ultra Crystal Optics",
    subtitle = "Full native 1.0x optical lens refraction & maximum visual fidelity",
  );

  companion object {
    fun fromKey(key: String?): FxPerformanceMode =
      entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: AUTO
  }
}

/**
 * Built-in Liquid Glass Studio theme presets.
 */
enum class FxGlassPreset(
  val key: String,
  val title: String,
  val subtitle: String,
  val tintArgb: Int,
  val opacity: Float,
  val vibrancy: Float,
  val blurDp: Float,
  val lensHeight: Float,
  val lensAmount: Float,
  val cornerRadiusDp: Float,
  val chromatic: Boolean,
  val previewPrimary: Color,
  val previewSecondary: Color,
) {
  CRYSTAL_DARK_LENS(
    key = "CRYSTAL_DARK_LENS",
    title = "Crystal Dark Lens (Default)",
    subtitle = "Clear 0dp optical lens (0.80 amount, 0.50 height) on black-blur glass",
    tintArgb = 0,
    opacity = 0.18f,
    vibrancy = 1.20f,
    blurDp = 0f,
    lensHeight = 0.50f,
    lensAmount = 0.80f,
    cornerRadiusDp = 18f,
    chromatic = true,
    previewPrimary = Color(0xFF00E5FF),
    previewSecondary = Color(0xFF1B1D24),
  ),
  SERENE_ICE(
    key = "SERENE_ICE",
    title = "Serene Ice Blue",
    subtitle = "Crystal clear frosted sapphire & crisp white curved liquid glass",
    tintArgb = 0xFFDDF3FF.toInt(),
    opacity = 0.16f,
    vibrancy = 1.25f,
    blurDp = 0f,
    lensHeight = 0.54f,
    lensAmount = 0.85f,
    cornerRadiusDp = 24f,
    chromatic = true,
    previewPrimary = Color(0xFF4CC9F0),
    previewSecondary = Color(0xFF90E0EF),
  ),
  VIBRANT_RAINBOW(
    key = "VIBRANT_RAINBOW",
    title = "Vibrant Rainbow Prism",
    subtitle = "High-refraction chromatic glassmorphism with rainbow prism edges",
    tintArgb = 0xFFE8F4FF.toInt(),
    opacity = 0.18f,
    vibrancy = 1.75f,
    blurDp = 0f,
    lensHeight = 0.62f,
    lensAmount = 0.85f,
    cornerRadiusDp = 24f,
    chromatic = true,
    previewPrimary = Color(0xFF00E5FF),
    previewSecondary = Color(0xFFFF4D94),
  ),
  PHONK_RGB(
    key = "PHONK_RGB",
    title = "Phonk Neon RGB",
    subtitle = "Dark obsidian crystal lens tuned for vivid RGB beat explosions",
    tintArgb = 0xFF0D111A.toInt(),
    opacity = 0.28f,
    vibrancy = 1.60f,
    blurDp = 2f,
    lensHeight = 0.55f,
    lensAmount = 0.82f,
    cornerRadiusDp = 20f,
    chromatic = true,
    previewPrimary = Color(0xFF7B2CBF),
    previewSecondary = Color(0xFF00F5D4),
  ),
  APPLE_CLEAR(
    key = "APPLE_CLEAR",
    title = "Ultra Clear Crystal",
    subtitle = "Pure transparent optical iOS-style water lens",
    tintArgb = 0,
    opacity = 0.14f,
    vibrancy = 1.15f,
    blurDp = 0f,
    lensHeight = 0.50f,
    lensAmount = 0.80f,
    cornerRadiusDp = 22f,
    chromatic = true,
    previewPrimary = Color(0xFFE0F7FA),
    previewSecondary = Color(0xFFB3E5FC),
  );

  companion object {
    fun fromKey(key: String?): FxGlassPreset =
      entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: CRYSTAL_DARK_LENS
  }
}

/** Detects 4GB RAM or low-RAM Android devices once per Context check. */
fun isLowRam4GbDevice(context: Context): Boolean {
  return runCatching {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return false
    if (am.isLowRamDevice) return true
    val memInfo = ActivityManager.MemoryInfo()
    am.getMemoryInfo(memInfo)
    val fourPointSixGb = 4_600L * 1024L * 1024L
    memInfo.totalMem <= fourPointSixGb
  }.getOrDefault(false)
}

/**
 * Downsamples user gallery images before storing inside app private filesDir so 4GB RAM devices
 * never trigger OOM during custom background rendering.
 */
object FxCustomWallpaperStore {
  private const val FILE_NAME = "fx_custom_bg.jpg"
  private const val MAX_EDGE_PX = 1280

  val versionFlow = MutableStateFlow(0L)

  fun getTargetFile(context: Context): File = File(context.filesDir, FILE_NAME)

  suspend fun saveFromUri(context: Context, uri: Uri): String? =
    withContext(Dispatchers.IO) {
      runCatching {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val rawW = boundsOpts.outWidth
        val rawH = boundsOpts.outHeight
        if (rawW <= 0 || rawH <= 0) return@runCatching null

        var sampleSize = 1
        while (max(rawW / sampleSize, rawH / sampleSize) > MAX_EDGE_PX) {
          sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
          inSampleSize = sampleSize
          inPreferredConfig = Bitmap.Config.RGB_565
        }
        val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return@runCatching null

        val maxDim = max(decoded.width, decoded.height)
        val finalBitmap =
          if (maxDim > MAX_EDGE_PX) {
            val scale = MAX_EDGE_PX.toFloat() / maxDim.toFloat()
            Bitmap.createScaledBitmap(
              decoded,
              (decoded.width * scale).toInt().coerceAtLeast(1),
              (decoded.height * scale).toInt().coerceAtLeast(1),
              true,
            ).also {
              if (it !== decoded) decoded.recycle()
            }
          } else {
            decoded
          }

        val outFile = getTargetFile(context)
        FileOutputStream(outFile).use { fos ->
          finalBitmap.compress(Bitmap.CompressFormat.JPEG, 88, fos)
        }
        finalBitmap.recycle()
        versionFlow.value = System.currentTimeMillis()
        outFile.absolutePath
      }.getOrNull()
    }

  suspend fun clear(context: Context) =
    withContext(Dispatchers.IO) {
      runCatching {
        val f = getTargetFile(context)
        if (f.exists()) f.delete()
        versionFlow.value = System.currentTimeMillis()
      }
    }
}

@Immutable
data class BeatRgbState(
  val pulse: Float = 0f,
  val primaryGlow: Color = Color(0xFF00E5FF),
  val secondaryGlow: Color = Color(0xFFFF006E),
  val tertiaryGlow: Color = Color(0xFF8338EC),
)

private val BEAT_PALETTE =
  listOf(
    Color(0xFF00F5D4), // Electric Cyan
    Color(0xFFFF006E), // Phonk Crimson Pink
    Color(0xFF3A86FF), // Neon Blue
    Color(0xFF9B5DE5), // Acid Violet
    Color(0xFFFEE440), // Amber Gold
    Color(0xFF00BBF9), // Crystal Sky
  )

/**
 * Punchy zero-audio-noise Beat-Reactive RGB animator ("बम-बम" bass kick envelope).
 * Driven smoothly by playback progress & visual clock without touching AudioRecord / Visualizer,
 * and completely idle (0 frame callbacks) when paused or disabled.
 */
@Composable
fun rememberBeatReactiveRgbState(
  isPlaying: Boolean,
  positionProvider: () -> Long,
  enabled: Boolean = true,
  intensity: Float = 1.0f,
  accentColor: Color = Color(0xFF00E5FF),
  is4GbMode: Boolean = false,
): BeatRgbState {
  var phase by remember { mutableFloatStateOf(0f) }

  LaunchedEffect(isPlaying, enabled, is4GbMode) {
    if (!isPlaying || !enabled) {
      phase = 0f
      return@LaunchedEffect
    }
    var lastFrameMs = 0L
    val minStepMs = if (is4GbMode) 28L else 16L
    while (true) {
      withFrameMillis { frameMs ->
        if (lastFrameMs == 0L || frameMs - lastFrameMs >= minStepMs) {
          lastFrameMs = frameMs
          val songPosSec = positionProvider().coerceAtLeast(0L) / 1000f
          phase = (songPosSec * 2.45f + (frameMs % 60_000L) / 1000f * 0.55f)
        }
      }
    }
  }

  if (!enabled || !isPlaying) {
    return remember(accentColor) {
      BeatRgbState(
        pulse = 0f,
        primaryGlow = accentColor.copy(alpha = 0.55f),
        secondaryGlow = Color(0xFF3A86FF).copy(alpha = 0.45f),
        tertiaryGlow = Color(0xFF9B5DE5).copy(alpha = 0.35f),
      )
    }
  }

  // Sharp punchy kick attack for visible boom-boom RGB thump on every beat
  val beatCycle = (phase % 1f)
  val rawKick = (1f - beatCycle).pow(3.0f)
  val subPulse = 0.5f + 0.5f * sin(phase * PI.toFloat() * 2.0f)
  val pulse = ((0.72f * rawKick + 0.28f * subPulse) * intensity.coerceIn(0.2f, 1.5f)).coerceIn(0f, 1f)

  val colorIdxFloat = (phase * 0.48f) % BEAT_PALETTE.size
  val idxA = colorIdxFloat.toInt() % BEAT_PALETTE.size
  val idxB = (idxA + 1) % BEAT_PALETTE.size
  val idxC = (idxA + 3) % BEAT_PALETTE.size
  val frac = colorIdxFloat - idxA.toFloat()

  val primary = lerp(BEAT_PALETTE[idxA], BEAT_PALETTE[idxB], frac)
  val secondary = lerp(BEAT_PALETTE[idxB], BEAT_PALETTE[idxC], frac)
  val tertiary = lerp(accentColor, primary, 0.65f + 0.35f * abs(cos(phase)))

  return BeatRgbState(
    pulse = pulse,
    primaryGlow = primary,
    secondaryGlow = secondary,
    tertiaryGlow = tertiary,
  )
}

/**
 * Renders either the user's custom gallery wallpaper (if picked) OR the flagship Dark Black-Blur
 * ambient mesh backdrop behind all UI panels so crystal Liquid Glass lens surfaces refract rich depth.
 */
@Composable
fun FxCustomWallpaperLayer(
  bgPath: String,
  blurDp: Float,
  dimAlpha: Float,
  isDark: Boolean,
  is4GbLowRam: Boolean,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val version by FxCustomWallpaperStore.versionFlow.collectAsState()
  val hasCustomFile = remember(bgPath, version) { bgPath.isNotBlank() && File(bgPath).exists() }

  Box(modifier = modifier.fillMaxSize()) {
    if (hasCustomFile) {
      val effectiveBlur = if (is4GbLowRam) (blurDp * 0.65f).coerceAtMost(14f) else blurDp.coerceIn(0f, 28f)
      val imgModifier =
        if (effectiveBlur > 0.5f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          Modifier.fillMaxSize().blur(effectiveBlur.dp)
        } else {
          Modifier.fillMaxSize()
        }
      AsyncImage(
        model =
          remember(bgPath, version) {
            ImageRequest.Builder(context)
              .data(File(bgPath))
              .memoryCacheKey("fx_bg_${version}")
              .size(if (is4GbLowRam) 900 else 1280)
              .crossfade(true)
              .build()
          },
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = imgModifier,
      )
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              if (isDark) Color.Black.copy(alpha = dimAlpha.coerceIn(0.05f, 0.85f))
              else Color(0xFFEAF6FF).copy(alpha = (dimAlpha * 0.72f).coerceIn(0.05f, 0.75f))
            )
      )
    } else if (isDark) {
      // Single-pass ambient dark backdrop (zero multi-layer overdraw on 4GB-16GB RAM)
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    Color(0xFF0A0C12),
                    Color(0xFF101520),
                    Color(0xFF080A0F),
                  )
              )
            )
      )
    }
  }
}

/**
 * Allocation-free smoky frosted glassmorphism modifier tuned for 60fps 0%-lag scrolling on
 * 4GB/6GB/8GB/16GB RAM & Android 10-17. Never allocates `composed {}` per list row.
 */
fun Modifier.fxGlassCard(
  shape: CornerBasedShape = RoundedCornerShape(18.dp),
  enabled: Boolean = true,
  tintColor: Color = Color.Unspecified,
  surfaceAlpha: Float = 0.40f,
  borderAlpha: Float = 0.26f,
): Modifier {
  if (!enabled) return this
  val resolvedFill =
    when {
      tintColor != Color.Unspecified -> tintColor.copy(alpha = surfaceAlpha.coerceIn(0.10f, 0.56f))
      else -> Color(0xFF181E2B).copy(alpha = surfaceAlpha.coerceIn(0.16f, 0.48f))
    }
  val rimColor = Color.White.copy(alpha = borderAlpha.coerceIn(0.10f, 0.52f))

  return this.clip(shape)
    .background(color = resolvedFill, shape = shape)
    .border(width = 0.85.dp, color = rimColor, shape = shape)
}

/**
 * Vivid multi-layer RGB beat-reactive halo & illuminated neon edge glow for Expanded Player and
 * Floating MiniPlayer ("बम-बम" punchy glow on every beat).
 */
fun Modifier.fxRgbGlowBorder(
  rgbState: BeatRgbState,
  cornerRadiusDp: Dp = 24.dp,
  strokeWidth: Dp = 2.4.dp,
  haloAlpha: Float = 0.52f,
): Modifier =
  this.drawBehind {
    val radiusPx = cornerRadiusDp.toPx()
    val strokePx = strokeWidth.toPx()
    val kick = 0.45f + 0.55f * rgbState.pulse
    val brush =
      Brush.linearGradient(
        colors =
          listOf(
            rgbState.primaryGlow.copy(alpha = (0.95f * kick).coerceIn(0.35f, 1f)),
            rgbState.secondaryGlow.copy(alpha = (0.92f * kick).coerceIn(0.30f, 1f)),
            rgbState.tertiaryGlow.copy(alpha = (0.95f * kick).coerceIn(0.35f, 1f)),
            rgbState.primaryGlow.copy(alpha = (0.90f * kick).coerceIn(0.30f, 1f)),
          )
      )
    if (rgbState.pulse > 0.01f && haloAlpha > 0f) {
      // Wide outer bloom wave
      drawRoundRect(
        brush = brush,
        cornerRadius = CornerRadius(radiusPx, radiusPx),
        style = Stroke(width = strokePx * (3.2f + rgbState.pulse * 4.2f)),
        alpha = (haloAlpha * 0.65f * kick).coerceIn(0f, 0.85f),
      )
      // Intense inner neon aura
      drawRoundRect(
        brush = brush,
        cornerRadius = CornerRadius(radiusPx, radiusPx),
        style = Stroke(width = strokePx * (1.8f + rgbState.pulse * 1.8f)),
        alpha = (haloAlpha * kick).coerceIn(0f, 0.95f),
      )
    }
    drawRoundRect(
      brush = brush,
      cornerRadius = CornerRadius(radiusPx, radiusPx),
      style = Stroke(width = strokePx + (rgbState.pulse * 1.4.dp.toPx())),
    )
  }

/**
 * Zero-overhead pass-through on scrollable cards so 4GB-16GB devices maintain locked 60fps scroll.
 */
fun Modifier.fxLiquidAppear(enabled: Boolean = true): Modifier = this

/**
 * Zero-overhead pass-through (avoids per-row pointerInput/coroutine allocation in scrollable lists).
 */
fun Modifier.fxPressBounce(
  enabled: Boolean = true,
  pressedScale: Float = 0.955f,
): Modifier = this
