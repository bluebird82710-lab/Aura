package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppFolder
import com.example.data.model.InstalledApp
import com.example.data.model.MemoryTelemetry
import com.example.ui.theme.AuraThemeTokens
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.auraSpring
import com.example.ui.theme.folderColorForKey
import java.util.Locale

@Composable
fun RecentsOverlay(
  visible: Boolean,
  recentApps: List<InstalledApp>,
  folders: List<AppFolder>,
  memory: MemoryTelemetry,
  loadIcon: suspend (String) -> ImageBitmap?,
  onDismiss: () -> Unit,
  onLaunchApp: (InstalledApp) -> Unit,
  onCloseApp: (InstalledApp) -> Unit,
  onCloseAll: () -> Unit,
  onOpenAppInfo: (InstalledApp) -> Unit,
  onOpenAllApps: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(enabled = visible) { onDismiss() }

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(auraSpring(AuraThemeTokens.motion)),
    exit = fadeOut(auraSpring(AuraThemeTokens.motion)),
    modifier = modifier,
  ) {
    val auraColors = AuraThemeTokens.colors
    val haptics = LocalHapticFeedback.current
    val folderMap = remember(folders) { folders.associateBy { it.id } }
    val ramUsedGb = memory.ramUsedBytes / (1024f * 1024f * 1024f)
    val ramTotalGb = memory.ramTotalBytes / (1024f * 1024f * 1024f)

    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(
              Color.Black.copy(alpha = 0.86f),
              MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
            )
          )
        )
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss,
        ),
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.statusBars)
          .windowInsetsPadding(WindowInsets.navigationBars)
          .padding(vertical = 18.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        // Header: Title + Live RAM Chip + Close Button
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "Recent Apps",
              fontFamily = SpaceGroteskFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 26.sp,
              color = Color.White,
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                Icons.Rounded.Memory,
                contentDescription = null,
                tint = auraColors.accent,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = if (ramTotalGb > 0f) {
                  String.format(
                    Locale.getDefault(),
                    "RAM %.1f / %.1f GB (%d%%)",
                    ramUsedGb,
                    ramTotalGb,
                    (memory.ramFraction * 100).toInt(),
                  )
                } else "Swipe up on a card to close",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.72f),
              )
            }
          }

          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("recents_close_overlay"),
          ) {
            Icon(
              Icons.Rounded.Close,
              contentDescription = "Close Recents",
              tint = Color.White,
            )
          }
        }

        // Carousel Deck
        AnimatedVisibility(
          visible = true,
          enter = scaleIn(initialScale = 0.92f, animationSpec = auraSpring(AuraThemeTokens.motion)) + fadeIn(),
          exit = scaleOut(targetScale = 0.92f) + fadeOut(),
          modifier = Modifier.weight(1f),
        ) {
          if (recentApps.isEmpty()) {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 36.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Box(
                modifier = Modifier
                  .size(72.dp)
                  .clip(CircleShape)
                  .background(auraColors.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  Icons.Rounded.History,
                  contentDescription = null,
                  tint = auraColors.accent,
                  modifier = Modifier.size(34.dp),
                )
              }
              Spacer(Modifier.height(16.dp))
              Text(
                text = "All clear",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = Color.White,
              )
              Spacer(Modifier.height(6.dp))
              Text(
                text = "Apps you launch from Aura appear here. Swipe up or tap Close All anytime to clear background processes.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.68f),
                textAlign = TextAlign.Center,
              )
              Spacer(Modifier.height(18.dp))
              OutlinedButton(
                onClick = {
                  onDismiss()
                  onOpenAllApps()
                },
              ) {
                Icon(Icons.Rounded.Apps, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Browse All Apps", color = Color.White)
              }
            }
          } else {
            LazyRow(
              modifier = Modifier.fillMaxSize(),
              verticalAlignment = Alignment.CenterVertically,
              contentPadding = PaddingValues(horizontal = 24.dp),
              horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              items(recentApps, key = { it.packageName }) { app ->
                RecentTaskCard(
                  app = app,
                  folder = app.categoryId?.let { folderMap[it] },
                  loadIcon = loadIcon,
                  onLaunch = {
                    onDismiss()
                    onLaunchApp(app)
                  },
                  onClose = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCloseApp(app)
                  },
                  onOpenInfo = {
                    onDismiss()
                    onOpenAppInfo(app)
                  },
                )
              }
            }
          }
        }

        // Bottom Action Bar: Close All + Helper hint
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (recentApps.isNotEmpty()) {
            Button(
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onCloseAll()
              },
              shape = CircleShape,
              colors = ButtonDefaults.buttonColors(
                containerColor = auraColors.accent,
                contentColor = Color(0xFF04131D),
              ),
              contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
              modifier = Modifier
                .height(52.dp)
                .testTag("recents_close_all_button"),
            ) {
              Icon(Icons.Rounded.ClearAll, contentDescription = null, modifier = Modifier.size(20.dp))
              Spacer(Modifier.width(8.dp))
              Text(
                text = "Close All (${recentApps.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }
            Text(
              text = "Clears Aura recents & requests Android to stop background processes.",
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.50f),
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun RecentTaskCard(
  app: InstalledApp,
  folder: AppFolder?,
  loadIcon: suspend (String) -> ImageBitmap?,
  onLaunch: () -> Unit,
  onClose: () -> Unit,
  onOpenInfo: () -> Unit,
) {
  val auraColors = AuraThemeTokens.colors
  val folderColor = folder?.let { folderColorForKey(it.colorKey) } ?: auraColors.accent
  val density = LocalDensity.current
  val dismissThresholdPx = with(density) { 120.dp.toPx() }
  var dragOffsetY by remember { mutableFloatStateOf(0f) }
  val animatedY by animateFloatAsState(
    targetValue = dragOffsetY,
    animationSpec = auraSpring(AuraThemeTokens.motion),
    label = "recentCardDragY",
  )

  val relativeTime = remember(app.lastLaunchedAt) {
    val diffSec = ((System.currentTimeMillis() - app.lastLaunchedAt) / 1000L).coerceAtLeast(0L)
    when {
      diffSec < 60L -> "Just now"
      diffSec < 3_600L -> "${diffSec / 60L}m ago"
      diffSec < 86_400L -> "${diffSec / 3_600L}h ago"
      else -> "${diffSec / 86_400L}d ago"
    }
  }

  Column(
    modifier = Modifier
      .width(248.dp)
      .height(340.dp)
      .graphicsLayer {
        translationY = animatedY
        alpha = (1f + (animatedY / (dismissThresholdPx * 2.2f))).coerceIn(0.25f, 1f)
        val sc = (1f + (animatedY / (dismissThresholdPx * 8f))).coerceIn(0.86f, 1f)
        scaleX = sc
        scaleY = sc
      }
      .pointerInput(app.packageName) {
        detectVerticalDragGestures(
          onVerticalDrag = { change, amount ->
            if (amount < 0f || dragOffsetY < 0f) {
              change.consume()
              dragOffsetY = (dragOffsetY + amount).coerceAtMost(0f)
            }
          },
          onDragEnd = {
            if (dragOffsetY < -dismissThresholdPx) {
              onClose()
            }
            dragOffsetY = 0f
          },
          onDragCancel = { dragOffsetY = 0f },
        )
      }
      .clip(RoundedCornerShape(30.dp))
      .background(
        Brush.verticalGradient(
          listOf(
            auraColors.glassSurfaceElevated,
            folderColor.copy(alpha = 0.16f),
          )
        )
      )
      .border(1.dp, folderColor.copy(alpha = 0.50f), RoundedCornerShape(30.dp))
      .clickable(onClick = onLaunch)
      .padding(18.dp)
      .testTag("recent_card_${app.packageName}"),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    // Card Top Bar
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Box(
        modifier = Modifier
          .clip(CircleShape)
          .background(folderColor.copy(alpha = 0.22f))
          .padding(horizontal = 10.dp, vertical = 4.dp),
      ) {
        Text(
          text = folder?.name ?: "App",
          style = MaterialTheme.typography.labelSmall,
          color = folderColor,
          maxLines = 1,
        )
      }
      Row {
        IconButton(onClick = onOpenInfo) {
          Icon(
            Icons.Rounded.Info,
            contentDescription = "App info / Force stop",
            tint = Color.White.copy(alpha = 0.72f),
            modifier = Modifier.size(18.dp),
          )
        }
        IconButton(
          onClick = onClose,
          modifier = Modifier.testTag("recent_close_${app.packageName}"),
        ) {
          Icon(
            Icons.Rounded.Close,
            contentDescription = "Close ${app.label}",
            tint = Color.White,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }

    // Center App Hero Preview
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      AppIconView(
        packageName = app.packageName,
        label = app.label,
        loadIcon = loadIcon,
        size = 86.dp,
        cornerRadius = 24.dp,
      )
      Text(
        text = app.label,
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
      Text(
        text = app.packageName,
        style = MaterialTheme.typography.labelSmall,
        color = Color.White.copy(alpha = 0.45f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    // Bottom Metadata Row
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = relativeTime,
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 11.sp,
        color = Color.White.copy(alpha = 0.7f),
      )
      Text(
        text = "${app.launchCount}x opened",
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 11.sp,
        color = folderColor,
      )
    }
  }
}
