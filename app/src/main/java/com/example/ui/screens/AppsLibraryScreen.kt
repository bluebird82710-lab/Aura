package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppFolder
import com.example.data.model.AppsViewMode
import com.example.data.model.InstalledApp
import com.example.ui.AuraUiState
import com.example.ui.FILTER_ALL
import com.example.ui.FILTER_HIDDEN
import com.example.ui.FILTER_PINNED
import com.example.ui.FILTER_UNSORTED
import com.example.ui.components.AppIconView
import com.example.ui.components.GlassCard
import com.example.ui.components.folderIconVector
import com.example.ui.theme.AuraThemeTokens
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.folderColorForKey

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppsLibraryScreen(
  state: AuraUiState,
  loadIcon: suspend (String) -> ImageBitmap?,
  searchFocusRequester: FocusRequester,
  onSearchChange: (String) -> Unit,
  onSelectFilter: (String) -> Unit,
  onToggleViewMode: () -> Unit,
  onCreateFolder: () -> Unit,
  onEditFolder: (AppFolder) -> Unit,
  onAddAppsToFolder: (AppFolder) -> Unit,
  onRefreshApps: () -> Unit,
  onLaunchApp: (InstalledApp) -> Unit,
  onLongPressApp: (InstalledApp) -> Unit,
  topPadding: PaddingValues,
  modifier: Modifier = Modifier,
) {
  val auraColors = AuraThemeTokens.colors
  val keyboard = LocalSoftwareKeyboardController.current
  val filteredApps = state.filteredApps
  val activeFolder = remember(state.selectedFolderFilter, state.folders) {
    state.folders.firstOrNull { it.id == state.selectedFolderFilter }
  }
  val folderMap = remember(state.folders) { state.folders.associateBy { it.id } }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 680.dp)
        .fillMaxSize()
        .padding(top = topPadding.calculateTopPadding() + 22.dp),
    ) {
      // Title & Quick Controls
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = activeFolder?.name ?: when (state.selectedFolderFilter) {
              FILTER_PINNED -> "Pinned"
              FILTER_UNSORTED -> "Unsorted"
              FILTER_HIDDEN -> "Hidden"
              else -> "All Apps"
            },
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${filteredApps.size} app${if (filteredApps.size == 1) "" else "s"} · hold to organize",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onRefreshApps,
            modifier = Modifier.testTag("apps_refresh_button"),
          ) {
            Icon(
              Icons.Rounded.Refresh,
              contentDescription = "Sync installed apps",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
          if (activeFolder != null) {
            IconButton(
              onClick = { onAddAppsToFolder(activeFolder) },
              modifier = Modifier.testTag("apps_add_to_folder"),
            ) {
              Icon(
                Icons.Rounded.Add,
                contentDescription = "Add apps to folder",
                tint = folderColorForKey(activeFolder.colorKey),
              )
            }
            IconButton(
              onClick = { onEditFolder(activeFolder) },
              modifier = Modifier.testTag("apps_edit_folder"),
            ) {
              Icon(
                Icons.Rounded.Edit,
                contentDescription = "Edit folder",
                tint = folderColorForKey(activeFolder.colorKey),
              )
            }
          }
          IconButton(
            onClick = onToggleViewMode,
            modifier = Modifier.testTag("apps_view_mode_toggle"),
          ) {
            Icon(
              imageVector = if (state.preferences.appsViewMode == AppsViewMode.GRID) {
                Icons.Rounded.ViewAgenda
              } else {
                Icons.Rounded.GridView
              },
              contentDescription = "Switch view mode",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
          if (activeFolder == null) {
            IconButton(
              onClick = onCreateFolder,
              modifier = Modifier.testTag("apps_new_folder"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Create new folder",
                tint = auraColors.accent,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Live Search Bar
      OutlinedTextField(
        value = state.searchQuery,
        onValueChange = onSearchChange,
        placeholder = { Text("Search installed apps…") },
        leadingIcon = {
          Icon(Icons.Rounded.Search, contentDescription = null, tint = auraColors.accent)
        },
        trailingIcon = {
          if (state.searchQuery.isNotEmpty()) {
            IconButton(
              onClick = { onSearchChange("") },
              modifier = Modifier.testTag("search_clear_button"),
            ) {
              Icon(Icons.Rounded.Close, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        shape = CircleShape,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
        keyboardActions = KeyboardActions(
          onGo = {
            filteredApps.firstOrNull()?.let {
              keyboard?.hide()
              onLaunchApp(it)
            }
          }
        ),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = auraColors.glassSurfaceElevated,
          unfocusedContainerColor = auraColors.glassSurface,
          focusedBorderColor = auraColors.accent,
          unfocusedBorderColor = auraColors.glassBorder,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp)
          .focusRequester(searchFocusRequester)
          .testTag("apps_search_input"),
      )

      Spacer(modifier = Modifier.height(12.dp))

      // Category / Folder Filter Chips
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterPill(
          label = "All",
          selected = state.selectedFolderFilter == FILTER_ALL,
          accent = auraColors.accent,
          onClick = { onSelectFilter(FILTER_ALL) },
        )
        FilterPill(
          label = "Pinned",
          selected = state.selectedFolderFilter == FILTER_PINNED,
          accent = auraColors.accentSecondary,
          onClick = { onSelectFilter(FILTER_PINNED) },
        )
        state.folders.forEach { folder ->
          FilterPill(
            label = folder.name,
            selected = state.selectedFolderFilter == folder.id,
            accent = folderColorForKey(folder.colorKey),
            iconKey = folder.iconKey,
            onClick = { onSelectFilter(folder.id) },
          )
        }
        FilterPill(
          label = "Unsorted",
          selected = state.selectedFolderFilter == FILTER_UNSORTED,
          accent = MaterialTheme.colorScheme.onSurfaceVariant,
          onClick = { onSelectFilter(FILTER_UNSORTED) },
        )
        val hiddenCount = state.apps.count { it.isHidden }
        if (hiddenCount > 0 || state.selectedFolderFilter == FILTER_HIDDEN) {
          FilterPill(
            label = "Hidden ($hiddenCount)",
            selected = state.selectedFolderFilter == FILTER_HIDDEN,
            accent = auraColors.thermalWarm,
            onClick = { onSelectFilter(FILTER_HIDDEN) },
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Apps Content
      if (!state.isAppsLoaded) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = auraColors.accent)
        }
      } else if (filteredApps.isEmpty()) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 56.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            Icons.Rounded.Apps,
            contentDescription = null,
            tint = auraColors.textMuted,
            modifier = Modifier.size(48.dp),
          )
          Text(
            text = if (state.searchQuery.isNotBlank()) "No matching apps" else "This folder is empty",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = if (state.searchQuery.isNotBlank()) {
              "Try a different name or switch to All apps."
            } else {
              "Long-press any app in All to organize it here."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      } else {
        AnimatedContent(
          targetState = state.preferences.appsViewMode,
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "appsViewMode",
          modifier = Modifier.weight(1f),
        ) { mode ->
          when (mode) {
            AppsViewMode.GRID -> {
              LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 82.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                  start = 16.dp,
                  end = 16.dp,
                  top = 4.dp,
                  bottom = 110.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                items(filteredApps, key = { it.packageName }) { app ->
                  Column(
                    modifier = Modifier
                      .clip(RoundedCornerShape(18.dp))
                      .combinedClickable(
                        onClick = { onLaunchApp(app) },
                        onLongClick = { onLongPressApp(app) },
                      )
                      .padding(vertical = 8.dp, horizontal = 4.dp)
                      .testTag("grid_app_${app.packageName}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                  ) {
                    AppIconView(
                      packageName = app.packageName,
                      label = app.label,
                      loadIcon = loadIcon,
                      size = 54.dp,
                      cornerRadius = 17.dp,
                    )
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

            AppsViewMode.LIST -> {
              LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                  start = 18.dp,
                  end = 18.dp,
                  top = 4.dp,
                  bottom = 110.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                items(filteredApps, key = { it.packageName }) { app ->
                  val folder = app.categoryId?.let { folderMap[it] }
                  GlassCard(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(18.dp))
                      .combinedClickable(
                        onClick = { onLaunchApp(app) },
                        onLongClick = { onLongPressApp(app) },
                      ),
                    shape = RoundedCornerShape(18.dp),
                  ) {
                    Row(
                      modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                      AppIconView(app.packageName, app.label, loadIcon, size = 44.dp, cornerRadius = 13.dp)
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = app.label,
                          style = MaterialTheme.typography.titleMedium,
                          color = MaterialTheme.colorScheme.onSurface,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                          text = folder?.name ?: "Unsorted",
                          style = MaterialTheme.typography.labelSmall,
                          color = folder?.let { folderColorForKey(it.colorKey) }
                            ?: MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                      IconButton(
                        onClick = { onLongPressApp(app) },
                        modifier = Modifier.testTag("list_app_more_${app.packageName}"),
                      ) {
                        Icon(
                          Icons.Rounded.MoreVert,
                          contentDescription = "Organize ${app.label}",
                          tint = MaterialTheme.colorScheme.onSurfaceVariant,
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
  }
}

@Composable
private fun FilterPill(
  label: String,
  selected: Boolean,
  accent: Color,
  onClick: () -> Unit,
  iconKey: String? = null,
) {
  Row(
    modifier = Modifier
      .heightIn(min = 48.dp)
      .clip(CircleShape)
      .background(
        if (selected) accent.copy(alpha = 0.22f) else AuraThemeTokens.colors.glassSurface
      )
      .border(
        width = 1.dp,
        color = if (selected) accent else AuraThemeTokens.colors.glassBorder.copy(alpha = 0.55f),
        shape = CircleShape,
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 9.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    if (iconKey != null) {
      Icon(
        imageVector = folderIconVector(iconKey),
        contentDescription = null,
        tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(15.dp),
      )
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
    )
  }
}
