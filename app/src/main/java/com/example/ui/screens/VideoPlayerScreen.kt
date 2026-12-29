package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import android.view.KeyEvent
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.data.local.ChapterEntity
import com.example.data.local.EqPresetEntity
import com.example.data.model.AspectMode
import com.example.data.model.DecoderMode
import com.example.data.model.EqualizerState
import com.example.data.model.RepeatMode
import com.example.data.model.SubtitleEdgeStyle
import com.example.data.model.SubtitleStylePrefs
import com.example.data.model.VideoFormatUtils
import com.example.player.EnginePlaybackState
import com.example.ui.theme.BurntOrange
import com.example.ui.theme.BurntOrangeBright
import com.example.ui.theme.BurntOrangeContainer
import com.example.ui.theme.CinemaCharcoal
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.FrostedEspresso
import com.example.ui.theme.FrostedEspressoBorder
import com.example.ui.theme.OnPosterMuted
import com.example.ui.theme.OnPosterPrimary
import com.example.ui.theme.PaperElevated
import com.example.viewmodel.PlayerSessionUiState
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(
    exoPlayer: ExoPlayer?,
    session: PlayerSessionUiState,
    engine: EnginePlaybackState,
    chapters: List<ChapterEntity>,
    eqState: EqualizerState,
    eqPresets: List<EqPresetEntity>,
    subtitleStyle: SubtitleStylePrefs,
    skipSeconds: Int,
    onClose: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onStepFrame: (forward: Boolean) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onTemporarySpeed: (Float) -> Unit,
    onCycleRepeat: () -> Unit,
    onCycleAspect: () -> Unit,
    onToggleOrientation: () -> Unit,
    onEnterPip: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleLock: () -> Unit,
    onSetPointA: () -> Unit,
    onSetPointB: () -> Unit,
    onClearAbLoop: () -> Unit,
    onSelectAudio: (com.example.data.model.AudioTrackOption) -> Unit,
    onSelectEmbeddedSub: (com.example.data.model.SubtitleTrackOption?) -> Unit,
    onLoadExternalSub: () -> Unit,
    onToggleExternalSub: (Boolean) -> Unit,
    onClearExternalSub: () -> Unit,
    onAdjustSubOffset: (Long) -> Unit,
    onResetSubOffset: () -> Unit,
    onSubtitleStyleChange: (SubtitleStylePrefs) -> Unit,
    onEqEnabled: (Boolean) -> Unit,
    onEqBand: (Int, Float) -> Unit,
    onBassBoost: (Int) -> Unit,
    onVolumeBoost: (Int) -> Unit,
    onSelectPreset: (EqPresetEntity) -> Unit,
    onSaveCustomPreset: (String) -> Unit,
    onDeleteCustomPreset: (Long) -> Unit,
    onAddChapterAtCurrent: (String) -> Unit,
    onScrubPreview: (Long) -> Unit,
    onClearScrubPreview: () -> Unit,
    onRetryWithFfmpeg: () -> Unit,
    onSwitchDecoderMode: (DecoderMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler {
        if (!session.controlsLocked) onClose()
    }

    val context = LocalContext.current
    val activity = context as? Activity
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val focusRequester = remember { FocusRequester() }

    var controlsVisible by remember { mutableStateOf(true) }
    var hudInteractionTick by remember { mutableIntStateOf(0) }
    var showTracksSheet by remember { mutableStateOf(false) }
    var showSpeedSheet by remember { mutableStateOf(false) }
    var showEqSheet by remember { mutableStateOf(false) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var showBookmarkDialog by remember { mutableStateOf(false) }

    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPositionMs by remember { mutableStateOf(0L) }

    // Gesture feedback indicators
    var brightnessLevel by remember { mutableFloatStateOf(activity?.window?.attributes?.screenBrightness?.takeIf { it >= 0f } ?: 0.5f) }
    var volumeLevel by remember {
        mutableFloatStateOf(
            audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() /
                audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        )
    }
    var gestureHudLabel by remember { mutableStateOf<String?>(null) }
    var gestureHudValue by remember { mutableFloatStateOf(0f) }
    var gestureHudIsBrightness by remember { mutableStateOf(true) }
    var seekFeedbackText by remember { mutableStateOf<String?>(null) }
    var seekFeedbackLeft by remember { mutableStateOf(false) }

    // Horizontal swipe-to-seek gesture state
    var isSwipeSeeking by remember { mutableStateOf(false) }
    var swipeSeekStartMs by remember { mutableStateOf(0L) }
    var swipeSeekTargetMs by remember { mutableStateOf(0L) }

    // Press-and-hold 2x speed state
    var isHoldSpeedActive by remember { mutableStateOf(false) }
    var speedBeforeHold by remember { mutableFloatStateOf(1.0f) }

    val anySheetOpen = showTracksSheet || showSpeedSheet || showEqSheet || showInfoSheet || showBookmarkDialog

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    LaunchedEffect(controlsVisible, engine.isPlaying, isScrubbing, anySheetOpen, hudInteractionTick) {
        if (controlsVisible && engine.isPlaying && !isScrubbing && !anySheetOpen && engine.errorInfo == null) {
            delay(4000L)
            controlsVisible = false
        }
    }

    LaunchedEffect(seekFeedbackText) {
        if (seekFeedbackText != null) {
            delay(650L)
            seekFeedbackText = null
        }
    }

    val displayedPosition = if (isScrubbing) scrubPositionMs else engine.positionMs
    val totalDuration = engine.durationMs.coerceAtLeast(1L)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaCharcoal)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (keyEvent.nativeKeyEvent.keyCode) {
                    KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_K -> { onTogglePlayPause(); true }
                    KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_J -> {
                        onSeekBy(-(skipSeconds * 1000L))
                        seekFeedbackLeft = true; seekFeedbackText = "-${skipSeconds}s"
                        true
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_L -> {
                        onSeekBy(skipSeconds * 1000L)
                        seekFeedbackLeft = false; seekFeedbackText = "+${skipSeconds}s"
                        true
                    }
                    KeyEvent.KEYCODE_DPAD_UP -> {
                        val maxV = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                        val curV = (audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) + 1).coerceAtMost(maxV)
                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, curV, 0)
                        volumeLevel = curV.toFloat() / maxV
                        true
                    }
                    KeyEvent.KEYCODE_DPAD_DOWN -> {
                        val maxV = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                        val curV = (audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) - 1).coerceAtLeast(0)
                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, curV, 0)
                        volumeLevel = curV.toFloat() / maxV
                        true
                    }
                    KeyEvent.KEYCODE_M -> {
                        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_TOGGLE_MUTE, 0)
                        true
                    }
                    KeyEvent.KEYCODE_COMMA -> { onStepFrame(false); true }
                    KeyEvent.KEYCODE_PERIOD -> { onStepFrame(true); true }
                    KeyEvent.KEYCODE_LEFT_BRACKET -> { onSpeedChange((engine.playbackSpeed - 0.25f).coerceAtLeast(0.25f)); true }
                    KeyEvent.KEYCODE_RIGHT_BRACKET -> { onSpeedChange((engine.playbackSpeed + 0.25f).coerceAtMost(3.0f)); true }
                    KeyEvent.KEYCODE_F -> { onToggleOrientation(); true }
                    KeyEvent.KEYCODE_P -> { onEnterPip(); true }
                    KeyEvent.KEYCODE_A -> { onSetPointA(); true }
                    KeyEvent.KEYCODE_B -> { onSetPointB(); true }
                    KeyEvent.KEYCODE_C -> { onToggleExternalSub(!session.showExternalSubtitles); true }
                    else -> false
                }
            },
    ) {
        // Real Media3 ExoPlayer surface
        if (exoPlayer != null) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                        isClickable = false
                        isFocusable = false
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                        )
                        player = exoPlayer
                    }
                },
                update = { view ->
                    if (view.player !== exoPlayer) view.player = exoPlayer
                    view.resizeMode = when (session.aspectMode) {
                        AspectMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                        AspectMode.ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        AspectMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Custom Styled External Subtitle Overlay
        val activeSub = session.activeSubtitleText
        if (session.showExternalSubtitles && !activeSub.isNullOrBlank()) {
            val edgeShadow = when (subtitleStyle.edgeStyle) {
                SubtitleEdgeStyle.NONE -> null
                SubtitleEdgeStyle.SHADOW -> Shadow(Color.Black.copy(alpha = 0.85f), Offset(2f, 3f), 6f)
                SubtitleEdgeStyle.OUTLINE -> Shadow(Color.Black, Offset(0f, 0f), 8f)
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp)
                    .padding(bottom = if (controlsVisible && !session.isInPipMode) 170.dp else 36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = subtitleStyle.bgOpacity))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Text(
                    text = activeSub,
                    style = TextStyle(
                        color = Color(subtitleStyle.colorArgb),
                        fontSize = if (session.isInPipMode) 11.sp else subtitleStyle.fontSizeSp.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        shadow = edgeShadow,
                    ),
                )
            }
        }

        // Everything below is hidden cleanly during Picture-in-Picture mini window
        if (!session.isInPipMode) {
            // Interactive Gesture Layer:
            // - Tap: toggle HUD
            // - Double-tap: ±skip
            // - Press & hold: temporary 2× speed playback (restores previous speed on release)
            // - Horizontal drag: swipe-to-seek with live time & thumbnail preview
            // - Vertical drag (left/right): brightness / volume (allows boost badge when > 100%)
            if (!session.controlsLocked && engine.errorInfo == null) {
                val skipSecondsState by rememberUpdatedState(skipSeconds)
                val totalDurationState by rememberUpdatedState(totalDuration)
                val positionMsState by rememberUpdatedState(engine.positionMs)
                val playbackSpeedState by rememberUpdatedState(engine.playbackSpeed)
                val volumeBoostState by rememberUpdatedState(eqState.volumeBoostPercent)
                val onSeekByState by rememberUpdatedState(onSeekBy)
                val onSeekToState by rememberUpdatedState(onSeekTo)
                val onTemporarySpeedState by rememberUpdatedState(onTemporarySpeed)
                val onScrubPreviewState by rememberUpdatedState(onScrubPreview)
                val onClearScrubPreviewState by rememberUpdatedState(onClearScrubPreview)

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = {
                                    if (!isHoldSpeedActive) {
                                        controlsVisible = !controlsVisible
                                        hudInteractionTick++
                                    }
                                },
                                onDoubleTap = { offset ->
                                    val skipMs = skipSecondsState * 1000L
                                    if (offset.x < size.width / 2f) {
                                        onSeekByState(-skipMs)
                                        seekFeedbackLeft = true
                                        seekFeedbackText = "-${skipSecondsState}s"
                                    } else {
                                        onSeekByState(skipMs)
                                        seekFeedbackLeft = false
                                        seekFeedbackText = "+${skipSecondsState}s"
                                    }
                                    hudInteractionTick++
                                },
                                onLongPress = {
                                    if (!isSwipeSeeking && !isHoldSpeedActive) {
                                        speedBeforeHold = playbackSpeedState
                                        isHoldSpeedActive = true
                                        onTemporarySpeedState(2.0f)
                                    }
                                },
                            )
                        }
                        .pointerInput(Unit) {
                            // Release listener so press-and-hold 2x always restores cleanly on finger up/cancel
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val allUp = event.changes.none { it.pressed }
                                    if (allUp) {
                                        if (isHoldSpeedActive) {
                                            isHoldSpeedActive = false
                                            onTemporarySpeedState(speedBeforeHold)
                                        }
                                        break
                                    }
                                }
                            }
                        }
                        .pointerInput(Unit) {
                            val touchSlop = viewConfiguration.touchSlop
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val startX = down.position.x
                                val startY = down.position.y
                                var totalDx = 0f
                                var totalDy = 0f
                                var dragMode = 0 // 0=undecided, 1=horizontal seek, 2=vertical bright/vol
                                val startOnLeft = startX < size.width / 2f
                                val basePosMs = positionMsState

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) {
                                        if (dragMode == 1 && isSwipeSeeking) {
                                            onSeekToState(swipeSeekTargetMs)
                                            isSwipeSeeking = false
                                            onClearScrubPreviewState()
                                        } else if (dragMode == 2) {
                                            gestureHudLabel = null
                                        }
                                        break
                                    }

                                    val stepDx = change.position.x - change.previousPosition.x
                                    val stepDy = change.position.y - change.previousPosition.y
                                    totalDx += stepDx
                                    totalDy += stepDy

                                    if (dragMode == 0 && (abs(totalDx) > touchSlop || abs(totalDy) > touchSlop)) {
                                        if (isHoldSpeedActive) {
                                            // Cancel hold speed if user starts dragging
                                            isHoldSpeedActive = false
                                            onTemporarySpeedState(speedBeforeHold)
                                        }
                                        dragMode = if (abs(totalDx) > abs(totalDy)) 1 else 2
                                        if (dragMode == 1) {
                                            swipeSeekStartMs = basePosMs
                                            swipeSeekTargetMs = basePosMs
                                            isSwipeSeeking = true
                                        }
                                    }

                                    when (dragMode) {
                                        1 -> {
                                            change.consume()
                                            val maxDur = totalDurationState.coerceAtLeast(1L)
                                            val spanMs = min(maxDur, 180_000L).toFloat()
                                            val deltaMs = (totalDx / size.width.coerceAtLeast(1)) * spanMs
                                            val target = (swipeSeekStartMs + deltaMs.toLong()).coerceIn(0L, maxDur)
                                            swipeSeekTargetMs = target
                                            onScrubPreviewState(target)
                                        }
                                        2 -> {
                                            change.consume()
                                            val delta = -stepDy / (size.height * 0.7f)
                                            if (startOnLeft && activity != null) {
                                                brightnessLevel = (brightnessLevel + delta).coerceIn(0.02f, 1f)
                                                val lp = activity.window.attributes
                                                lp.screenBrightness = brightnessLevel
                                                activity.window.attributes = lp
                                                gestureHudIsBrightness = true
                                                gestureHudValue = brightnessLevel
                                                gestureHudLabel = "${(brightnessLevel * 100).roundToInt()}%"
                                            } else {
                                                volumeLevel = (volumeLevel + delta).coerceIn(0f, 1f)
                                                val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                                                audioManager.setStreamVolume(
                                                    AudioManager.STREAM_MUSIC,
                                                    (volumeLevel * maxVol).roundToInt(),
                                                    0,
                                                )
                                                gestureHudIsBrightness = false
                                                gestureHudValue = volumeLevel
                                                val boostSuffix = if (volumeBoostState > 100) " +${volumeBoostState - 100}%" else ""
                                                gestureHudLabel = "${(volumeLevel * 100).roundToInt()}%$boostSuffix"
                                            }
                                        }
                                    }
                                }
                            }
                        },
                ) {}
            } else if (session.controlsLocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures {
                                controlsVisible = !controlsVisible
                                hudInteractionTick++
                            }
                        },
                )
            }

            // Double-tap seek ripple badge
            AnimatedVisibility(
                visible = seekFeedbackText != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(if (seekFeedbackLeft) Alignment.CenterStart else Alignment.CenterEnd)
                    .padding(horizontal = 42.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = FrostedEspresso,
                    border = BorderStroke(1.dp, FrostedEspressoBorder),
                ) {
                    Text(
                        text = seekFeedbackText.orEmpty(),
                        style = MaterialTheme.typography.titleMedium.copy(color = OnPosterPrimary),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    )
                }
            }

            // Horizontal Swipe-to-Seek Preview HUD (with thumbnail + time delta)
            AnimatedVisibility(
                visible = isSwipeSeeking,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.Center),
            ) {
                val deltaSec = ((swipeSeekTargetMs - swipeSeekStartMs) / 1000L)
                val deltaText = when {
                    deltaSec > 0 -> "+${VideoFormatUtils.formatDuration(swipeSeekTargetMs - swipeSeekStartMs)}"
                    deltaSec < 0 -> "-${VideoFormatUtils.formatDuration(swipeSeekStartMs - swipeSeekTargetMs)}"
                    else -> "0:00"
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = FrostedEspresso,
                    border = BorderStroke(1.dp, FrostedEspressoBorder),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        session.scrubPreviewBitmap?.let { bmp ->
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Swipe seek preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(148.dp)
                                    .height(84.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                        }
                        Text(
                            text = VideoFormatUtils.formatDuration(swipeSeekTargetMs),
                            style = MaterialTheme.typography.titleLarge.copy(color = OnPosterPrimary),
                        )
                        Text(
                            text = deltaText,
                            style = MaterialTheme.typography.labelSmall.copy(color = OnPosterMuted),
                        )
                    }
                }
            }

            // Floating 2× Hold Speed Pill Badge
            AnimatedVisibility(
                visible = isHoldSpeedActive,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 64.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = BurntOrange,
                    shadowElevation = 8.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FastForward,
                            contentDescription = "2x speed active",
                            tint = OnPosterPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "2× Speed",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = OnPosterPrimary,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
            }

            // Vertical Brightness / Volume gesture pill HUD
            AnimatedVisibility(
                visible = gestureHudLabel != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.Center),
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = FrostedEspresso,
                    border = BorderStroke(1.dp, FrostedEspressoBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = if (gestureHudIsBrightness) Icons.Rounded.BrightnessHigh else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = BurntOrange,
                        )
                        Box(
                            modifier = Modifier
                                .width(100.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.25f)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(gestureHudValue)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(BurntOrange),
                            )
                        }
                        Text(
                            text = gestureHudLabel.orEmpty(),
                            style = MaterialTheme.typography.labelSmall.copy(color = OnPosterPrimary),
                        )
                    }
                }
            }

            // Buffering indicator
            if (engine.isBuffering && engine.errorInfo == null) {
                CircularProgressIndicator(
                    color = BurntOrange,
                    strokeWidth = 3.dp,
                    modifier = Modifier.align(Alignment.Center),
                )
            }

            // Clear Codec / Playback Error Diagnostics Card
            engine.errorInfo?.let { err ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CinemaCharcoal.copy(alpha = 0.88f))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = PaperElevated,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = BurntOrange, modifier = Modifier.size(44.dp))
                            Text(
                                text = err.title,
                                style = MaterialTheme.typography.headlineSmall.copy(color = EspressoInk),
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = err.message,
                                style = MaterialTheme.typography.bodyMedium.copy(color = EspressoInk.copy(alpha = 0.78f)),
                                textAlign = TextAlign.Center,
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EspressoInk.copy(alpha = 0.08f),
                            ) {
                                Text(
                                    text = err.errorCodeName + (err.codecHint?.let { " • $it" } ?: ""),
                                    style = MaterialTheme.typography.labelSmall.copy(color = EspressoInk),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            if (err.canRetryWithFfmpeg) {
                                Button(
                                    onClick = onRetryWithFfmpeg,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = BurntOrange,
                                        contentColor = OnPosterPrimary,
                                    ),
                                    modifier = Modifier.fillMaxWidth().height(46.dp),
                                ) { Text("Retry with FFmpeg engine") }
                            }
                            OutlinedButton(
                                onClick = onClose,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().height(46.dp),
                            ) { Text("Back to library", color = EspressoInk) }
                        }
                    }
                }
            }

            // Player HUD Controls Overlay
            AnimatedVisibility(
                visible = controlsVisible && engine.errorInfo == null,
                enter = fadeIn(animationSpec = tween(160)),
                exit = fadeOut(animationSpec = tween(220)),
                modifier = Modifier.fillMaxSize(),
            ) {
                if (session.controlsLocked) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        IconButton(
                            onClick = onToggleLock,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .statusBarsPadding()
                                .padding(16.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(FrostedEspresso)
                                    .border(1.dp, FrostedEspressoBorder, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = "Unlock controls", tint = BurntOrange)
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to CinemaCharcoal.copy(alpha = 0.78f),
                                    0.25f to Color.Transparent,
                                    0.7f to Color.Transparent,
                                    1f to CinemaCharcoal.copy(alpha = 0.9f),
                                )
                            ),
                    ) {
                        // Top Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = onClose, modifier = Modifier.testTag("player_back_button")) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(FrostedEspresso)
                                        .border(0.75.dp, FrostedEspressoBorder, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Close player", tint = OnPosterPrimary, modifier = Modifier.size(20.dp))
                                }
                            }
                            Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                                Text(
                                    text = session.activeVideo?.title ?: "Playing",
                                    style = MaterialTheme.typography.titleMedium.copy(color = OnPosterPrimary),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                val meta = buildList {
                                    session.activeVideo?.format?.let { add(it) }
                                    if (engine.videoHeight > 0) add(VideoFormatUtils.formatResolutionBadge(engine.videoWidth, engine.videoHeight))
                                    if (engine.activeDecoderMode == DecoderMode.PREFER_FFMPEG) add("FFmpeg")
                                }.joinToString(" • ")
                                if (meta.isNotBlank()) {
                                    Text(meta, style = MaterialTheme.typography.labelSmall.copy(color = OnPosterMuted))
                                }
                            }
                            IconButton(onClick = { onToggleFavorite(); hudInteractionTick++ }) {
                                Icon(
                                    imageVector = if (session.activeVideo?.isFavorite == true) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (session.activeVideo?.isFavorite == true) BurntOrangeBright else OnPosterPrimary,
                                )
                            }
                            IconButton(onClick = { showInfoSheet = true; hudInteractionTick++ }, modifier = Modifier.testTag("player_info_button")) {
                                Icon(Icons.Rounded.Info, contentDescription = "Video info", tint = OnPosterPrimary)
                            }
                            IconButton(onClick = { onEnterPip(); hudInteractionTick++ }, modifier = Modifier.testTag("player_pip_button")) {
                                Icon(Icons.Rounded.PictureInPictureAlt, contentDescription = "Picture in Picture", tint = OnPosterPrimary)
                            }
                        }

                        // Center Playback Controls
                        Row(
                            modifier = Modifier.align(Alignment.Center),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            IconButton(
                                onClick = { onPrevious(); hudInteractionTick++ },
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(FrostedEspresso)
                                    .border(0.75.dp, FrostedEspressoBorder, CircleShape),
                            ) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = OnPosterPrimary, modifier = Modifier.size(26.dp))
                            }
                            IconButton(
                                onClick = { onSeekBy(-(skipSeconds * 1000L)); hudInteractionTick++ },
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(FrostedEspresso)
                                    .border(0.75.dp, FrostedEspressoBorder, CircleShape)
                                    .testTag("player_rewind_button"),
                            ) {
                                Icon(Icons.Rounded.Replay10, contentDescription = "Rewind", tint = OnPosterPrimary, modifier = Modifier.size(28.dp))
                            }
                            Surface(
                                shape = CircleShape,
                                color = BurntOrange,
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .clickable { onTogglePlayPause(); hudInteractionTick++ }
                                    .testTag("player_play_pause_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (engine.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (engine.isPlaying) "Pause" else "Play",
                                        tint = OnPosterPrimary,
                                        modifier = Modifier.size(38.dp),
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onSeekBy(skipSeconds * 1000L); hudInteractionTick++ },
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(FrostedEspresso)
                                    .border(0.75.dp, FrostedEspressoBorder, CircleShape)
                                    .testTag("player_forward_button"),
                            ) {
                                Icon(Icons.Rounded.Forward10, contentDescription = "Forward", tint = OnPosterPrimary, modifier = Modifier.size(28.dp))
                            }
                            IconButton(
                                onClick = { onNext(); hudInteractionTick++ },
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(FrostedEspresso)
                                    .border(0.75.dp, FrostedEspressoBorder, CircleShape),
                            ) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = OnPosterPrimary, modifier = Modifier.size(26.dp))
                            }
                        }

                        // Bottom Timeline & Pro Quick Tools
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                        ) {
                            // Live Thumbnail Preview Bubble while scrubbing
                            AnimatedVisibility(visible = isScrubbing) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = FrostedEspresso,
                                        border = BorderStroke(1.dp, FrostedEspressoBorder),
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(6.dp),
                                        ) {
                                            session.scrubPreviewBitmap?.let { bmp ->
                                                Image(
                                                    bitmap = bmp.asImageBitmap(),
                                                    contentDescription = "Scrub preview",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .width(136.dp)
                                                        .height(76.dp)
                                                        .clip(RoundedCornerShape(12.dp)),
                                                )
                                                Spacer(Modifier.height(4.dp))
                                            }
                                            Text(
                                                text = VideoFormatUtils.formatDuration(scrubPositionMs),
                                                style = MaterialTheme.typography.labelSmall.copy(color = OnPosterPrimary),
                                            )
                                        }
                                    }
                                }
                            }

                            // Timecode Row + Frame Stepper Pills
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = VideoFormatUtils.formatDuration(displayedPosition),
                                    style = MaterialTheme.typography.labelSmall.copy(color = OnPosterPrimary),
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    MiniPlayerPill("-1F") { onStepFrame(false); hudInteractionTick++ }
                                    MiniPlayerPill("+1F") { onStepFrame(true); hudInteractionTick++ }
                                }
                                Text(
                                    text = VideoFormatUtils.formatDuration(engine.durationMs),
                                    style = MaterialTheme.typography.labelSmall.copy(color = OnPosterMuted),
                                )
                            }

                            // Scrubbing Timeline with Chapter Marker ticks & A-B Loop highlight
                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                val trackWidth = maxWidth
                                Slider(
                                    value = (displayedPosition.toFloat() / totalDuration.toFloat()).coerceIn(0f, 1f),
                                    onValueChange = { frac ->
                                        isScrubbing = true
                                        val target = (frac * totalDuration).toLong()
                                        scrubPositionMs = target
                                        onScrubPreview(target)
                                    },
                                    onValueChangeFinished = {
                                        onSeekTo(scrubPositionMs)
                                        isScrubbing = false
                                        onClearScrubPreview()
                                        hudInteractionTick++
                                    },
                                    colors = SliderDefaults.colors(
                                        thumbColor = BurntOrangeBright,
                                        activeTrackColor = BurntOrangeBright,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.24f),
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("player_timeline_slider"),
                                )
                                // Render chapter markers directly along the timeline
                                chapters.forEach { ch ->
                                    val frac = (ch.timestampMs.toFloat() / totalDuration.toFloat()).coerceIn(0f, 1f)
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.CenterStart)
                                            .offset {
                                                IntOffset(
                                                    x = ((trackWidth.toPx() - 24.dp.toPx()) * frac + 12.dp.toPx()).roundToInt(),
                                                    y = 0,
                                                )
                                            }
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(OnPosterPrimary),
                                    )
                                }
                            }

                            // Quick Action Bar (scrollable for small screens)
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                item {
                                    PlayerQuickChip(
                                        icon = Icons.Rounded.Speed,
                                        label = VideoFormatUtils.formatSpeed(engine.playbackSpeed),
                                        active = engine.playbackSpeed != 1.0f,
                                        onClick = { showSpeedSheet = true },
                                    )
                                }
                                item {
                                    PlayerQuickChip(
                                        icon = Icons.Rounded.ClosedCaption,
                                        label = "Tracks",
                                        active = session.showExternalSubtitles || !engine.subtitlesDisabled,
                                        onClick = { showTracksSheet = true },
                                    )
                                }
                                item {
                                    PlayerQuickChip(
                                        icon = Icons.Rounded.Equalizer,
                                        label = if (eqState.volumeBoostPercent > 100) "${eqState.volumeBoostPercent}%" else "EQ",
                                        active = (eqState.isEnabled && eqState.activePresetName != "Flat") || eqState.volumeBoostPercent > 100,
                                        onClick = { showEqSheet = true },
                                    )
                                }
                                item {
                                    val aSet = session.abLoopStartMs != null
                                    val bSet = session.abLoopEndMs != null
                                    PlayerQuickChip(
                                        icon = Icons.Rounded.Repeat,
                                        label = when {
                                            aSet && bSet -> "A–B On"
                                            aSet -> "Set B"
                                            else -> "A–B"
                                        },
                                        active = aSet,
                                        onClick = {
                                            when {
                                                !aSet -> onSetPointA()
                                                !bSet -> onSetPointB()
                                                else -> onClearAbLoop()
                                            }
                                        },
                                    )
                                }
                                item {
                                    PlayerQuickChip(
                                        icon = Icons.Rounded.BookmarkAdd,
                                        label = "Mark",
                                        onClick = { showBookmarkDialog = true },
                                    )
                                }
                                item {
                                    PlayerQuickChip(
                                        icon = if (session.repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                        label = session.repeatMode.label,
                                        active = session.repeatMode != RepeatMode.OFF,
                                        onClick = onCycleRepeat,
                                    )
                                }
                                item {
                                    PlayerQuickChip(
                                        icon = Icons.Rounded.AspectRatio,
                                        label = session.aspectMode.label,
                                        onClick = onCycleAspect,
                                    )
                                }
                                item {
                                    PlayerQuickChip(
                                        icon = Icons.Rounded.LockOpen,
                                        label = "Lock",
                                        onClick = onToggleLock,
                                    )
                                }
                                item {
                                    PlayerQuickChip(
                                        icon = Icons.Rounded.ScreenRotation,
                                        label = if (session.isFullscreenLandscape) "Portrait" else "Rotate",
                                        onClick = onToggleOrientation,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTracksSheet) {
        TracksAndSubtitlesSheet(
            audioTracks = engine.audioTracks,
            subtitleTracks = engine.subtitleTracks,
            subtitlesDisabled = engine.subtitlesDisabled,
            externalSubName = session.externalSubName,
            externalSubCueCount = session.externalSubCues.size,
            showExternalSubtitles = session.showExternalSubtitles,
            subtitleOffsetMs = session.subtitleOffsetMs,
            subtitleStyle = subtitleStyle,
            onDismiss = { showTracksSheet = false },
            onSelectAudio = onSelectAudio,
            onSelectEmbeddedSub = onSelectEmbeddedSub,
            onLoadExternalSub = onLoadExternalSub,
            onToggleExternalSub = onToggleExternalSub,
            onClearExternalSub = onClearExternalSub,
            onAdjustOffset = onAdjustSubOffset,
            onResetOffset = onResetSubOffset,
            onSubtitleStyleChange = onSubtitleStyleChange,
        )
    }

    if (showSpeedSheet) {
        PlaybackSpeedSheet(
            currentSpeed = engine.playbackSpeed,
            onDismiss = { showSpeedSheet = false },
            onSelectSpeed = onSpeedChange,
        )
    }

    if (showEqSheet) {
        EqualizerBottomSheet(
            eqState = eqState,
            presets = eqPresets,
            onDismiss = { showEqSheet = false },
            onToggleEnabled = onEqEnabled,
            onBandChange = onEqBand,
            onBassBoostChange = onBassBoost,
            onVolumeBoostChange = onVolumeBoost,
            onSelectPreset = onSelectPreset,
            onSaveCustomPreset = onSaveCustomPreset,
            onDeleteCustomPreset = onDeleteCustomPreset,
        )
    }

    if (showInfoSheet && session.activeVideo != null) {
        VideoInfoSheet(
            video = session.activeVideo,
            videoWidth = engine.videoWidth.takeIf { it > 0 } ?: session.activeVideo.width,
            videoHeight = engine.videoHeight.takeIf { it > 0 } ?: session.activeVideo.height,
            frameRate = engine.frameRate,
            bitrateBps = engine.bitrateBps,
            videoCodec = engine.videoCodec,
            audioTracks = engine.audioTracks,
            subtitleTracks = engine.subtitleTracks,
            decoderMode = engine.activeDecoderMode,
            onSwitchDecoder = onSwitchDecoderMode,
            onDismiss = { showInfoSheet = false },
        )
    }

    if (showBookmarkDialog) {
        var label by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showBookmarkDialog = false },
            containerColor = PaperElevated,
            shape = RoundedCornerShape(26.dp),
            title = { Text("Bookmark Scene", style = MaterialTheme.typography.headlineMedium) },
            text = {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Chapter label") },
                    placeholder = { Text("at ${VideoFormatUtils.formatDuration(engine.positionMs)}") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddChapterAtCurrent(label.ifBlank { "Bookmark ${VideoFormatUtils.formatDuration(engine.positionMs)}" })
                        showBookmarkDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BurntOrange,
                        contentColor = OnPosterPrimary,
                    ),
                    shape = RoundedCornerShape(10.dp),
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showBookmarkDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun MiniPlayerPill(label: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = FrostedEspresso,
        border = BorderStroke(0.75.dp, FrostedEspressoBorder),
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = OnPosterPrimary))
        }
    }
}

@Composable
private fun PlayerQuickChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (active) BurntOrangeContainer else FrostedEspresso,
        border = BorderStroke(0.75.dp, if (active) BurntOrangeBright else FrostedEspressoBorder),
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (active) BurntOrangeBright else OnPosterPrimary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall.copy(color = OnPosterPrimary),
            )
        }
    }
}
