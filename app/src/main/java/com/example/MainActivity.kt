package com.example

import android.Manifest
import android.app.PictureInPictureParams
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AddStreamDialog
import com.example.ui.components.FloatingBottomNavBar
import com.example.ui.screens.EqualizerBottomSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VideoDetailScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.theme.BurntOrangeSoft
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.FramesTheme
import com.example.ui.theme.FrostedEspressoStrong
import com.example.ui.theme.IvoryCanvas
import com.example.ui.theme.PaperElevated
import com.example.viewmodel.AppTab
import com.example.viewmodel.FramesViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val viewModel: FramesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
        )

        viewModel.handleIncomingViewIntent(intent)

        setContent {
            FramesTheme {
                FramesApp(
                    viewModel = viewModel,
                    onEnterPip = { enterFramesPipMode() },
                    onApplyOrientation = { landscape ->
                        requestedOrientation = if (landscape) {
                            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        } else {
                            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                        }
                    },
                    onUpdateSystemBars = { immersiveDark ->
                        val controller = WindowCompat.getInsetsController(window, window.decorView)
                        controller.isAppearanceLightStatusBars = false
                        controller.isAppearanceLightNavigationBars = false
                        controller.systemBarsBehavior =
                            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                        if (immersiveDark) {
                            controller.hide(WindowInsetsCompat.Type.systemBars())
                        } else {
                            controller.show(WindowInsetsCompat.Type.systemBars())
                        }
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        viewModel.handleIncomingViewIntent(intent)
    }

    override fun onPause() {
        super.onPause()
        viewModel.persistCurrentProgress()
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        val session = viewModel.playerSession.value
        val engine = viewModel.engineState.value
        if (session.isPlayerOpen && engine.isPlaying && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            enterFramesPipMode()
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration,
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        viewModel.setPipMode(isInPictureInPictureMode)
    }

    private fun enterFramesPipMode() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val eng = viewModel.engineState.value
        val w = eng.videoWidth.takeIf { it > 0 } ?: 16
        val h = eng.videoHeight.takeIf { it > 0 } ?: 9
        val aspect = (w.toFloat() / h.toFloat()).coerceIn(0.42f, 2.38f)
        val rational = if (aspect >= 1f) {
            Rational((aspect * 100).toInt(), 100)
        } else {
            Rational(100, (100 / aspect).toInt().coerceAtLeast(1))
        }
        runCatching {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(rational)
                .build()
            enterPictureInPictureMode(params)
        }
    }
}

@Composable
private fun FramesApp(
    viewModel: FramesViewModel,
    onEnterPip: () -> Unit,
    onApplyOrientation: (Boolean) -> Unit,
    onUpdateSystemBars: (Boolean) -> Unit,
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val allVideos by viewModel.allVideos.collectAsStateWithLifecycle()
    val filteredLibrary by viewModel.filteredLibraryVideos.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsStateWithLifecycle()
    val playlists by viewModel.playlistsWithVideos.collectAsStateWithLifecycle()
    val selectedPlaylistId by viewModel.selectedPlaylistId.collectAsStateWithLifecycle()
    val detailVideo by viewModel.detailVideo.collectAsStateWithLifecycle()
    val detailChapters by viewModel.detailChapters.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val librarySort by viewModel.librarySort.collectAsStateWithLifecycle()
    val libraryFilter by viewModel.libraryFilter.collectAsStateWithLifecycle()
    val isGridView by viewModel.isGridView.collectAsStateWithLifecycle()
    val isImporting by viewModel.isImporting.collectAsStateWithLifecycle()
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val eqState by viewModel.eqState.collectAsStateWithLifecycle()
    val eqPresets by viewModel.eqPresets.collectAsStateWithLifecycle()
    val playerSession by viewModel.playerSession.collectAsStateWithLifecycle()
    val engineState by viewModel.engineState.collectAsStateWithLifecycle()
    val activeChapters by viewModel.activeVideoChapters.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val mediaPermission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_VIDEO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    var showAddStreamDialog by remember { mutableStateOf(false) }
    var showGlobalEqSheet by remember { mutableStateOf(false) }

    val mediaPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            viewModel.scanDeviceVideos(silentIfEmpty = false)
        } else {
            viewModel.showToast("Permission denied — use Import Files to pick videos")
        }
    }

    val requestScanDeviceVideos = {
        val granted = ContextCompat.checkSelfPermission(context, mediaPermission) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            viewModel.scanDeviceVideos(silentIfEmpty = false)
        } else {
            mediaPermissionLauncher.launch(mediaPermission)
        }
    }

    // Automatically scan device folders on launch if permission is already granted
    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(context, mediaPermission) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            viewModel.scanDeviceVideos(silentIfEmpty = true)
        }
    }

    // SAF Multi-Video Picker (fallback / manual import)
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.importLocalVideos(uris)
        }
    }

    // SAF External Subtitle Picker (.srt, .ass, .ssa, .vtt)
    val subtitlePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        uri?.let { viewModel.loadExternalSubtitle(it) }
    }

    val openVideoImporter = {
        videoPickerLauncher.launch(
            arrayOf(
                "video/*",
                "application/x-matroska",
                "application/octet-stream",
            )
        )
    }

    val openSubtitleImporter = {
        subtitlePickerLauncher.launch(arrayOf("*/*"))
    }

    // Sync system bars and orientation with player state
    LaunchedEffect(playerSession.isPlayerOpen, playerSession.isFullscreenLandscape) {
        onUpdateSystemBars(playerSession.isPlayerOpen)
        onApplyOrientation(playerSession.isPlayerOpen && playerSession.isFullscreenLandscape)
    }

    DisposableEffect(Unit) {
        onDispose { onApplyOrientation(false) }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2600L)
            viewModel.clearToast()
        }
    }

    val homeListState = rememberLazyListState()
    val libraryGridState = rememberLazyGridState()
    val libraryListState = rememberLazyListState()
    val playlistsListState = rememberLazyListState()
    val settingsListState = rememberLazyListState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryCanvas),
    ) {
        // Main Tabs
        Crossfade(targetState = selectedTab, label = "tabCrossfade") { tab ->
            when (tab) {
                AppTab.HOME -> HomeScreen(
                    allVideos = allVideos,
                    recentlyPlayed = recentlyPlayed,
                    favorites = favorites,
                    playlists = playlists,
                    isScanning = isScanning,
                    onScanClick = requestScanDeviceVideos,
                    onImportClick = openVideoImporter,
                    onAddStreamClick = { showAddStreamDialog = true },
                    onOpenEqualizerClick = { showGlobalEqSheet = true },
                    onPlayVideo = { viewModel.playVideo(it) },
                    onOpenDetail = { viewModel.openVideoDetail(it.uriString) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onOpenPlaylist = { id ->
                        viewModel.selectTab(AppTab.PLAYLISTS)
                        viewModel.openPlaylist(id)
                    },
                    onViewAllLibrary = { viewModel.selectTab(AppTab.LIBRARY) },
                    listState = homeListState,
                )

                AppTab.LIBRARY -> LibraryScreen(
                    videos = filteredLibrary,
                    searchQuery = searchQuery,
                    sort = librarySort,
                    filter = libraryFilter,
                    isGridView = isGridView,
                    isImporting = isImporting,
                    isScanning = isScanning,
                    onSearchChange = viewModel::setSearchQuery,
                    onSortChange = viewModel::setLibrarySort,
                    onFilterChange = viewModel::setLibraryFilter,
                    onToggleView = viewModel::toggleGridView,
                    onScanClick = requestScanDeviceVideos,
                    onImportClick = openVideoImporter,
                    onAddStreamClick = { showAddStreamDialog = true },
                    onPlayVideo = { viewModel.playVideo(it, queue = filteredLibrary) },
                    onOpenDetail = { viewModel.openVideoDetail(it.uriString) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    gridState = libraryGridState,
                    listState = libraryListState,
                )

                AppTab.PLAYLISTS -> PlaylistsScreen(
                    playlists = playlists,
                    allVideos = allVideos,
                    selectedPlaylistId = selectedPlaylistId,
                    repeatMode = playerSession.repeatMode,
                    onSelectPlaylist = viewModel::openPlaylist,
                    onClosePlaylist = viewModel::closePlaylist,
                    onCreatePlaylist = viewModel::createPlaylist,
                    onRenamePlaylist = viewModel::renamePlaylist,
                    onDeletePlaylist = viewModel::deletePlaylist,
                    onAddVideoToPlaylist = viewModel::addVideoToPlaylist,
                    onRemoveVideoFromPlaylist = viewModel::removeVideoFromPlaylist,
                    onMoveVideo = viewModel::movePlaylistItem,
                    onPlayPlaylist = viewModel::playPlaylist,
                    onPlayVideoInPlaylist = { v, list -> viewModel.playVideo(v, queue = list, startAtMs = 0L) },
                    onCycleRepeat = viewModel::cycleRepeatMode,
                    listState = playlistsListState,
                )

                AppTab.SETTINGS -> SettingsScreen(
                    preferences = preferences,
                    totalVideos = allVideos.size,
                    totalBytes = allVideos.sumOf { it.fileSizeBytes },
                    onDecoderModeChange = viewModel::setDecoderMode,
                    onAutoPlayChange = viewModel::setAutoPlayNext,
                    onRememberSpeedChange = viewModel::setRememberSpeed,
                    onResumeAutoChange = viewModel::setResumeAutomatically,
                    onSkipSecondsChange = viewModel::setSkipSeconds,
                    onSubtitleStyleChange = viewModel::updateSubtitleStyle,
                    onOpenEqualizer = { showGlobalEqSheet = true },
                    onClearHistory = viewModel::clearPlaybackHistory,
                    listState = settingsListState,
                )
            }
        }

        // Floating frosted-glass bottom pill nav bar (hidden during detail/player)
        AnimatedVisibility(
            visible = detailVideo == null && !playerSession.isPlayerOpen,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            FloatingBottomNavBar(
                selectedTab = selectedTab,
                onSelectTab = viewModel::selectTab,
            )
        }

        // Video Detail Frosted Overlay Sheet Screen
        AnimatedVisibility(
            visible = detailVideo != null && !playerSession.isPlayerOpen,
            enter = fadeIn() + slideInVertically { it / 6 },
            exit = fadeOut() + slideOutVertically { it / 6 },
        ) {
            detailVideo?.let { video ->
                VideoDetailScreen(
                    video = video,
                    chapters = detailChapters,
                    playlists = playlists,
                    onBack = viewModel::closeVideoDetail,
                    onPlay = { startAt -> viewModel.playVideo(video, startAtMs = startAt) },
                    onToggleFavorite = { viewModel.toggleFavorite(video) },
                    onUpdateNotes = { viewModel.updateVideoNotes(video.uriString, it) },
                    onUpdateMeta = { t, c -> viewModel.updateVideoMeta(video.uriString, t, c) },
                    onAddToPlaylist = { plId -> viewModel.addVideoToPlaylist(plId, video.uriString) },
                    onAddChapter = { title, ts -> viewModel.addChapter(video.uriString, title, ts) },
                    onDeleteChapter = viewModel::deleteChapter,
                    onDeleteVideo = { viewModel.deleteVideo(video) },
                )
            }
        }

        // Fullscreen Media3 ExoPlayer Screen
        AnimatedVisibility(
            visible = playerSession.isPlayerOpen,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            VideoPlayerScreen(
                exoPlayer = viewModel.playerManager.playerOrNull,
                session = playerSession,
                engine = engineState,
                chapters = activeChapters,
                eqState = eqState,
                eqPresets = eqPresets,
                subtitleStyle = preferences.subtitleStyle,
                skipSeconds = preferences.defaultSkipSeconds,
                onClose = viewModel::closePlayer,
                onTogglePlayPause = viewModel.playerManager::togglePlayPause,
                onSeekTo = viewModel.playerManager::seekTo,
                onSeekBy = viewModel.playerManager::seekBy,
                onStepFrame = viewModel.playerManager::stepFrame,
                onNext = viewModel::playNextInQueue,
                onPrevious = viewModel::playPreviousInQueue,
                onSpeedChange = viewModel::setSpeed,
                onTemporarySpeed = viewModel::setTemporarySpeed,
                onCycleRepeat = viewModel::cycleRepeatMode,
                onCycleAspect = viewModel::cycleAspectMode,
                onToggleOrientation = viewModel::toggleFullscreenOrientation,
                onEnterPip = onEnterPip,
                onToggleFavorite = { playerSession.activeVideo?.let(viewModel::toggleFavorite) },
                onToggleLock = viewModel::toggleControlsLocked,
                onSetPointA = viewModel::setAbPointA,
                onSetPointB = viewModel::setAbPointB,
                onClearAbLoop = viewModel::clearAbLoop,
                onSelectAudio = viewModel.playerManager::selectAudioTrack,
                onSelectEmbeddedSub = viewModel.playerManager::selectEmbeddedSubtitleTrack,
                onLoadExternalSub = openSubtitleImporter,
                onToggleExternalSub = viewModel::toggleExternalSubtitles,
                onClearExternalSub = viewModel::clearExternalSubtitle,
                onAdjustSubOffset = viewModel::adjustSubtitleOffset,
                onResetSubOffset = { viewModel.setSubtitleOffset(0L) },
                onSubtitleStyleChange = viewModel::updateSubtitleStyle,
                onEqEnabled = viewModel::setEqEnabled,
                onEqBand = viewModel::setEqBand,
                onBassBoost = viewModel::setBassBoost,
                onVolumeBoost = viewModel::setVolumeBoost,
                onSelectPreset = viewModel::applyEqPreset,
                onSaveCustomPreset = viewModel::saveCurrentAsCustomPreset,
                onDeleteCustomPreset = viewModel::deleteCustomPreset,
                onAddChapterAtCurrent = viewModel::addChapterAtCurrent,
                onScrubPreview = viewModel::requestScrubPreview,
                onClearScrubPreview = viewModel::clearScrubPreview,
                onRetryWithFfmpeg = {
                    viewModel.playerManager.retryWithFfmpeg(engineState.positionMs)
                },
                onSwitchDecoderMode = viewModel::setDecoderMode,
            )
        }

        // Subtle Floating Toast Banner
        AnimatedVisibility(
            visible = toastMessage != null && !playerSession.isInPipMode,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (playerSession.isPlayerOpen) 24.dp else 94.dp, start = 20.dp, end = 20.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = FrostedEspressoStrong,
                border = BorderStroke(0.75.dp, BurntOrangeSoft),
                shadowElevation = 10.dp,
            ) {
                Text(
                    text = toastMessage.orEmpty(),
                    style = MaterialTheme.typography.labelLarge.copy(color = EspressoInk),
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
                )
            }
        }
    }

    if (showAddStreamDialog) {
        AddStreamDialog(
            onDismiss = { showAddStreamDialog = false },
            onAddStream = { url, title, autoPlay ->
                showAddStreamDialog = false
                viewModel.importStreamAndMaybePlay(url, title, autoPlay)
            },
        )
    }

    if (showGlobalEqSheet) {
        EqualizerBottomSheet(
            eqState = eqState,
            presets = eqPresets,
            onDismiss = { showGlobalEqSheet = false },
            onToggleEnabled = viewModel::setEqEnabled,
            onBandChange = viewModel::setEqBand,
            onBassBoostChange = viewModel::setBassBoost,
            onVolumeBoostChange = viewModel::setVolumeBoost,
            onSelectPreset = viewModel::applyEqPreset,
            onSaveCustomPreset = viewModel::saveCurrentAsCustomPreset,
            onDeleteCustomPreset = viewModel::deleteCustomPreset,
        )
    }
}
