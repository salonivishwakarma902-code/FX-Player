package echo.music.iad1tya.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import echo.music.iad1tya.security.FxAppLockVault
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/**
 * Pure 60 FPS Jetpack Compose 2D Signed-Distance-Field / Metaball Optical Glass Components
 * inspired by OPTIC Vol. 2 — seamlessly tinted with MaterialTheme.colorScheme & Frosted Glass
 * so zero dark/black cards clash with custom wallpapers across Android 8–17.
 */

private fun DrawPathSminBridge(
  path: Path,
  leftRightX: Float,
  rightLeftX: Float,
  cy: Float,
  halfHeight: Float,
  neckStrength: Float,
) {
  path.reset()
  if (neckStrength <= 0.02f || rightLeftX <= leftRightX) return
  val midX = (leftRightX + rightLeftX) * 0.5f
  val pinch = (halfHeight * (1f - 0.58f * neckStrength)).coerceAtLeast(3f)
  path.moveTo(leftRightX - 4f, cy - halfHeight)
  path.cubicTo(midX - 6f, cy - pinch, midX + 6f, cy - pinch, rightLeftX + 4f, cy - halfHeight)
  path.lineTo(rightLeftX + 4f, cy + halfHeight)
  path.cubicTo(midX + 6f, cy + pinch, midX - 6f, cy + pinch, leftRightX - 4f, cy + halfHeight)
  path.close()
}

/**
 * 01. OPTIC OTP Fusion — Automatically plays random 4-digit crystal fusion -> emerald Verified
 * capsule on Google Login or Account Creation, blended directly with the live FX theme.
 */
@Composable
fun FxOtpFusionCard(
  title: String = "FX Security Handshake",
  subtitle: String = "Verifying encrypted session...",
  onVerified: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val digits = remember { List(4) { Random.nextInt(0, 10).toString() } }
  var filledCount by remember { mutableIntStateOf(0) }
  var fused by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    delay(160)
    for (i in 1..4) {
      filledCount = i
      delay(180)
    }
    delay(220)
    fused = true
    delay(720)
    onVerified()
  }

  val spacing by
    animateDpAsState(
      targetValue = if (fused) 0.dp else 12.dp,
      animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
      label = "otpGap",
    )
  val fuseProgress by
    animateFloatAsState(
      targetValue = if (fused) 1f else 0f,
      animationSpec = tween(420, easing = FastOutSlowInEasing),
      label = "otpFuse",
    )
  val accentColor = MaterialTheme.colorScheme.primary
  val emerald = Color(0xFF10B981)

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(14.dp),
    modifier =
      modifier
        .fillMaxWidth()
        .fxGlassCard(
          shape = RoundedCornerShape(28.dp),
          tintColor = accentColor,
          surfaceAlpha = 0.30f,
          borderAlpha = 0.44f,
        )
        .padding(horizontal = 20.dp, vertical = 22.dp),
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
      text = if (fused) "Session Verified ✓" else subtitle,
      style = MaterialTheme.typography.bodySmall,
      color = if (fused) emerald else MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.fillMaxWidth().height(68.dp),
    ) {
      if (fuseProgress > 0.05f) {
        Box(
          modifier =
            Modifier.width(232.dp)
              .height(58.dp)
              .graphicsLayer { alpha = fuseProgress }
              .fxGlassCard(
                shape = CircleShape,
                tintColor = emerald,
                surfaceAlpha = 0.32f,
                borderAlpha = 0.56f,
              ),
          contentAlignment = Alignment.Center,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = null,
              tint = emerald,
              modifier = Modifier.size(22.dp),
            )
            Text(
              text = "Verified",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      if (fuseProgress < 0.92f) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(spacing),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.graphicsLayer { alpha = 1f - fuseProgress },
        ) {
          digits.forEachIndexed { idx, d ->
            val active = idx < filledCount
            val scale by
              animateFloatAsState(
                targetValue = if (active) 1.06f else 0.96f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
                label = "tileScale$idx",
              )
            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.size(width = 50.dp, height = 56.dp)
                  .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                  }
                  .fxGlassCard(
                    shape = RoundedCornerShape(16.dp),
                    tintColor = if (active) accentColor else Color.Unspecified,
                    surfaceAlpha = if (active) 0.34f else 0.20f,
                    borderAlpha = if (active) 0.58f else 0.28f,
                  ),
            ) {
              Text(
                text = if (active) d else "•",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}

/**
 * 03. OPTIC Reaction Dock — Blooms 5 magnetic crystal reaction orbs (❤️ 🔥 👑 🎧 ⚡) above
 * the Like button using SDF elastic bridges & blends smoothly into any wallpaper/player palette.
 */
data class FxVibeReaction(val emoji: String, val label: String, val tint: Color)

val FX_DEFAULT_REACTIONS =
  listOf(
    FxVibeReaction("❤️", "Love", Color(0xFFFF4D6D)),
    FxVibeReaction("🔥", "Fire", Color(0xFFFF7B00)),
    FxVibeReaction("👑", "Top", Color(0xFFFFC300)),
    FxVibeReaction("🎧", "Vibe", Color(0xFF00E5FF)),
    FxVibeReaction("⚡", "Phonk", Color(0xFFA855F7)),
  )

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FxReactionLikeButton(
  isLiked: Boolean,
  selectedEmoji: String? = null,
  onToggleLike: () -> Unit,
  onReactionSelected: (FxVibeReaction) -> Unit = {},
  iconTint: Color = MaterialTheme.colorScheme.onSurface,
  modifier: Modifier = Modifier,
) {
  val haptic = LocalHapticFeedback.current
  var showDock by remember { mutableStateOf(false) }
  var activeEmoji by remember(selectedEmoji, isLiked) {
    mutableStateOf(if (isLiked) selectedEmoji else null)
  }

  val pillScale by
    animateFloatAsState(
      targetValue = if (isLiked) 1.08f else 1f,
      animationSpec = spring(dampingRatio = 0.52f, stiffness = 450f),
      label = "reactScale",
    )

  Box(contentAlignment = Alignment.Center, modifier = modifier) {
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.height(40.dp)
          .clip(CircleShape)
          .graphicsLayer {
            scaleX = pillScale
            scaleY = pillScale
          }
          .fxGlassCard(
            shape = CircleShape,
            tintColor = if (isLiked) Color(0xFFFF4D6D) else Color.Unspecified,
            surfaceAlpha = if (isLiked) 0.30f else 0.22f,
            borderAlpha = if (isLiked) 0.52f else 0.32f,
          )
          .combinedClickable(
            onClick = {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              if (!isLiked) {
                // Immediately toggle like so HeartBurstIcon particle explosion plays AND open Reaction Dock
                onToggleLike()
                showDock = true
              } else {
                onToggleLike()
                activeEmoji = null
                showDock = false
              }
            },
            onLongClick = {
              haptic.performHapticFeedback(HapticFeedbackType.LongPress)
              showDock = !showDock
            },
          )
          .padding(horizontal = 12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        if (isLiked && activeEmoji != null && activeEmoji != "❤️") {
          Text(text = activeEmoji!!, fontSize = 16.sp)
        } else {
          HeartBurstIcon(
            isLiked = isLiked,
            iconSize = 20.dp,
            likedColor = Color(0xFFFF4D6D),
            unlikedColor = iconTint,
          )
        }
      }
    }

    if (showDock) {
      Popup(
        alignment = Alignment.TopCenter,
        offset = IntOffset(0, with(LocalDensity.current) { (-62).dp.roundToPx() }),
        onDismissRequest = { showDock = false },
        properties = PopupProperties(focusable = true),
      ) {
        var entered by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { entered = true }
        val dockScale by
          animateFloatAsState(
            targetValue = if (entered) 1f else 0.72f,
            animationSpec = spring(dampingRatio = 0.62f, stiffness = 460f),
            label = "dockEnter",
          )
        val dockAlpha by animateFloatAsState(if (entered) 1f else 0f, tween(180), label = "dockAlpha")

        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier =
            Modifier.graphicsLayer {
                scaleX = dockScale
                scaleY = dockScale
                alpha = dockAlpha
              }
              .fxGlassCard(
                shape = CircleShape,
                tintColor = MaterialTheme.colorScheme.primary,
                surfaceAlpha = 0.42f,
                borderAlpha = 0.56f,
              )
              .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
          FX_DEFAULT_REACTIONS.forEach { reaction ->
            var pressed by remember { mutableStateOf(false) }
            val orbScale by
              animateFloatAsState(
                targetValue = if (pressed) 1.32f else 1f,
                animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f),
                label = "orb_${reaction.label}",
              )
            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.size(38.dp)
                  .graphicsLayer {
                    scaleX = orbScale
                    scaleY = orbScale
                    if (pressed) translationY = -10f
                  }
                  .fxGlassCard(
                    shape = CircleShape,
                    tintColor = reaction.tint,
                    surfaceAlpha = 0.30f,
                    borderAlpha = 0.48f,
                  )
                  .clickable {
                    pressed = true
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    activeEmoji = reaction.emoji
                    if (!isLiked) onToggleLike()
                    onReactionSelected(reaction)
                    showDock = false
                  },
            ) {
              Text(text = reaction.emoji, fontSize = 18.sp)
            }
          }
        }
      }
    }
  }
}

/**
 * 04. OPTIC Face ID & Encrypted PIN Lock Overlay — Smooth cyan laser sweep & square-to-Unlocked
 * pill morph integrated with Android BiometricPrompt & Keystore Vault.
 */
@Composable
fun FxFaceIdLockOverlay(
  onUnlocked: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val hasPin = remember { FxAppLockVault.hasPin(context) }
  val useBio = remember { FxAppLockVault.isBiometricEnabled(context) && FxAppLockVault.canUseBiometric(context) }

  var pinInput by remember { mutableStateOf("") }
  var errorText by remember { mutableStateOf<String?>(null) }
  var isUnlockedAnim by remember { mutableStateOf(false) }
  var isScanning by remember { mutableStateOf(useBio) }

  val morphWidth by
    animateDpAsState(
      targetValue = if (isUnlockedAnim) 196.dp else 84.dp,
      animationSpec = spring(dampingRatio = 0.68f, stiffness = 380f),
      label = "bioWidth",
    )
  val infiniteTransition = rememberInfiniteTransition(label = "laserSweep")
  val laserFraction by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(1150, easing = LinearEasing), RepeatMode.Reverse),
      label = "laserY",
    )

  fun triggerUnlockSuccess() {
    isScanning = false
    isUnlockedAnim = true
  }

  LaunchedEffect(isUnlockedAnim) {
    if (isUnlockedAnim) {
      delay(650)
      FxAppLockVault.unlock()
      onUnlocked()
    }
  }

  LaunchedEffect(Unit) {
    if (useBio) {
      delay(220)
      FxAppLockVault.promptBiometric(
        context = context,
        onSuccess = { triggerUnlockSuccess() },
        onError = { msg ->
          isScanning = false
          if (msg.isNotBlank()) errorText = msg
        },
      )
    }
  }

  val emerald = Color(0xFF10B981)
  val cyan = MaterialTheme.colorScheme.primary

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.72f))
        .systemBarsPadding()
        .padding(24.dp),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(18.dp),
      modifier =
        Modifier.fillMaxWidth()
          .fxGlassCard(
            shape = RoundedCornerShape(30.dp),
            tintColor = cyan,
            surfaceAlpha = 0.28f,
            borderAlpha = 0.44f,
          )
          .padding(24.dp),
    ) {
      Text(
        text = "FX Player Vault",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onSurface,
      )

      // 04 Morphing Square -> Unlocked Pill with cyan laser sweep
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.width(morphWidth)
            .height(84.dp)
            .fxGlassCard(
              shape = RoundedCornerShape(if (isUnlockedAnim) 42.dp else 24.dp),
              tintColor = if (isUnlockedAnim) emerald else cyan,
              surfaceAlpha = 0.30f,
              borderAlpha = 0.56f,
            )
            .clickable(enabled = !isUnlockedAnim && useBio) {
              isScanning = true
              errorText = null
              FxAppLockVault.promptBiometric(
                context = context,
                onSuccess = { triggerUnlockSuccess() },
                onError = { msg ->
                  isScanning = false
                  if (msg.isNotBlank()) errorText = msg
                },
              )
            },
      ) {
        if (isScanning && !isUnlockedAnim) {
          Canvas(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(24.dp))) {
            val y = size.height * (0.14f + 0.72f * laserFraction)
            drawLine(
              brush = Brush.horizontalGradient(listOf(Color.Transparent, cyan, Color.White, cyan, Color.Transparent)),
              start = Offset(8f, y),
              end = Offset(size.width - 8f, y),
              strokeWidth = 3.5f,
              cap = StrokeCap.Round,
            )
          }
        }

        if (isUnlockedAnim) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Rounded.LockOpen, contentDescription = null, tint = emerald, modifier = Modifier.size(24.dp))
            Text(
              text = "Unlocked ✓",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        } else {
          Icon(
            imageVector = Icons.Rounded.Face,
            contentDescription = "Face ID Unlock",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(38.dp),
          )
        }
      }

      if (errorText != null) {
        Text(
          text = errorText!!,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
          textAlign = TextAlign.Center,
        )
      }

      if (hasPin && !isUnlockedAnim) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          repeat(4) { i ->
            val filled = i < pinInput.length
            Box(
              modifier =
                Modifier.size(16.dp)
                  .clip(CircleShape)
                  .background(
                    if (filled) cyan else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.30f),
                  ),
            )
          }
        }

        val keypad = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("BIO", "0", "DEL"))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          keypad.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
              row.forEach { key ->
                val enabled = !(key == "BIO" && !useBio)
                Box(
                  contentAlignment = Alignment.Center,
                  modifier =
                    Modifier.size(62.dp)
                      .alpha(if (enabled) 1f else 0.35f)
                      .fxGlassCard(
                        shape = CircleShape,
                        surfaceAlpha = 0.22f,
                        borderAlpha = 0.32f,
                      )
                      .clickable(enabled = enabled) {
                        errorText = null
                        when (key) {
                          "DEL" -> if (pinInput.isNotEmpty()) pinInput = pinInput.dropLast(1)
                          "BIO" -> {
                            isScanning = true
                            FxAppLockVault.promptBiometric(
                              context = context,
                              onSuccess = { triggerUnlockSuccess() },
                              onError = { isScanning = false },
                            )
                          }
                          else -> {
                            if (pinInput.length < 4) {
                              pinInput += key
                              if (pinInput.length == 4) {
                                if (FxAppLockVault.verifyPin(context, pinInput)) {
                                  triggerUnlockSuccess()
                                } else {
                                  errorText = "Wrong PIN, try again"
                                  pinInput = ""
                                }
                              }
                            }
                          }
                        }
                      },
                ) {
                  Text(
                    text = if (key == "DEL") "⌫" else if (key == "BIO") "🙂" else key,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

/**
 * 05. OPTIC Liquid Rating — 5-star horizontal scrubber with smooth SDF Gaussian dome wave.
 */
@Composable
fun FxLiquidRatingBar(
  rating: Float,
  onRatingChanged: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  var scrubX by remember { mutableFloatStateOf(-1f) }
  var isScrubbing by remember { mutableStateOf(false) }
  var ratedLocked by remember(rating) { mutableStateOf(rating > 0f) }
  val gold = Color(0xFFFFC300)

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
    modifier = modifier,
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.fillMaxWidth()
          .height(62.dp)
          .fxGlassCard(
            shape = CircleShape,
            tintColor = if (ratedLocked) gold else MaterialTheme.colorScheme.primary,
            surfaceAlpha = 0.28f,
            borderAlpha = 0.44f,
          )
          .pointerInput(Unit) {
            detectHorizontalDragGestures(
              onDragStart = { offset ->
                isScrubbing = true
                scrubX = offset.x
                val star = ((offset.x / size.width.toFloat()) * 5f).coerceIn(1f, 5f)
                onRatingChanged(kotlin.math.ceil(star.toDouble()).toFloat())
              },
              onHorizontalDrag = { change, _ ->
                scrubX = change.position.x
                val star = ((change.position.x / size.width.toFloat()) * 5f).coerceIn(1f, 5f)
                onRatingChanged(kotlin.math.ceil(star.toDouble()).toFloat())
              },
              onDragEnd = {
                isScrubbing = false
                ratedLocked = true
              },
            )
          }
          .pointerInput(Unit) {
            detectTapGestures { offset ->
              val star = ((offset.x / size.width.toFloat()) * 5f).coerceIn(1f, 5f)
              onRatingChanged(kotlin.math.ceil(star.toDouble()).toFloat())
              ratedLocked = true
            }
          },
    ) {
      if (isScrubbing && scrubX >= 0f) {
        Canvas(modifier = Modifier.fillMaxSize().clip(CircleShape)) {
          val waveX = scrubX.coerceIn(24f, size.width - 24f)
          val domePath = Path()
          domePath.moveTo(0f, size.height)
          for (i in 0..32) {
            val px = size.width * (i / 32f)
            val dist = (px - waveX) / (size.width * 0.14f)
            val lift = exp((-dist * dist).toDouble()).toFloat() * (size.height * 0.36f)
            domePath.lineTo(px, size.height * 0.55f - lift)
          }
          domePath.lineTo(size.width, size.height)
          domePath.close()
          drawPath(
            path = domePath,
            brush = Brush.verticalGradient(listOf(gold.copy(alpha = 0.28f), Color.Transparent)),
          )
        }
      }

      Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
      ) {
        (1..5).forEach { idx ->
          val active = idx <= rating.roundToInt()
          val s by
            animateFloatAsState(
              targetValue = if (active && isScrubbing) 1.24f else if (active) 1.08f else 0.94f,
              animationSpec = spring(dampingRatio = 0.52f, stiffness = 480f),
              label = "star$idx",
            )
          Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = "$idx star",
            tint = if (active) gold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
            modifier =
              Modifier.size(30.dp).graphicsLayer {
                scaleX = s
                scaleY = s
              },
          )
        }
      }
    }

    if (ratedLocked && rating > 0f) {
      Text(
        text = String.format(Locale.US, "%.1f · Rated ✓ Thank you!", rating),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = gold,
      )
    } else {
      Text(
        text = "Slide or tap stars to rate FX Player",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

/**
 * 06. OPTIC Split Confirm Pill — Tapping splits horizontally along an amber SDF neck into
 * Cancel & Confirm orbs; Confirm fuses both back into an emerald Done capsule.
 */
@Composable
fun FxSplitConfirmButton(
  idleLabel: String,
  confirmLabel: String = "Confirm",
  cancelLabel: String = "Cancel",
  doneLabel: String = "Done ✓",
  onConfirm: () -> Unit,
  onCancel: (() -> Unit)? = null,
  startSplit: Boolean = false,
  modifier: Modifier = Modifier,
) {
  var stage by remember { mutableIntStateOf(if (startSplit) 1 else 0) } // 0 = idle, 1 = split, 2 = done
  val splitProgress by
    animateFloatAsState(
      targetValue = if (stage == 1) 1f else 0f,
      animationSpec = spring(dampingRatio = 0.68f, stiffness = 340f),
      label = "splitNeck",
    )

  LaunchedEffect(stage) {
    if (stage == 2) {
      if (startSplit) {
        delay(220)
        onConfirm()
      } else {
        delay(900)
        stage = 0
      }
    }
  }

  val emerald = Color(0xFF10B981)
  val amber = Color(0xFFF59E0B)
  val primary = MaterialTheme.colorScheme.primary

  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier.fillMaxWidth().height(50.dp),
  ) {
    if (splitProgress > 0.05f && splitProgress < 0.92f) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val bridge = Path()
        val halfH = size.height * 0.36f
        val mid = size.width * 0.5f
        val gap = 14f * splitProgress
        DrawPathSminBridge(bridge, mid - gap, mid + gap, size.height * 0.5f, halfH, 1f - splitProgress)
        drawPath(bridge, color = amber.copy(alpha = 0.38f * (1f - splitProgress)))
      }
    }

    if (stage == 1) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.weight(1f)
              .height(46.dp)
              .fxGlassCard(
                shape = CircleShape,
                tintColor = MaterialTheme.colorScheme.onSurfaceVariant,
                surfaceAlpha = 0.24f,
                borderAlpha = 0.36f,
              )
              .clickable {
                if (onCancel != null) {
                  onCancel()
                } else {
                  stage = 0
                }
              },
        ) {
          Text(
            text = cancelLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.weight(1f)
              .height(46.dp)
              .fxGlassCard(
                shape = CircleShape,
                tintColor = emerald,
                surfaceAlpha = 0.34f,
                borderAlpha = 0.56f,
              )
              .clickable {
                stage = 2
                if (!startSplit) onConfirm()
              },
        ) {
          Text(
            text = confirmLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    } else {
      val isDone = stage == 2
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.fillMaxWidth()
            .height(46.dp)
            .fxGlassCard(
              shape = CircleShape,
              tintColor = if (isDone) emerald else primary,
              surfaceAlpha = 0.30f,
              borderAlpha = 0.48f,
            )
            .clickable(enabled = !isDone) { stage = 1 },
      ) {
        Text(
          text = if (isDone) doneLabel else idleLabel,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = if (isDone) emerald else MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

/**
 * 07. OPTIC Live Download Orb — Morphs from rounded pill/icon to cyan orbital progress orb with
 * condensing SDF droplet, settling into emerald Saved ✓ state.
 */
@Composable
fun FxLiveDownloadOrb(
  isDownloading: Boolean,
  isDownloaded: Boolean,
  progress: Float = 0.65f,
  onClick: () -> Unit,
  sizeDp: Dp = 42.dp,
  modifier: Modifier = Modifier,
) {
  val cyan = Color(0xFF00E5FF)
  val emerald = Color(0xFF10B981)
  val infinite = rememberInfiniteTransition(label = "dlOrb")
  val spin by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing)),
      label = "dlSpin",
    )
  val dropletY by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing)),
      label = "dlDrop",
    )

  val tint =
    when {
      isDownloaded -> emerald
      isDownloading -> cyan
      else -> Color.Unspecified
    }

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .size(sizeDp)
        .fxPressBounce(pressedScale = 0.90f)
        .fxGlassCard(
          shape = CircleShape,
          tintColor = tint,
          surfaceAlpha = if (isDownloaded || isDownloading) 0.30f else 0.22f,
          borderAlpha = if (isDownloaded || isDownloading) 0.56f else 0.34f,
        )
        .clickable(onClick = onClick),
  ) {
    if (isDownloading) {
      Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
        drawArc(
          color = cyan,
          startAngle = spin,
          sweepAngle = (progress.coerceIn(0.20f, 0.92f) * 280f),
          useCenter = false,
          style = Stroke(width = 3.2f, cap = StrokeCap.Round),
        )
        // Condensing SDF bottom droplet
        val dropOffset = size.height * (0.76f + 0.18f * dropletY)
        drawCircle(
          color = cyan.copy(alpha = (1f - dropletY) * 0.85f),
          radius = 3.4f * (1f - 0.35f * dropletY),
          center = Offset(size.width * 0.5f, dropOffset),
        )
      }
    }
    Icon(
      imageVector = if (isDownloaded) Icons.Rounded.Check else Icons.Rounded.Download,
      contentDescription = null,
      tint =
        when {
          isDownloaded -> emerald
          isDownloading -> cyan
          else -> MaterialTheme.colorScheme.onSurface
        },
      modifier = Modifier.size(sizeDp * 0.48f),
    )
  }
}

/**
 * 08. OPTIC Magnetic Save / Bookmark — Stretches lower glass wall on save with spring recoil,
 * turns gold/primary, and organically buds a floating Saved pill chip.
 */
@Composable
fun FxMagneticBookmarkButton(
  isSaved: Boolean,
  tagLabel: String = "Saved",
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val gold = Color(0xFFFFC300)
  val pullOffset by
    animateFloatAsState(
      targetValue = if (isSaved) 0f else 0f,
      label = "noop",
    )
  val stretchAnim = remember { Animatable(0f) }
  var justSaved by remember { mutableStateOf(false) }

  LaunchedEffect(isSaved) {
    if (isSaved) {
      stretchAnim.snapTo(1f)
      stretchAnim.animateTo(
        targetValue = 0f,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = 420f),
      )
      justSaved = true
      delay(1500)
      justSaved = false
    }
  }

  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    modifier = modifier,
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.size(40.dp)
          .graphicsLayer {
            scaleY = 1f + stretchAnim.value * 0.24f
            translationY = stretchAnim.value * 4f + pullOffset
          }
          .fxGlassCard(
            shape = CircleShape,
            tintColor = if (isSaved) gold else Color.Unspecified,
            surfaceAlpha = if (isSaved) 0.30f else 0.22f,
            borderAlpha = if (isSaved) 0.56f else 0.34f,
          )
          .clickable(onClick = onClick),
    ) {
      Icon(
        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
        contentDescription = "Save to playlist",
        tint = if (isSaved) gold else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.size(20.dp),
      )
    }

    AnimatedVisibility(
      visible = justSaved,
      enter = fadeIn() + scaleIn(initialScale = 0.7f),
      exit = fadeOut() + scaleOut(targetScale = 0.7f),
    ) {
      Box(
        modifier =
          Modifier.fxGlassCard(
            shape = CircleShape,
            tintColor = gold,
            surfaceAlpha = 0.30f,
            borderAlpha = 0.52f,
          )
            .padding(horizontal = 10.dp, vertical = 5.dp),
      ) {
        Text(
          text = tagLabel,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = gold,
        )
      }
    }
  }
}

/**
 * 09. OPTIC Dynamic Call / Live Audio Pill — Emerald live acoustic waveform + ticking timer with
 * detached circular ruby End/Stop orb connected by smooth SDF spacing.
 */
@Composable
fun FxDynamicAudioPill(
  label: String,
  isActive: Boolean,
  onStopOrEnd: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var seconds by remember(isActive) { mutableLongStateOf(0L) }
  LaunchedEffect(isActive) {
    seconds = 0L
    while (true) {
      delay(1000L)
      seconds++
    }
  }

  val emerald = Color(0xFF10B981)
  val ruby = Color(0xFFEF4444)
  val infinite = rememberInfiniteTransition(label = "wavePill")
  val phase by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = (2f * PI).toFloat(),
      animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing)),
      label = "wavePhase",
    )

  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    modifier = modifier,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier =
        Modifier.fxGlassCard(
          shape = CircleShape,
          tintColor = if (isActive) emerald else MaterialTheme.colorScheme.primary,
          surfaceAlpha = 0.30f,
          borderAlpha = 0.50f,
        )
          .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
      if (isActive) {
        Canvas(modifier = Modifier.size(width = 24.dp, height = 16.dp)) {
          val bars = 4
          val bw = size.width / (bars * 1.8f)
          for (i in 0 until bars) {
            val amp = 0.35f + 0.65f * abs(sin(phase + i * 1.15f))
            val bh = size.height * amp
            val bx = i * (bw * 1.8f) + bw * 0.4f
            drawRoundRect(
              color = emerald,
              topLeft = Offset(bx, (size.height - bh) * 0.5f),
              size = Size(bw, bh),
              cornerRadius = CornerRadius(bw, bw),
            )
          }
        }
      } else {
        Icon(
          imageVector = Icons.Rounded.GraphicEq,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(16.dp),
        )
      }
      val min = seconds / 60
      val sec = seconds % 60
      Text(
        text = if (isActive) "$label · $min:${"%02d".format(sec)}" else label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }

    AnimatedVisibility(visible = isActive, enter = scaleIn() + fadeIn(), exit = scaleOut() + fadeOut()) {
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.size(34.dp)
            .fxGlassCard(
              shape = CircleShape,
              tintColor = ruby,
              surfaceAlpha = 0.36f,
              borderAlpha = 0.60f,
            )
            .clickable(onClick = onStopOrEnd),
      ) {
        Icon(
          imageVector = Icons.Rounded.CallEnd,
          contentDescription = "Stop",
          tint = Color.White,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

/**
 * 02. OPTIC Liquid Tabs — Smooth sliding crystal capsule with elastic SDF bridge stretch across
 * tab transitions, matching FX Player's zero-lag glassmorphism language.
 */
@Composable
fun FxOpticLiquidTabs(
  tabs: List<String>,
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (tabs.isEmpty()) return
  val haptic = LocalHapticFeedback.current
  val safeIndex = selectedIndex.coerceIn(0, tabs.lastIndex)
  val animatedIndex by
    animateFloatAsState(
      targetValue = safeIndex.toFloat(),
      animationSpec = spring(dampingRatio = 0.68f, stiffness = 420f),
      label = "opticTabSlide",
    )
  val stretchProgress = abs(animatedIndex - safeIndex.toFloat()).coerceIn(0f, 1f)
  val accentColor = MaterialTheme.colorScheme.primary

  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxWidth()
        .height(48.dp)
        .fxGlassCard(
          shape = CircleShape,
          tintColor = Color.Unspecified,
          surfaceAlpha = 0.24f,
          borderAlpha = 0.34f,
        )
        .padding(4.dp),
  ) {
    val tabWidthPx = constraints.maxWidth.toFloat() / tabs.size.coerceAtLeast(1)
    val tabHeightPx = constraints.maxHeight.toFloat()
    val bridgePath = remember { Path() }

    Canvas(modifier = Modifier.fillMaxSize()) {
      val pillLeft = animatedIndex * tabWidthPx
      val pillWidth = tabWidthPx
      val radiusPx = size.height * 0.5f

      if (stretchProgress > 0.03f) {
        val targetLeft = safeIndex * tabWidthPx
        val leftX = minOf(pillLeft, targetLeft) + radiusPx * 0.5f
        val rightX = maxOf(pillLeft, targetLeft) + pillWidth - radiusPx * 0.5f
        DrawPathSminBridge(
          path = bridgePath,
          leftRightX = leftX,
          rightLeftX = rightX,
          cy = size.height * 0.5f,
          halfHeight = size.height * 0.34f,
          neckStrength = stretchProgress,
        )
        drawPath(path = bridgePath, color = accentColor.copy(alpha = 0.24f * stretchProgress))
      }

      drawRoundRect(
        color = accentColor.copy(alpha = 0.28f),
        topLeft = Offset(pillLeft, 0f),
        size = Size(pillWidth, tabHeightPx),
        cornerRadius = CornerRadius(radiusPx, radiusPx),
      )
      drawRoundRect(
        color = accentColor.copy(alpha = 0.60f),
        topLeft = Offset(pillLeft, 0f),
        size = Size(pillWidth, tabHeightPx),
        cornerRadius = CornerRadius(radiusPx, radiusPx),
        style = Stroke(width = 1.2.dp.toPx()),
      )
    }

    Row(modifier = Modifier.fillMaxSize()) {
      tabs.forEachIndexed { idx, label ->
        val selected = idx == safeIndex
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.weight(1f)
              .fillMaxSize()
              .clip(CircleShape)
              .clickable {
                if (idx != safeIndex) {
                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onSelect(idx)
                }
              },
        ) {
          Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
          )
        }
      }
    }
  }
}
