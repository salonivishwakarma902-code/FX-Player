package echo.music.iad1tya.ui.component

import android.app.ActivityManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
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
    label = "Auto (Smart 4GB RAM Guard)",
    subtitle = "Automatically scales shader resolution on 4GB RAM phones for smooth 60fps",
  ),
  TURBO_4GB(
    key = "TURBO_4GB",
    label = "4GB RAM Turbo (Zero Lag)",
    subtitle = "Lightweight GPU-cached frosted glass + crisp specular borders, zero stutter",
  ),
  BALANCED(
    key = "BALANCED",
    label = "Balanced Liquid Glass",
    subtitle = "Real backdrop blur on Player & Nav Dock with low-allocation cards",
  ),
  ULTRA(
    key = "ULTRA",
    label = "Ultra Crystal Optics",
    subtitle = "Maximum optical refraction & lens depth on high-RAM flagships",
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
  SERENE_ICE(
    key = "SERENE_ICE",
    title = "Serene Ice Blue",
    subtitle = "Calming frosted sapphire & crisp white liquid panels",
    tintArgb = 0xFFDDF3FF.toInt(),
    opacity = 0.24f,
    vibrancy = 1.25f,
    blurDp = 10f,
    lensHeight = 0.48f,
    lensAmount = 0.52f,
    cornerRadiusDp = 24f,
    chromatic = true,
    previewPrimary = Color(0xFF4CC9F0),
    previewSecondary = Color(0xFF90E0EF),
  ),
  VIBRANT_RAINBOW(
    key = "VIBRANT_RAINBOW",
    title = "Vibrant Rainbow Prism",
    subtitle = "Soft ambient rainbow glassmorphism with chromatic depth",
    tintArgb = 0xFFE8F4FF.toInt(),
    opacity = 0.22f,
    vibrancy = 1.65f,
    blurDp = 12f,
    lensHeight = 0.62f,
    lensAmount = 0.66f,
    cornerRadiusDp = 26f,
    chromatic = true,
    previewPrimary = Color(0xFF00E5FF),
    previewSecondary = Color(0xFFFF4D94),
  ),
  PHONK_RGB(
    key = "PHONK_RGB",
    title = "Phonk Neon RGB",
    subtitle = "Dark Obsidian frosted glass tuned for RGB beat glow",
    tintArgb = 0xFF0D1B2A.toInt(),
    opacity = 0.42f,
    vibrancy = 1.50f,
    blurDp = 11f,
    lensHeight = 0.55f,
    lensAmount = 0.58f,
    cornerRadiusDp = 22f,
    chromatic = true,
    previewPrimary = Color(0xFF7B2CBF),
    previewSecondary = Color(0xFF00F5D4),
  ),
  MIDNIGHT_FROST(
    key = "MIDNIGHT_FROST",
    title = "Midnight Frosted",
    subtitle = "Minimal deep midnight glass for battery & AMOLED contrast",
    tintArgb = 0xFF0B1320.toInt(),
    opacity = 0.50f,
    vibrancy = 1.05f,
    blurDp = 9f,
    lensHeight = 0.35f,
    lensAmount = 0.40f,
    cornerRadiusDp = 20f,
    chromatic = false,
    previewPrimary = Color(0xFF1D3557),
    previewSecondary = Color(0xFF457B9D),
  ),
  APPLE_CLEAR(
    key = "APPLE_CLEAR",
    title = "Ultra Clear Crystal",
    subtitle = "Clean translucent iOS-inspired liquid lens optics",
    tintArgb = 0xFFFFFFFF.toInt(),
    opacity = 0.16f,
    vibrancy = 1.15f,
    blurDp = 8f,
    lensHeight = 0.50f,
    lensAmount = 0.50f,
    cornerRadiusDp = 24f,
    chromatic = true,
    previewPrimary = Color(0xFFE0F7FA),
    previewSecondary = Color(0xFFB3E5FC),
  );

  companion object {
    fun fromKey(key: String?): FxGlassPreset =
      entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: SERENE_ICE
  }
}

/** Detects 4GB RAM or low-RAM Android devices once per Context check. */
fun isLowRam4GbDevice(context: Context): Boolean {
  return runCatching {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return false
    if (am.isLowRamDevice) return true
    val memInfo = ActivityManager.MemoryInfo()
    am.getMemoryInfo(memInfo)
    // Treat devices <= 4.6 GB total RAM as 4GB-class for smooth GPU headroom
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
  val secondaryGlow: Color = Color(0xFF6C63FF),
  val tertiaryGlow: Color = Color(0xFFFF4D94),
)

private val BEAT_PALETTE =
  listOf(
    Color(0xFF00E5FF), // Ice Cyan
    Color(0xFF3A86FF), // Sapphire Blue
    Color(0xFF8338EC), // Electric Violet
    Color(0xFFFF006E), // Phonk Magenta
    Color(0xFF06D6A0), // Emerald Aqua
    Color(0xFF4CC9F0), // Serene Sky
  )

/**
 * Lightweight zero-audio-noise Beat-Reactive RGB animator.
 * Driven smoothly by playback progress & harmonic tempo without touching AudioRecord / Visualizer,
 * and completely idle (0 frame callbacks) when paused or disabled.
 */
@Composable
fun rememberBeatReactiveRgbState(
  isPlaying: Boolean,
  positionProvider: () -> Long,
  enabled: Boolean = true,
  intensity: Float = 0.85f,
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
    // Cap RGB animation cadence to save GPU on 4GB devices while staying buttery
    val minStepMs = if (is4GbMode) 33L else 16L
    while (true) {
      withFrameMillis { frameMs ->
        if (lastFrameMs == 0L || frameMs - lastFrameMs >= minStepMs) {
          lastFrameMs = frameMs
          val songPosSec = positionProvider().coerceAtLeast(0L) / 1000f
          // Continuous smooth progression blending song timestamp & visual clock
          phase = (songPosSec * 2.15f + (frameMs % 60_000L) / 1000f * 0.45f)
        }
      }
    }
  }

  if (!enabled || !isPlaying) {
    return remember(accentColor) {
      BeatRgbState(
        pulse = 0f,
        primaryGlow = accentColor.copy(alpha = 0.45f),
        secondaryGlow = Color(0xFF4CC9F0).copy(alpha = 0.35f),
        tertiaryGlow = Color(0xFF3A86FF).copy(alpha = 0.25f),
      )
    }
  }

  // Sharp rhythmic kick attack + smooth decay simulating 132 BPM Drift Phonk beat envelope
  val beatCycle = (phase % 1f)
  val rawBeat = (1f - beatCycle).pow(2.4f)
  val subHarmonic = 0.5f + 0.5f * sin(phase * PI.toFloat() * 1.5f)
  val pulse = ((0.65f * rawBeat + 0.35f * subHarmonic) * intensity.coerceIn(0.1f, 1.5f)).coerceIn(0f, 1f)

  val colorIdxFloat = (phase * 0.28f) % BEAT_PALETTE.size
  val idxA = colorIdxFloat.toInt() % BEAT_PALETTE.size
  val idxB = (idxA + 1) % BEAT_PALETTE.size
  val idxC = (idxA + 3) % BEAT_PALETTE.size
  val frac = colorIdxFloat - idxA.toFloat()

  val primary = lerp(BEAT_PALETTE[idxA], BEAT_PALETTE[idxB], frac)
  val secondary = lerp(BEAT_PALETTE[idxB], BEAT_PALETTE[idxC], frac)
  val tertiary = lerp(accentColor, primary, 0.55f + 0.35f * abs(cos(phase)))

  return BeatRgbState(
    pulse = pulse,
    primaryGlow = primary,
    secondaryGlow = secondary,
    tertiaryGlow = tertiary,
  )
}

/**
 * Renders the user's custom gallery wallpaper (with adjustable blur & dim) behind the whole app
 * so Liquid Glass surfaces refract real rich imagery cleanly even on 4GB RAM devices.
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
    }
  }
}

/**
 * Lightweight frosted liquid glass card modifier tuned specifically for scrolling lists
 * (Songs, Podcasts, Settings, About). Uses single-pass GPU gradient + specular border instead of
 * expensive per-item RenderNode blur so 4GB RAM phones maintain 60fps.
 */
fun Modifier.fxGlassCard(
  shape: CornerBasedShape = RoundedCornerShape(20.dp),
  enabled: Boolean = true,
  tintColor: Color = Color.Unspecified,
  surfaceAlpha: Float = 0.20f,
  borderAlpha: Float = 0.34f,
): Modifier = composed {
  if (!enabled) return@composed this
  val dark = isSystemInDarkTheme()
  val resolvedFill =
    if (tintColor != Color.Unspecified) {
      tintColor.copy(alpha = surfaceAlpha.coerceIn(0.06f, 0.60f))
    } else if (dark) {
      Color(0xFF8FD6FF).copy(alpha = 0.085f)
    } else {
      Color(0xFFFFFFFF).copy(alpha = 0.58f)
    }
  val secondaryFill =
    if (dark) Color(0xFF0E1D34).copy(alpha = 0.42f) else Color(0xFFDDF1FF).copy(alpha = 0.42f)

  val rimBrush =
    Brush.linearGradient(
      colors =
        if (dark) {
          listOf(
            Color.White.copy(alpha = borderAlpha.coerceIn(0.12f, 0.55f)),
            Color(0xFF7CE7FF).copy(alpha = borderAlpha * 0.55f),
            Color.White.copy(alpha = borderAlpha * 0.18f),
          )
        } else {
          listOf(
            Color.White.copy(alpha = 0.85f),
            Color(0xFF90E0EF).copy(alpha = 0.50f),
            Color.White.copy(alpha = 0.35f),
          )
        }
    )

  this.clip(shape)
    .background(Brush.verticalGradient(colors = listOf(resolvedFill, secondaryFill)), shape)
    .border(width = 0.9.dp, brush = rimBrush, shape = shape)
}

/**
 * Renders a smooth RGB beat-reactive halo & illuminated border around rounded surfaces
 * (Expanded Player card & minimized FloatingMiniPlayer) without heavy offscreen allocations.
 */
fun Modifier.fxRgbGlowBorder(
  rgbState: BeatRgbState,
  cornerRadiusDp: Dp = 24.dp,
  strokeWidth: Dp = 1.6.dp,
  haloAlpha: Float = 0.24f,
): Modifier =
  this.drawBehind {
    val radiusPx = cornerRadiusDp.toPx()
    val strokePx = strokeWidth.toPx()
    val pulseBoost = 0.55f + 0.45f * rgbState.pulse
    val brush =
      Brush.linearGradient(
        colors =
          listOf(
            rgbState.primaryGlow.copy(alpha = (0.85f * pulseBoost).coerceIn(0.25f, 1f)),
            rgbState.secondaryGlow.copy(alpha = (0.75f * pulseBoost).coerceIn(0.20f, 1f)),
            rgbState.tertiaryGlow.copy(alpha = (0.80f * pulseBoost).coerceIn(0.20f, 1f)),
          )
      )
    if (rgbState.pulse > 0.01f && haloAlpha > 0f) {
      drawRoundRect(
        brush = brush,
        cornerRadius = CornerRadius(radiusPx, radiusPx),
        style = Stroke(width = strokePx * (2.6f + rgbState.pulse * 2.2f)),
        alpha = haloAlpha * pulseBoost,
      )
    }
    drawRoundRect(
      brush = brush,
      cornerRadius = CornerRadius(radiusPx, radiusPx),
      style = Stroke(width = strokePx),
    )
  }

/**
 * Subtle physical liquid press-bounce using GPU-only graphicsLayer (zero re-layout overhead).
 */
fun Modifier.fxPressBounce(
  enabled: Boolean = true,
  pressedScale: Float = 0.968f,
): Modifier = composed {
  if (!enabled) return@composed this
  var isPressed by remember { mutableStateOf(false) }
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) pressedScale else 1f,
      animationSpec =
        spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessMediumLow,
        ),
      label = "fxPressBounce",
    )
  this.pointerInput(enabled) {
    awaitPointerEventScope {
      while (true) {
        awaitFirstDown(requireUnconsumed = false)
        isPressed = true
        waitForUpOrCancellation()
        isPressed = false
      }
    }
  }.graphicsLayer {
    scaleX = scale
    scaleY = scale
  }
}
