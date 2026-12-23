package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppFolder
import com.example.data.model.InstalledApp
import com.example.ui.AuraUiState
import com.example.ui.components.AppIconView
import com.example.ui.components.DualThermalGaugeWidget
import com.example.ui.components.FluidClockHeroWidget
import com.example.ui.components.FolderPreviewCard
import com.example.ui.components.GlassCard
import com.example.ui.components.QuickControlsRibbon
import com.example.ui.components.VitalMetricsWidget
import com.example.ui.theme.AuraThemeTokens
import com.example.ui.theme.SpaceGroteskFontFamily

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
  state: AuraUiState,
  loadIcon: suspend (String) -> ImageBitmap?,
  onOpenCustomizer: () -> Unit,
  onOpenControlCenter: () -> Unit,
  onOpenUiSwitcher: () -> Unit,
  onOpenRecents: () -> Unit,
  onOpenSearch: () -> Unit,
  onOpenAlarms: () -> Unit,
  onToggleTempUnit: () -> Unit,
  onOpenControlsTab: () -> Unit,
  onOpenAllApps: () -> Unit,
  onOpenFolder: (AppFolder) -> Unit,
  onCreateFolder: () -> Unit,
  onLaunchApp: (InstalledApp) -> Unit,
  onLongPressApp: (InstalledApp) -> Unit,
  onToggleTorch: () -> Unit,
  onOpenInternet: () -> Unit,
  onCycleRinger: () -> Unit,
  onToggleRotate: () -> Unit,
  onOpenBatterySaver: () -> Unit,
  onOpenSystemSettings: () -> Unit,
  topPadding: PaddingValues,
  modifier: Modifier = Modifier,
) {
  val auraColors = AuraThemeTokens.colors
  val pinnedFolders = state.pinnedFolders.ifEmpty { state.folders.take(4) }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 620.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(
        top = topPadding.calculateTopPadding() + 22.dp,
        bottom = 176.dp,
        start = 18.dp,
        end = 18.dp,
      ),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Minimal Aura Header
      item(key = "home_header") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "AURA",
              fontFamily = SpaceGroteskFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 18.sp,
              letterSpacing = 3.sp,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "· ${state.visibleApps.size} apps",
              style = MaterialTheme.typography.labelMedium,
              color = auraColors.textMuted,
              modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onOpenAllApps)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            )
          }

          Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
            IconButton(
              onClick = onOpenUiSwitcher,
              modifier = Modifier.testTag("home_switch_ui_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = "Switch Phone UI",
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
            IconButton(
              onClick = onOpenControlCenter,
              modifier = Modifier.testTag("home_control_center_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = "Open Control Center",
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
            IconButton(
              onClick = onOpenSearch,
              modifier = Modifier.testTag("home_search_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search apps",
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
            IconButton(
              onClick = onOpenCustomizer,
              modifier = Modifier.testTag("home_customizer_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = "Customize Aura",
                tint = auraColors.accent,
              )
            }
          }
        }
      }

      // Hero Fluid Clock Widget
      item(key = "hero_clock") {
        FluidClockHeroWidget(
          battery = state.telemetry.battery,
          showSeconds = state.preferences.showSeconds,
          onClickClock = onOpenAlarms,
        )
      }

      // Dual Thermal Gauge Widget (Battery & CPU)
      item(key = "thermal_gauges") {
        DualThermalGaugeWidget(
          telemetry = state.telemetry,
          tempUnit = state.preferences.tempUnit,
          onToggleUnit = onToggleTempUnit,
          onClickOpenHub = onOpenControlsTab,
        )
      }

      // Quick Controls Ribbon
      item(key = "quick_controls") {
        QuickControlsRibbon(
          controls = state.controls,
          onToggleTorch = onToggleTorch,
          onOpenInternet = onOpenInternet,
          onCycleRinger = onCycleRinger,
          onToggleRotate = onToggleRotate,
          onOpenBatterySaver = onOpenBatterySaver,
          onOpenSettings = onOpenSystemSettings,
        )
      }

      // Pinned Folders Section Header
      item(key = "folders_header") {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "FOLDERS",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 1.6.sp,
          )
          Row(
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clip(CircleShape)
              .clickable(onClick = onCreateFolder)
              .padding(horizontal = 10.dp, vertical = 6.dp)
              .testTag("home_new_folder"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = auraColors.accent, modifier = Modifier.size(16.dp))
            Text(
              text = "New",
              style = MaterialTheme.typography.labelLarge,
              color = auraColors.accent,
            )
          }
        }
      }

      // 2-Column Interactive Folder Cards
      val folderRows = pinnedFolders.chunked(2)
      items(folderRows.size, key = { idx -> "folder_row_$idx" }) { rowIdx ->
        val row = folderRows[rowIdx]
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          row.forEach { folder ->
            FolderPreviewCard(
              folder = folder,
              apps = state.appsInFolder(folder.id),
              loadIcon = loadIcon,
              onClick = { onOpenFolder(folder) },
              modifier = Modifier.weight(1f),
            )
          }
          if (row.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
          }
        }
      }

      // Recent launches strip (only shown when user has actually launched apps from Aura)
      if (state.recentApps.isNotEmpty()) {
        item(key = "recent_apps") {
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
          ) {
            Column(
              modifier = Modifier.padding(vertical = 14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "RECENT",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  letterSpacing = 1.6.sp,
                )
                Text(
                  text = "Manage / Close All",
                  style = MaterialTheme.typography.labelMedium,
                  color = auraColors.accent,
                  modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onOpenRecents)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("home_open_recents"),
                )
              }
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState())
                  .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                state.recentApps.forEach { app ->
                  Column(
                    modifier = Modifier
                      .width(64.dp)
                      .clip(RoundedCornerShape(16.dp))
                      .combinedClickable(
                        onClick = { onLaunchApp(app) },
                        onLongClick = { onLongPressApp(app) },
                      )
                      .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    AppIconView(app.packageName, app.label, loadIcon, size = 48.dp, cornerRadius = 15.dp)
                    Text(
                      text = app.label,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      textAlign = TextAlign.Center,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // RAM & Storage Vital Widget
      item(key = "vitals") {
        VitalMetricsWidget(
          telemetry = state.telemetry,
          onClick = onOpenControlsTab,
        )
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FloatingHomeDock(
  dockApps: List<InstalledApp>,
  loadIcon: suspend (String) -> ImageBitmap?,
  onLaunchApp: (InstalledApp) -> Unit,
  onLongPressApp: (InstalledApp) -> Unit,
  onOpenAllApps: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val auraColors = AuraThemeTokens.colors
  Box(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 24.dp),
    contentAlignment = Alignment.Center,
  ) {
    GlassCard(
      modifier = Modifier
        .widthIn(max = 396.dp)
        .fillMaxWidth(),
      shape = RoundedCornerShape(26.dp),
      elevated = true,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        dockApps.take(4).forEach { app ->
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(16.dp))
              .combinedClickable(
                onClick = { onLaunchApp(app) },
                onLongClick = { onLongPressApp(app) },
              )
              .padding(4.dp)
              .testTag("dock_app_${app.packageName}"),
            contentAlignment = Alignment.Center,
          ) {
            AppIconView(
              packageName = app.packageName,
              label = app.label,
              loadIcon = loadIcon,
              size = 48.dp,
              cornerRadius = 15.dp,
            )
          }
        }
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(auraColors.accent.copy(alpha = 0.20f))
            .clickable(onClick = onOpenAllApps)
            .testTag("dock_all_apps_button"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Apps,
            contentDescription = "All Apps",
            tint = auraColors.accent,
            modifier = Modifier.size(24.dp),
          )
        }
      }
    }
  }
}
