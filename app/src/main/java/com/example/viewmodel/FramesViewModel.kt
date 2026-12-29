package com.example.viewmodel

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ChapterEntity
import com.example.data.local.EqPresetEntity
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistItemEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.VideoEntity
import com.example.data.model.AppPreferences
import com.example.data.model.AspectMode
import com.example.data.model.DecoderMode
import com.example.data.model.EqualizerState
import com.example.data.model.LibraryFilter
import com.example.data.model.LibrarySort
import com.example.data.model.RepeatMode
import com.example.data.model.SubtitleCue
import com.example.data.model.SubtitleStylePrefs
import com.example.data.repository.FramesRepository
import com.example.player.EnginePlaybackState
import com.example.player.FramesPlayerManager
import com.example.util.SubtitleParser
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class AppTab { HOME, LIBRARY, PLAYLISTS, SETTINGS }

@Immutable
data class PlaylistWithVideos(
    val playlist: PlaylistEntity,
    val videos: List<VideoEntity>,
)

@Immutable
data class PlayerSessionUiState(
    val activeVideo: VideoEntity? = null,
    val queue: List<VideoEntity> = emptyList(),
    val queueIndex: Int = -1,
    val isPlayerOpen: Boolean = false,
    val isFullscreenLandscape: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val shuffleEnabled: Boolean = false,
    val aspectMode: AspectMode = AspectMode.FIT,
    val abLoopStartMs: Long? = null,
    val abLoopEndMs: Long? = null,
    val externalSubCues: List<SubtitleCue> = emptyList(),
    val externalSubName: String? = null,
    val subtitleOffsetMs: Long = 0L,
    val showExternalSubtitles: Boolean = true,
    val activeSubtitleText: String? = null,
    val isInPipMode: Boolean = false,
    val scrubPreviewBitmap: Bitmap? = null,
    val controlsLocked: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class FramesViewModel(application: Application) : AndroidViewModel(application) {
    val repository = FramesRepository(application)
    val prefsRepository = PreferencesRepository(application)

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _detailVideoUri = MutableStateFlow<String?>(null)
    val detailVideoUri: StateFlow<String?> = _detailVideoUri.asStateFlow()

    private val _selectedPlaylistId = MutableStateFlow<Long?>(null)
    val selectedPlaylistId: StateFlow<Long?> = _selectedPlaylistId.asStateFlow()

    // Library search, sort, filter, view mode
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _librarySort = MutableStateFlow(LibrarySort.RECENT)
    val librarySort: StateFlow<LibrarySort> = _librarySort.asStateFlow()

    private val _libraryFilter = MutableStateFlow(LibraryFilter.ALL)
    val libraryFilter: StateFlow<LibraryFilter> = _libraryFilter.asStateFlow()

    private val _isGridView = MutableStateFlow(true)
    val isGridView: StateFlow<Boolean> = _isGridView.asStateFlow()

    private val _isImporting = MutableStateFlow(false)
    val isImporting: StateFlow<Boolean> = _isImporting.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Preferences
    val preferences: StateFlow<AppPreferences> = prefsRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppPreferences())

    // Database Flows
    val allVideos: StateFlow<List<VideoEntity>> = repository.allVideos
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val favorites: StateFlow<List<VideoEntity>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val recentlyPlayed: StateFlow<List<VideoEntity>> = repository.recentlyPlayed
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val eqPresets: StateFlow<List<EqPresetEntity>> = repository.allEqPresets
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val detailVideo: StateFlow<VideoEntity?> = _detailVideoUri
        .flatMapLatest { uri -> if (uri == null) flowOf(null) else repository.observeVideo(uri) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val detailChapters: StateFlow<List<ChapterEntity>> = _detailVideoUri
        .flatMapLatest { uri -> if (uri == null) flowOf(emptyList()) else repository.observeChapters(uri) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlistsWithVideos: StateFlow<List<PlaylistWithVideos>> = combine(
        repository.allPlaylists,
        repository.allPlaylistItems,
        allVideos,
    ) { playlists, items, videos ->
        val videoMap = videos.associateBy { it.uriString }
        val itemsByPlaylist = items.groupBy { it.playlistId }
        playlists.map { pl ->
            val ordered = itemsByPlaylist[pl.id]
                .orEmpty()
                .sortedBy { it.position }
                .mapNotNull { videoMap[it.videoUri] }
            PlaylistWithVideos(pl, ordered)
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val filteredLibraryVideos: StateFlow<List<VideoEntity>> = combine(
        allVideos,
        _searchQuery,
        _librarySort,
        _libraryFilter,
    ) { videos, query, sort, filter ->
        val q = query.trim().lowercase()
        val filtered = videos.filter { v ->
            val matchesQuery = q.isEmpty() ||
                v.title.lowercase().contains(q) ||
                v.format.lowercase().contains(q) ||
                v.collection.lowercase().contains(q) ||
                v.videoCodec.orEmpty().lowercase().contains(q)
            val matchesFilter = when (filter) {
                LibraryFilter.ALL -> true
                LibraryFilter.MKV -> v.format.equals("MKV", ignoreCase = true)
                LibraryFilter.MP4_MOV -> v.format in listOf("MP4", "MOV")
                LibraryFilter.WEBM_AVI -> v.format in listOf("WEBM", "AVI", "FLV", "WMV", "TS")
                LibraryFilter.FAVORITES -> v.isFavorite
                LibraryFilter.UNWATCHED -> !v.isWatched
            }
            matchesQuery && matchesFilter
        }
        when (sort) {
            LibrarySort.RECENT -> filtered.sortedByDescending { maxOf(it.lastPlayedAt, it.dateAdded) }
            LibrarySort.TITLE -> filtered.sortedBy { it.title.lowercase() }
            LibrarySort.DURATION -> filtered.sortedByDescending { it.durationMs }
            LibrarySort.SIZE -> filtered.sortedByDescending { it.fileSizeBytes }
            LibrarySort.PROGRESS -> filtered.sortedByDescending { it.progressFraction }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Equalizer state
    private val _eqState = MutableStateFlow(EqualizerState())
    val eqState: StateFlow<EqualizerState> = _eqState.asStateFlow()

    // Player engine & session
    private val _playerSession = MutableStateFlow(PlayerSessionUiState())
    val playerSession: StateFlow<PlayerSessionUiState> = _playerSession.asStateFlow()

    val activeVideoChapters: StateFlow<List<ChapterEntity>> = _playerSession
        .flatMapLatest { s ->
            val uri = s.activeVideo?.uriString
            if (uri == null) flowOf(emptyList()) else repository.observeChapters(uri)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playerManager = FramesPlayerManager(
        context = application,
        onVideoEnded = { handleVideoEnded() },
        onTracksUpdated = { audioCount, subCount, w, h, codec, fps, bitrate ->
            val active = _playerSession.value.activeVideo ?: return@FramesPlayerManager
            viewModelScope.launch {
                repository.updateStreamTelemetry(active.uriString, audioCount, subCount, w, h, codec, fps, bitrate)
            }
        },
    )

    val engineState: StateFlow<EnginePlaybackState> = playerManager.state

    private var progressTickerJob: Job? = null
    private var scrubPreviewJob: Job? = null
    private var lastSavedAtMs: Long = 0L

    init {
        startProgressTicker()
    }

    private fun startProgressTicker() {
        progressTickerJob?.cancel()
        progressTickerJob = viewModelScope.launch {
            while (isActive) {
                val session = _playerSession.value
                if (session.isPlayerOpen && session.activeVideo != null) {
                    playerManager.pollProgress()
                    val eng = playerManager.state.value

                    // A-B repeat loop enforcement
                    val loopA = session.abLoopStartMs
                    val loopB = session.abLoopEndMs
                    if (loopA != null && loopB != null && loopB > loopA + 300L && eng.positionMs >= loopB) {
                        playerManager.seekTo(loopA)
                    }

                    // External subtitle cue sync
                    if (session.showExternalSubtitles && session.externalSubCues.isNotEmpty()) {
                        val cueText = SubtitleParser.findActiveCueText(
                            cues = session.externalSubCues,
                            positionMs = eng.positionMs,
                            offsetMs = session.subtitleOffsetMs,
                        )
                        if (cueText != session.activeSubtitleText) {
                            _playerSession.update { it.copy(activeSubtitleText = cueText) }
                        }
                    } else if (session.activeSubtitleText != null) {
                        _playerSession.update { it.copy(activeSubtitleText = null) }
                    }

                    // Persist progress every 4 seconds while playing
                    val now = System.currentTimeMillis()
                    if (eng.isPlaying && eng.positionMs > 0L && now - lastSavedAtMs > 4000L) {
                        lastSavedAtMs = now
                        repository.updateProgress(session.activeVideo.uriString, eng.positionMs, eng.durationMs)
                    }
                }
                delay(120L)
            }
        }
    }

    // Navigation
    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun openVideoDetail(uriString: String) {
        _detailVideoUri.value = uriString
    }

    fun closeVideoDetail() {
        _detailVideoUri.value = null
    }

    fun openPlaylist(playlistId: Long) {
        _selectedPlaylistId.value = playlistId
    }

    fun closePlaylist() {
        _selectedPlaylistId.value = null
    }

    // Library controls
    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setLibrarySort(sort: LibrarySort) { _librarySort.value = sort }
    fun setLibraryFilter(filter: LibraryFilter) { _libraryFilter.value = filter }
    fun toggleGridView() { _isGridView.value = !_isGridView.value }
    fun clearToast() { _toastMessage.value = null }
    fun showToast(msg: String) { _toastMessage.value = msg }

    fun importLocalVideos(uris: List<Uri>, collection: String = "Local Library") {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _isImporting.value = true
            try {
                val imported = repository.importLocalVideos(uris, collection)
                _toastMessage.value = if (imported.size == 1) {
                    "Added \"${imported.first().title}\""
                } else {
                    "Added ${imported.size} videos to library"
                }
            } finally {
                _isImporting.value = false
            }
        }
    }

    fun scanDeviceVideos(silentIfEmpty: Boolean = false) {
        if (_isScanning.value) return
        viewModelScope.launch {
            _isScanning.value = true
            try {
                val added = repository.scanDeviceVideos()
                when {
                    added == 1 -> _toastMessage.value = "Found 1 new video"
                    added > 1 -> _toastMessage.value = "Found $added new videos"
                    !silentIfEmpty -> _toastMessage.value = "All device folders are up to date"
                }
            } finally {
                _isScanning.value = false
            }
        }
    }

    fun importStreamAndMaybePlay(url: String, title: String?, autoPlay: Boolean) {
        if (url.isBlank()) return
        viewModelScope.launch {
            _isImporting.value = true
            try {
                val video = repository.importStreamUrl(url.trim(), title?.trim(), collection = "Streams")
                _toastMessage.value = "Stream added: ${video.title}"
                if (autoPlay) playVideo(video)
            } finally {
                _isImporting.value = false
            }
        }
    }

    fun handleIncomingViewIntent(intent: Intent?) {
        val uri = intent?.data ?: return
        if (intent.action == Intent.ACTION_VIEW) {
            viewModelScope.launch {
                val imported = repository.importLocalVideos(listOf(uri), collection = "Opened")
                imported.firstOrNull()?.let { playVideo(it) }
            }
        }
    }

    // Playback operations
    fun playVideo(
        video: VideoEntity,
        queue: List<VideoEntity> = emptyList(),
        startAtMs: Long? = null,
    ) {
        viewModelScope.launch {
            val fresh = repository.getVideo(video.uriString) ?: video
            val prefs = preferences.value
            val effectiveQueue = if (queue.isNotEmpty()) queue else allVideos.value.ifEmpty { listOf(fresh) }
            val index = effectiveQueue.indexOfFirst { it.uriString == fresh.uriString }.coerceAtLeast(0)

            val resumePos = when {
                startAtMs != null -> startAtMs
                prefs.resumeAutomatically && fresh.hasResumeProgress -> fresh.lastPositionMs
                else -> 0L
            }
            val startSpeed = if (prefs.rememberSpeed) prefs.defaultSpeed else 1.0f

            // Load persisted external subtitle if present, or auto-match sibling subtitle in the same folder
            var parsedCues: List<SubtitleCue> = emptyList()
            var effectiveSubName: String? = fresh.externalSubtitleName
            var autoMatchedLabel: String? = null
            if (!fresh.externalSubtitleUri.isNullOrBlank()) {
                parsedCues = SubtitleParser.parseFromUri(
                    getApplication(),
                    Uri.parse(fresh.externalSubtitleUri),
                    fresh.externalSubtitleName,
                )
            } else {
                val matched = repository.findMatchingSubtitleForVideo(fresh)
                if (matched != null) {
                    val (subUri, subName) = matched
                    val cues = SubtitleParser.parseFromUri(getApplication(), subUri, subName)
                    if (cues.isNotEmpty()) {
                        parsedCues = cues
                        effectiveSubName = subName
                        autoMatchedLabel = subName
                        repository.setExternalSubtitle(fresh.uriString, subUri.toString(), subName)
                    }
                }
            }

            _playerSession.value = PlayerSessionUiState(
                activeVideo = fresh,
                queue = effectiveQueue,
                queueIndex = index,
                isPlayerOpen = true,
                isFullscreenLandscape = false,
                repeatMode = _playerSession.value.repeatMode,
                shuffleEnabled = _playerSession.value.shuffleEnabled,
                aspectMode = _playerSession.value.aspectMode,
                externalSubCues = parsedCues,
                externalSubName = effectiveSubName,
                subtitleOffsetMs = fresh.subtitleOffsetMs,
                showExternalSubtitles = parsedCues.isNotEmpty(),
            )

            repository.recordPlaybackStart(fresh.uriString)
            playerManager.loadMedia(
                uriString = fresh.uriString,
                startPositionMs = resumePos,
                autoPlay = true,
                speed = startSpeed,
                mode = prefs.decoderMode,
            )
            if (parsedCues.isNotEmpty()) {
                playerManager.disableEmbeddedSubtitlesForExternal()
            }
            if (autoMatchedLabel != null) {
                _toastMessage.value = "Auto-loaded $autoMatchedLabel"
            }
            playerManager.setRepeatMode(_playerSession.value.repeatMode)
            playerManager.applyEqualizerState(_eqState.value)
        }
    }

    fun playPlaylist(playlistWithVideos: PlaylistWithVideos, shuffle: Boolean = false) {
        val list = playlistWithVideos.videos
        if (list.isEmpty()) {
            _toastMessage.value = "Playlist is empty. Add videos first."
            return
        }
        val queue = if (shuffle) list.shuffled() else list
        _playerSession.update { it.copy(shuffleEnabled = shuffle) }
        playVideo(queue.first(), queue = queue, startAtMs = 0L)
    }

    fun closePlayer() {
        persistCurrentProgress()
        playerManager.pause()
        _playerSession.update {
            it.copy(
                isPlayerOpen = false,
                isFullscreenLandscape = false,
                scrubPreviewBitmap = null,
                controlsLocked = false,
            )
        }
    }

    fun persistCurrentProgress() {
        val active = _playerSession.value.activeVideo ?: return
        val eng = playerManager.state.value
        if (eng.positionMs > 0L) {
            viewModelScope.launch {
                repository.updateProgress(active.uriString, eng.positionMs, eng.durationMs)
            }
        }
    }

    fun playNextInQueue() {
        val s = _playerSession.value
        if (s.queue.isEmpty()) return
        val nextIndex = if (s.shuffleEnabled && s.queue.size > 1) {
            val candidates = s.queue.indices.filter { it != s.queueIndex }
            candidates.random()
        } else {
            s.queueIndex + 1
        }
        if (nextIndex in s.queue.indices) {
            persistCurrentProgress()
            playVideo(s.queue[nextIndex], queue = s.queue, startAtMs = 0L)
        } else if (s.repeatMode == RepeatMode.ALL) {
            persistCurrentProgress()
            playVideo(s.queue.first(), queue = s.queue, startAtMs = 0L)
        }
    }

    fun playPreviousInQueue() {
        val s = _playerSession.value
        if (playerManager.state.value.positionMs > 5000L) {
            playerManager.seekTo(0L)
            return
        }
        if (s.queue.isEmpty()) return
        val prevIndex = if (s.queueIndex > 0) s.queueIndex - 1 else s.queue.lastIndex
        persistCurrentProgress()
        playVideo(s.queue[prevIndex], queue = s.queue, startAtMs = 0L)
    }

    private fun handleVideoEnded() {
        val s = _playerSession.value
        val active = s.activeVideo
        val eng = playerManager.state.value
        if (active != null && eng.durationMs > 0L) {
            viewModelScope.launch {
                repository.updateProgress(active.uriString, eng.durationMs, eng.durationMs)
            }
        }
        if (s.repeatMode == RepeatMode.ONE) {
            playerManager.seekTo(0L)
            playerManager.play()
        } else if (preferences.value.autoPlayNext && (s.queueIndex < s.queue.lastIndex || s.repeatMode == RepeatMode.ALL)) {
            playNextInQueue()
        }
    }

    fun setSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.25f, 3.0f)
        playerManager.setSpeed(clamped)
        if (preferences.value.rememberSpeed) {
            viewModelScope.launch { prefsRepository.setDefaultSpeed(clamped) }
        }
    }

    /** Applies a transient playback speed (e.g. press-and-hold 2x) without persisting to DataStore. */
    fun setTemporarySpeed(speed: Float) {
        playerManager.setSpeed(speed.coerceIn(0.25f, 3.0f))
    }

    fun cycleRepeatMode() {
        val next = _playerSession.value.repeatMode.next()
        _playerSession.update { it.copy(repeatMode = next) }
        playerManager.setRepeatMode(next)
    }

    fun toggleShuffle() {
        _playerSession.update { it.copy(shuffleEnabled = !it.shuffleEnabled) }
    }

    fun cycleAspectMode() {
        val next = when (_playerSession.value.aspectMode) {
            AspectMode.FIT -> AspectMode.ZOOM
            AspectMode.ZOOM -> AspectMode.FILL
            AspectMode.FILL -> AspectMode.FIT
        }
        _playerSession.update { it.copy(aspectMode = next) }
    }

    fun toggleFullscreenOrientation() {
        _playerSession.update { it.copy(isFullscreenLandscape = !it.isFullscreenLandscape) }
    }

    fun setPipMode(inPip: Boolean) {
        _playerSession.update { it.copy(isInPipMode = inPip) }
    }

    fun toggleControlsLocked() {
        _playerSession.update { it.copy(controlsLocked = !it.controlsLocked) }
    }

    // A-B Repeat
    fun setAbPointA() {
        val pos = playerManager.state.value.positionMs
        _playerSession.update {
            val end = it.abLoopEndMs?.takeIf { e -> e > pos + 300L }
            it.copy(abLoopStartMs = pos, abLoopEndMs = end)
        }
    }

    fun setAbPointB() {
        val pos = playerManager.state.value.positionMs
        val start = _playerSession.value.abLoopStartMs ?: 0L
        if (pos > start + 300L) {
            _playerSession.update { it.copy(abLoopStartMs = start, abLoopEndMs = pos) }
        } else {
            _toastMessage.value = "Point B must be after Point A"
        }
    }

    fun clearAbLoop() {
        _playerSession.update { it.copy(abLoopStartMs = null, abLoopEndMs = null) }
    }

    // Subtitles
    fun loadExternalSubtitle(uri: Uri) {
        val active = _playerSession.value.activeVideo ?: return
        viewModelScope.launch {
            runCatching {
                getApplication<Application>().contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val name = repository.getFileDisplayName(uri)
            val cues = SubtitleParser.parseFromUri(getApplication(), uri, name)
            if (cues.isEmpty()) {
                _toastMessage.value = "Could not parse subtitle cues from $name"
                return@launch
            }
            repository.setExternalSubtitle(active.uriString, uri.toString(), name)
            playerManager.disableEmbeddedSubtitlesForExternal()
            _playerSession.update {
                it.copy(
                    externalSubCues = cues,
                    externalSubName = name,
                    showExternalSubtitles = true,
                )
            }
            _toastMessage.value = "Loaded ${cues.size} cues from $name"
        }
    }

    fun adjustSubtitleOffset(deltaMs: Long) {
        val next = (_playerSession.value.subtitleOffsetMs + deltaMs).coerceIn(-10_000L, 10_000L)
        setSubtitleOffset(next)
    }

    fun setSubtitleOffset(offsetMs: Long) {
        val clamped = offsetMs.coerceIn(-10_000L, 10_000L)
        _playerSession.update { it.copy(subtitleOffsetMs = clamped) }
        _playerSession.value.activeVideo?.let { active ->
            viewModelScope.launch { repository.setSubtitleOffset(active.uriString, clamped) }
        }
    }

    fun toggleExternalSubtitles(show: Boolean) {
        _playerSession.update { it.copy(showExternalSubtitles = show) }
        if (show) playerManager.disableEmbeddedSubtitlesForExternal()
    }

    fun clearExternalSubtitle() {
        val active = _playerSession.value.activeVideo ?: return
        viewModelScope.launch { repository.setExternalSubtitle(active.uriString, null, null) }
        _playerSession.update {
            it.copy(externalSubCues = emptyList(), externalSubName = null, showExternalSubtitles = false, activeSubtitleText = null)
        }
    }

    fun updateSubtitleStyle(style: SubtitleStylePrefs) {
        viewModelScope.launch { prefsRepository.updateSubtitleStyle(style) }
    }

    // Timeline scrub preview
    fun requestScrubPreview(positionMs: Long) {
        val uri = _playerSession.value.activeVideo?.uriString ?: return
        scrubPreviewJob?.cancel()
        scrubPreviewJob = viewModelScope.launch {
            delay(60L) // debounce fast dragging
            val bmp = repository.extractFramePreview(uri, positionMs)
            _playerSession.update { it.copy(scrubPreviewBitmap = bmp) }
        }
    }

    fun clearScrubPreview() {
        scrubPreviewJob?.cancel()
        _playerSession.update { it.copy(scrubPreviewBitmap = null) }
    }

    // Equalizer
    fun setEqEnabled(enabled: Boolean) {
        val next = _eqState.value.copy(isEnabled = enabled)
        _eqState.value = next
        playerManager.applyEqualizerState(next)
    }

    fun setEqBand(bandIndex: Int, gainDb: Float) {
        val current = _eqState.value.bandsDb.toMutableList()
        if (bandIndex !in current.indices) return
        current[bandIndex] = gainDb.coerceIn(-12f, 12f)
        val next = _eqState.value.copy(
            activePresetId = -1L,
            activePresetName = "Custom",
            bandsDb = current,
        )
        _eqState.value = next
        playerManager.applyEqualizerState(next)
    }

    fun setBassBoost(strength: Int) {
        val next = _eqState.value.copy(
            activePresetId = -1L,
            activePresetName = "Custom",
            bassBoostStrength = strength.coerceIn(0, 1000),
        )
        _eqState.value = next
        playerManager.applyEqualizerState(next)
    }

    fun setVolumeBoost(percent: Int) {
        val next = _eqState.value.copy(
            volumeBoostPercent = percent.coerceIn(100, 200),
        )
        _eqState.value = next
        playerManager.applyEqualizerState(next)
    }

    fun applyEqPreset(preset: EqPresetEntity) {
        val next = _eqState.value.copy(
            activePresetId = preset.id,
            activePresetName = preset.name,
            bandsDb = preset.parseBands(),
            bassBoostStrength = preset.bassBoost,
            isEnabled = true,
        )
        _eqState.value = next
        playerManager.applyEqualizerState(next)
    }

    fun saveCurrentAsCustomPreset(name: String) {
        if (name.isBlank()) return
        val cur = _eqState.value
        viewModelScope.launch {
            val id = repository.saveCustomEqPreset(name, cur.bandsDb, cur.bassBoostStrength)
            _eqState.update { it.copy(activePresetId = id, activePresetName = name.trim()) }
            _toastMessage.value = "Saved EQ preset \"$name\""
        }
    }

    fun deleteCustomPreset(id: Long) {
        viewModelScope.launch { repository.deleteCustomEqPreset(id) }
    }

    // Video mutations
    fun toggleFavorite(video: VideoEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(video.uriString, video.isFavorite)
            if (_playerSession.value.activeVideo?.uriString == video.uriString) {
                _playerSession.update {
                    it.copy(activeVideo = it.activeVideo?.copy(isFavorite = !video.isFavorite))
                }
            }
        }
    }

    fun updateVideoNotes(uri: String, notes: String) {
        viewModelScope.launch { repository.updateNotes(uri, notes) }
    }

    fun updateVideoMeta(uri: String, title: String, collection: String) {
        viewModelScope.launch {
            repository.updateTitleAndCollection(uri, title.trim(), collection.trim().ifBlank { "Local Library" })
        }
    }

    fun deleteVideo(video: VideoEntity) {
        viewModelScope.launch {
            repository.deleteVideo(video.uriString)
            if (_detailVideoUri.value == video.uriString) _detailVideoUri.value = null
            _toastMessage.value = "Removed \"${video.title}\""
        }
    }

    // Chapters
    fun addChapterAtCurrent(title: String) {
        val active = _playerSession.value.activeVideo ?: return
        val pos = playerManager.state.value.positionMs
        viewModelScope.launch {
            repository.addChapter(active.uriString, title.ifBlank { "Chapter" }, pos)
            _toastMessage.value = "Bookmark added"
        }
    }

    fun addChapter(videoUri: String, title: String, timestampMs: Long) {
        viewModelScope.launch {
            repository.addChapter(videoUri, title.ifBlank { "Bookmark" }, timestampMs)
        }
    }

    fun deleteChapter(chapterId: Long) {
        viewModelScope.launch { repository.deleteChapter(chapterId) }
    }

    // Playlists
    fun createPlaylist(name: String, description: String, accentIndex: Int) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createPlaylist(name, description, accentIndex)
            _toastMessage.value = "Created playlist \"$name\""
        }
    }

    fun renamePlaylist(playlist: PlaylistEntity, name: String, description: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.updatePlaylist(playlist.copy(name = name.trim(), description = description.trim()))
        }
    }

    fun deletePlaylist(id: Long) {
        viewModelScope.launch {
            repository.deletePlaylist(id)
            if (_selectedPlaylistId.value == id) _selectedPlaylistId.value = null
        }
    }

    fun addVideoToPlaylist(playlistId: Long, videoUri: String) {
        viewModelScope.launch {
            repository.addVideoToPlaylist(playlistId, videoUri)
            _toastMessage.value = "Added to playlist"
        }
    }

    fun removeVideoFromPlaylist(playlistId: Long, videoUri: String) {
        viewModelScope.launch { repository.removeVideoFromPlaylist(playlistId, videoUri) }
    }

    fun movePlaylistItem(playlistId: Long, currentList: List<VideoEntity>, fromIndex: Int, toIndex: Int) {
        if (fromIndex !in currentList.indices || toIndex !in currentList.indices) return
        val mutable = currentList.map { it.uriString }.toMutableList()
        val item = mutable.removeAt(fromIndex)
        mutable.add(toIndex, item)
        viewModelScope.launch { repository.reorderPlaylist(playlistId, mutable) }
    }

    // Settings
    fun setDecoderMode(mode: DecoderMode) {
        viewModelScope.launch {
            prefsRepository.setDecoderMode(mode)
            if (_playerSession.value.isPlayerOpen && _playerSession.value.activeVideo != null) {
                playerManager.loadMedia(
                    uriString = _playerSession.value.activeVideo!!.uriString,
                    startPositionMs = playerManager.state.value.positionMs,
                    autoPlay = playerManager.state.value.isPlaying,
                    mode = mode,
                )
            }
        }
    }

    fun setAutoPlayNext(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setAutoPlayNext(enabled) }
    }

    fun setRememberSpeed(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setRememberSpeed(enabled) }
    }

    fun setResumeAutomatically(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setResumeAutomatically(enabled) }
    }

    fun setSkipSeconds(seconds: Int) {
        viewModelScope.launch { prefsRepository.setSkipSeconds(seconds) }
    }

    fun clearPlaybackHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _toastMessage.value = "Playback history cleared"
        }
    }

    override fun onCleared() {
        progressTickerJob?.cancel()
        scrubPreviewJob?.cancel()
        playerManager.releaseAll()
        super.onCleared()
    }
}
