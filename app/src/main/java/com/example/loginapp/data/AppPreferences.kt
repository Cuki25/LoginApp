package com.example.loginapp.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persistent user preferences backed by SharedPreferences.
 * All fields are exposed as StateFlow so Compose can observe them reactively.
 */
class AppPreferences(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // ── Dark mode ─────────────────────────────────────────────────────────────
    private val _darkMode = MutableStateFlow(prefs.getBoolean(KEY_DARK_MODE, false))
    val darkMode: StateFlow<Boolean> = _darkMode.asStateFlow()
    fun setDarkMode(enabled: Boolean) { prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply(); _darkMode.value = enabled }

    // ── Read aloud (TTS) ──────────────────────────────────────────────────────
    private val _readAloud = MutableStateFlow(prefs.getBoolean(KEY_READ_ALOUD, false))
    val readAloud: StateFlow<Boolean> = _readAloud.asStateFlow()
    fun setReadAloud(enabled: Boolean) { prefs.edit().putBoolean(KEY_READ_ALOUD, enabled).apply(); _readAloud.value = enabled }

    // ── Language — "en" or "fil" ──────────────────────────────────────────────
    private val _language = MutableStateFlow(prefs.getString(KEY_LANGUAGE, "en") ?: "en")
    val language: StateFlow<String> = _language.asStateFlow()
    fun setLanguage(lang: String) { prefs.edit().putString(KEY_LANGUAGE, lang).apply(); _language.value = lang }

    // ── TTS speech rate — "0.8", "1.0", "1.2" ────────────────────────────────
    private val _ttsRate = MutableStateFlow(prefs.getString(KEY_TTS_RATE, "1.0") ?: "1.0")
    val ttsRate: StateFlow<String> = _ttsRate.asStateFlow()
    fun setTtsRate(rate: String) { prefs.edit().putString(KEY_TTS_RATE, rate).apply(); _ttsRate.value = rate }

    // ── Emergency dial confirmation ───────────────────────────────────────────
    private val _dialConfirm = MutableStateFlow(prefs.getBoolean(KEY_DIAL_CONFIRM, true))
    val dialConfirm: StateFlow<Boolean> = _dialConfirm.asStateFlow()
    fun setDialConfirm(v: Boolean) { prefs.edit().putBoolean(KEY_DIAL_CONFIRM, v).apply(); _dialConfirm.value = v }

    // ── Text size scale — "standard" or "large" ───────────────────────────────
    private val _textScale = MutableStateFlow(prefs.getString(KEY_TEXT_SCALE, "standard") ?: "standard")
    val textScale: StateFlow<String> = _textScale.asStateFlow()
    fun setTextScale(scale: String) { prefs.edit().putString(KEY_TEXT_SCALE, scale).apply(); _textScale.value = scale }

    // -- Font scale as Float for Compose density -------------------------------
    private val _fontScale = MutableStateFlow(textScaleToFloat(prefs.getString(KEY_TEXT_SCALE, "standard") ?: "standard"))
    val fontScale: StateFlow<Float> = _fontScale.asStateFlow()
    
    private fun textScaleToFloat(scale: String): Float = when (scale) {
        "small"       -> 0.85f
        "standard"    -> 1.0f
        "large"       -> 1.15f
        "extra_large" -> 1.30f
        else          -> 1.0f
    }
    
    fun updateFontScale(scale: String) {
        setTextScale(scale)
        _fontScale.value = textScaleToFloat(scale)
    }

    companion object {
        private const val PREFS_NAME      = "medkit_prefs"
        private const val KEY_DARK_MODE   = "dark_mode"
        private const val KEY_READ_ALOUD  = "read_aloud"
        private const val KEY_LANGUAGE    = "language"
        private const val KEY_TTS_RATE    = "tts_rate"
        private const val KEY_DIAL_CONFIRM = "dial_confirm"
        private const val KEY_TEXT_SCALE  = "text_scale"
    }
}

