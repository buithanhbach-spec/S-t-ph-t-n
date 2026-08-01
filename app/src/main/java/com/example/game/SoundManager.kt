package com.example.game

import android.media.AudioManager
import android.media.ToneGenerator

class SoundManager {
    private val toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 100)

    fun playCorrectSound() {
        // High pitched beep
        toneGenerator.startTone(ToneGenerator.TONE_PROP_PROMPT, 150)
    }

    fun playWrongSound() {
        // Low pitched boop
        toneGenerator.startTone(ToneGenerator.TONE_SUP_ERROR, 300)
    }
    
    fun playGoalSound() {
        // Simulate a goal celebration with a few rapid high notes
        Thread {
            toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 100)
            Thread.sleep(150)
            toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 100)
            Thread.sleep(150)
            toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 300)
        }.start()
    }
    
    fun release() {
        toneGenerator.release()
    }
}
