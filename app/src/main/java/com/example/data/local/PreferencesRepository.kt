package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppPreferences
import com.example.data.model.DecoderMode
import com.example.data.model.SubtitleEdgeStyle
import com.example.data.model.SubtitleStylePrefs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.framesDataStore: DataStore<Preferences> by preferencesDataStore(name = "frames_prefs")

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val DECODER_MODE = stringPreferencesKey("decoder_mode")
        val AUTO_PLAY_NEXT = booleanPreferencesKey("auto_play_next")
        val REMEMBER_SPEED = booleanPreferencesKey("remember_speed")
        val DEFAULT_SPEED = floatPreferencesKey("default_speed")
        val SKIP_SECONDS = intPreferencesKey("skip_seconds")
        val RESUME_AUTO = booleanPreferencesKey("resume_auto")
        val SUB_FONT_SIZE = floatPreferencesKey("sub_font_size")
        val SUB_COLOR = longPreferencesKey("sub_color")
        val SUB_BG_OPACITY = floatPreferencesKey("sub_bg_opacity")
        val SUB_VERTICAL_BIAS = floatPreferencesKey("sub_vertical_bias")
        val SUB_EDGE_STYLE = stringPreferencesKey("sub_edge_style")
    }

    val preferencesFlow: Flow<AppPreferences> = context.framesDataStore.data.map { prefs ->
        val decoder = runCatching {
            DecoderMode.valueOf(prefs[Keys.DECODER_MODE] ?: DecoderMode.AUTO.name)
        }.getOrDefault(DecoderMode.AUTO)

        val edgeStyle = runCatching {
            SubtitleEdgeStyle.valueOf(prefs[Keys.SUB_EDGE_STYLE] ?: SubtitleEdgeStyle.SHADOW.name)
        }.getOrDefault(SubtitleEdgeStyle.SHADOW)

        AppPreferences(
            decoderMode = decoder,
            autoPlayNext = prefs[Keys.AUTO_PLAY_NEXT] ?: true,
            rememberSpeed = prefs[Keys.REMEMBER_SPEED] ?: true,
            defaultSpeed = (prefs[Keys.DEFAULT_SPEED] ?: 1.0f).coerceIn(0.25f, 3.0f),
            defaultSkipSeconds = (prefs[Keys.SKIP_SECONDS] ?: 10).coerceIn(5, 30),
            resumeAutomatically = prefs[Keys.RESUME_AUTO] ?: true,
            subtitleStyle = SubtitleStylePrefs(
                fontSizeSp = (prefs[Keys.SUB_FONT_SIZE] ?: 20f).coerceIn(14f, 36f),
                colorArgb = prefs[Keys.SUB_COLOR] ?: 0xFFFFFFFF,
                bgOpacity = (prefs[Keys.SUB_BG_OPACITY] ?: 0.58f).coerceIn(0f, 0.95f),
                verticalBias = (prefs[Keys.SUB_VERTICAL_BIAS] ?: 0.08f).coerceIn(0.03f, 0.35f),
                edgeStyle = edgeStyle,
            ),
        )
    }

    suspend fun setDecoderMode(mode: DecoderMode) {
        context.framesDataStore.edit { it[Keys.DECODER_MODE] = mode.name }
    }

    suspend fun setAutoPlayNext(enabled: Boolean) {
        context.framesDataStore.edit { it[Keys.AUTO_PLAY_NEXT] = enabled }
    }

    suspend fun setRememberSpeed(enabled: Boolean) {
        context.framesDataStore.edit { it[Keys.REMEMBER_SPEED] = enabled }
    }

    suspend fun setDefaultSpeed(speed: Float) {
        context.framesDataStore.edit { it[Keys.DEFAULT_SPEED] = speed.coerceIn(0.25f, 3.0f) }
    }

    suspend fun setSkipSeconds(seconds: Int) {
        context.framesDataStore.edit { it[Keys.SKIP_SECONDS] = seconds.coerceIn(5, 30) }
    }

    suspend fun setResumeAutomatically(enabled: Boolean) {
        context.framesDataStore.edit { it[Keys.RESUME_AUTO] = enabled }
    }

    suspend fun updateSubtitleStyle(style: SubtitleStylePrefs) {
        context.framesDataStore.edit {
            it[Keys.SUB_FONT_SIZE] = style.fontSizeSp.coerceIn(14f, 36f)
            it[Keys.SUB_COLOR] = style.colorArgb
            it[Keys.SUB_BG_OPACITY] = style.bgOpacity.coerceIn(0f, 0.95f)
            it[Keys.SUB_VERTICAL_BIAS] = style.verticalBias.coerceIn(0.03f, 0.35f)
            it[Keys.SUB_EDGE_STYLE] = style.edgeStyle.name
        }
    }
}
