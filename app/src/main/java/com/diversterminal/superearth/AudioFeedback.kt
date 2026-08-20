package com.diversterminal.superearth

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import android.view.HapticFeedbackConstants
import android.view.View
import com.diversterminal.superearth.audio.StratagemAudioProfiles
import com.diversterminal.superearth.model.Stratagem
import java.util.Locale

class AudioFeedback(
    private val context: Context,
    private val settings: TerminalSettings
) : TextToSpeech.OnInitListener {
    private val soundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val inputSound = soundPool.load(context, R.raw.input_tick, 1)
    private val errorSound = soundPool.load(context, R.raw.input_error, 1)
    private val successSound = soundPool.load(context, R.raw.input_success, 1)
    private val bootSound = soundPool.load(context, R.raw.terminal_boot, 1)
    private var ttsReady = false
    private val textToSpeech = TextToSpeech(context, this)
    private val handler = Handler(Looper.getMainLooper())
    private val pendingStages = ArrayDeque<AudioStage>()
    private var activeCallout: MediaPlayer? = null
    private var sequenceGeneration = 0

    private data class AudioStage(
        val resourceId: Int,
        val volume: Float,
        val delayAfterMs: Long,
        val maximumDurationMs: Long? = null,
        val fadeOutDurationMs: Long = 0L,
        val onFinished: (() -> Unit)? = null
    )

    override fun onInit(status: Int) {
        ttsReady = status == TextToSpeech.SUCCESS
        if (ttsReady) {
            textToSpeech.setSpeechRate(0.88f)
            textToSpeech.setPitch(0.82f)
        }
    }

    fun boot() {
        play(bootSound, 0.42f)
    }

    fun input(view: View) {
        play(inputSound, 0.52f)
        if (settings.vibrationEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
    }

    fun error() {
        play(errorSound, 0.8f)
        vibrate(longArrayOf(0, 65, 45, 110), intArrayOf(0, 150, 0, 230))
    }

    @SuppressLint("DiscouragedApi")
    fun success(stratagem: Stratagem, onAuthorizationResponseFinished: () -> Unit) {
        play(successSound, 1f)
        vibrate(longArrayOf(0, 45, 35, 70, 45, 145), intArrayOf(0, 100, 0, 150, 0, 230))
        if (!settings.audioEnabled) {
            onAuthorizationResponseFinished()
            return
        }

        stopSequence()
        val language = if (settings.chineseVoice) "zh" else "en"
        val profile = StratagemAudioProfiles.forStratagem(stratagem)
        addStage(
            "og_helldiver_${language}_v${settings.helldiverVoice}_${profile.helldiver.resourceKey}",
            volume = 0.92f,
            delayAfterMs = 140L
        )
        var responseStageQueued = false
        profile.dispatcher?.let {
            responseStageQueued = addStage(
                "og_dispatch_${language}_${it.resourceKey}",
                volume = 0.9f,
                delayAfterMs = 220L,
                onFinished = onAuthorizationResponseFinished
            )
        }
        profile.eaglePilot?.let {
            responseStageQueued = addStage(
                "og_eagle_${language}_${it.resourceKey}",
                volume = 0.92f,
                delayAfterMs = 170L,
                onFinished = onAuthorizationResponseFinished
            )
        }
        profile.effectKey?.let {
            addStage(
                "og_effect_$it",
                volume = 0.78f,
                delayAfterMs = 0L,
                maximumDurationMs = 8_500L,
                fadeOutDurationMs = 450L
            )
        }

        if (pendingStages.isEmpty()) {
            val legacyId = rawResource("callout_${stratagem.id}_$language")
            if (legacyId != 0) {
                pendingStages.add(AudioStage(legacyId, 0.88f, 0L, onFinished = onAuthorizationResponseFinished))
                responseStageQueued = true
            } else {
                speakFallback(stratagem)
                onAuthorizationResponseFinished()
                return
            }
        }
        if (!responseStageQueued) onAuthorizationResponseFinished()
        val generation = sequenceGeneration
        handler.postDelayed({ playNextStage(generation) }, 110L)
    }

    fun previewHelldiverVoice() {
        if (!settings.audioEnabled) return
        stopSequence()
        val language = if (settings.chineseVoice) "zh" else "en"
        addStage(
            "og_helldiver_${language}_v${settings.helldiverVoice}_stratagem_selected",
            volume = 0.92f,
            delayAfterMs = 0L
        )
        playNextStage(sequenceGeneration)
    }

    fun stopAudio() {
        stopSequence()
        textToSpeech.stop()
    }

    @SuppressLint("DiscouragedApi")
    private fun addStage(
        resourceName: String,
        volume: Float,
        delayAfterMs: Long,
        maximumDurationMs: Long? = null,
        fadeOutDurationMs: Long = 0L,
        onFinished: (() -> Unit)? = null
    ): Boolean {
        val resourceId = rawResource(resourceName)
        if (resourceId != 0) {
            pendingStages.add(
                AudioStage(resourceId, volume, delayAfterMs, maximumDurationMs, fadeOutDurationMs, onFinished)
            )
            return true
        }
        return false
    }

    @SuppressLint("DiscouragedApi")
    private fun rawResource(name: String): Int = context.resources.getIdentifier(
        name,
        "raw",
        context.packageName
    )

    private fun playNextStage(generation: Int) {
        if (generation != sequenceGeneration || !settings.audioEnabled) return
        val stage = pendingStages.removeFirstOrNull() ?: return
        val player = MediaPlayer.create(context, stage.resourceId)
        if (player == null) {
            stage.onFinished?.invoke()
            handler.postDelayed({ playNextStage(generation) }, stage.delayAfterMs)
            return
        }
        activeCallout = player
        player.setVolume(stage.volume, stage.volume)
        player.setOnCompletionListener {
            finishStage(it, stage, generation)
        }
        player.start()
        stage.maximumDurationMs?.let { maximum ->
            if (stage.fadeOutDurationMs > 0L && maximum > stage.fadeOutDurationMs) {
                handler.postDelayed({
                    fadeOutStage(player, stage, generation, stage.fadeOutDurationMs)
                }, maximum - stage.fadeOutDurationMs)
            }
            handler.postDelayed({
                if (generation == sequenceGeneration && activeCallout === player) {
                    finishStage(player, stage, generation)
                }
            }, maximum)
        }
    }

    private fun fadeOutStage(
        player: MediaPlayer,
        stage: AudioStage,
        generation: Int,
        durationMs: Long,
        elapsedMs: Long = 0L
    ) {
        if (generation != sequenceGeneration || activeCallout !== player) return
        val progress = (elapsedMs.toFloat() / durationMs).coerceIn(0f, 1f)
        val volume = stage.volume * (1f - progress)
        player.setVolume(volume, volume)
        if (progress < 1f) {
            handler.postDelayed({
                fadeOutStage(player, stage, generation, durationMs, elapsedMs + 50L)
            }, 50L)
        }
    }

    private fun finishStage(
        player: MediaPlayer,
        stage: AudioStage,
        generation: Int
    ) {
        if (activeCallout !== player) return
        activeCallout = null
        runCatching {
            if (player.isPlaying) player.stop()
        }
        player.release()
        stage.onFinished?.invoke()
        handler.postDelayed({ playNextStage(generation) }, stage.delayAfterMs)
    }

    private fun stopSequence() {
        sequenceGeneration += 1
        handler.removeCallbacksAndMessages(null)
        pendingStages.clear()
        activeCallout?.let { player ->
            runCatching {
                if (player.isPlaying) player.stop()
            }
            player.release()
        }
        activeCallout = null
    }

    private fun speakFallback(stratagem: Stratagem) {
        if (!ttsReady) return
        val locale = if (settings.chineseVoice) Locale.SIMPLIFIED_CHINESE else Locale.US
        val result = textToSpeech.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            textToSpeech.language = Locale.US
        }
        val phrase = if (settings.chineseVoice) {
            "${stratagem.nameZh}，已批准部署"
        } else {
            "${stratagem.nameEn}. Deployment authorized."
        }
        textToSpeech.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "stratagem_callout")
    }

    private fun play(soundId: Int, volume: Float) {
        if (settings.audioEnabled) {
            soundPool.play(soundId, volume, volume, 1, 0, 1f)
        }
    }

    private fun vibrate(pattern: LongArray, amplitudes: IntArray) {
        if (!settings.vibrationEnabled) return
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        vibrator.vibrate(VibrationEffect.createWaveform(pattern, amplitudes, -1))
    }

    fun close() {
        stopSequence()
        soundPool.release()
        textToSpeech.stop()
        textToSpeech.shutdown()
    }
}
