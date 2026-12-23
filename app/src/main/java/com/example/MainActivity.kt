package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppFolder
import com.example.data.model.AppsViewMode
import com.example.data.model.InstalledApp
import com.example.data.model.TempUnit
import com.example.data.model.UiModeChoice
import com.example.data.system.BiometricCapabilities
import com.example.data.system.BiometricLockController
import com.example.ui.AuraViewModel
import com.example.ui.FILTER_ALL
import com.example.ui.components.AddAppsToFolderDialog
import com.example.ui.components.AppActionsSheet
import com.example.ui.components.AuraCustomizerSheet
import com.example.ui.components.AuraPinLockOverlay
import com.example.ui.components.ControlCenterShade
import com.example.ui.components.FloatingGlassNavBar
import com.example.ui.components.FolderEditorDialog
import com.example.ui.components.FolderExpandOverlay
import com.example.ui.components.RecentsOverlay
import com.example.ui.components.TopControlPullHandle
import com.example.ui.components.UiSwitcherDialog
import com.example.ui.screens.AppsLibraryScreen
import com.example.ui.screens.FloatingHomeDock
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LockScreenStudioScreen
import com.example.ui.screens.SystemHubScreen
import com.example.ui.screens.SystemSetupScreen
import com.example.ui.theme.AuraTheme
import com.example.ui.theme.AuraThemeTokens
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.auraSpring
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
  private val viewModel: AuraViewModel by viewModels()
  private lateinit var biometricController: BiometricLockController
  private val biometricCapabilities = MutableStateFlow(BiometricCapabilities())
  private val homePressCounter = MutableStateFlow(0)
  private val screenOffCounter = MutableStateFlow(0)
  private val resumeCounter = MutableStateFlow(0)
  private var wentToBackground = false
  private var screenOffReceiverRegistered = false

  private val screenOffReceiver = object : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
      if (intent?.action == Intent.ACTION_SCREEN_OFF) {
        screenOffCounter.value += 1
      }
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    applyMaxRefreshRate()
    biometricController = BiometricLockController(this)
    biometricCapabilities.value = biometricController.queryCapabilities()
    registerScreenOffReceiver()
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    setContent {
      val state by viewModel.uiState.collectAsStateWithLifecycle()
      val isLight = state.preferences.themeMode == ThemeMode.LIGHT

      LaunchedEffect(isLight) {
        enableEdgeToEdge(
          statusBarStyle = if (isLight) {
            SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
          } else {
            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
          },
          navigationBarStyle = if (isLight) {
            SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
          } else {
            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
          },
        )
      }

      AuraTheme(
        themeMode = state.preferences.themeMode,
        accentPalette = state.preferences.accentPalette,
        motionProfile = state.preferences.motionProfile,
      ) {
        val bioCaps by biometricCapabilities.collectAsStateWithLifecycle()
        AuraRootShell(
          viewModel = viewModel,
          biometricCapabilities = bioCaps,
          homePressCounter = homePressCounter,
          screenOffCounter = screenOffCounter,
          resumeCounter = resumeCounter,
          onTriggerBiometrics = { allowWeakFace, onSuccess, onFallbackPin, onError ->
            biometricController.authenticate(
              activity = this@MainActivity,
              title = "Unlock Aura Home",
              subtitle = if (allowWeakFace) "Verify with Fingerprint or Face" else "Verify with Fingerprint",
              negativeButtonText = "Use Aura PIN",
              allowWeakFace = allowWeakFace,
              onSuccess = onSuccess,
              onFallbackPin = onFallbackPin,
              onError = onError,
            )
          },
          onApplyWindowBrightness = { fraction ->
            val lp = window.attributes
            lp.screenBrightness = fraction.coerceIn(0.05f, 1f)
            window.attributes = lp
          },
        )
      }
    }
  }

  private fun registerScreenOffReceiver() {
    if (screenOffReceiverRegistered) return
    runCatching {
      ContextCompat.registerReceiver(
        this,
        screenOffReceiver,
        IntentFilter(Intent.ACTION_SCREEN_OFF),
        ContextCompat.RECEIVER_NOT_EXPORTED,
      )
      screenOffReceiverRegistered = true
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    if (intent.hasCategory(Intent.CATEGORY_HOME)) {
      homePressCounter.value += 1
    }
  }

  override fun onStart() {
    super.onStart()
    if (wentToBackground) {
      wentToBackground = false
      resumeCounter.value += 1
    }
  }

  override fun onStop() {
    wentToBackground = true
    super.onStop()
  }

  override fun onResume() {
    super.onResume()
    applyMaxRefreshRate()
    biometricCapabilities.value = biometricController.queryCapabilities()
    viewModel.onResume()
  }

  override fun onWindowFocusChanged(hasFocus: Boolean) {
    super.onWindowFocusChanged(hasFocus)
    if (hasFocus) applyMaxRefreshRate()
  }

  private fun applyMaxRefreshRate(targetHz: Float = 144f) {
    runCatching {
      val dm = getSystemService(android.hardware.display.DisplayManager::class.java)
      val activeDisplay = dm?.getDisplay(android.view.Display.DEFAULT_DISPLAY) ?: return
      val currentMode = activeDisplay.mode ?: return
      val modes = activeDisplay.supportedModes ?: return
      val sameRes = modes.filter {
        it.physicalWidth == currentMode.physicalWidth && it.physicalHeight == currentMode.physicalHeight
      }.ifEmpty { modes.toList() }
      val bestMode = sameRes
        .filter { it.refreshRate <= targetHz + 1f }
        .maxByOrNull { it.refreshRate }
        ?: sameRes.maxByOrNull { it.refreshRate }
        ?: return
      val lp = window.attributes
      if (lp.preferredDisplayModeId != bestMode.modeId || lp.preferredRefreshRate != bestMode.refreshRate) {
        lp.preferredDisplayModeId = bestMode.modeId
        lp.preferredRefreshRate = bestMode.refreshRate
        window.attributes = lp
      }
    }
  }

  override fun onPause() {
    super.onPause()
    viewModel.onPause()
  }

  override fun onDestroy() {
    if (screenOffReceiverRegistered) {
      runCatching { unregisterReceiver(screenOffReceiver) }
      screenOffReceiverRegistered = false
    }
    super.onDestroy()
  }
}

@Composable
private fun AuraRootShell(
  viewModel: AuraViewModel,
  biometricCapabilities: BiometricCapabilities,
  homePressCounter: MutableStateFlow<Int>,
  screenOffCounter: MutableStateFlow<Int>,
  resumeCounter: MutableStateFlow<Int>,
  onTriggerBiometrics: (
    allowWeakFace: Boolean,
    onSuccess: () -> Unit,
    onFallbackPin: () -> Unit,
    onError: (String) -> Unit,
  ) -> Unit,
  onApplyWindowBrightness: (Float) -> Unit,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val scope = rememberCoroutineScope()
  val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })
  val snackbarHostState = remember { SnackbarHostState() }
  val searchFocusRequester = remember { FocusRequester() }

  var expandedFolderId by remember { mutableStateOf<String?>(null) }
  var selectedAppForSheet by remember { mutableStateOf<InstalledApp?>(null) }
  var showFolderEditor by remember { mutableStateOf(false) }
  var folderBeingEdited by remember { mutableStateOf<AppFolder?>(null) }
  var pendingAppForNewFolder by remember { mutableStateOf<InstalledApp?>(null) }
  var showCustomizer by remember { mutableStateOf(false) }
  var showManualSetup by remember { mutableStateOf(false) }
  var showLockStudio by remember { mutableStateOf(false) }
  var showRecents by remember { mutableStateOf(false) }
  var showUiSwitcher by remember { mutableStateOf(false) }
  var folderForAddingApps by remember { mutableStateOf<AppFolder?>(null) }
  var isShadeOpen by remember { mutableStateOf(false) }
  var isShadeDragging by remember { mutableStateOf(false) }
  var shadeDragOffsetPx by remember { mutableStateOf(0f) }
  var isAuraLocked by rememberSaveable { mutableStateOf(false) }
  var initialLockChecked by rememberSaveable { mutableStateOf(false) }

  val homePressCount by homePressCounter.collectAsStateWithLifecycle()
  val screenOffCount by screenOffCounter.collectAsStateWithLifecycle()
  val resumeCount by resumeCounter.collectAsStateWithLifecycle()
  var lastHandledHomeCount by remember { mutableStateOf(homePressCount) }
  var lastHandledScreenOffCount by remember { mutableStateOf(screenOffCount) }
  var lastHandledResumeCount by remember { mutableStateOf(resumeCount) }

  LaunchedEffect(state.isAppsLoaded, state.preferences.lockScreen.isAppLockEnabled, state.preferences.lockScreen.hasPinSet) {
    if (!initialLockChecked && state.isAppsLoaded) {
      initialLockChecked = true
      if (state.preferences.lockScreen.isAppLockEnabled && state.preferences.lockScreen.hasPinSet) {
        isAuraLocked = true
      }
    }
  }

  LaunchedEffect(homePressCount) {
    if (homePressCount != lastHandledHomeCount) {
      lastHandledHomeCount = homePressCount
      expandedFolderId = null
      selectedAppForSheet = null
      showFolderEditor = false
      folderForAddingApps = null
      showCustomizer = false
      showManualSetup = false
      showLockStudio = false
      showRecents = false
      showUiSwitcher = false
      isShadeOpen = false
      isShadeDragging = false
      shadeDragOffsetPx = 0f
      pagerState.scrollToPage(0)
    }
  }

  LaunchedEffect(screenOffCount) {
    if (screenOffCount != lastHandledScreenOffCount) {
      lastHandledScreenOffCount = screenOffCount
      val lockCfg = state.preferences.lockScreen
      if (lockCfg.isAppLockEnabled && lockCfg.hasPinSet && lockCfg.lockOnScreenOff) {
        isAuraLocked = true
      }
    }
  }

  LaunchedEffect(resumeCount) {
    if (resumeCount != lastHandledResumeCount) {
      lastHandledResumeCount = resumeCount
      val lockCfg = state.preferences.lockScreen
      if (lockCfg.isAppLockEnabled && lockCfg.hasPinSet && lockCfg.lockOnResume) {
        isAuraLocked = true
      }
    }
  }

  val lockNowAction: () -> Unit = {
    val lockCfg = state.preferences.lockScreen
    if (lockCfg.isAppLockEnabled && lockCfg.hasPinSet) {
      showLockStudio = false
      showCustomizer = false
      showRecents = false
      showUiSwitcher = false
      isShadeOpen = false
      isAuraLocked = true
    } else {
      showLockStudio = true
      scope.launch { snackbarHostState.showSnackbar("Set an Aura PIN first to lock Aura") }
    }
  }

  val homeRoleLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartActivityForResult(),
  ) {
    viewModel.refreshTelemetryNow()
    viewModel.completeUiModeSetup(UiModeChoice.AURA_HOME)
    showManualSetup = false
  }

  val requestAuraHome: () -> Unit = {
    val roleIntent = viewModel.settingsController.createDefaultHomeRoleIntent()
    if (roleIntent != null) {
      runCatching { homeRoleLauncher.launch(roleIntent) }
        .onFailure { viewModel.settingsController.openDefaultHomePicker() }
    } else if (!viewModel.settingsController.isDefaultHomeLauncher()) {
      viewModel.settingsController.openDefaultHomePicker()
    }
    viewModel.completeUiModeSetup(UiModeChoice.AURA_HOME)
    showManualSetup = false
  }

  val expandedFolder = remember(expandedFolderId, state.folders) {
    expandedFolderId?.let { id -> state.folders.firstOrNull { it.id == id } }
  }

  LaunchedEffect(Unit) {
    viewModel.toastEvents.collect { msg ->
      snackbarHostState.showSnackbar(msg)
    }
  }

  // Pressing back from Apps/Controls returns smoothly to Home
  BackHandler(enabled = pagerState.currentPage != 0 && expandedFolder == null && !showFolderEditor && !isShadeOpen && folderForAddingApps == null) {
    scope.launch { pagerState.animateScrollToPage(0) }
  }

  // Consume Back presses peacefully on Aura Home so repeated Back never exits to a lock screen
  BackHandler(
    enabled = pagerState.currentPage == 0 &&
      expandedFolder == null &&
      !showFolderEditor &&
      !isShadeOpen &&
      folderForAddingApps == null &&
      selectedAppForSheet == null &&
      !showCustomizer &&
      !showManualSetup &&
      !showLockStudio &&
      !showRecents &&
      !showUiSwitcher &&
      !isAuraLocked,
  ) {
    // Stay cleanly on Aura Home
  }

  val statusPadding = WindowInsets.statusBars.asPaddingValues()

  Box(modifier = Modifier.fillMaxSize()) {
  // Show first-launch System UI integration picker or when manually reopened
  if (showManualSetup || (!state.preferences.hasCompletedSetup && state.isAppsLoaded)) {
    BackHandler(enabled = showManualSetup) { showManualSetup = false }
    SystemSetupScreen(
      isAlreadyDefaultHome = state.controls.isDefaultHome,
      canWriteSettings = state.controls.canWriteSettings,
      topPadding = PaddingValues(top = statusPadding.calculateTopPadding()),
      onUseAuraHome = requestAuraHome,
      onKeepOriginalSystemUi = {
        viewModel.completeUiModeSetup(UiModeChoice.ORIGINAL_SYSTEM)
        showManualSetup = false
      },
      onEnableWriteSettings = {
        viewModel.settingsController.openWriteSettingsPermission()
      },
    )
  } else if (showLockStudio) {
    val context = androidx.compose.ui.platform.LocalContext.current
    Box(modifier = Modifier.fillMaxSize()) {
      LockScreenStudioScreen(
        config = state.preferences.lockScreen,
        telemetry = state.telemetry,
        tempUnit = state.preferences.tempUnit,
        isTorchOn = state.controls.isTorchOn,
        biometricCapabilities = biometricCapabilities,
        topPadding = PaddingValues(top = statusPadding.calculateTopPadding()),
        onConfigChange = viewModel::saveLockScreenConfig,
        onLaunchLiveGlance = {
          context.startActivity(Intent(context, AuraLockActivity::class.java))
        },
        onApplyLockWallpaper = { alsoHome ->
          viewModel.applyLockWallpaper(R.drawable.img_obsidian_wallpaper_1797933857974, alsoHome)
        },
        onOpenSecuritySettings = { viewModel.settingsController.openSecuritySettings() },
        onOpenBiometricEnroll = { viewModel.settingsController.openBiometricEnrollSettings() },
        onOpenLockNotifications = { viewModel.settingsController.openLockNotificationsSettings() },
        onSavePin = viewModel::saveAuraPin,
        onClearPin = viewModel::clearAuraPin,
        onVerifyPin = viewModel::verifyAuraPin,
        onTestBiometrics = {
          onTriggerBiometrics(
            state.preferences.lockScreen.isFaceEnabled || biometricCapabilities.isWeakEnrolled,
            { scope.launch { snackbarHostState.showSnackbar("Biometric verified successfully") } },
            { scope.launch { snackbarHostState.showSnackbar("Switched to Aura PIN fallback") } },
            { err -> scope.launch { snackbarHostState.showSnackbar(err) } },
          )
        },
        onBiometricMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
        onLockNow = lockNowAction,
        onBack = { showLockStudio = false },
      )
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .padding(bottom = 24.dp, start = 20.dp, end = 20.dp),
      )
    }
  } else {

  val auraColors = AuraThemeTokens.colors
  val wallpaperAlpha = if (state.preferences.themeMode == ThemeMode.AMOLED) {
    state.preferences.wallpaperIntensity * 0.45f
  } else if (state.preferences.themeMode == ThemeMode.LIGHT) {
    state.preferences.wallpaperIntensity * 0.14f
  } else {
    state.preferences.wallpaperIntensity * 0.78f
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
  ) {
    // Parallax Obsidian ambient wallpaper
    Image(
      painter = painterResource(id = R.drawable.img_obsidian_wallpaper_1797933857974),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
          val pageOffset = pagerState.currentPage + pagerState.currentPageOffsetFraction
          scaleX = 1.18f
          scaleY = 1.18f
          translationX = (1f - pageOffset) * 38f
          alpha = wallpaperAlpha
        },
    )

    // Atmospheric vignette scrim for crisp widget readability
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              MaterialTheme.colorScheme.background.copy(alpha = if (auraColors.isDark) 0.45f else 0.70f),
              Color.Transparent,
              MaterialTheme.colorScheme.background.copy(alpha = if (auraColors.isDark) 0.72f else 0.85f),
            )
          )
        ),
    )

    // 3-Page Fluid Horizontal Launcher Pager
    HorizontalPager(
      state = pagerState,
      modifier = Modifier.fillMaxSize(),
      beyondViewportPageCount = 1,
    ) { page ->
      val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
      Box(
        modifier = Modifier
          .fillMaxSize()
          .graphicsLayer {
            val absOffset = kotlin.math.abs(pageOffset).coerceIn(0f, 1f)
            alpha = 1f - absOffset * 0.22f
            scaleX = 1f - absOffset * 0.03f
            scaleY = 1f - absOffset * 0.03f
          },
      ) {
        when (page) {
          0 -> HomeScreen(
            state = state,
            loadIcon = viewModel::loadIcon,
            onOpenCustomizer = { showCustomizer = true },
            onOpenControlCenter = { isShadeOpen = true },
            onOpenUiSwitcher = { showUiSwitcher = true },
            onOpenRecents = { showRecents = true },
            onOpenSearch = {
              scope.launch {
                pagerState.animateScrollToPage(1)
                delay(280)
                runCatching { searchFocusRequester.requestFocus() }
              }
            },
            onOpenAlarms = { viewModel.settingsController.openAlarms() },
            onToggleTempUnit = {
              val next = if (state.preferences.tempUnit == TempUnit.CELSIUS) TempUnit.FAHRENHEIT else TempUnit.CELSIUS
              viewModel.setTempUnit(next)
            },
            onOpenControlsTab = { scope.launch { pagerState.animateScrollToPage(2) } },
            onOpenAllApps = {
              viewModel.selectFolderFilter(FILTER_ALL)
              scope.launch { pagerState.animateScrollToPage(1) }
            },
            onOpenFolder = { folder -> expandedFolderId = folder.id },
            onCreateFolder = {
              folderBeingEdited = null
              showFolderEditor = true
            },
            onLaunchApp = viewModel::launchApp,
            onLongPressApp = { app -> selectedAppForSheet = app },
            onToggleTorch = viewModel::toggleTorch,
            onOpenInternet = { viewModel.settingsController.openInternetPanel() },
            onCycleRinger = viewModel::cycleRingerMode,
            onToggleRotate = viewModel::toggleAutoRotate,
            onOpenBatterySaver = { viewModel.settingsController.openBatterySaverSettings() },
            onOpenSystemSettings = { viewModel.settingsController.openSystemSettings() },
            topPadding = PaddingValues(top = statusPadding.calculateTopPadding()),
          )

          1 -> AppsLibraryScreen(
            state = state,
            loadIcon = viewModel::loadIcon,
            searchFocusRequester = searchFocusRequester,
            onSearchChange = viewModel::setSearchQuery,
            onSelectFilter = viewModel::selectFolderFilter,
            onToggleViewMode = {
              val next = if (state.preferences.appsViewMode == AppsViewMode.GRID) {
                AppsViewMode.LIST
              } else {
                AppsViewMode.GRID
              }
              viewModel.setAppsViewMode(next)
            },
            onCreateFolder = {
              folderBeingEdited = null
              showFolderEditor = true
            },
            onEditFolder = { folder ->
              folderBeingEdited = folder
              showFolderEditor = true
            },
            onAddAppsToFolder = { folder ->
              folderForAddingApps = folder
            },
            onRefreshApps = viewModel::refreshApps,
            onLaunchApp = viewModel::launchApp,
            onLongPressApp = { app -> selectedAppForSheet = app },
            topPadding = PaddingValues(top = statusPadding.calculateTopPadding()),
          )

          2 -> SystemHubScreen(
            state = state,
            controller = viewModel.settingsController,
            onRefreshTelemetry = viewModel::refreshTelemetryNow,
            onToggleUnit = {
              val next = if (state.preferences.tempUnit == TempUnit.CELSIUS) TempUnit.FAHRENHEIT else TempUnit.CELSIUS
              viewModel.setTempUnit(next)
            },
            onOpenCustomizer = { showCustomizer = true },
            onToggleTorch = viewModel::toggleTorch,
            onBrightnessChange = { fraction ->
              viewModel.setBrightness(fraction)
              if (!state.controls.canWriteSettings) {
                onApplyWindowBrightness(fraction)
              }
            },
            onToggleRotate = viewModel::toggleAutoRotate,
            onVolumeChange = viewModel::setStreamVolume,
            onRingerMode = viewModel::setRingerMode,
            onAudioBoostEnabled = viewModel::setAudioBoostEnabled,
            onBassBoostChange = viewModel::setBassBoostPercent,
            onVolumeBoostChange = viewModel::setVolumeBoostPercent,
            onAudioBoostPreset = viewModel::applyAudioBoostPreset,
            onRequestAuraHome = requestAuraHome,
            onOpenModeSetup = { showManualSetup = true },
            onOpenLockStudio = { showLockStudio = true },
            topPadding = PaddingValues(top = statusPadding.calculateTopPadding()),
          )
        }
      }
    }

    // Floating Home Dock (smoothly slides in/out when on Home page)
    Box(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(bottom = 92.dp),
    ) {
      AnimatedVisibility(
        visible = pagerState.currentPage == 0,
        enter = slideInVertically(auraSpring(AuraThemeTokens.motion)) { it / 2 } + fadeIn(),
        exit = slideOutVertically(auraSpring(AuraThemeTokens.motion)) { it / 2 } + fadeOut(),
      ) {
        FloatingHomeDock(
          dockApps = state.dockApps,
          loadIcon = viewModel::loadIcon,
          onLaunchApp = viewModel::launchApp,
          onLongPressApp = { app -> selectedAppForSheet = app },
          onOpenAllApps = {
            viewModel.selectFolderFilter(FILTER_ALL)
            scope.launch { pagerState.animateScrollToPage(1) }
          },
        )
      }
    }

    // Floating Pill Navigation Bar (respects system nav bar insets)
    FloatingGlassNavBar(
      selectedPage = pagerState.currentPage,
      onSelectPage = { target ->
        scope.launch { pagerState.animateScrollToPage(target) }
      },
      onOpenRecents = { showRecents = true },
      recentsCount = state.recentApps.size,
      modifier = Modifier.align(Alignment.BottomCenter),
    )

    // Persistent Top Pull-Down Grabber Handle (swipe down anywhere at top for Control Center!)
    if (!isShadeOpen) {
      TopControlPullHandle(
        onDragStart = {
          isShadeDragging = true
          shadeDragOffsetPx = 0f
        },
        onDragDelta = { offset ->
          shadeDragOffsetPx = offset
        },
        onDragEnd = { shouldOpen ->
          isShadeDragging = false
          shadeDragOffsetPx = 0f
          isShadeOpen = shouldOpen
        },
        onClickOpen = { isShadeOpen = true },
        topPadding = PaddingValues(top = statusPadding.calculateTopPadding()),
        modifier = Modifier.align(Alignment.TopCenter),
      )
    }

    // Pull-Down Control Center Shade
    ControlCenterShade(
      isOpen = isShadeOpen,
      dragOffsetPx = shadeDragOffsetPx,
      isDragging = isShadeDragging,
      state = state,
      controller = viewModel.settingsController,
      onDismiss = {
        isShadeDragging = false
        shadeDragOffsetPx = 0f
        isShadeOpen = false
      },
      onDragUpdate = { delta ->
        isShadeDragging = true
        shadeDragOffsetPx = delta
      },
      onDragRelease = { keepOpen ->
        isShadeDragging = false
        shadeDragOffsetPx = 0f
        isShadeOpen = keepOpen
      },
      onOpenAllApps = {
        viewModel.selectFolderFilter(FILTER_ALL)
        scope.launch { pagerState.animateScrollToPage(1) }
      },
      onOpenRecents = { showRecents = true },
      onOpenUiSwitcher = { showUiSwitcher = true },
      onOpenThermalsHub = {
        scope.launch { pagerState.animateScrollToPage(2) }
      },
      onToggleTorch = viewModel::toggleTorch,
      onBrightnessChange = { fraction ->
        viewModel.setBrightness(fraction)
        if (!state.controls.canWriteSettings) {
          onApplyWindowBrightness(fraction)
        }
      },
      onToggleRotate = viewModel::toggleAutoRotate,
      onVolumeChange = viewModel::setStreamVolume,
      onRingerMode = viewModel::setRingerMode,
      onAudioBoostEnabled = viewModel::setAudioBoostEnabled,
      onBassBoostChange = viewModel::setBassBoostPercent,
      onVolumeBoostChange = viewModel::setVolumeBoostPercent,
      onLockNow = lockNowAction,
      topPadding = PaddingValues(top = statusPadding.calculateTopPadding()),
    )

    // Snackbar Feedback
    SnackbarHost(
      hostState = snackbarHostState,
      modifier = Modifier
        .align(Alignment.TopCenter)
        .padding(top = statusPadding.calculateTopPadding() + 26.dp, start = 20.dp, end = 20.dp),
    ) { data ->
      Snackbar(
        snackbarData = data,
        containerColor = auraColors.glassSurfaceElevated,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.large,
      )
    }

    // Spring-Animated Expanded Folder Overlay
    FolderExpandOverlay(
      folder = expandedFolder,
      apps = expandedFolder?.let { state.appsInFolder(it.id) }.orEmpty(),
      loadIcon = viewModel::loadIcon,
      onDismiss = { expandedFolderId = null },
      onLaunchApp = viewModel::launchApp,
      onLongPressApp = { app -> selectedAppForSheet = app },
      onEditFolder = { folder ->
        folderBeingEdited = folder
        showFolderEditor = true
      },
      onAddApps = { folder ->
        folderForAddingApps = folder
      },
      onOpenLibrary = { folder ->
        viewModel.selectFolderFilter(folder.id)
        scope.launch { pagerState.animateScrollToPage(1) }
      },
    )

    // Multi-Select Add All Apps to Folder Dialog
    folderForAddingApps?.let { targetFolder ->
      AddAppsToFolderDialog(
        folder = targetFolder,
        allApps = state.visibleApps,
        loadIcon = viewModel::loadIcon,
        onDismiss = { folderForAddingApps = null },
        onSaveSelection = { selectedPackages ->
          viewModel.setFolderApps(targetFolder, selectedPackages)
          folderForAddingApps = null
        },
      )
    }

    // App Organization Action Sheet
    selectedAppForSheet?.let { selectedApp ->
      val liveApp = state.apps.firstOrNull { it.packageName == selectedApp.packageName } ?: selectedApp
      AppActionsSheet(
        app = liveApp,
        folders = state.folders,
        loadIcon = viewModel::loadIcon,
        onDismiss = { selectedAppForSheet = null },
        onLaunch = { viewModel.launchApp(liveApp) },
        onAssignFolder = { folderId ->
          viewModel.assignAppToFolder(liveApp, folderId)
          selectedAppForSheet = null
        },
        onCreateFolderForApp = {
          pendingAppForNewFolder = liveApp
          selectedAppForSheet = null
          folderBeingEdited = null
          showFolderEditor = true
        },
        onToggleFavorite = { viewModel.toggleFavorite(liveApp) },
        onToggleDock = { viewModel.togglePinnedDock(liveApp) },
        onToggleHidden = {
          viewModel.toggleHidden(liveApp)
          selectedAppForSheet = null
        },
        onOpenAppInfo = { viewModel.openAppInfo(liveApp) },
      )
    }

    // Folder Create / Edit Dialog
    if (showFolderEditor) {
      FolderEditorDialog(
        initialFolder = folderBeingEdited,
        onDismiss = {
          showFolderEditor = false
          pendingAppForNewFolder = null
        },
        onSave = { id, name, iconKey, colorKey, pinToHome ->
          viewModel.saveFolder(id, name, iconKey, colorKey, pinToHome)
          val pending = pendingAppForNewFolder
          if (pending != null && id == null) {
            scope.launch {
              delay(120)
              val createdId = viewModel.uiState.value.folders
                .lastOrNull { it.name == name }?.id
              if (createdId != null) {
                viewModel.assignAppToFolder(pending, createdId)
              }
            }
          }
          pendingAppForNewFolder = null
          showFolderEditor = false
        },
        onDelete = { folder ->
          viewModel.deleteFolder(folder)
          if (expandedFolderId == folder.id) expandedFolderId = null
          showFolderEditor = false
        },
      )
    }

    // Aura Studio Theme & Motion Customizer Sheet
    if (showCustomizer) {
      AuraCustomizerSheet(
        preferences = state.preferences,
        isDefaultHome = state.controls.isDefaultHome,
        onDismiss = { showCustomizer = false },
        onThemeMode = viewModel::setThemeMode,
        onAccent = viewModel::setAccentPalette,
        onMotion = viewModel::setMotionProfile,
        onTempUnit = viewModel::setTempUnit,
        onShowSeconds = viewModel::setShowSeconds,
        onWallpaperIntensity = viewModel::setWallpaperIntensity,
        onSetDefaultHome = requestAuraHome,
        onOpenUiModeSwitcher = { showUiSwitcher = true },
      )
    }

    // Recent Apps Carousel & Close All Overlay
    RecentsOverlay(
      visible = showRecents,
      recentApps = state.recentApps,
      folders = state.folders,
      memory = state.telemetry.memory,
      loadIcon = viewModel::loadIcon,
      onDismiss = { showRecents = false },
      onLaunchApp = viewModel::launchApp,
      onCloseApp = viewModel::closeRecentApp,
      onCloseAll = viewModel::closeAllRecents,
      onOpenAppInfo = viewModel::openAppInfo,
      onOpenAllApps = {
        viewModel.selectFolderFilter(FILTER_ALL)
        scope.launch { pagerState.animateScrollToPage(1) }
      },
    )

    // Quick Switch UI Dialog (Aura Home <-> Original System UI)
    if (showUiSwitcher) {
      UiSwitcherDialog(
        isDefaultHome = state.controls.isDefaultHome,
        onDismiss = { showUiSwitcher = false },
        onUseAuraHome = requestAuraHome,
        onUseOriginalSystemUi = {
          viewModel.completeUiModeSetup(UiModeChoice.ORIGINAL_SYSTEM)
          viewModel.settingsController.openDefaultHomePicker()
        },
        onOpenFullSetup = { showManualSetup = true },
      )
    }
  }
  }

    // Outermost Aura PIN & Biometric Lock Overlay covering all screens & dialogs
    AuraPinLockOverlay(
      visible = isAuraLocked && state.preferences.lockScreen.isAppLockEnabled && state.preferences.lockScreen.hasPinSet,
      config = state.preferences.lockScreen,
      telemetry = state.telemetry,
      tempUnit = state.preferences.tempUnit,
      isTorchOn = state.controls.isTorchOn,
      canUseBiometrics = biometricCapabilities.canAuthenticateAny,
      onVerifyPin = viewModel::verifyAuraPin,
      onTriggerBiometrics = { onFallbackPin, onError ->
        onTriggerBiometrics(
          state.preferences.lockScreen.isFaceEnabled,
          { isAuraLocked = false },
          onFallbackPin,
          onError,
        )
      },
      onShortcutAction = { shortcut ->
        when (shortcut) {
          com.example.data.model.LockShortcut.TORCH -> viewModel.toggleTorch()
          com.example.data.model.LockShortcut.CAMERA -> viewModel.settingsController.openCamera()
          com.example.data.model.LockShortcut.PHONE -> viewModel.settingsController.openDialer()
          com.example.data.model.LockShortcut.ALARMS -> viewModel.settingsController.openAlarms()
          com.example.data.model.LockShortcut.NONE -> Unit
        }
      },
      onUnlocked = { isAuraLocked = false },
    )
  }
}
