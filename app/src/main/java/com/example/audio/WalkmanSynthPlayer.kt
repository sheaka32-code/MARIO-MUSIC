package com.example.audio

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.util.Log
import com.example.data.Track
import kotlin.math.sin
import kotlin.math.PI
import java.util.concurrent.atomic.AtomicBoolean

class WalkmanSynthPlayer {
    private val TAG = "WalkmanSynthPlayer"
    private val SAMPLE_RATE = 22050
    private var audioTrack: AudioTrack? = null
    private val isPlaying = AtomicBoolean(false)
    private var synthThread: Thread? = null

    // Synth state parameters (thread-safe)
    @Volatile private var currentTrack: Track? = null
    @Volatile private var volume = 0.5f
    @Volatile private var eqBass = 1.0f    // Band 1: Bass
    @Volatile private var eqLowMid = 1.0f  // Band 2: Low-mid
    @Volatile private var eqMid = 1.0f     // Band 3: Mid
    @Volatile private var eqHighMid = 1.0f // Band 4: High-mid
    @Volatile private var eqTreble = 1.0f  // Band 5: Treble
    @Volatile private var isClearAudio = false
    @Volatile private var playPositionMs = 0L

    // Notification callback for track progress and real-time visualizer values
    var onProgressUpdate: ((progressMs: Long) -> Unit)? = null
    var onVisualizerUpdate: ((amplitudes: FloatArray) -> Unit)? = null

    fun setTrack(track: Track, startPositionMs: Long = 0L) {
        currentTrack = track
        playPositionMs = startPositionMs
    }

    fun play() {
        if (isPlaying.get()) return
        isPlaying.set(true)

        try {
            val minBufferSize = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferSize = (minBufferSize * 2).coerceAtLeast(4096)

            audioTrack = AudioTrack(
                AudioManager.STREAM_MUSIC,
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize,
                AudioTrack.MODE_STREAM
            ).apply {
                setStereoVolume(volume, volume)
            }

            audioTrack?.play()
        } catch (e: Exception) {
            Log.e(TAG, "Error starting AudioTrack", e)
        }

        synthThread = Thread {
            runSynthLoop()
        }.apply {
            priority = Thread.MAX_PRIORITY
            start()
        }
    }

    fun pause() {
        if (!isPlaying.get()) return
        isPlaying.set(false)
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (e: Exception) {
            Log.e(TAG, "Error pausing AudioTrack", e)
        }
        audioTrack = null
        synthThread = null
    }

    fun stop() {
        pause()
        playPositionMs = 0L
    }

    fun seekTo(positionMs: Long) {
        playPositionMs = positionMs.coerceIn(0L, currentTrack?.duration ?: 100000L)
    }

    fun setVolume(vol: Float) {
        volume = vol.coerceIn(0.0f, 1.0f)
        try {
            audioTrack?.setStereoVolume(volume, volume)
        } catch (e: Exception) {
            // Safe fallback
        }
    }

    fun setEqualizer(bass: Float, lowMid: Float, mid: Float, highMid: Float, treble: Float) {
        eqBass = bass
        eqLowMid = lowMid
        eqMid = mid
        eqHighMid = highMid
        eqTreble = treble
    }

    fun setClearAudio(enabled: Boolean) {
        isClearAudio = enabled
    }

    fun release() {
        stop()
    }

    private fun runSynthLoop() {
        val buffer = ShortArray(1024)
        var sampleIndex = (playPositionMs * SAMPLE_RATE / 1000).toDouble()

        // Visualizer bands (8 frequency bins for visualizer callback)
        val vizAmplitudes = FloatArray(8)

        while (isPlaying.get()) {
            val track = currentTrack
            if (track == null) {
                Thread.sleep(50)
                continue
            }

            val bpm = track.tempo
            val beatDurationSec = 60.0 / bpm
            val samplesPerBeat = (SAMPLE_RATE * beatDurationSec).toInt()
            val samplesPerEightNote = samplesPerBeat / 2

            // Melodic pentatonic scales for our track synthesis
            val baseFreq = track.baseFrequency
            val scale = listOf(1.0, 1.25, 1.5, 1.667, 1.875, 2.0, 2.5, 3.0)

            for (i in buffer.indices) {
                val currentSamplePos = sampleIndex + i
                val beatIndex = (currentSamplePos / samplesPerEightNote).toInt()
                val sampleInBeat = (currentSamplePos % samplesPerEightNote).toInt()
                val phaseInBeat = sampleInBeat.toDouble() / samplesPerEightNote

                // Volume envelope for the note (plucked exponential decay)
                val envelope = Math.exp(-6.0 * phaseInBeat)

                // Select note pitch from our scale using a repeating pattern based on beat index
                val notePattern = listOf(0, 2, 4, 3, 5, 4, 7, 6, 2, 4, 5, 7, 3, 1, 0, 2)
                val scaleIndex = notePattern[beatIndex % notePattern.size]
                val noteFreq = baseFreq * scale[scaleIndex % scale.size]

                // --- 1. Lead Arpeggiator (affected by Mid, High-Mid, Treble EQ) ---
                val radLead = 2.0 * PI * noteFreq * currentSamplePos / SAMPLE_RATE
                val leadWave = sin(radLead)
                // Boost treble if ClearAudio+ is enabled
                val clearAudioTrebleBoost = if (isClearAudio) 1.5f else 1.0f
                val leadVolume = 0.15 * envelope * eqMid * eqHighMid * clearAudioTrebleBoost
                val leadSample = leadWave * leadVolume

                // --- 2. Low Bass Bassline (affected by Bass EQ) ---
                // Changes pitch slower (e.g. every 4 beats)
                val bassNoteIndex = (beatIndex / 4) % 4
                val bassFreqs = listOf(baseFreq * 0.5, baseFreq * 0.75, baseFreq * 0.66, baseFreq * 1.0)
                val bassFreq = bassFreqs[bassNoteIndex]
                val radBass = 2.0 * PI * bassFreq * currentSamplePos / SAMPLE_RATE
                // Rich square/triangle style wave for retro feeling
                val bassWave = if (sin(radBass) > 0) 1.0 else -1.0
                val clearAudioBassBoost = if (isClearAudio) 1.8f else 1.0f
                val bassEnvelope = Math.exp(-3.0 * phaseInBeat)
                val bassVolume = 0.18 * bassEnvelope * eqBass * clearAudioBassBoost
                val bassSample = bassWave * bassVolume

                // --- 3. Rhythm/Drum: Simulated Kick on Beat (affected by Bass EQ) ---
                val isBeatRoot = (beatIndex % 2 == 0)
                val kickEnvelope = if (isBeatRoot) Math.exp(-25.0 * phaseInBeat) else 0.0
                val kickFreq = 120.0 * (1.0 - phaseInBeat).coerceAtLeast(0.1) // Sweeping pitch
                val radKick = 2.0 * PI * kickFreq * currentSamplePos / SAMPLE_RATE
                val kickSample = sin(radKick) * kickEnvelope * 0.25 * eqBass

                // --- 4. Rhythm/Drum: Simulated Hi-Hat (White Noise) on Off-Beat (affected by Treble EQ) ---
                val isOffBeat = (beatIndex % 2 == 1)
                val hatEnvelope = if (isOffBeat) Math.exp(-40.0 * phaseInBeat) else 0.0
                val noise = (Math.random() * 2.0 - 1.0)
                val hatSample = noise * hatEnvelope * 0.06 * eqTreble

                // --- Combined Audio Signal ---
                val combinedSignal = leadSample + bassSample + kickSample + hatSample

                // Clip signal to protect ears and hardware
                val clipped = combinedSignal.coerceIn(-1.0, 1.0)

                // Convert to PCM 16-bit
                buffer[i] = (clipped * Short.MAX_VALUE).toInt().toShort()
            }

            // Write PCM buffer to AudioTrack
            val written = audioTrack?.write(buffer, 0, buffer.size) ?: 0
            if (written > 0) {
                sampleIndex += written
                playPositionMs = (sampleIndex * 1000 / SAMPLE_RATE).toLong()

                // If track ended, wrap around or stop
                if (playPositionMs >= track.duration) {
                    playPositionMs = 0L
                    sampleIndex = 0.0
                }

                // Callbacks on UI thread
                onProgressUpdate?.invoke(playPositionMs)

                // Generate visualizer values based on current signal frequencies
                // Simulate band responses for a beautiful retro spectrum visualizer
                val currentBeatPower = Math.abs(buffer[0].toFloat() / Short.MAX_VALUE)
                val currentLeadPower = Math.abs(buffer[buffer.size / 4].toFloat() / Short.MAX_VALUE)
                val currentBassPower = Math.abs(buffer[buffer.size / 2].toFloat() / Short.MAX_VALUE)

                for (idx in 0..7) {
                    val basePower = when (idx) {
                        0, 1 -> currentBassPower * eqBass * 1.5f   // Bass
                        2, 3 -> currentBeatPower * eqLowMid * 1.2f // Low Mid
                        4, 5 -> currentLeadPower * eqMid * 1.1f    // Mid
                        else -> currentLeadPower * eqHighMid * eqTreble * 1.4f // High
                    }
                    val noiseOffset = (Math.random() * 0.15).toFloat()
                    vizAmplitudes[idx] = (basePower * 1.2f + noiseOffset).coerceIn(0.02f, 1.0f)
                }
                onVisualizerUpdate?.invoke(vizAmplitudes.clone())
            } else {
                Thread.sleep(10)
            }
        }
    }
}
