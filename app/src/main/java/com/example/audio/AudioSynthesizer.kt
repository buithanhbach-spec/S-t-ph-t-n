package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

data class Note(
    val name: String,
    val frequency: Float,
    val durationMs: Int
)

class AudioSynthesizer {

    private val scope = CoroutineScope(Dispatchers.Default)
    private var melodyJob: Job? = null

    private val _isPlayingMelody = MutableStateFlow(false)
    val isPlayingMelody: StateFlow<Boolean> = _isPlayingMelody.asStateFlow()

    private val _currentNoteIndex = MutableStateFlow(0)
    val currentNoteIndex: StateFlow<Int> = _currentNoteIndex.asStateFlow()

    private val _currentFrequency = MutableStateFlow(0f)
    val currentFrequency: StateFlow<Float> = _currentFrequency.asStateFlow()

    fun playTone(frequency: Float, durationMs: Int, volume: Float = 0.8f) {
        if (frequency <= 0f) return
        scope.launch {
            generateAndPlayPCM(frequency, durationMs, volume)
        }
    }

    private fun generateAndPlayPCM(frequency: Float, durationMs: Int, volume: Float = 0.8f) {
        try {
            val sampleRate = 22050
            val numSamples = (durationMs * sampleRate / 1000)
            val sample = DoubleArray(numSamples)
            val generatedSnd = ByteArray(2 * numSamples)

            // Generate sine wave with soft envelope to avoid clicking
            val attackSamples = (sampleRate * 0.01).toInt()
            val releaseSamples = (sampleRate * 0.02).toInt()

            for (i in 0 until numSamples) {
                var env = 1.0
                if (i < attackSamples) {
                    env = i.toDouble() / attackSamples
                } else if (i > numSamples - releaseSamples) {
                    env = (numSamples - i).toDouble() / releaseSamples
                }

                // Add slight harmonic for richer instrument tone (piano-like)
                val fundamental = sin(2.0 * PI * i.toDouble() / (sampleRate / frequency))
                val harmonic1 = 0.3 * sin(4.0 * PI * i.toDouble() / (sampleRate / frequency))
                val harmonic2 = 0.1 * sin(6.0 * PI * i.toDouble() / (sampleRate / frequency))

                sample[i] = (fundamental + harmonic1 + harmonic2) * env * volume
            }

            var idx = 0
            for (dVal in sample) {
                val valClamped = dVal.coerceIn(-1.0, 1.0)
                val valShort = (valClamped * 32767).toInt().toShort()
                generatedSnd[idx++] = (valShort.toInt() and 0x00ff).toByte()
                generatedSnd[idx++] = (valShort.toInt() and 0xff00 shr 8).toByte()
            }

            val minBufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )

            val bufferSize = Math.max(minBufferSize, generatedSnd.size)

            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(generatedSnd, 0, generatedSnd.size)
            audioTrack.play()

            Thread.sleep(durationMs.toLong())
            audioTrack.stop()
            audioTrack.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playMelody(notes: List<Note>, onComplete: (() -> Unit)? = null) {
        stopMelody()
        melodyJob = scope.launch {
            _isPlayingMelody.value = true
            for (i in notes.indices) {
                if (!_isPlayingMelody.value) break
                val note = notes[i]
                _currentNoteIndex.value = i
                _currentFrequency.value = note.frequency

                if (note.frequency > 0) {
                    generateAndPlayPCM(note.frequency, note.durationMs)
                } else {
                    // Rest / Silence
                    Thread.sleep(note.durationMs.toLong())
                }
                Thread.sleep(30L) // Small gap between notes
            }
            _isPlayingMelody.value = false
            _currentFrequency.value = 0f
            onComplete?.invoke()
        }
    }

    fun stopMelody() {
        _isPlayingMelody.value = false
        _currentFrequency.value = 0f
        melodyJob?.cancel()
        melodyJob = null
    }

    fun playCorrectSound() {
        scope.launch {
            val correctNotes = listOf(
                Note("C5", 523.25f, 100),
                Note("E5", 659.25f, 100),
                Note("G5", 783.99f, 120),
                Note("C6", 1046.50f, 250)
            )
            for (note in correctNotes) {
                generateAndPlayPCM(note.frequency, note.durationMs, 0.9f)
            }
        }
    }

    fun playWrongSound() {
        scope.launch {
            val wrongNotes = listOf(
                Note("G3", 196.00f, 150),
                Note("C#3", 138.59f, 300)
            )
            for (note in wrongNotes) {
                generateAndPlayPCM(note.frequency, note.durationMs, 0.9f)
            }
        }
    }

    fun playComboSound(comboLevel: Int) {
        scope.launch {
            val baseFreq = 523.25f + (comboLevel * 50f)
            val comboNotes = listOf(
                Note("C", baseFreq, 80),
                Note("E", baseFreq * 1.25f, 80),
                Note("G", baseFreq * 1.50f, 150)
            )
            for (note in comboNotes) {
                generateAndPlayPCM(note.frequency, note.durationMs, 0.9f)
            }
        }
    }

    fun playTickSound() {
        scope.launch {
            generateAndPlayPCM(880f, 30, 0.3f)
        }
    }
}

// Frequency constants for standard music notes
object Notes {
    const val REST = 0f
    const val C4 = 261.63f
    const val CS4 = 277.18f
    const val D4 = 293.66f
    const val DS4 = 311.13f
    const val E4 = 329.63f
    const val F4 = 349.23f
    const val FS4 = 369.99f
    const val G4 = 392.00f
    const val GS4 = 415.30f
    const val A4 = 440.00f
    const val AS4 = 466.16f
    const val B4 = 493.88f
    const val C5 = 523.25f
    const val CS5 = 554.37f
    const val D5 = 587.33f
    const val DS5 = 622.25f
    const val E5 = 659.25f
    const val F5 = 698.46f
    const val FS5 = 739.99f
    const val G5 = 783.99f
    const val GS5 = 830.61f
    const val A5 = 880.00f
    const val B5 = 987.77f
    const val C6 = 1046.50f
}
