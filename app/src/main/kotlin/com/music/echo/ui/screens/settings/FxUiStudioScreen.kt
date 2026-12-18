package echo.music.iad1tya.ui.screens.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import echo.music.iad1tya.LocalPlayerAwareWindowInsets
import echo.music.iad1tya.R
import echo.music.iad1tya.constants.FxCardGlassEnabledKey
import echo.music.iad1tya.constants.FxCustomBgBlurKey
import echo.music.iad1tya.constants.FxCustomBgDimKey
import echo.music.iad1tya.constants.FxCustomBgPathKey
import echo.music.iad1tya.constants.FxGlassPresetKey
import echo.music.iad1tya.constants.FxGlobalCornerRadiusKey
import echo.music.iad1tya.constants.FxPerformanceModeKey
import echo.music.iad1tya.constants.FxRgbBeatIntensityKey
import echo.music.iad1tya.constants.FxRgbBeatSyncEnabledKey
import echo.music.iad1tya.constants.FxSmoothAnimationsEnabledKey
import echo.music.iad1tya.constants.FxStartupSoundEnabledKey
import echo.music.iad1tya.constants.LiquidGlassBlurRadiusKey
import echo.music.iad1tya.constants.LiquidGlassChromaticAberrationKey
import echo.music.iad1tya.constants.LiquidGlassGlobalEnabledKey
import echo.music.iad1tya.constants.LiquidGlassLensAmountKey
import echo.music.iad1tya.constants.LiquidGlassLensHeightKey
import echo.music.iad1tya.constants.LiquidGlassSurfaceOpacityKey
import echo.music.iad1tya.constants.LiquidGlassSurfaceTintColorKey
import echo.music.iad1tya.constants.LiquidGlassVibrancyKey
import echo.music.iad1tya.ui.component.FxCustomWallpaperStore
import echo.music.iad1tya.ui.component.FxGlassPreset
import echo.music.iad1tya.ui.component.FxPerformanceMode
import echo.music.iad1tya.ui.component.IconButton
import echo.music.iad1tya.ui.component.LocalGlassEffectConfig
import echo.music.iad1tya.ui.component.Material3SettingsGroup
import echo.music.iad1tya.ui.component.Material3SettingsItem
import echo.music.iad1tya.ui.component.fxGlassCard
import echo.music.iad1tya.ui.component.fxRgbGlowBorder
import echo.music.iad1tya.ui.component.isLowRam4GbDevice
import echo.music.iad1tya.ui.component.rememberBeatReactiveRgbState
import echo.music.iad1tya.ui.utils.backToMain
import echo.music.iad1tya.utils.rememberPreference
import java.io.File
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FxUiStudioScreen(
  navController: NavController,
  scrollBehavior: TopAppBarScrollBehavior,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val is4GbDevice = remember(context) { isLowRam4GbDevice(context) }

  var selectedPresetKey by rememberPreference(FxGlassPresetKey, defaultValue = FxGlassPreset.CRYSTAL_DARK_LENS.key)
  var perfModeKey by rememberPreference(FxPerformanceModeKey, defaultValue = FxPerformanceMode.AUTO.key)
  var customBgPath by rememberPreference(FxCustomBgPathKey, defaultValue = "")
  var customBgBlur by rememberPreference(FxCustomBgBlurKey, defaultValue = 24f)
  var customBgDim by rememberPreference(FxCustomBgDimKey, defaultValue = 0.62f)

  var globalEnabled by rememberPreference(LiquidGlassGlobalEnabledKey, defaultValue = false)
  var surfaceTintInt by rememberPreference(LiquidGlassSurfaceTintColorKey, defaultValue = 0)
  var surfaceOpacity by rememberPreference(LiquidGlassSurfaceOpacityKey, defaultValue = 0.18f)
  var vibrancy by rememberPreference(LiquidGlassVibrancyKey, defaultValue = 1.20f)
  var blurRadius by rememberPreference(LiquidGlassBlurRadiusKey, defaultValue = 0f)
  var lensHeight by rememberPreference(LiquidGlassLensHeightKey, defaultValue = 0.50f)
  var lensAmount by rememberPreference(LiquidGlassLensAmountKey, defaultValue = 0.80f)
  var chromaticAberration by rememberPreference(LiquidGlassChromaticAberrationKey, defaultValue = true)

  var cardGlassEnabled by rememberPreference(FxCardGlassEnabledKey, defaultValue = true)
  var smoothAnimations by rememberPreference(FxSmoothAnimationsEnabledKey, defaultValue = true)
  var rgbBeatSync by rememberPreference(FxRgbBeatSyncEnabledKey, defaultValue = true)
  var rgbIntensity by rememberPreference(FxRgbBeatIntensityKey, defaultValue = 1.40f)
  var startupSound by rememberPreference(FxStartupSoundEnabledKey, defaultValue = true)
  var cornerRadius by rememberPreference(FxGlobalCornerRadiusKey, defaultValue = 32f)

  val galleryPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        scope.launch {
          val savedPath = FxCustomWallpaperStore.saveFromUri(context, uri)
          if (!savedPath.isNullOrBlank()) {
            customBgPath = savedPath
          }
        }
      }
    }

  val previewRgb =
    rememberBeatReactiveRgbState(
      isPlaying = rgbBeatSync,
      positionProvider = { System.currentTimeMillis() },
      enabled = rgbBeatSync,
      intensity = rgbIntensity,
      is4GbMode = is4GbDevice,
    )

  Column(
    modifier =
      Modifier.fillMaxSize()
        .windowInsetsPadding(LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
  ) {
    TopAppBar(
      title = { Text("FX Custom UI Studio") },
      navigationIcon = {
        IconButton(
          onClick = navController::navigateUp,
          onLongClick = navController::backToMain,
        ) {
          Icon(
            painterResource(R.drawable.arrow_back),
            contentDescription = null,
          )
        }
      },
      scrollBehavior = scrollBehavior,
    )

    Column(
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      val studioGlassConfig = LocalGlassEffectConfig.current
      // Live Preview Banner
      val currentPreset = FxGlassPreset.fromKey(selectedPresetKey)
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .fxRgbGlowBorder(
              rgbState = previewRgb,
              cornerRadiusDp = cornerRadius.dp,
              strokeWidth = 1.6.dp,
              haloAlpha = if (rgbBeatSync) 0.25f else 0f,
            )
            .fxGlassCard(
              shape = RoundedCornerShape(cornerRadius.dp),
              tintColor = currentPreset.previewPrimary,
              surfaceAlpha = 0.28f,
              borderAlpha = 0.42f,
            )
            .padding(18.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "FX Liquid Glass Engine",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text =
                if (is4GbDevice) "4GB RAM Guard Active • ${currentPreset.title}"
                else "High-RAM Optics • ${currentPreset.title}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Box(
            modifier =
              Modifier.size(44.dp)
                .clip(CircleShape)
                .background(
                  Brush.linearGradient(
                    listOf(currentPreset.previewPrimary, currentPreset.previewSecondary)
                  )
                ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = Color.White,
            )
          }
        }
      }

      // 1-Tap Liquid Glass Presets
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "LIQUID GLASS THEME PACKS",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(horizontal = 4.dp),
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          FxGlassPreset.entries.forEach { preset ->
            val selected = selectedPresetKey == preset.key
            Column(
              modifier =
                Modifier.width(156.dp)
                  .clip(RoundedCornerShape(20.dp))
                  .background(
                    Brush.linearGradient(
                      listOf(
                        preset.previewPrimary.copy(alpha = if (selected) 0.34f else 0.14f),
                        preset.previewSecondary.copy(alpha = if (selected) 0.28f else 0.10f),
                      )
                    )
                  )
                  .border(
                    width = if (selected) 2.dp else 1.dp,
                    color =
                      if (selected) preset.previewPrimary
                      else Color.White.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(20.dp),
                  )
                  .clickable {
                    selectedPresetKey = preset.key
                    globalEnabled = true
                    surfaceTintInt = preset.tintArgb
                    surfaceOpacity = preset.opacity
                    vibrancy = preset.vibrancy
                    blurRadius = preset.blurDp
                    lensHeight = preset.lensHeight
                    lensAmount = preset.lensAmount
                    chromaticAberration = preset.chromatic
                    cornerRadius = preset.cornerRadiusDp
                  }
                  .padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(20.dp)
                      .clip(CircleShape)
                      .background(
                        Brush.linearGradient(listOf(preset.previewPrimary, preset.previewSecondary))
                      )
                )
                Text(
                  text = if (selected) "Active" else "Preset",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color =
                    if (selected) preset.previewPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = preset.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
              )
              Text(
                text = preset.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
              )
            }
          }
        }
      }

      // Custom Background Wallpaper Section
      val hasBg = customBgPath.isNotBlank() && File(customBgPath).exists()
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .fxGlassCard(
              shape = RoundedCornerShape(22.dp),
              tintColor = studioGlassConfig.surfaceTintColor,
              surfaceAlpha = 0.28f,
              borderAlpha = 0.36f,
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(Icons.Rounded.Image, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          Column {
            Text(
              text = "Custom App Background UI",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text =
                if (hasBg) "Custom image active behind Liquid Glass panels"
                else "Pick any wallpaper from Gallery for live glass refraction",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = {
              galleryPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
              )
            },
            shape = RoundedCornerShape(16.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier = Modifier.weight(1f),
          ) {
            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (hasBg) "Change Wallpaper" else "Pick Wallpaper")
          }
          if (hasBg) {
            OutlinedButton(
              onClick = {
                scope.launch {
                  FxCustomWallpaperStore.clear(context)
                  customBgPath = ""
                }
              },
              shape = RoundedCornerShape(16.dp),
            ) {
              Icon(Icons.Rounded.DeleteOutline, contentDescription = "Reset Wallpaper")
            }
          }
        }

        if (hasBg) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "Wallpaper Frosted Blur: ${customBgBlur.roundToInt()} dp",
              style = MaterialTheme.typography.labelMedium,
            )
            Slider(
              value = customBgBlur,
              onValueChange = { customBgBlur = it },
              valueRange = 0f..24f,
            )
            Text(
              text = "Backdrop Dim: ${(customBgDim * 100).roundToInt()}%",
              style = MaterialTheme.typography.labelMedium,
            )
            Slider(
              value = customBgDim,
              onValueChange = { customBgDim = it },
              valueRange = 0.08f..0.80f,
            )
          }
        }
      }

      // 4GB RAM Performance Tier Selector
      Material3SettingsGroup(
        title = "4GB RAM Lag-Free Optimization",
        items =
          FxPerformanceMode.entries.map { mode ->
            val selected = perfModeKey == mode.key
            Material3SettingsItem(
              customIcon = {
                Icon(
                  imageVector = Icons.Rounded.Speed,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                )
              },
              title = {
                Text(
                  text = mode.label,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                )
              },
              description = { Text(mode.subtitle) },
              trailingContent = {
                Switch(
                  checked = selected,
                  onCheckedChange = { if (it) perfModeKey = mode.key },
                )
              },
              onClick = { perfModeKey = mode.key },
            )
          },
      )

      // Beat RGB, Water Sound & Visual Toggles
      Material3SettingsGroup(
        title = "Beat RGB, Splash SFX & Cards",
        items =
          listOf(
            Material3SettingsItem(
              customIcon = {
                Icon(
                  imageVector = Icons.Rounded.GraphicEq,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                )
              },
              title = { Text("Beat-Reactive RGB Glow (Player & MiniPlayer)") },
              description = { Text("Smooth tempo-synced RGB edge light with zero audio noise") },
              trailingContent = {
                Switch(
                  checked = rgbBeatSync,
                  onCheckedChange = { rgbBeatSync = it },
                )
              },
              onClick = { rgbBeatSync = !rgbBeatSync },
            ),
            Material3SettingsItem(
              customIcon = {
                Icon(
                  imageVector = Icons.Rounded.WaterDrop,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                )
              },
              title = { Text("Water-Drop Startup Sound") },
              description = { Text("Acoustic droplet chime during 1s Liquid Glass launch") },
              trailingContent = {
                Switch(
                  checked = startupSound,
                  onCheckedChange = { startupSound = it },
                )
              },
              onClick = { startupSound = !startupSound },
            ),
            Material3SettingsItem(
              customIcon = {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                )
              },
              title = { Text("Liquid Glass Cards Across App") },
              description = { Text("Apply frosted panels to Songs, Podcasts & Settings") },
              trailingContent = {
                Switch(
                  checked = cardGlassEnabled,
                  onCheckedChange = { cardGlassEnabled = it },
                )
              },
              onClick = { cardGlassEnabled = !cardGlassEnabled },
            ),
            Material3SettingsItem(
              customIcon = {
                Icon(
                  imageVector = Icons.Rounded.Tune,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                )
              },
              title = { Text("Smooth Spring Animations") },
              description = { Text("Tactile liquid bounce on taps & smooth list reveals") },
              trailingContent = {
                Switch(
                  checked = smoothAnimations,
                  onCheckedChange = { smoothAnimations = it },
                )
              },
              onClick = { smoothAnimations = !smoothAnimations },
            ),
          ),
      )

      // Intensity & Roundness Sliders + Link to Fine Optics
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .fxGlassCard(
              shape = RoundedCornerShape(22.dp),
              tintColor = studioGlassConfig.surfaceTintColor,
              surfaceAlpha = 0.28f,
              borderAlpha = 0.36f,
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "RGB Glow Intensity: ${(rgbIntensity * 100).roundToInt()}%",
          style = MaterialTheme.typography.labelLarge,
        )
        Slider(
          value = rgbIntensity,
          onValueChange = { rgbIntensity = it },
          valueRange = 0.25f..1.40f,
          enabled = rgbBeatSync,
        )
        Text(
          text = "Global Glass Corner Radius: ${cornerRadius.roundToInt()} dp",
          style = MaterialTheme.typography.labelLarge,
        )
        Slider(
          value = cornerRadius,
          onValueChange = { cornerRadius = it },
          valueRange = 12f..32f,
        )
        OutlinedButton(
          onClick = { navController.navigate("settings/appearance/liquidglass") },
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Fine-Tune Refraction, Blur & Lens Optics")
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}
