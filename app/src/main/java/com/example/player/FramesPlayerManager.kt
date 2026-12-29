package com.example.player

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.annotation.OptIn
import androidx.compose.runtime.Immutable
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import com.example.data.model.AudioTrackOption
import com.example.data.model.DecoderMode
import com.example.data.model.EqualizerState
import com.example.data.model.PlayerErrorInfo
import com.example.data.model.RepeatMode
import com.example.data.model.SubtitleTrackOption
import com.example.data.model.VideoFormatUtils
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.NextRenderersFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

@Immutable
data class EnginePlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isEnded: Boolean = false,
    val positionMs: Long = 0L,
    val bufferedPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val videoWidth: Int = 0,
    val videoHeight: Int = 0,
    val frameRate: Float = 24f,
    val bitrateBps: Long = 0L,
    val videoCodec: String? = null,
    val audioTracks: List<AudioTrackOption> = emptyList(),
    val subtitleTracks: List<SubtitleTrackOption> = emptyList(),
    val subtitlesDisabled: Boolean = false,
    val activeDecoderMode: DecoderMode = DecoderMode.AUTO,
    val errorInfo: PlayerErrorInfo? = null,
    val hardwareEqAvailable: Boolean = true,
)

@OptIn(UnstableApi::class)
class FramesPlayerManager(
    private val context: Context,
    private val onVideoEnded: () -> Unit,
    private val onTracksUpdated: (audioCount: Int, subCount: Int, w: Int, h: Int, codec: String?, fps: Float, bitrate: Long) -> Unit,
) {
    private val eqController = AudioEqualizerController()
    private var trackSelector: DefaultTrackSelector? = null
    private var exoPlayer: ExoPlayer? = null
    private var currentUriString: String? = null
    private var latestEqState: EqualizerState = EqualizerState()

    private val _state = MutableStateFlow(EnginePlaybackState())
    val state: StateFlow<EnginePlaybackState> = _state.asStateFlow()

    val playerOrNull: ExoPlayer?
        get() = exoPlayer

    fun ensurePlayer(mode: DecoderMode): ExoPlayer {
        val existing = exoPlayer
        if (existing != null && _state.value.activeDecoderMode == mode) {
            return existing
        }

        val previousPosition = existing?.currentPosition ?: 0L
        val previousSpeed = existing?.playbackParameters?.speed ?: _state.value.playbackSpeed
        val previousPlayWhenReady = existing?.playWhenReady ?: true
        val previousUri = currentUriString
        releasePlayerOnly()

        val selector = DefaultTrackSelector(context)
        trackSelector = selector

        val renderersFactory = createRenderersFactory(mode)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()

        val player = ExoPlayer.Builder(context, renderersFactory)
            .setTrackSelector(selector)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setSeekBackIncrementMs(10_000L)
            .setSeekForwardIncrementMs(10_000L)
            .build()

        player.playbackParameters = PlaybackParameters(previousSpeed)
        player.addListener(playerListener)
        player.addAnalyticsListener(analyticsListener)
        exoPlayer = player

        _state.update { it.copy(activeDecoderMode = mode, errorInfo = null) }

        if (previousUri != null) {
            loadMedia(previousUri, startPositionMs = previousPosition, autoPlay = previousPlayWhenReady)
        }
        return player
    }

    private fun createRenderersFactory(mode: DecoderMode): DefaultRenderersFactory {
        val extensionMode = when (mode) {
            DecoderMode.AUTO -> DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON
            DecoderMode.PREFER_FFMPEG -> DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER
            DecoderMode.HARDWARE_ONLY -> DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF
        }
        return try {
            NextRenderersFactory(context).apply {
                setExtensionRendererMode(extensionMode)
                setEnableDecoderFallback(true)
            }
        } catch (t: Throwable) {
            Log.w("FramesPlayer", "NextRenderersFactory unavailable, using DefaultRenderersFactory", t)
            DefaultRenderersFactory(context).apply {
                setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF)
                setEnableDecoderFallback(true)
            }
        }
    }

    fun loadMedia(
        uriString: String,
        startPositionMs: Long = 0L,
        autoPlay: Boolean = true,
        speed: Float = _state.value.playbackSpeed,
        mode: DecoderMode = _state.value.activeDecoderMode,
    ) {
        currentUriString = uriString
        val player = ensurePlayer(mode)
        _state.update {
            it.copy(
                errorInfo = null,
                isEnded = false,
                isBuffering = true,
                positionMs = startPositionMs.coerceAtLeast(0L),
            )
        }
        val mediaItem = MediaItem.Builder()
            .setUri(Uri.parse(uriString))
            .build()
        player.setMediaItem(mediaItem, startPositionMs.coerceAtLeast(0L))
        player.playbackParameters = PlaybackParameters(speed.coerceIn(0.25f, 3.0f))
        player.playWhenReady = autoPlay
        player.prepare()
    }

    fun retryWithFfmpeg(resumePositionMs: Long) {
        val uri = currentUriString ?: return
        loadMedia(
            uriString = uri,
            startPositionMs = resumePositionMs,
            autoPlay = true,
            mode = DecoderMode.PREFER_FFMPEG,
        )
    }

    fun play() {
        exoPlayer?.let {
            if (it.playbackState == Player.STATE_ENDED) it.seekTo(0L)
            it.play()
        }
    }

    fun pause() {
        exoPlayer?.pause()
    }

    fun togglePlayPause() {
        exoPlayer?.let {
            if (it.isPlaying) it.pause() else play()
        }
    }

    fun seekTo(positionMs: Long) {
        val player = exoPlayer ?: return
        val max = player.duration.takeIf { it > 0L } ?: Long.MAX_VALUE
        val target = positionMs.coerceIn(0L, max)
        player.seekTo(target)
        _state.update { it.copy(positionMs = target, isEnded = false) }
    }

    fun seekBy(deltaMs: Long) {
        val player = exoPlayer ?: return
        seekTo(player.currentPosition + deltaMs)
    }

    fun stepFrame(forward: Boolean) {
        val player = exoPlayer ?: return
        player.pause()
        val fps = _state.value.frameRate.takeIf { it in 10f..144f } ?: 24f
        val frameMs = (1000f / fps).toLong().coerceAtLeast(16L)
        val delta = if (forward) frameMs else -frameMs
        seekTo(player.currentPosition + delta)
    }

    fun setSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.25f, 3.0f)
        exoPlayer?.playbackParameters = PlaybackParameters(clamped)
        _state.update { it.copy(playbackSpeed = clamped) }
    }

    fun setRepeatMode(repeatMode: RepeatMode) {
        exoPlayer?.repeatMode = repeatMode.toMedia3Mode()
    }

    fun selectAudioTrack(option: AudioTrackOption) {
        val player = exoPlayer ?: return
        val groups = player.currentTracks.groups
        if (option.groupIndex !in groups.indices) return
        val group = groups[option.groupIndex]
        val params = player.trackSelectionParameters
            .buildUpon()
            .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, option.trackIndex))
            .build()
        player.trackSelectionParameters = params
    }

    fun selectEmbeddedSubtitleTrack(option: SubtitleTrackOption?) {
        val player = exoPlayer ?: return
        val builder = player.trackSelectionParameters.buildUpon()
        if (option == null) {
            builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            _state.update { it.copy(subtitlesDisabled = true) }
        } else {
            val groups = player.currentTracks.groups
            if (option.groupIndex in groups.indices) {
                val group = groups[option.groupIndex]
                builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                builder.setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, option.trackIndex))
                _state.update { it.copy(subtitlesDisabled = false) }
            }
        }
        player.trackSelectionParameters = builder.build()
    }

    fun disableEmbeddedSubtitlesForExternal() {
        val player = exoPlayer ?: return
        player.trackSelectionParameters = player.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            .build()
        _state.update { it.copy(subtitlesDisabled = true) }
    }

    fun applyEqualizerState(eqState: EqualizerState) {
        latestEqState = eqState
        val sessionId = exoPlayer?.audioSessionId ?: 0
        if (sessionId > 0) {
            val available = eqController.attachToSession(sessionId, eqState)
            _state.update { it.copy(hardwareEqAvailable = available) }
        }
    }

    fun pollProgress() {
        val player = exoPlayer ?: return
        val duration = player.duration.takeIf { it != C.TIME_UNSET && it > 0L } ?: _state.value.durationMs
        _state.update {
            it.copy(
                positionMs = player.currentPosition.coerceAtLeast(0L),
                bufferedPositionMs = player.bufferedPosition.coerceAtLeast(0L),
                durationMs = duration,
                isPlaying = player.isPlaying,
            )
        }
    }

    fun releasePlayerOnly() {
        eqController.release()
        exoPlayer?.removeListener(playerListener)
        exoPlayer?.removeAnalyticsListener(analyticsListener)
        exoPlayer?.release()
        exoPlayer = null
        trackSelector = null
    }

    fun releaseAll() {
        currentUriString = null
        releasePlayerOnly()
    }

    private val analyticsListener = object : AnalyticsListener {
        override fun onAudioSessionIdChanged(eventTime: AnalyticsListener.EventTime, audioSessionId: Int) {
            if (audioSessionId > 0) {
                val ok = eqController.attachToSession(audioSessionId, latestEqState)
                _state.update { it.copy(hardwareEqAvailable = ok) }
            }
        }
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying) }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val player = exoPlayer ?: return
            val duration = player.duration.takeIf { it != C.TIME_UNSET && it > 0L } ?: 0L
            when (playbackState) {
                Player.STATE_BUFFERING -> _state.update { it.copy(isBuffering = true, durationMs = duration) }
                Player.STATE_READY -> {
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isEnded = false,
                            durationMs = duration,
                            errorInfo = null,
                        )
                    }
                    if (player.audioSessionId > 0) {
                        val ok = eqController.attachToSession(player.audioSessionId, latestEqState)
                        _state.update { it.copy(hardwareEqAvailable = ok) }
                    }
                }
                Player.STATE_ENDED -> {
                    _state.update { it.copy(isBuffering = false, isPlaying = false, isEnded = true, durationMs = duration) }
                    onVideoEnded()
                }
                Player.STATE_IDLE -> _state.update { it.copy(isBuffering = false) }
            }
        }

        override fun onVideoSizeChanged(videoSize: VideoSize) {
            if (videoSize.width > 0 && videoSize.height > 0) {
                _state.update { it.copy(videoWidth = videoSize.width, videoHeight = videoSize.height) }
            }
        }

        override fun onTracksChanged(tracks: Tracks) {
            val audioList = mutableListOf<AudioTrackOption>()
            val subList = mutableListOf<SubtitleTrackOption>()
            var videoCodec: String? = _state.value.videoCodec
            var fps = _state.value.frameRate
            var bitrate = _state.value.bitrateBps
            var width = _state.value.videoWidth
            var height = _state.value.videoHeight

            tracks.groups.forEachIndexed { groupIdx, group ->
                when (group.type) {
                    C.TRACK_TYPE_VIDEO -> {
                        for (i in 0 until group.length) {
                            if (group.isTrackSelected(i) || videoCodec == null) {
                                val fmt = group.getTrackFormat(i)
                                videoCodec = VideoFormatUtils.humanizeCodec(fmt.sampleMimeType ?: fmt.codecs)
                                if (fmt.frameRate != Format.NO_VALUE.toFloat() && fmt.frameRate > 0f) {
                                    fps = fmt.frameRate
                                }
                                if (fmt.bitrate != Format.NO_VALUE && fmt.bitrate > 0) {
                                    bitrate = fmt.bitrate.toLong()
                                }
                                if (fmt.width > 0) width = fmt.width
                                if (fmt.height > 0) height = fmt.height
                            }
                        }
                    }
                    C.TRACK_TYPE_AUDIO -> {
                        for (i in 0 until group.length) {
                            val fmt = group.getTrackFormat(i)
                            val lang = fmt.language?.let { Locale.forLanguageTag(it).displayLanguage }
                                ?.takeIf { it.isNotBlank() } ?: "Track ${audioList.size + 1}"
                            val codec = VideoFormatUtils.humanizeCodec(fmt.sampleMimeType ?: fmt.codecs)
                            val channels = fmt.channelCount.takeIf { it > 0 } ?: 2
                            val label = fmt.label?.takeIf { it.isNotBlank() }
                                ?: "$lang • $codec ${if (channels >= 6) "5.1" else "${channels}.0"}"
                            audioList.add(
                                AudioTrackOption(
                                    groupIndex = groupIdx,
                                    trackIndex = i,
                                    label = label,
                                    language = lang,
                                    codec = codec,
                                    channels = channels,
                                    sampleRateHz = fmt.sampleRate.takeIf { it > 0 } ?: 48000,
                                    isSelected = group.isTrackSelected(i),
                                    isSupported = group.isTrackSupported(i),
                                )
                            )
                        }
                    }
                    C.TRACK_TYPE_TEXT -> {
                        for (i in 0 until group.length) {
                            val fmt = group.getTrackFormat(i)
                            val lang = fmt.language?.let { Locale.forLanguageTag(it).displayLanguage }
                                ?.takeIf { it.isNotBlank() } ?: "Sub ${subList.size + 1}"
                            val formatName = VideoFormatUtils.humanizeCodec(fmt.sampleMimeType ?: fmt.codecs)
                            val label = fmt.label?.takeIf { it.isNotBlank() } ?: "$lang ($formatName)"
                            subList.add(
                                SubtitleTrackOption(
                                    groupIndex = groupIdx,
                                    trackIndex = i,
                                    label = label,
                                    language = lang,
                                    format = formatName,
                                    isSelected = group.isTrackSelected(i),
                                    isSupported = group.isTrackSupported(i),
                                )
                            )
                        }
                    }
                }
            }

            _state.update {
                it.copy(
                    audioTracks = audioList,
                    subtitleTracks = subList,
                    videoCodec = videoCodec,
                    frameRate = fps,
                    bitrateBps = bitrate,
                    videoWidth = width,
                    videoHeight = height,
                )
            }
            onTracksUpdated(audioList.size, subList.size, width, height, videoCodec, fps, bitrate)
        }

        override fun onPlayerError(error: PlaybackException) {
            val codeName = PlaybackException.getErrorCodeName(error.errorCode)
            val isCodecError = error.errorCode in listOf(
                PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
                PlaybackException.ERROR_CODE_DECODING_FAILED,
                PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED,
                PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES,
                PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED,
            )
            val canRetry = _state.value.activeDecoderMode != DecoderMode.PREFER_FFMPEG
            val friendlyTitle = when {
                isCodecError -> "Codec Not Supported by Hardware"
                error.errorCode == PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND -> "Video File Unavailable"
                error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED -> "Stream Connection Failed"
                else -> "Playback Interrupted"
            }
            val friendlyMessage = when {
                isCodecError -> "Your device's hardware decoder couldn't decode this track (${error.localizedMessage ?: codeName}). Try switching to the FFmpeg software engine."
                error.errorCode == PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND -> "Permission may have expired or the file was moved. Re-import this video from your library."
                else -> error.localizedMessage ?: "An unexpected playback error occurred ($codeName)."
            }
            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorInfo = PlayerErrorInfo(
                        title = friendlyTitle,
                        message = friendlyMessage,
                        errorCodeName = codeName,
                        codecHint = _state.value.videoCodec,
                        canRetryWithFfmpeg = canRetry,
                    ),
                )
            }
        }
    }
}
