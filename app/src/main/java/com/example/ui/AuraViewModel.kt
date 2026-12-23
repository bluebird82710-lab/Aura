package com.example.ui

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AuraDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.model.AppFolder
import com.example.data.model.AppsViewMode
import com.example.data.model.AudioBoostConfig
import com.example.data.model.AudioBoostPreset
import com.example.data.model.AudioBoostStatus
import com.example.data.model.AuraPreferences
import com.example.data.model.InstalledApp
import com.example.data.model.LockScreenConfig
import com.example.data.model.RingerModeState
import com.example.data.model.SystemControlState
import com.example.data.model.SystemTelemetry
import com.example.data.model.TempUnit
import com.example.data.model.UiModeChoice
import com.example.data.system.AudioBoostController
import com.example.data.system.InstalledAppsRepository
import com.example.data.system.SystemSettingsController
import com.example.data.system.TelemetryMonitor
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.MotionProfile
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

const val FILTER_ALL = "__ALL__"
const val FILTER_PINNED = "__PINNED__"
const val FILTER_UNSORTED = "__UNSORTED__"
const val FILTER_HIDDEN = "__HIDDEN__"

@Immutable
data class AuraUiState(
  val preferences: AuraPreferences = AuraPreferences(),
  val apps: List<InstalledApp> = emptyList(),
  val folders: List<AppFolder> = emptyList(),
  val telemetry: SystemTelemetry = SystemTelemetry(),
  val controls: SystemControlState = SystemControlState(),
  val audioBoostStatus: AudioBoostStatus = AudioBoostStatus(),
  val selectedFolderFilter: String = FILTER_ALL,
  val searchQuery: String = "",
  val isAppsLoaded: Boolean = false,
) {
  val visibleApps: List<InstalledApp>
    get() = apps.filter { !it.isHidden }

  val dockApps: List<InstalledApp>
    get() = visibleApps.filter { it.isPinnedDock }.take(5).ifEmpty { visibleApps.take(4) }

  val recentApps: List<InstalledApp>
    get() = visibleApps
      .filter { it.lastLaunchedAt > 0L }
      .sortedByDescending { it.lastLaunchedAt }
      .take(16)

  val pinnedFolders: List<AppFolder>
    get() = folders.filter { it.isPinnedToHome }

  fun appsInFolder(folderId: String): List<InstalledApp> =
    visibleApps.filter { it.categoryId == folderId }

  val filteredApps: List<InstalledApp>
    get() {
      val query = searchQuery.trim().lowercase()
      val base = when (selectedFolderFilter) {
        FILTER_ALL -> visibleApps
        FILTER_PINNED -> visibleApps.filter { it.isFavorite || it.isPinnedDock }
        FILTER_UNSORTED -> visibleApps.filter { it.categoryId == null }
        FILTER_HIDDEN -> apps.filter { it.isHidden }
        else -> visibleApps.filter { it.categoryId == selectedFolderFilter }
      }
      return if (query.isEmpty()) base else base.filter {
        it.label.lowercase().contains(query) || it.packageName.lowercase().contains(query)
      }
    }
}

class AuraViewModel(application: Application) : AndroidViewModel(application) {
  private val database = AuraDatabase.getInstance(application)
  val appsRepo = InstalledAppsRepository(application, database.auraDao())
  private val prefsRepo = PreferencesRepository(application)
  private val telemetryMonitor = TelemetryMonitor(application)
  val settingsController = SystemSettingsController(application)
  private val audioBoostController = AudioBoostController()

  private val _selectedFilter = MutableStateFlow(FILTER_ALL)
  private val _searchQuery = MutableStateFlow("")
  private val _isAppsLoaded = MutableStateFlow(false)
  private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val toastEvents = _toastEvents.asSharedFlow()

  private var pollingJob: Job? = null
  private var packageReceiverRegistered = false

  private val packageReceiver = object : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
      viewModelScope.launch {
        appsRepo.refreshInstalledAppsOnly()
      }
    }
  }

  private val mergedAppsFlow = combine(
    appsRepo.rawApps,
    appsRepo.placements,
    appsRepo.usage,
  ) { rawApps, placements, usages ->
    val placementMap = placements.associateBy { it.packageName }
    val usageMap = usages.associateBy { it.packageName }
    rawApps.map { raw ->
      val p = placementMap[raw.packageName]
      val u = usageMap[raw.packageName]
      InstalledApp(
        packageName = raw.packageName,
        activityName = raw.activityName,
        label = raw.label,
        systemCategory = raw.systemCategory,
        isSystemApp = raw.isSystemApp,
        categoryId = p?.categoryId,
        isFavorite = p?.isFavorite == true,
        isPinnedDock = p?.isPinnedDock == true,
        isHidden = p?.isHidden == true,
        launchCount = u?.launchCount ?: 0,
        lastLaunchedAt = u?.lastLaunchedAt ?: 0L,
      )
    }
  }

  private val headerStateFlow = combine(
    _selectedFilter,
    _searchQuery,
    _isAppsLoaded,
  ) { filter, query, loaded -> Triple(filter, query, loaded) }

  private val coreDataFlow = combine(
    prefsRepo.preferences,
    mergedAppsFlow,
    appsRepo.folders,
  ) { prefs, apps, folders -> Triple(prefs, apps, folders) }

  private val systemStateFlow = combine(
    telemetryMonitor.telemetry,
    settingsController.state,
    audioBoostController.status,
  ) { telemetry, controls, boostStatus -> Triple(telemetry, controls, boostStatus) }

  val uiState: StateFlow<AuraUiState> = combine(
    coreDataFlow,
    systemStateFlow,
    headerStateFlow,
  ) { (prefs, apps, folders), (telemetry, controls, boostStatus), (filter, query, loaded) ->
    AuraUiState(
      preferences = prefs,
      apps = apps,
      folders = folders,
      telemetry = telemetry,
      controls = controls,
      audioBoostStatus = boostStatus,
      selectedFolderFilter = filter,
      searchQuery = query,
      isAppsLoaded = loaded,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = AuraUiState(),
  )

  init {
    viewModelScope.launch {
      appsRepo.ensureSeededAndRefresh()
      _isAppsLoaded.value = true
    }
    viewModelScope.launch {
      prefsRepo.preferences.collect { prefs ->
        audioBoostController.applyConfig(prefs.audioBoost)
      }
    }
    registerPackageListener()
    startTelemetryLoop()
  }

  private fun registerPackageListener() {
    if (packageReceiverRegistered) return
    val filter = IntentFilter().apply {
      addAction(Intent.ACTION_PACKAGE_ADDED)
      addAction(Intent.ACTION_PACKAGE_REMOVED)
      addAction(Intent.ACTION_PACKAGE_REPLACED)
      addDataScheme("package")
    }
    runCatching {
      getApplication<Application>().registerReceiver(packageReceiver, filter)
      packageReceiverRegistered = true
    }
  }

  fun onResume() {
    telemetryMonitor.startBatteryListening()
    settingsController.startCallbacks()
    viewModelScope.launch {
      telemetryMonitor.sampleHardwareTelemetry()
      appsRepo.refreshInstalledAppsOnly()
    }
    startTelemetryLoop()
  }

  fun onPause() {
    telemetryMonitor.stopBatteryListening()
    settingsController.stopCallbacks()
    pollingJob?.cancel()
    pollingJob = null
  }

  private fun startTelemetryLoop() {
    if (pollingJob?.isActive == true) return
    pollingJob = viewModelScope.launch {
      while (isActive) {
        telemetryMonitor.sampleHardwareTelemetry()
        settingsController.refreshState()
        delay(2_500L)
      }
    }
  }

  fun refreshTelemetryNow() {
    viewModelScope.launch {
      telemetryMonitor.sampleHardwareTelemetry()
      settingsController.refreshState()
    }
  }

  suspend fun loadIcon(packageName: String): ImageBitmap? = appsRepo.loadAppIcon(packageName)

  fun launchApp(app: InstalledApp) {
    viewModelScope.launch {
      val ok = appsRepo.launchApp(app)
      if (!ok) {
        _toastEvents.tryEmit("Unable to open ${app.label}")
      }
    }
  }

  fun openAppInfo(app: InstalledApp) = appsRepo.openAppInfo(app.packageName)

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun selectFolderFilter(filterId: String) {
    _selectedFilter.value = filterId
  }

  fun assignAppToFolder(app: InstalledApp, folderId: String?) {
    viewModelScope.launch {
      appsRepo.assignAppToFolder(app.packageName, folderId)
      val folderName = uiState.value.folders.firstOrNull { it.id == folderId }?.name ?: "Unsorted"
      _toastEvents.tryEmit("Moved ${app.label} to $folderName")
    }
  }

  fun setFolderApps(folder: AppFolder, selectedPackages: Set<String>) {
    viewModelScope.launch {
      appsRepo.setFolderApps(folder.id, selectedPackages)
      _toastEvents.tryEmit("Updated ${folder.name} (${selectedPackages.size} apps)")
    }
  }

  fun refreshApps() {
    viewModelScope.launch {
      appsRepo.refreshInstalledAppsOnly()
      _toastEvents.tryEmit("Synced ${uiState.value.visibleApps.size} installed apps")
    }
  }

  fun toggleFavorite(app: InstalledApp) {
    viewModelScope.launch {
      appsRepo.toggleFavorite(app.packageName)
    }
  }

  fun togglePinnedDock(app: InstalledApp) {
    viewModelScope.launch {
      val currentDockCount = uiState.value.apps.count { it.isPinnedDock }
      if (!app.isPinnedDock && currentDockCount >= 5) {
        _toastEvents.tryEmit("Dock holds up to 5 apps")
        return@launch
      }
      appsRepo.togglePinnedDock(app.packageName)
    }
  }

  fun toggleHidden(app: InstalledApp) {
    viewModelScope.launch {
      appsRepo.toggleHidden(app.packageName)
      _toastEvents.tryEmit(if (app.isHidden) "Unhid ${app.label}" else "Hid ${app.label}")
    }
  }

  fun saveFolder(
    id: String?,
    name: String,
    iconKey: String,
    colorKey: String,
    isPinnedToHome: Boolean,
  ) {
    viewModelScope.launch {
      val sortOrder = uiState.value.folders.firstOrNull { it.id == id }?.sortOrder
        ?: uiState.value.folders.size
      val savedId = appsRepo.saveFolder(id, name, iconKey, colorKey, isPinnedToHome, sortOrder)
      if (id == null) {
        _selectedFilter.value = savedId
        _toastEvents.tryEmit("Created folder \"$name\"")
      } else {
        _toastEvents.tryEmit("Updated \"$name\"")
      }
    }
  }

  fun deleteFolder(folder: AppFolder) {
    viewModelScope.launch {
      appsRepo.deleteFolder(folder.id)
      if (_selectedFilter.value == folder.id) {
        _selectedFilter.value = FILTER_ALL
      }
      _toastEvents.tryEmit("Deleted \"${folder.name}\"")
    }
  }

  fun toggleFolderPinnedToHome(folder: AppFolder) {
    viewModelScope.launch {
      appsRepo.toggleFolderPinnedToHome(folder)
    }
  }

  // System Controls
  fun toggleTorch() {
    val ok = settingsController.toggleTorch()
    if (!ok) _toastEvents.tryEmit("Flashlight unavailable")
  }

  fun setBrightness(fraction: Float) {
    settingsController.setBrightness(fraction)
  }

  fun toggleAutoRotate() {
    val ok = settingsController.toggleAutoRotate()
    if (!ok) _toastEvents.tryEmit("Enable write settings to toggle rotation directly")
  }

  fun setStreamVolume(streamType: Int, value: Int) {
    settingsController.setStreamVolume(streamType, value)
  }

  fun setRingerMode(mode: RingerModeState) {
    val ok = settingsController.setRingerMode(mode)
    if (!ok) _toastEvents.tryEmit("Adjust Do Not Disturb in Sound Settings")
  }

  fun cycleRingerMode() = settingsController.cycleRingerMode()

  // App-wide Audio Booster (Bass Boost + Volume/Loudness Enhancer)
  fun setAudioBoostEnabled(enabled: Boolean) {
    val current = uiState.value.preferences.audioBoost
    val next = if (enabled && current.bassPercent == 0 && current.volumeBoostPercent == 0) {
      current.copy(enabled = true, bassPercent = 50, volumeBoostPercent = 35, preset = AudioBoostPreset.BASS)
    } else {
      current.copy(enabled = enabled, preset = if (!enabled) AudioBoostPreset.OFF else current.preset)
    }
    audioBoostController.applyConfig(next)
    viewModelScope.launch { prefsRepo.saveAudioBoostConfig(next) }
  }

  fun setBassBoostPercent(percent: Int) {
    val clamped = percent.coerceIn(0, 100)
    val current = uiState.value.preferences.audioBoost
    val next = current.copy(
      enabled = clamped > 0 || current.volumeBoostPercent > 0,
      bassPercent = clamped,
      preset = AudioBoostPreset.OFF,
    )
    audioBoostController.applyConfig(next)
    viewModelScope.launch { prefsRepo.saveAudioBoostConfig(next) }
  }

  fun setVolumeBoostPercent(percent: Int) {
    val clamped = percent.coerceIn(0, 100)
    val current = uiState.value.preferences.audioBoost
    val next = current.copy(
      enabled = clamped > 0 || current.bassPercent > 0,
      volumeBoostPercent = clamped,
      preset = AudioBoostPreset.OFF,
    )
    audioBoostController.applyConfig(next)
    viewModelScope.launch { prefsRepo.saveAudioBoostConfig(next) }
  }

  fun applyAudioBoostPreset(preset: AudioBoostPreset) {
    val next = AudioBoostConfig(
      enabled = preset.enabled,
      bassPercent = preset.bassPercent,
      volumeBoostPercent = preset.volumeBoostPercent,
      preset = preset,
    )
    audioBoostController.applyConfig(next)
    viewModelScope.launch { prefsRepo.saveAudioBoostConfig(next) }
  }

  // Preferences
  fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { prefsRepo.setThemeMode(mode) }
  fun setAccentPalette(palette: AccentPalette) = viewModelScope.launch { prefsRepo.setAccentPalette(palette) }
  fun setMotionProfile(profile: MotionProfile) = viewModelScope.launch { prefsRepo.setMotionProfile(profile) }
  fun setTempUnit(unit: TempUnit) = viewModelScope.launch { prefsRepo.setTempUnit(unit) }
  fun setWallpaperIntensity(value: Float) = viewModelScope.launch { prefsRepo.setWallpaperIntensity(value) }
  fun setShowSeconds(show: Boolean) = viewModelScope.launch { prefsRepo.setShowSeconds(show) }
  fun setAppsViewMode(mode: AppsViewMode) = viewModelScope.launch { prefsRepo.setAppsViewMode(mode) }
  fun completeUiModeSetup(choice: UiModeChoice) = viewModelScope.launch {
    prefsRepo.setUiModeSetup(choice)
  }
  fun saveLockScreenConfig(config: LockScreenConfig) = viewModelScope.launch {
    prefsRepo.saveLockScreenConfig(config)
  }
  fun saveAuraPin(pin: String) = viewModelScope.launch {
    prefsRepo.saveAuraPin(pin)
    _toastEvents.tryEmit("Aura PIN Lock enabled (${pin.length}-digit)")
  }
  fun setAuraLockEnabled(enabled: Boolean) = viewModelScope.launch {
    prefsRepo.setAuraLockEnabled(enabled)
    _toastEvents.tryEmit(if (enabled) "Aura PIN Lock enabled" else "Aura PIN Lock paused")
  }
  fun clearAuraPin() = viewModelScope.launch {
    prefsRepo.clearAuraPin()
    _toastEvents.tryEmit("Aura PIN Lock removed")
  }
  suspend fun verifyAuraPin(pin: String): Boolean = prefsRepo.verifyAuraPin(pin)
  fun applyLockWallpaper(drawableResId: Int, alsoSetHome: Boolean) {
    viewModelScope.launch {
      val ok = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        settingsController.applyLockWallpaper(drawableResId, alsoSetHome)
      }
      _toastEvents.tryEmit(
        if (ok) {
          if (alsoSetHome) "Applied 1080p wallpaper to Lock & Home" else "Applied 1080p wallpaper to Lock Screen"
        } else "Unable to set wallpaper on this device"
      )
    }
  }

  fun closeRecentApp(app: InstalledApp) {
    viewModelScope.launch {
      appsRepo.closeRecentApp(app.packageName)
      telemetryMonitor.sampleHardwareTelemetry()
      _toastEvents.tryEmit("Closed ${app.label}")
    }
  }

  fun closeAllRecents() {
    viewModelScope.launch {
      val currentRecents = uiState.value.recentApps
      val cleared = appsRepo.closeAllRecents(currentRecents.map { it.packageName })
      telemetryMonitor.sampleHardwareTelemetry()
      _toastEvents.tryEmit(
        if (cleared > 0) "Cleared $cleared recent app${if (cleared == 1) "" else "s"}"
        else "Recents cleared"
      )
    }
  }

  override fun onCleared() {
    super.onCleared()
    onPause()
    audioBoostController.release()
    if (packageReceiverRegistered) {
      runCatching { getApplication<Application>().unregisterReceiver(packageReceiver) }
      packageReceiverRegistered = false
    }
  }
}
