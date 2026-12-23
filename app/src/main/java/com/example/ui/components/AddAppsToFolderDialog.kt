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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppFolder
import com.example.data.model.InstalledApp
import com.example.ui.theme.AuraThemeTokens
import com.example.ui.theme.folderColorForKey

@Composable
fun AddAppsToFolderDialog(
  folder: AppFolder,
  allApps: List<InstalledApp>,
  loadIcon: suspend (String) -> ImageBitmap?,
  onDismiss: () -> Unit,
  onSaveSelection: (Set<String>) -> Unit,
) {
  val accent = folderColorForKey(folder.colorKey)
  var query by remember { mutableStateOf("") }
  var selected by remember(folder, allApps) {
    mutableStateOf(allApps.filter { it.categoryId == folder.id }.map { it.packageName }.toSet())
  }
  val filtered = remember(query, allApps) {
    val q = query.trim().lowercase()
    if (q.isEmpty()) allApps else allApps.filter {
      it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    GlassCard(
      modifier = Modifier
        .padding(18.dp)
        .widthIn(max = 460.dp)
        .fillMaxWidth(),
      shape = RoundedCornerShape(28.dp),
      elevated = true,
      accentBorder = accent.copy(alpha = 0.55f),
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
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Add Apps to ${folder.name}",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${selected.size} of ${allApps.size} selected",
              style = MaterialTheme.typography.bodySmall,
              color = accent,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "Close")
          }
        }

        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          placeholder = { Text("Search all installed apps…") },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = accent) },
          trailingIcon = {
            if (query.isNotEmpty()) {
              IconButton(onClick = { query = "" }) {
                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
              }
            }
          },
          singleLine = true,
          shape = CircleShape,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accent,
            unfocusedBorderColor = AuraThemeTokens.colors.glassBorder,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("add_apps_search_input"),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          TextButton(onClick = { selected = selected + filtered.map { it.packageName } }) {
            Text("Select All (${filtered.size})", color = accent)
          }
          TextButton(onClick = { selected = emptySet() }) {
            Text("Clear", color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }

        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 360.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          items(filtered, key = { it.packageName }) { app ->
            val checked = app.packageName in selected
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                  if (checked) accent.copy(alpha = 0.14f)
                  else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f)
                )
                .border(
                  1.dp,
                  if (checked) accent.copy(alpha = 0.5f) else Color.Transparent,
                  RoundedCornerShape(16.dp),
                )
                .clickable {
                  selected = if (checked) selected - app.packageName else selected + app.packageName
                }
                .padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              AppIconView(app.packageName, app.label, loadIcon, size = 38.dp, cornerRadius = 11.dp)
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = app.label,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = app.packageName,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Box(
                modifier = Modifier
                  .size(24.dp)
                  .clip(CircleShape)
                  .background(if (checked) accent else Color.Transparent)
                  .border(
                    width = 1.5.dp,
                    color = if (checked) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    shape = CircleShape,
                  ),
                contentAlignment = Alignment.Center,
              ) {
                if (checked) {
                  Icon(
                    Icons.Rounded.Check,
                    contentDescription = "Selected",
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
            }
          }
        }

        Spacer(Modifier.height(2.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(onClick = onDismiss) { Text("Cancel") }
          Spacer(Modifier.width(8.dp))
          Button(
            onClick = { onSaveSelection(selected) },
            modifier = Modifier.testTag("add_apps_save_button"),
          ) {
            Text("Save (${selected.size})")
          }
        }
      }
    }
  }
}
