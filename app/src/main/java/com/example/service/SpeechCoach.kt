package com.example.service

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class SpeechCoach(context: Context) : TextToSpeech.OnInitListener {

    private val appContext: Context = context.applicationContext
    private var tts: TextToSpeech? = TextToSpeech(appContext, this)
    private var isInitializing: Boolean = true
    private var pendingLocaleTag: String? = null
    private var pendingText: String? = null
    private var pendingUtteranceKey: String? = null
    private var pendingSlow: Boolean = false
    private var pendingBaseRate: Float = 0.94f
    private var pendingPitch: Float = 1.0f

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _activeUtteranceKey = MutableStateFlow<String?>(null)
    val activeUtteranceKey: StateFlow<String?> = _activeUtteranceKey.asStateFlow()

    private val _ttsNotice = MutableStateFlow<String?>(null)
    val ttsNotice: StateFlow<String?> = _ttsNotice.asStateFlow()

    private fun ensureEngineCreated() {
        if (tts == null && !isInitializing) {
            isInitializing = true
            _isReady.value = false
            tts = TextToSpeech(appContext, this)
        }
    }

    override fun onInit(status: Int) {
        isInitializing = false
        if (status == TextToSpeech.SUCCESS) {
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _activeUtteranceKey.value = utteranceId
                }

                override fun onDone(utteranceId: String?) {
                    if (_activeUtteranceKey.value == utteranceId) {
                        _activeUtteranceKey.value = null
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    if (_activeUtteranceKey.value == utteranceId) {
                        _activeUtteranceKey.value = null
                    }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    if (_activeUtteranceKey.value == utteranceId) {
                        _activeUtteranceKey.value = null
                    }
                }
            })
            _isReady.value = true
            val queuedText = pendingText
            val queuedLocale = pendingLocaleTag
            val queuedKey = pendingUtteranceKey
            if (queuedText != null && queuedLocale != null && queuedKey != null) {
                val slow = pendingSlow
                val rate = pendingBaseRate
                val pitch = pendingPitch
                clearPendingSpeak()
                speak(queuedText, queuedLocale, slow, queuedKey, rate, pitch)
            }
        } else {
            _isReady.value = false
            clearPendingSpeak()
        }
    }

    fun speak(
        text: String,
        localeTag: String,
        slow: Boolean = false,
        utteranceKey: String = "tts_${text.hashCode()}",
        baseRate: Float = 0.94f,
        pitch: Float = 1.0f,
    ) {
        if (tts == null) {
            pendingText = text
            pendingLocaleTag = localeTag
            pendingUtteranceKey = utteranceKey
            pendingSlow = slow
            pendingBaseRate = baseRate
            pendingPitch = pitch
            ensureEngineCreated()
            return
        }

        val engine = tts
        if (engine == null || !_isReady.value) {
            _ttsNotice.value = "Mesin Text-to-Speech Android sedang disiapkan atau belum tersedia di perangkat ini."
            return
        }

        if (_activeUtteranceKey.value == utteranceKey) {
            stop()
            return
        }

        val locale = Locale.forLanguageTag(localeTag)
        val availability = engine.isLanguageAvailable(locale)
        when {
            availability >= TextToSpeech.LANG_AVAILABLE -> {
                engine.language = locale
            }
            engine.isLanguageAvailable(Locale.US) >= TextToSpeech.LANG_AVAILABLE -> {
                engine.language = Locale.US
            }
            else -> {
                engine.language = Locale.getDefault()
            }
        }
        val finalRate = if (slow) 0.70f else baseRate.coerceIn(0.60f, 1.25f)
        engine.setSpeechRate(finalRate)
        engine.setPitch(pitch.coerceIn(0.70f, 1.45f))
        _activeUtteranceKey.value = utteranceKey
        val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceKey)
        if (result == TextToSpeech.ERROR) {
            _activeUtteranceKey.value = null
            _ttsNotice.value = "Gagal memutar audio pelafalan."
        }
    }

    private fun clearPendingSpeak() {
        pendingText = null
        pendingLocaleTag = null
        pendingUtteranceKey = null
    }

    fun clearNotice() {
        _ttsNotice.value = null
    }

    fun stop() {
        clearPendingSpeak()
        runCatching { tts?.stop() }
        _activeUtteranceKey.value = null
    }

    fun release() {
        clearPendingSpeak()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        isInitializing = false
        _isReady.value = false
        _activeUtteranceKey.value = null
    }
}
