package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AuraThemeTokens
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.auraSpring

@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(24.dp),
  elevated: Boolean = false,
  accentBorder: Color? = null,
  content: @Composable () -> Unit,
) {
  val auraColors = AuraThemeTokens.colors
  val fill = if (elevated) auraColors.glassSurfaceElevated else auraColors.glassSurface
  val borderColor = accentBorder ?: auraColors.glassBorder
  val borderBrush = if (accentBorder != null) {
    Brush.linearGradient(
      colors = listOf(borderColor.copy(alpha = 0.65f), auraColors.glassBorder.copy(alpha = 0.35f))
    )
  } else {
    Brush.linearGradient(
      colors = listOf(
        Color.White.copy(alpha = if (auraColors.isDark) 0.14f else 0.70f),
        borderColor.copy(alpha = 0.40f),
      )
    )
  }

  Surface(
    modifier = modifier,
    shape = shape,
    color = fill,
    border = BorderStroke(1.dp, borderBrush),
    shadowElevation = if (auraColors.isDark) 0.dp else 4.dp,
    tonalElevation = 0.dp,
  ) {
    content()
  }
}

@Composable
fun rememberPressScale(
  interactionSource: MutableInteractionSource,
  targetScale: Float = 0.96f,
): Float {
  val pressed by interactionSource.collectIsPressedAsState()
  val motion = AuraThemeTokens.motion
  val scale by animateFloatAsState(
    targetValue = if (pressed) targetScale else 1f,
    animationSpec = auraSpring(motion),
    label = "pressScale",
  )
  return scale
}

@Composable
fun AppIconView(
  packageName: String,
  label: String,
  loadIcon: suspend (String) -> ImageBitmap?,
  modifier: Modifier = Modifier,
  size: Dp = 52.dp,
  cornerRadius: Dp = 16.dp,
) {
  var bitmap by remember(packageName) { mutableStateOf<ImageBitmap?>(null) }
  LaunchedEffect(packageName) {
    bitmap = loadIcon(packageName)
  }
  val alpha by animateFloatAsState(
    targetValue = if (bitmap != null) 1f else 0f,
    animationSpec = auraSpring(AuraThemeTokens.motion),
    label = "iconFade",
  )
  val accent = AuraThemeTokens.colors.accent
  val shape = RoundedCornerShape(cornerRadius)

  Box(
    modifier = modifier
      .size(size)
      .clip(shape)
      .background(
        Brush.linearGradient(
          listOf(
            MaterialTheme.colorScheme.surfaceVariant,
            accent.copy(alpha = 0.12f),
          )
        )
      )
      .border(
        width = 0.5.dp,
        color = Color.White.copy(alpha = if (AuraThemeTokens.colors.isDark) 0.10f else 0.4f),
        shape = shape,
      ),
    contentAlignment = Alignment.Center,
  ) {
    val loaded = bitmap
    if (loaded != null) {
      Image(
        bitmap = loaded,
        contentDescription = "$label icon",
        modifier = Modifier
          .fillMaxSize()
          .graphicsLayer { this.alpha = alpha },
        contentScale = ContentScale.Crop,
        filterQuality = FilterQuality.High,
      )
    } else {
      Text(
        text = label.take(1).uppercase(),
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

fun folderIconVector(key: String, filled: Boolean = true): ImageVector = when (key.uppercase()) {
  "STAR" -> if (filled) Icons.Rounded.Star else Icons.Outlined.StarOutline
  "APPS" -> if (filled) Icons.Rounded.GridView else Icons.Outlined.GridView
  "MEDIA" -> if (filled) Icons.Rounded.PlayCircle else Icons.Outlined.PlayCircle
  "WORK" -> if (filled) Icons.Rounded.Work else Icons.Outlined.WorkOutline
  "CHAT" -> if (filled) Icons.Rounded.Forum else Icons.Outlined.Forum
  "GAMES" -> if (filled) Icons.Rounded.SportsEsports else Icons.Outlined.SportsEsports
  "TOOLS" -> if (filled) Icons.Rounded.Build else Icons.Outlined.Build
  "MUSIC" -> if (filled) Icons.Rounded.MusicNote else Icons.Outlined.MusicNote
  "CAMERA" -> if (filled) Icons.Rounded.CameraAlt else Icons.Outlined.CameraAlt
  "EXPLORE" -> if (filled) Icons.Rounded.Explore else Icons.Outlined.Explore
  "FINANCE" -> if (filled) Icons.Rounded.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
  "HEALTH" -> if (filled) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder
  else -> if (filled) Icons.Rounded.Apps else Icons.Outlined.Apps
}

@Composable
fun FloatingGlassNavBar(
  selectedPage: Int,
  onSelectPage: (Int) -> Unit,
  onOpenRecents: () -> Unit,
  recentsCount: Int,
  modifier: Modifier = Modifier,
) {
  val auraColors = AuraThemeTokens.colors
  val motion = AuraThemeTokens.motion
  val haptics = LocalHapticFeedback.current

  val items = remember {
    listOf(
      Triple(0, "Home", Pair(Icons.Rounded.Home, Icons.Outlined.Home)),
      Triple(1, "Apps", Pair(Icons.Rounded.Apps, Icons.Outlined.Apps)),
      Triple(2, "Controls", Pair(Icons.Rounded.Tune, Icons.Outlined.Tune)),
    )
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(horizontal = 20.dp, vertical = 12.dp),
    contentAlignment = Alignment.Center,
  ) {
    GlassCard(
      modifier = Modifier
        .widthIn(max = 400.dp)
        .fillMaxWidth()
        .height(64.dp),
      shape = CircleShape,
      elevated = true,
    ) {
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        BoxWithConstraints(
          modifier = Modifier
            .weight(3f)
            .fillMaxHeight(),
        ) {
          val segmentWidth = maxWidth / items.size
          val indicatorOffset by animateDpAsState(
            targetValue = segmentWidth * selectedPage,
            animationSpec = auraSpring(motion),
            label = "navPillOffset",
          )

          // Sliding luminous pill indicator
          Box(
            modifier = Modifier
              .offset(x = indicatorOffset)
              .width(segmentWidth)
              .fillMaxHeight()
              .clip(CircleShape)
              .background(
                Brush.horizontalGradient(
                  listOf(
                    auraColors.accent.copy(alpha = if (auraColors.isDark) 0.24f else 0.20f),
                    auraColors.accentSecondary.copy(alpha = if (auraColors.isDark) 0.20f else 0.16f),
                  )
                )
              )
              .border(
                width = 1.dp,
                color = auraColors.accent.copy(alpha = 0.40f),
                shape = CircleShape,
              ),
          )

          Row(modifier = Modifier.fillMaxSize()) {
            items.forEach { (index, label, icons) ->
              val isSelected = selectedPage == index
              val tint by animateColorAsState(
                targetValue = if (isSelected) auraColors.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = auraSpring(motion),
                label = "navIconTint",
              )
              val iconScale by animateFloatAsState(
                targetValue = if (isSelected) 1.06f else 0.96f,
                animationSpec = auraSpring(motion),
                label = "navIconScale",
              )
              Box(
                modifier = Modifier
                  .weight(1f)
                  .fillMaxHeight()
                  .clip(CircleShape)
                  .clickable(
                    role = Role.Tab,
                    onClick = {
                      if (!isSelected) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectPage(index)
                      }
                    },
                  )
                  .testTag("nav_tab_${label.lowercase()}"),
                contentAlignment = Alignment.Center,
              ) {
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Center,
                ) {
                  Icon(
                    imageVector = if (isSelected) icons.first else icons.second,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier
                      .size(21.dp)
                      .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                      },
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = tint,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }

        // Divider + Recents Deck Action Button
        Box(
          modifier = Modifier
            .width(1.dp)
            .height(26.dp)
            .background(auraColors.glassBorder.copy(alpha = 0.6f)),
        )
        Box(
          modifier = Modifier
            .weight(0.95f)
            .fillMaxHeight()
            .clip(CircleShape)
            .clickable {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onOpenRecents()
            }
            .testTag("nav_tab_recents"),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Box(contentAlignment = Alignment.TopEnd) {
              Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = "Recent Apps",
                tint = if (recentsCount > 0) auraColors.accentSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(21.dp),
              )
              if (recentsCount > 0) {
                Box(
                  modifier = Modifier
                    .offset(x = 6.dp, y = (-3).dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(auraColors.accentSecondary),
                )
              }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "Recents",
              style = MaterialTheme.typography.labelSmall,
              color = if (recentsCount > 0) auraColors.accentSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
              fontWeight = FontWeight.Medium,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}
