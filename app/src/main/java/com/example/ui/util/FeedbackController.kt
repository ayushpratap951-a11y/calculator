package com.example.ui.util

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Provides real Android haptic vibration and crisp acoustic click sound feedback
 * when enabled in Settings. Safely handles devices or test environments without audio/vibrator hardware.
 */
class FeedbackController(context: Context) {
    private val appContext = context.applicationContext

    private val audioManager: AudioManager? = runCatching {
        appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }.getOrNull()

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    fun onKeyFeedback(
        hapticEnabled: Boolean,
        soundEnabled: Boolean,
        isStrong: Boolean = false
    ) {
        if (hapticEnabled) {
            triggerHaptic(isStrong)
        }
        if (soundEnabled) {
            triggerSound()
        }
    }

    private fun triggerHaptic(isStrong: Boolean) {
        runCatching {
            val vib = vibrator ?: return
            if (!vib.hasVibrator()) return
            val durationMs = if (isStrong) 26L else 14L
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amplitude = if (isStrong) 140 else 75
                vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        }
    }

    private fun triggerSound() {
        runCatching {
            audioManager?.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.45f)
        }
    }
}
