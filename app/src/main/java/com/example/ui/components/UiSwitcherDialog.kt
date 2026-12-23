package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AuraThemeTokens

@Composable
fun UiSwitcherDialog(
  isDefaultHome: Boolean,
  onDismiss: () -> Unit,
  onUseAuraHome: () -> Unit,
  onUseOriginalSystemUi: () -> Unit,
  onOpenFullSetup: () -> Unit,
) {
  val auraColors = AuraThemeTokens.colors
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    GlassCard(
      modifier = Modifier
        .padding(20.dp)
        .widthIn(max = 420.dp)
        .fillMaxWidth(),
      shape = RoundedCornerShape(28.dp),
      elevated = true,
      accentBorder = auraColors.accent.copy(alpha = 0.5f),
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = auraColors.accent)
            Text(
              text = "Switch Phone UI",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "Close")
          }
        }

        Text(
          text = "Switch seamlessly between Aura and your phone's original system launcher anytime.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        SwitcherOptionCard(
          icon = Icons.Rounded.Home,
          title = "Aura Home UI",
          subtitle = "Custom widgets, pull-down controls, folders & thermals",
          accent = auraColors.accent,
          isActive = isDefaultHome,
          onClick = {
            onDismiss()
            onUseAuraHome()
          },
          tag = "switcher_aura_home",
        )

        SwitcherOptionCard(
          icon = Icons.Rounded.Smartphone,
          title = "Original System UI",
          subtitle = "Restore your phone's built-in launcher via Home Settings",
          accent = auraColors.accentSecondary,
          isActive = !isDefaultHome,
          onClick = {
            onDismiss()
            onUseOriginalSystemUi()
          },
          tag = "switcher_original_ui",
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(
            onClick = {
              onDismiss()
              onOpenFullSetup()
            },
          ) {
            Text("Open Mode Setup")
          }
        }
      }
    }
  }
}

@Composable
private fun SwitcherOptionCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  accent: Color,
  isActive: Boolean,
  onClick: () -> Unit,
  tag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .background(if (isActive) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
      .border(
        width = if (isActive) 1.5.dp else 1.dp,
        color = if (isActive) accent else AuraThemeTokens.colors.glassBorder.copy(alpha = 0.45f),
        shape = RoundedCornerShape(20.dp),
      )
      .clickable(onClick = onClick)
      .padding(14.dp)
      .testTag(tag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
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
    Column(modifier = Modifier.weight(1f)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        if (isActive) {
          Text(
            text = "ACTIVE",
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
          )
        }
      }
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (isActive) {
      Icon(Icons.Rounded.CheckCircle, contentDescription = "Active", tint = accent, modifier = Modifier.size(22.dp))
    }
  }
}
