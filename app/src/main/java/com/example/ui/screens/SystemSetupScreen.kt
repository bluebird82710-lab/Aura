package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.UiModeChoice
import com.example.ui.components.GlassCard
import com.example.ui.theme.AuraThemeTokens
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.auraSpring

@Composable
fun SystemSetupScreen(
  isAlreadyDefaultHome: Boolean,
  canWriteSettings: Boolean,
  topPadding: PaddingValues,
  onUseAuraHome: () -> Unit,
  onKeepOriginalSystemUi: () -> Unit,
  onEnableWriteSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val auraColors = AuraThemeTokens.colors
  var selectedMode by remember {
    mutableStateOf(
      if (isAlreadyDefaultHome) UiModeChoice.AURA_HOME else UiModeChoice.AURA_HOME
    )
  }

  val infinite = rememberInfiniteTransition(label = "setupGlow")
  val glowScale by infinite.animateFloat(
    initialValue = 0.96f,
    targetValue = 1.05f,
    animationSpec = infiniteRepeatable(
      animation = tween(2600, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "glowScale",
  )

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_obsidian_wallpaper_1797933857974),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer { alpha = if (auraColors.isDark) 0.55f else 0.14f },
    )
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(
              MaterialTheme.colorScheme.background.copy(alpha = 0.55f),
              MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
            )
          )
        ),
    )

    Column(
      modifier = Modifier
        .widthIn(max = 480.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(
          top = topPadding.calculateTopPadding() + 28.dp,
          start = 22.dp,
          end = 22.dp,
          bottom = 16.dp,
        )
        .windowInsetsPadding(WindowInsets.navigationBars),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Spacer(Modifier.height(10.dp))
        // Animated Aura Prism Emblem
        Box(
          modifier = Modifier
            .size(96.dp)
            .graphicsLayer {
              scaleX = glowScale
              scaleY = glowScale
            }
            .clip(RoundedCornerShape(28.dp))
            .border(
              1.dp,
              auraColors.accent.copy(alpha = 0.45f),
              RoundedCornerShape(28.dp),
            ),
          contentAlignment = Alignment.Center,
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_aura_icon_1797933854802),
            contentDescription = "Aura emblem",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }

        Spacer(Modifier.height(6.dp))

        Text(
          text = "Welcome to Aura",
          fontFamily = SpaceGroteskFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 32.sp,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "Choose how you want Aura integrated into your daily phone experience. You can switch anytime.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 8.dp),
        )

        Spacer(Modifier.height(12.dp))

        // Option 1: Set as System Home UI
        ModeChoiceCard(
          icon = Icons.Rounded.Home,
          title = "Use Aura as System Home UI",
          badge = if (isAlreadyDefaultHome) "ACTIVE" else "RECOMMENDED",
          subtitle = "Make Aura your default Home screen with pull-down Control Center, custom folders, and live CPU/battery thermals.",
          accent = auraColors.accent,
          selected = selectedMode == UiModeChoice.AURA_HOME,
          onClick = { selectedMode = UiModeChoice.AURA_HOME },
          tag = "setup_option_aura_home",
        )

        // Option 2: Keep Original System UI
        ModeChoiceCard(
          icon = Icons.Rounded.Smartphone,
          title = "Keep Original System UI",
          badge = null,
          subtitle = "Keep your phone's built-in Home screen unchanged and open Aura whenever you want its controls, folders, and widgets.",
          accent = auraColors.accentSecondary,
          selected = selectedMode == UiModeChoice.ORIGINAL_SYSTEM,
          onClick = { selectedMode = UiModeChoice.ORIGINAL_SYSTEM },
          tag = "setup_option_original_ui",
        )

        // Optional Direct Hardware Control Check
        if (selectedMode == UiModeChoice.AURA_HOME && !canWriteSettings) {
          Spacer(Modifier.height(4.dp))
          GlassCard(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(18.dp))
              .clickable(onClick = onEnableWriteSettings),
            shape = RoundedCornerShape(18.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(Icons.Rounded.Tune, contentDescription = null, tint = auraColors.thermalWarm, modifier = Modifier.size(18.dp))
              Text(
                text = "Optional: Enable Write Settings for direct system brightness & rotation",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = "Grant",
                style = MaterialTheme.typography.labelLarge,
                color = auraColors.accent,
              )
            }
          }
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 24.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Button(
          onClick = {
            if (selectedMode == UiModeChoice.AURA_HOME) onUseAuraHome()
            else onKeepOriginalSystemUi()
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("setup_continue_button"),
          shape = RoundedCornerShape(18.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = if (selectedMode == UiModeChoice.AURA_HOME) auraColors.accent else auraColors.accentSecondary,
            contentColor = Color(0xFF04131D),
          ),
        ) {
          Icon(
            imageVector = if (selectedMode == UiModeChoice.AURA_HOME) Icons.Rounded.AutoAwesome else Icons.Rounded.Smartphone,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = if (selectedMode == UiModeChoice.AURA_HOME) {
              if (isAlreadyDefaultHome) "Continue to Aura Home" else "Set Aura as Default Home"
            } else {
              "Continue with Original UI"
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }

        Text(
          text = "Note: Android handles lock screen and system status bar via the OS, while Default Home replaces your daily home experience.",
          style = MaterialTheme.typography.bodySmall,
          color = auraColors.textMuted,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
private fun ModeChoiceCard(
  icon: ImageVector,
  title: String,
  badge: String?,
  subtitle: String,
  accent: Color,
  selected: Boolean,
  onClick: () -> Unit,
  tag: String,
) {
  val motion = AuraThemeTokens.motion
  val borderColor by animateColorAsState(
    targetValue = if (selected) accent else AuraThemeTokens.colors.glassBorder.copy(alpha = 0.5f),
    animationSpec = auraSpring(motion),
    label = "modeBorder",
  )
  val bgColor by animateColorAsState(
    targetValue = if (selected) accent.copy(alpha = 0.14f) else AuraThemeTokens.colors.glassSurface,
    animationSpec = auraSpring(motion),
    label = "modeBg",
  )

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(24.dp))
      .background(bgColor)
      .border(width = if (selected) 1.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(24.dp))
      .clickable(onClick = onClick)
      .padding(18.dp)
      .testTag(tag),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f),
      ) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(accent.copy(alpha = 0.22f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        }
        Column {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (badge != null) {
            Text(
              text = badge,
              style = MaterialTheme.typography.labelSmall,
              color = accent,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
      if (selected) {
        Icon(
          Icons.Rounded.CheckCircle,
          contentDescription = "Selected",
          tint = accent,
          modifier = Modifier.size(24.dp),
        )
      } else {
        Box(
          modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .border(1.5.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f), CircleShape),
        )
      }
    }
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
