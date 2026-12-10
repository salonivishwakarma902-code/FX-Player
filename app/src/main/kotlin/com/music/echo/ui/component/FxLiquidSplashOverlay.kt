package echo.music.iad1tya.ui.component

import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import echo.music.iad1tya.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Brief (~1s) Liquid Glass launch splash overlay with concentric water-ripple expansion and
 * acoustic water-drop chime ([R.raw.fx_liquid_drop]).
 */
@Composable
fun FxLiquidSplashOverlay(
  soundEnabled: Boolean,
  onFinished: () -> Unit,
) {
  val context = LocalContext.current
  var visible by remember { mutableStateOf(true) }

  val orbScale = remember { Animatable(0.72f) }
  val rippleProgress = remember { Animatable(0f) }
  val revealScale = remember { Animatable(1f) }
  val overlayAlpha = remember { Animatable(1f) }

  val soundPool = remember {
    SoundPool.Builder()
      .setMaxStreams(1)
      .setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
          .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
          .build()
      )
      .build()
  }

  DisposableEffect(Unit) {
    val soundId =
      if (soundEnabled) {
        runCatching { soundPool.load(context, R.raw.fx_liquid_drop, 1) }.getOrDefault(0)
      } else {
        0
      }
    soundPool.setOnLoadCompleteListener { sp, sampleId, status ->
      if (status == 0 && sampleId == soundId && soundEnabled) {
        runCatching { sp.play(sampleId, 0.72f, 0.72f, 1, 0, 1.0f) }
      }
    }
    onDispose {
      runCatching { soundPool.release() }
    }
  }

  LaunchedEffect(Unit) {
    launch {
      orbScale.animateTo(
        targetValue = 1.0f,
        animationSpec =
          spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
          ),
      )
    }
    launch {
      rippleProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 920, easing = FastOutSlowInEasing),
      )
    }
    delay(920L)
    launch {
      revealScale.animateTo(
        targetValue = 1.18f,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
      )
    }
    overlayAlpha.animateTo(
      targetValue = 0f,
      animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
    )
    visible = false
    onFinished()
  }

  AnimatedVisibility(
    visible = visible,
    exit = fadeOut(tween(150)),
    modifier = Modifier.fillMaxSize().zIndex(99f),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .graphicsLayer {
            alpha = overlayAlpha.value
            scaleX = revealScale.value
            scaleY = revealScale.value
          }
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  Color(0xFF061022),
                  Color(0xFF0B2347),
                  Color(0xFF08142B),
                )
            )
          ),
      contentAlignment = Alignment.Center,
    ) {
      // Concentric water-drop ripples
      Canvas(modifier = Modifier.fillMaxSize()) {
        val center = this.center
        val maxR = size.minDimension * 0.46f
        val p1 = rippleProgress.value
        val p2 = ((rippleProgress.value - 0.18f) / 0.82f).coerceIn(0f, 1f)
        val p3 = ((rippleProgress.value - 0.34f) / 0.66f).coerceIn(0f, 1f)

        listOf(p1 to 0xFF4CC9F0, p2 to 0xFF90E0EF, p3 to 0xFF00E5FF).forEach { (prog, hex) ->
          if (prog > 0f && prog < 1f) {
            drawCircle(
              color = Color(hex).copy(alpha = (1f - prog) * 0.52f),
              radius = maxR * (0.24f + prog * 0.76f),
              center = center,
              style = Stroke(width = (1f - prog) * 6.dp.toPx() + 1.dp.toPx()),
            )
          }
        }
      }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Box(
          modifier =
            Modifier.size(116.dp)
              .graphicsLayer {
                scaleX = orbScale.value
                scaleY = orbScale.value
              }
              .fxGlassCard(
                shape = CircleShape,
                tintColor = Color(0xFF7CE7FF),
                surfaceAlpha = 0.24f,
                borderAlpha = 0.65f,
              ),
          contentAlignment = Alignment.Center,
        ) {
          Image(
            painter = painterResource(R.mipmap.ic_launcher_foreground),
            contentDescription = "FX Player",
            modifier = Modifier.size(106.dp),
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
          text = "FX Player",
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.ExtraBold,
          color = Color.White,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Box(
          modifier =
            Modifier.fxGlassCard(
              shape = RoundedCornerShape(999.dp),
              tintColor = Color(0xFF4CC9F0),
              surfaceAlpha = 0.16f,
              borderAlpha = 0.42f,
            )
        ) {
          Text(
            text = "LIQUID GLASS AUDIO",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF9FEFFF),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
          )
        }
      }
    }
  }
}
