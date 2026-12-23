package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppFolder
import com.example.data.model.AuraPreferences
import com.example.data.model.FolderIconOption
import com.example.data.model.InstalledApp
import com.example.data.model.TempUnit
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.AuraColors
import com.example.ui.theme.AuraThemeTokens
import com.example.ui.theme.MotionProfile
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.auraSpring
import com.example.ui.theme.folderColorForKey

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderExpandOverlay(
  folder: AppFolder?,
  apps: List<InstalledApp>,
  loadIcon: suspend (String) -> ImageBitmap?,
  onDismiss: () -> Unit,
  onLaunchApp: (InstalledApp) -> Unit,
  onLongPressApp: (InstalledApp) -> Unit,
  onEditFolder: (AppFolder) -> Unit,
  onAddApps: (AppFolder) -> Unit,
  onOpenLibrary: (AppFolder) -> Unit,
) {
  BackHandler(enabled = folder != null) { onDismiss() }

  AnimatedVisibility(
    visible = folder != null,
    enter = fadeIn(auraSpring(AuraThemeTokens.motion)),
    exit = fadeOut(auraSpring(AuraThemeTokens.motion)),
  ) {
    val activeFolder = folder ?: return@AnimatedVisibility
    val color = folderColorForKey(activeFolder.colorKey)
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(AuraThemeTokens.colors.scrim)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss,
        ),
      contentAlignment = Alignment.Center,
    ) {
      AnimatedVisibility(
        visible = true,
        enter = scaleIn(initialScale = 0.86f, animationSpec = auraSpring(AuraThemeTokens.motion)) + fadeIn(),
        exit = scaleOut(targetScale = 0.88f, animationSpec = auraSpring(AuraThemeTokens.motion)) + fadeOut(),
      ) {
        GlassCard(
          modifier = Modifier
            .padding(horizontal = 20.dp)
            .widthIn(max = 440.dp)
            .fillMaxWidth()
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            ),
          shape = RoundedCornerShape(30.dp),
          elevated = true,
          accentBorder = color.copy(alpha = 0.6f),
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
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
                    .background(color.copy(alpha = 0.2f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = folderIconVector(activeFolder.iconKey),
                    contentDescription = activeFolder.name,
                    tint = color,
                    modifier = Modifier.size(22.dp),
                  )
                }
                Column {
                  Text(
                    text = activeFolder.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "${apps.size} app${if (apps.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              Row {
                IconButton(
                  onClick = { onAddApps(activeFolder) },
                  modifier = Modifier.testTag("folder_overlay_add_apps"),
                ) {
                  Icon(Icons.Rounded.Add, contentDescription = "Add apps to folder", tint = color)
                }
                IconButton(
                  onClick = { onEditFolder(activeFolder) },
                  modifier = Modifier.testTag("folder_overlay_edit"),
                ) {
                  Icon(Icons.Rounded.Edit, contentDescription = "Edit folder", tint = color)
                }
                IconButton(
                  onClick = onDismiss,
                  modifier = Modifier.testTag("folder_overlay_close"),
                ) {
                  Icon(
                    Icons.Rounded.Close,
                    contentDescription = "Close folder",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (apps.isEmpty()) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = folderIconVector(activeFolder.iconKey, filled = false),
                  contentDescription = null,
                  tint = color.copy(alpha = 0.55f),
                  modifier = Modifier.size(44.dp),
                )
                Text(
                  text = "No apps in this folder yet",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "Long-press any app in Apps to move it here.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(onClick = {
                  onDismiss()
                  onOpenLibrary(activeFolder)
                }) {
                  Text("Browse Apps")
                }
              }
            } else {
              LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
              ) {
                items(apps, key = { it.packageName }) { app ->
                  Column(
                    modifier = Modifier
                      .clip(RoundedCornerShape(16.dp))
                      .combinedClickable(
                        onClick = {
                          onDismiss()
                          onLaunchApp(app)
                        },
                        onLongClick = { onLongPressApp(app) },
                      )
                      .padding(vertical = 6.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    AppIconView(app.packageName, app.label, loadIcon, size = 50.dp, cornerRadius = 15.dp)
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
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppActionsSheet(
  app: InstalledApp,
  folders: List<AppFolder>,
  loadIcon: suspend (String) -> ImageBitmap?,
  onDismiss: () -> Unit,
  onLaunch: () -> Unit,
  onAssignFolder: (String?) -> Unit,
  onCreateFolderForApp: () -> Unit,
  onToggleFavorite: () -> Unit,
  onToggleDock: () -> Unit,
  onToggleHidden: () -> Unit,
  onOpenAppInfo: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onSurface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        AppIconView(app.packageName, app.label, loadIcon, size = 56.dp, cornerRadius = 17.dp)
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = app.label,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = app.packageName,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Button(
          onClick = {
            onDismiss()
            onLaunch()
          },
          modifier = Modifier.testTag("app_sheet_open"),
        ) {
          Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Open")
        }
      }

      // Move to Folder section
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "FOLDER / CATEGORY",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          letterSpacing = 1.2.sp,
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FolderChip(
            label = "None",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            selected = app.categoryId == null,
            onClick = { onAssignFolder(null) },
          )
          folders.forEach { folder ->
            FolderChip(
              label = folder.name,
              color = folderColorForKey(folder.colorKey),
              icon = folderIconVector(folder.iconKey),
              selected = app.categoryId == folder.id,
              onClick = { onAssignFolder(folder.id) },
            )
          }
          FolderChip(
            label = "New",
            color = AuraThemeTokens.colors.accent,
            icon = Icons.Rounded.Add,
            selected = false,
            onClick = onCreateFolderForApp,
          )
        }
      }

      // Action rows
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SheetActionRow(
          icon = if (app.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
          title = if (app.isFavorite) "Remove from Favorites" else "Add to Favorites",
          tint = AuraColors.ThermalHot,
          onClick = onToggleFavorite,
        )
        SheetActionRow(
          icon = Icons.Rounded.PushPin,
          title = if (app.isPinnedDock) "Unpin from Home Dock" else "Pin to Home Dock",
          tint = AuraThemeTokens.colors.accent,
          onClick = onToggleDock,
        )
        SheetActionRow(
          icon = if (app.isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
          title = if (app.isHidden) "Show in App Library" else "Hide from App Library",
          tint = AuraThemeTokens.colors.accentSecondary,
          onClick = onToggleHidden,
        )
        SheetActionRow(
          icon = Icons.Rounded.Info,
          title = "System App Info",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          onClick = {
            onDismiss()
            onOpenAppInfo()
          },
        )
      }
    }
  }
}

@Composable
private fun FolderChip(
  label: String,
  color: Color,
  selected: Boolean,
  onClick: () -> Unit,
  icon: ImageVector? = null,
) {
  Row(
    modifier = Modifier
      .heightIn(min = 48.dp)
      .clip(CircleShape)
      .background(
        if (selected) color.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceVariant
      )
      .border(
        width = 1.dp,
        color = if (selected) color else AuraThemeTokens.colors.glassBorder.copy(alpha = 0.55f),
        shape = CircleShape,
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    if (selected) {
      Icon(Icons.Rounded.Check, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
    } else if (icon != null) {
      Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      color = if (selected) color else MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun SheetActionRow(
  icon: ImageVector,
  title: String,
  tint: Color,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 52.dp)
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Box(
      modifier = Modifier
        .size(36.dp)
        .clip(RoundedCornerShape(11.dp))
        .background(tint.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
    }
    Text(
      text = title,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
fun FolderEditorDialog(
  initialFolder: AppFolder?,
  onDismiss: () -> Unit,
  onSave: (id: String?, name: String, iconKey: String, colorKey: String, pinToHome: Boolean) -> Unit,
  onDelete: ((AppFolder) -> Unit)? = null,
) {
  var name by remember(initialFolder) { mutableStateOf(initialFolder?.name.orEmpty()) }
  var iconKey by remember(initialFolder) { mutableStateOf(initialFolder?.iconKey ?: "STAR") }
  var colorKey by remember(initialFolder) { mutableStateOf(initialFolder?.colorKey ?: "CYAN") }
  var pinned by remember(initialFolder) { mutableStateOf(initialFolder?.isPinnedToHome ?: true) }
  val selectedColor = folderColorForKey(colorKey)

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
      accentBorder = selectedColor.copy(alpha = 0.5f),
    ) {
      Column(
        modifier = Modifier
          .verticalScroll(rememberScrollState())
          .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = if (initialFolder == null) "New Folder" else "Edit Folder",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(selectedColor.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(folderIconVector(iconKey), contentDescription = null, tint = selectedColor)
          }
        }

        OutlinedTextField(
          value = name,
          onValueChange = { if (it.length <= 24) name = it },
          label = { Text("Folder name") },
          placeholder = { Text("e.g. Daily Focus, Finance") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("folder_name_input"),
          shape = RoundedCornerShape(16.dp),
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "ACCENT COLOR",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            AuraColors.FolderPalette.forEach { (key, swatch) ->
              val isSelected = key == colorKey
              Box(
                modifier = Modifier
                  .size(48.dp)
                  .clip(CircleShape)
                  .clickable { colorKey = key },
                contentAlignment = Alignment.Center,
              ) {
                Box(
                  modifier = Modifier
                    .size(if (isSelected) 36.dp else 30.dp)
                    .clip(CircleShape)
                    .background(swatch)
                    .border(
                      width = if (isSelected) 2.5.dp else 0.dp,
                      color = Color.White,
                      shape = CircleShape,
                    ),
                  contentAlignment = Alignment.Center,
                ) {
                  if (isSelected) {
                    Icon(
                      Icons.Rounded.Check,
                      contentDescription = key,
                      tint = Color.Black,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "ICON",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FolderIconOption.entries.forEach { option ->
              val active = option.key == iconKey
              Box(
                modifier = Modifier
                  .size(48.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(
                    if (active) selectedColor.copy(alpha = 0.22f)
                    else MaterialTheme.colorScheme.surfaceVariant
                  )
                  .border(
                    width = 1.dp,
                    color = if (active) selectedColor else Color.Transparent,
                    shape = RoundedCornerShape(14.dp),
                  )
                  .clickable { iconKey = option.key },
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = folderIconVector(option.key),
                  contentDescription = option.label,
                  tint = if (active) selectedColor else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Pin to Home",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Show this 2×2 folder on your Home screen",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(checked = pinned, onCheckedChange = { pinned = it })
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (initialFolder != null && onDelete != null) {
            TextButton(
              onClick = { onDelete(initialFolder) },
              colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
              modifier = Modifier.testTag("folder_delete_button"),
            ) {
              Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(4.dp))
              Text("Delete")
            }
          } else {
            Spacer(Modifier.width(4.dp))
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onDismiss) { Text("Cancel") }
            Button(
              onClick = { onSave(initialFolder?.id, name.trim().ifEmpty { "Folder" }, iconKey, colorKey, pinned) },
              modifier = Modifier.testTag("folder_save_button"),
            ) {
              Text(if (initialFolder == null) "Create" else "Save")
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuraCustomizerSheet(
  preferences: AuraPreferences,
  isDefaultHome: Boolean,
  onDismiss: () -> Unit,
  onThemeMode: (ThemeMode) -> Unit,
  onAccent: (AccentPalette) -> Unit,
  onMotion: (MotionProfile) -> Unit,
  onTempUnit: (TempUnit) -> Unit,
  onShowSeconds: (Boolean) -> Unit,
  onWallpaperIntensity: (Float) -> Unit,
  onSetDefaultHome: () -> Unit,
  onOpenUiModeSwitcher: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onSurface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      Text(
        text = "Aura Studio",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      // Theme Mode
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("THEME", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ThemeMode.entries.forEach { mode ->
            val selected = preferences.themeMode == mode
            Box(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                  if (selected) AuraThemeTokens.colors.accent.copy(alpha = 0.22f)
                  else MaterialTheme.colorScheme.surfaceVariant
                )
                .border(
                  1.dp,
                  if (selected) AuraThemeTokens.colors.accent else AuraThemeTokens.colors.glassBorder.copy(alpha = 0.5f),
                  RoundedCornerShape(14.dp),
                )
                .clickable { onThemeMode(mode) }
                .testTag("theme_mode_${mode.name.lowercase()}"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = mode.label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) AuraThemeTokens.colors.accent else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      // Accent Swatches
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("ACCENT", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          AccentPalette.entries.forEach { palette ->
            val selected = preferences.accentPalette == palette
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .clickable { onAccent(palette) }
                .padding(6.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(palette.primary)
                  .border(if (selected) 2.5.dp else 0.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                if (selected) {
                  Icon(Icons.Rounded.Check, contentDescription = palette.label, tint = Color.Black, modifier = Modifier.size(18.dp))
                }
              }
              Spacer(Modifier.height(4.dp))
              Text(
                text = palette.label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // Motion Feel
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("MOTION FEEL", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          MotionProfile.entries.forEach { profile ->
            val selected = preferences.motionProfile == profile
            Box(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                  if (selected) AuraThemeTokens.colors.accentSecondary.copy(alpha = 0.22f)
                  else MaterialTheme.colorScheme.surfaceVariant
                )
                .border(
                  1.dp,
                  if (selected) AuraThemeTokens.colors.accentSecondary else AuraThemeTokens.colors.glassBorder.copy(alpha = 0.5f),
                  RoundedCornerShape(14.dp),
                )
                .clickable { onMotion(profile) },
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = profile.label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) AuraThemeTokens.colors.accentSecondary else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      // Wallpaper glow slider
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("WALLPAPER GLOW", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(
            text = "${(preferences.wallpaperIntensity * 100).toInt()}%",
            style = MaterialTheme.typography.labelMedium,
            color = AuraThemeTokens.colors.accent,
          )
        }
        Slider(
          value = preferences.wallpaperIntensity,
          onValueChange = onWallpaperIntensity,
          colors = SliderDefaults.colors(
            thumbColor = AuraThemeTokens.colors.accent,
            activeTrackColor = AuraThemeTokens.colors.accent,
          ),
        )
      }

      // Toggles
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("Temperature Unit", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          TempUnit.entries.forEach { unit ->
            val selected = preferences.tempUnit == unit
            Box(
              modifier = Modifier
                .size(width = 52.dp, height = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                  if (selected) AuraThemeTokens.colors.accent.copy(alpha = 0.22f)
                  else MaterialTheme.colorScheme.surfaceVariant
                )
                .clickable { onTempUnit(unit) },
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = unit.symbol,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) AuraThemeTokens.colors.accent else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("Show Clock Seconds", style = MaterialTheme.typography.titleMedium)
        Switch(checked = preferences.showSeconds, onCheckedChange = onShowSeconds)
      }

      // Default Launcher / UI Mode Switcher
      GlassCard(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .clickable {
            onDismiss()
            onOpenUiModeSwitcher()
          },
        shape = RoundedCornerShape(20.dp),
        accentBorder = (if (isDefaultHome) AuraThemeTokens.colors.thermalNominal else AuraThemeTokens.colors.accent).copy(alpha = 0.45f),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(
            Icons.Rounded.Home,
            contentDescription = null,
            tint = if (isDefaultHome) AuraThemeTokens.colors.thermalNominal else AuraThemeTokens.colors.accent,
            modifier = Modifier.size(22.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (isDefaultHome) "Aura Home is Active" else "Using Original System UI",
              style = MaterialTheme.typography.titleSmall,
            )
            Text(
              text = if (isDefaultHome) {
                "Tap to switch back or adjust UI mode"
              } else {
                "Tap to set Aura as your default Home UI"
              },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Icon(
            Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
