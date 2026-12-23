package com.example.data.system

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.data.local.AppCategoryEntity
import com.example.data.local.AppPlacementEntity
import com.example.data.local.AppUsageEntity
import com.example.data.local.AuraDao
import com.example.data.local.AuraDatabase
import com.example.data.model.AppFolder
import com.example.data.model.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

data class RawInstalledApp(
  val packageName: String,
  val activityName: String,
  val label: String,
  val systemCategory: Int,
  val isSystemApp: Boolean,
)

class InstalledAppsRepository(
  private val context: Context,
  private val dao: AuraDao,
) {
  private val pm: PackageManager = context.packageManager
  private val iconCache = LruCache<String, ImageBitmap>(80)

  private val _rawApps = MutableStateFlow<List<RawInstalledApp>>(emptyList())
  val rawApps: StateFlow<List<RawInstalledApp>> = _rawApps.asStateFlow()

  val folders: Flow<List<AppFolder>> = dao.observeCategories().map { list ->
    list.map {
      AppFolder(
        id = it.id,
        name = it.name,
        iconKey = it.iconKey,
        colorKey = it.colorKey,
        sortOrder = it.sortOrder,
        isPinnedToHome = it.isPinnedToHome,
        isDefault = it.isDefault,
      )
    }
  }

  val placements: Flow<List<AppPlacementEntity>> = dao.observePlacements()
  val usage: Flow<List<AppUsageEntity>> = dao.observeUsage()

  suspend fun ensureSeededAndRefresh() = withContext(Dispatchers.IO) {
    if (dao.countCategories() == 0) {
      dao.insertCategoriesIgnore(AuraDatabase.defaultCategories)
    }
    val discovered = queryLaunchableApps()
    _rawApps.value = discovered

    // Seed initial automatic folder placements for any newly seen app without overwriting user edits.
    val dockCandidates = pickInitialDockPackages(discovered)
    val initialPlacements = discovered.map { app ->
      AppPlacementEntity(
        packageName = app.packageName,
        categoryId = suggestCategoryId(app),
        isFavorite = app.packageName in dockCandidates,
        isPinnedDock = app.packageName in dockCandidates,
        isHidden = false,
      )
    }
    dao.insertPlacementsIgnore(initialPlacements)
  }

  suspend fun refreshInstalledAppsOnly() = withContext(Dispatchers.IO) {
    val discovered = queryLaunchableApps()
    _rawApps.value = discovered
  }

  private fun queryLaunchableApps(): List<RawInstalledApp> {
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
    } else {
      @Suppress("DEPRECATION")
      pm.queryIntentActivities(intent, 0)
    }

    val selfPackage = context.packageName
    return resolveInfos
      .asSequence()
      .mapNotNull { info ->
        val activityInfo = info.activityInfo ?: return@mapNotNull null
        val pkg = activityInfo.packageName ?: return@mapNotNull null
        if (pkg == selfPackage) return@mapNotNull null
        val appInfo = activityInfo.applicationInfo
        val label = info.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrBlank() } ?: pkg
        val sysCategory = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          appInfo?.category ?: ApplicationInfo.CATEGORY_UNDEFINED
        } else {
          -1
        }
        val isSystem = appInfo != null && (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
        RawInstalledApp(
          packageName = pkg,
          activityName = activityInfo.name ?: "",
          label = label,
          systemCategory = sysCategory,
          isSystemApp = isSystem,
        )
      }
      .distinctBy { it.packageName }
      .sortedBy { it.label.lowercase() }
      .toList()
  }

  private fun pickInitialDockPackages(apps: List<RawInstalledApp>): Set<String> {
    val preferredKeywords = listOf("dialer", "phone", "message", "mms", "camera", "chrome", "browser")
    val selected = linkedSetOf<String>()
    for (kw in preferredKeywords) {
      if (selected.size >= 4) break
      apps.firstOrNull { app ->
        app.packageName.lowercase().contains(kw) || app.label.lowercase().contains(kw)
      }?.let { selected.add(it.packageName) }
    }
    if (selected.size < 4) {
      apps.take(4 - selected.size).forEach { selected.add(it.packageName) }
    }
    return selected
  }

  private fun suggestCategoryId(app: RawInstalledApp): String {
    val pkg = app.packageName.lowercase()
    val label = app.label.lowercase()

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      when (app.systemCategory) {
        ApplicationInfo.CATEGORY_GAME -> return "cat_games"
        ApplicationInfo.CATEGORY_SOCIAL -> return "cat_social"
        ApplicationInfo.CATEGORY_AUDIO,
        ApplicationInfo.CATEGORY_VIDEO,
        ApplicationInfo.CATEGORY_IMAGE,
        -> return "cat_media"
        ApplicationInfo.CATEGORY_PRODUCTIVITY -> return "cat_work"
      }
    }

    return when {
      listOf("phone", "dialer", "contacts", "message", "mms", "settings", "clock", "alarm", "camera", "chrome", "browser")
        .any { pkg.contains(it) || label.contains(it) } -> "cat_essentials"
      listOf("chat", "social", "whatsapp", "telegram", "instagram", "discord", "reddit", "twitter", "facebook", "snap", "slack", "signal")
        .any { pkg.contains(it) || label.contains(it) } -> "cat_social"
      listOf("music", "spotify", "youtube", "video", "gallery", "photo", "netflix", "podcast", "player", "media", "vlc", "tiktok")
        .any { pkg.contains(it) || label.contains(it) } -> "cat_media"
      listOf("mail", "gmail", "calendar", "docs", "sheets", "drive", "notion", "notes", "office", "outlook", "keep", "tasks", "pdf")
        .any { pkg.contains(it) || label.contains(it) } -> "cat_work"
      listOf("game", "playgames", "steam", "chess", "puzzle")
        .any { pkg.contains(it) || label.contains(it) } -> "cat_games"
      else -> "cat_tools"
    }
  }

  suspend fun loadAppIcon(packageName: String): ImageBitmap? = withContext(Dispatchers.IO) {
    iconCache.get(packageName)?.let { return@withContext it }
    val drawable = runCatching { pm.getApplicationIcon(packageName) }.getOrNull()
      ?: return@withContext null
    val bitmap = drawableToBitmap(drawable, sizePx = 216)
    val imageBitmap = bitmap.asImageBitmap()
    iconCache.put(packageName, imageBitmap)
    imageBitmap
  }

  private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
    if (drawable is BitmapDrawable && drawable.bitmap != null) {
      return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
    }
    val width = if (drawable.intrinsicWidth > 0) sizePx else sizePx
    val height = if (drawable.intrinsicHeight > 0) sizePx else sizePx
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap
  }

  suspend fun launchApp(app: InstalledApp): Boolean {
    val launchIntent = pm.getLaunchIntentForPackage(app.packageName) ?: return false
    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
    val launched = runCatching {
      context.startActivity(launchIntent)
      true
    }.getOrDefault(false)
    if (launched) {
      withContext(Dispatchers.IO) {
        val current = dao.getUsage(app.packageName)
        dao.upsertUsage(
          AppUsageEntity(
            packageName = app.packageName,
            launchCount = (current?.launchCount ?: 0) + 1,
            lastLaunchedAt = System.currentTimeMillis(),
          )
        )
      }
    }
    return launched
  }

  fun openAppInfo(packageName: String) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
      data = Uri.fromParts("package", packageName, null)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
  }

  suspend fun assignAppToFolder(packageName: String, folderId: String?) = withContext(Dispatchers.IO) {
    val existing = dao.getPlacement(packageName)
    dao.upsertPlacement(
      (existing ?: AppPlacementEntity(packageName = packageName, categoryId = folderId))
        .copy(categoryId = folderId)
    )
  }

  suspend fun setFolderApps(folderId: String, selectedPackages: Set<String>) = withContext(Dispatchers.IO) {
    dao.clearCategoryFromPlacements(folderId)
    if (selectedPackages.isNotEmpty()) {
      val missing = selectedPackages.map { pkg ->
        AppPlacementEntity(packageName = pkg, categoryId = folderId)
      }
      dao.insertPlacementsIgnore(missing)
      dao.assignCategoryToPackages(folderId, selectedPackages.toList())
    }
  }

  suspend fun toggleFavorite(packageName: String) = withContext(Dispatchers.IO) {
    val existing = dao.getPlacement(packageName)
    val updated = existing?.copy(isFavorite = !existing.isFavorite)
      ?: AppPlacementEntity(packageName = packageName, categoryId = null, isFavorite = true)
    dao.upsertPlacement(updated)
  }

  suspend fun togglePinnedDock(packageName: String) = withContext(Dispatchers.IO) {
    val existing = dao.getPlacement(packageName)
    val updated = existing?.copy(isPinnedDock = !existing.isPinnedDock)
      ?: AppPlacementEntity(packageName = packageName, categoryId = null, isPinnedDock = true)
    dao.upsertPlacement(updated)
  }

  suspend fun toggleHidden(packageName: String) = withContext(Dispatchers.IO) {
    val existing = dao.getPlacement(packageName)
    val updated = existing?.copy(isHidden = !existing.isHidden)
      ?: AppPlacementEntity(packageName = packageName, categoryId = null, isHidden = true)
    dao.upsertPlacement(updated)
  }

  suspend fun saveFolder(
    id: String?,
    name: String,
    iconKey: String,
    colorKey: String,
    isPinnedToHome: Boolean,
    sortOrder: Int,
  ): String = withContext(Dispatchers.IO) {
    val folderId = id ?: "cat_${UUID.randomUUID().toString().take(8)}"
    dao.upsertCategory(
      AppCategoryEntity(
        id = folderId,
        name = name.trim().ifEmpty { "Folder" },
        iconKey = iconKey,
        colorKey = colorKey,
        sortOrder = sortOrder,
        isPinnedToHome = isPinnedToHome,
        isDefault = false,
      )
    )
    folderId
  }

  suspend fun deleteFolder(folderId: String) = withContext(Dispatchers.IO) {
    dao.clearCategoryFromPlacements(folderId)
    dao.deleteCategoryById(folderId)
  }

  suspend fun toggleFolderPinnedToHome(folder: AppFolder) = withContext(Dispatchers.IO) {
    dao.updateCategory(
      AppCategoryEntity(
        id = folder.id,
        name = folder.name,
        iconKey = folder.iconKey,
        colorKey = folder.colorKey,
        sortOrder = folder.sortOrder,
        isPinnedToHome = !folder.isPinnedToHome,
        isDefault = folder.isDefault,
      )
    )
  }

  suspend fun closeRecentApp(packageName: String) = withContext(Dispatchers.IO) {
    runCatching {
      val am = context.getSystemService(android.app.ActivityManager::class.java)
      am?.killBackgroundProcesses(packageName)
    }
    dao.deleteUsage(packageName)
  }

  suspend fun closeAllRecents(packageNames: List<String>): Int = withContext(Dispatchers.IO) {
    val am = context.getSystemService(android.app.ActivityManager::class.java)
    var count = 0
    for (pkg in packageNames) {
      if (pkg == context.packageName) continue
      runCatching {
        am?.killBackgroundProcesses(pkg)
        count++
      }
    }
    dao.clearAllUsage()
    count
  }
}
