package echo.music.iad1tya.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import echo.music.iad1tya.R
import echo.music.iad1tya.auth.FxGoogleAuth
import echo.music.iad1tya.constants.FxCustomBgBlurKey
import echo.music.iad1tya.constants.FxCustomBgDimKey
import echo.music.iad1tya.constants.FxCustomBgPathKey
import echo.music.iad1tya.ui.component.FxCustomWallpaperLayer
import echo.music.iad1tya.ui.component.fxGlassCard
import echo.music.iad1tya.ui.component.fxPressBounce
import echo.music.iad1tya.utils.rememberPreference
import kotlinx.coroutines.launch

@Composable
fun FxGoogleLoginScreen() {
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current
  val coroutineScope = rememberCoroutineScope()
  val isLoading by FxGoogleAuth.isLoading.collectAsState()
  val errorMessage by FxGoogleAuth.errorMessage.collectAsState()

  // 0 = Sign In, 1 = Create Account
  var authTab by rememberSaveable { mutableIntStateOf(0) }
  var displayName by rememberSaveable { mutableStateOf("") }
  var email by rememberSaveable { mutableStateOf("") }
  var password by rememberSaveable { mutableStateOf("") }
  var showPassword by rememberSaveable { mutableStateOf(false) }

  var entered by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) { entered = true }

  val cardScale by
    animateFloatAsState(
      targetValue = if (entered) 1f else 0.94f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
      label = "loginCardScale",
    )
  val cardAlpha by
    animateFloatAsState(
      targetValue = if (entered) 1f else 0f,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "loginCardAlpha",
    )

    val (fxBgPath) = rememberPreference(FxCustomBgPathKey, defaultValue = "")
    val (fxBgBlur) = rememberPreference(FxCustomBgBlurKey, defaultValue = 24f)
    val (fxBgDim) = rememberPreference(FxCustomBgDimKey, defaultValue = 0.62f)
    val primaryAura = MaterialTheme.colorScheme.primary
    val secondaryAura = MaterialTheme.colorScheme.tertiary
    val infiniteAurora = rememberInfiniteTransition(label = "loginAurora")
    val auroraShift by
      infiniteAurora.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4600, easing = LinearEasing), RepeatMode.Reverse),
        label = "auroraShift",
      )
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
    ) {
      FxCustomWallpaperLayer(
        bgPath = fxBgPath,
        blurDp = fxBgBlur,
        dimAlpha = fxBgDim.coerceAtMost(0.42f),
        isDark = true,
        is4GbLowRam = false,
      )
      // Animated crystalline aurora backdrop synced with theme palette
      Canvas(modifier = Modifier.fillMaxSize()) {
        val cx1 = size.width * (0.22f + 0.56f * auroraShift)
        val cy1 = size.height * (0.24f + 0.14f * auroraShift)
        val cx2 = size.width * (0.82f - 0.50f * auroraShift)
        val cy2 = size.height * (0.76f - 0.16f * auroraShift)
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(primaryAura.copy(alpha = 0.28f), Color.Transparent),
              center = androidx.compose.ui.geometry.Offset(cx1, cy1),
              radius = size.minDimension * 0.72f,
            ),
          radius = size.minDimension * 0.72f,
          center = androidx.compose.ui.geometry.Offset(cx1, cy1),
        )
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(secondaryAura.copy(alpha = 0.22f), Color.Transparent),
              center = androidx.compose.ui.geometry.Offset(cx2, cy2),
              radius = size.minDimension * 0.68f,
            ),
          radius = size.minDimension * 0.68f,
          center = androidx.compose.ui.geometry.Offset(cx2, cy2),
        )
      }

      Column(
        modifier =
          Modifier.fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 18.dp)
            .graphicsLayer {
              scaleX = cardScale
              scaleY = cardScale
              alpha = cardAlpha
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.fxPressBounce(!isLoading)
                .fxGlassCard(
                  shape = RoundedCornerShape(999.dp),
                  surfaceAlpha = 0.64f,
                  borderAlpha = 0.24f,
                )
                .clickable(enabled = !isLoading) {
                  FxGoogleAuth.skipLogin()
                }
                .padding(horizontal = 18.dp, vertical = 9.dp),
          ) {
            Text(
              text = "Skip",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
              color = Color.White.copy(alpha = 0.92f),
            )
          }
        }

      // Frosted Liquid Glass Brand Hero
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(96.dp)
              .fxGlassCard(
                shape = RoundedCornerShape(30.dp),
                tintColor = Color(0xFF6CD4FF),
                surfaceAlpha = 0.22f,
                borderAlpha = 0.52f,
              ),
          contentAlignment = Alignment.Center,
        ) {
          Image(
            painter = painterResource(R.mipmap.ic_launcher_foreground),
            contentDescription = "FX Player",
            modifier = Modifier.size(92.dp),
          )
        }

        Text(
          text = "FX Player",
          style = MaterialTheme.typography.headlineLarge,
          fontWeight = FontWeight.ExtraBold,
          color = Color.White,
        )

        Box(
          modifier =
            Modifier.fxGlassCard(
              shape = RoundedCornerShape(999.dp),
              tintColor = Color(0xFF00E5FF),
              surfaceAlpha = 0.16f,
              borderAlpha = 0.45f,
            )
        ) {
          Text(
            text = "LIQUID GLASS • FX PHONK",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF9BF0FF),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
          )
        }

        Text(
          text = "Sign in with Google or create your FX account to unlock lossless audio & custom Liquid UI.",
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFFC2DCF2),
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 12.dp),
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      // Main Frosted Liquid Glass Auth Panel
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .fxGlassCard(
              shape = RoundedCornerShape(28.dp),
              tintColor = Color(0xFF9AD8FF),
              surfaceAlpha = 0.16f,
              borderAlpha = 0.46f,
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Primary 1-tap Google Sign-In
        Button(
          onClick = {
            if (!isLoading) {
              FxGoogleAuth.clearError()
              coroutineScope.launch { FxGoogleAuth.signInWithGoogle(context) }
            }
          },
          enabled = !isLoading,
          shape = RoundedCornerShape(20.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = Color.White.copy(alpha = 0.94f),
              contentColor = Color(0xFF0B172A),
            ),
          modifier = Modifier.fillMaxWidth().height(54.dp).fxPressBounce(!isLoading),
        ) {
          if (isLoading) {
            CircularProgressIndicator(
              modifier = Modifier.size(20.dp),
              strokeWidth = 2.4.dp,
              color = Color(0xFF0B172A),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "Authenticating...",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          } else {
            Box(
              modifier = Modifier.size(26.dp).clip(CircleShape).background(Color(0xFFEAF4FF)),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "G",
                color = Color(0xFF1A73E8),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = "Continue with Google",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = Color.White.copy(alpha = 0.18f),
          )
          Text(
            text = "OR WITH EMAIL",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF9CC8E8),
          )
          HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = Color.White.copy(alpha = 0.18f),
          )
        }

        // Frosted Pill Mode Switcher: Sign In | Create Account
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .fxGlassCard(
                shape = RoundedCornerShape(16.dp),
                tintColor = Color(0xFF091529),
                surfaceAlpha = 0.45f,
                borderAlpha = 0.28f,
              )
              .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf("Sign In", "Create Account").forEachIndexed { index, label ->
            val selected = authTab == index
            Box(
              modifier =
                Modifier.weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .background(
                    if (selected) Color(0xFF38BDF8).copy(alpha = 0.28f) else Color.Transparent
                  )
                  .clickable {
                    FxGoogleAuth.clearError()
                    authTab = index
                  }
                  .padding(vertical = 10.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else Color(0xFFA0C4DF),
              )
            }
          }
        }

        val fieldColors =
          OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color(0xFFE2F1FF),
            focusedBorderColor = Color(0xFF4CC9F0),
            unfocusedBorderColor = Color.White.copy(alpha = 0.26f),
            focusedLabelColor = Color(0xFF90E0EF),
            unfocusedLabelColor = Color(0xFFA0C4DF),
            focusedLeadingIconColor = Color(0xFF4CC9F0),
            unfocusedLeadingIconColor = Color(0xFFA0C4DF),
            cursorColor = Color(0xFF4CC9F0),
            focusedContainerColor = Color(0xFF0A172B).copy(alpha = 0.35f),
            unfocusedContainerColor = Color(0xFF0A172B).copy(alpha = 0.22f),
          )

        AnimatedVisibility(
          visible = authTab == 1,
          enter = fadeIn() + expandVertically(),
          exit = fadeOut() + shrinkVertically(),
        ) {
          OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it },
            label = { Text("Full Name / Nickname") },
            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = fieldColors,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            modifier = Modifier.fillMaxWidth(),
          )
        }

        OutlinedTextField(
          value = email,
          onValueChange = { email = it },
          label = { Text("Email Address") },
          leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          colors = fieldColors,
          keyboardOptions =
            KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
          keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
          modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
          value = password,
          onValueChange = { password = it },
          label = { Text("Password (min 6 chars)") },
          leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
          trailingIcon = {
            IconButton(onClick = { showPassword = !showPassword }) {
              Icon(
                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                contentDescription = null,
                tint = Color(0xFFA0C4DF),
              )
            }
          },
          visualTransformation =
            if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          colors = fieldColors,
          keyboardOptions =
            KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
          keyboardActions =
            KeyboardActions(
              onDone = {
                focusManager.clearFocus()
                if (!isLoading) {
                  coroutineScope.launch {
                    if (authTab == 1) {
                      FxGoogleAuth.createAccountWithEmail(displayName, email, password)
                    } else {
                      FxGoogleAuth.signInWithEmail(email, password)
                    }
                  }
                }
              }
            ),
          modifier = Modifier.fillMaxWidth(),
        )

        if (!errorMessage.isNullOrBlank()) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF7F1D1D).copy(alpha = 0.72f),
          ) {
            Text(
              text = errorMessage ?: "",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFFFEE2E2),
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            )
          }
        }

        Button(
          onClick = {
            focusManager.clearFocus()
            if (!isLoading) {
              coroutineScope.launch {
                if (authTab == 1) {
                  FxGoogleAuth.createAccountWithEmail(displayName, email, password)
                } else {
                  FxGoogleAuth.signInWithEmail(email, password)
                }
              }
            }
          },
          enabled = !isLoading,
          shape = RoundedCornerShape(18.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = Color(0xFF00B4D8),
              contentColor = Color(0xFF04111F),
            ),
          modifier = Modifier.fillMaxWidth().height(52.dp).fxPressBounce(!isLoading),
        ) {
          Text(
            text = if (authTab == 1) "Create FX Account" else "Sign In with Email",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = "Account stored securely on server • Local 20 MB smart vault",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
  }
}
