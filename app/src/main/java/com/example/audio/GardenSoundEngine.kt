package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

interface GardenAudioFeedback {
    fun playPlant(enabled: Boolean)
    fun playWater(enabled: Boolean)
    fun playSun(enabled: Boolean)
    fun playCompost(enabled: Boolean)
    fun playShooBug(enabled: Boolean)
    fun playHarvest(plantName: String, enabled: Boolean)
    fun playHint(enabled: Boolean)
    fun speak(text: String, enabled: Boolean)
    fun release()
}

class AndroidGardenAudioFeedback(context: Context) : GardenAudioFeedback {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val indonesian = Locale.forLanguageTag("id-ID")
                    val result = tts?.setLanguage(indonesian)
                    ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
                    tts?.setPitch(1.12f)
                    tts?.setSpeechRate(0.95f)
                }
            }
        }
    }

    override fun playPlant(enabled: Boolean) {
        if (!enabled) return
        playNotes(listOf(523.25 to 90, 659.25 to 120))
    }

    override fun playWater(enabled: Boolean) {
        if (!enabled) return
        playNotes(listOf(587.33 to 65, 783.99 to 75, 987.77 to 90))
    }

    override fun playSun(enabled: Boolean) {
        if (!enabled) return
        playNotes(listOf(659.25 to 90, 880.00 to 130))
    }

    override fun playCompost(enabled: Boolean) {
        if (!enabled) return
        playNotes(listOf(523.25 to 70, 659.25 to 70, 783.99 to 110))
    }

    override fun playShooBug(enabled: Boolean) {
        if (!enabled) return
        playNotes(listOf(440.00 to 65, 554.37 to 65, 659.25 to 65, 880.00 to 110))
    }

    override fun playHarvest(plantName: String, enabled: Boolean) {
        if (!enabled) return
        playNotes(listOf(523.25 to 90, 659.25 to 90, 783.99 to 90, 1046.50 to 210))
        speak("Hore! Kamu panen $plantName!", enabled = true)
    }

    override fun playHint(enabled: Boolean) {
        if (!enabled) return
        playNotes(listOf(392.00 to 80, 440.00 to 90))
    }

    override fun speak(text: String, enabled: Boolean) {
        if (!enabled || !ttsReady) return
        runCatching {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "kebun_${System.currentTimeMillis()}")
        }
    }

    private fun playNotes(notes: List<Pair<Double, Int>>) {
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (_, ms) -> (sampleRate * ms) / 1000 }
                if (totalSamples <= 0) return@runCatching
                val pcm = ShortArray(totalSamples)
                var offset = 0
                for ((freq, durationMs) in notes) {
                    val count = (sampleRate * durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val progress = i.toDouble() / count.coerceAtLeast(1)
                        val attack = (progress / 0.08).coerceAtMost(1.0)
                        val decay = (1.0 - progress).coerceAtLeast(0.0)
                        val envelope = attack * decay
                        val wave = 0.75 * sin(2.0 * PI * freq * t) +
                            0.25 * sin(4.0 * PI * freq * t)
                        pcm[offset + i] = (wave * envelope * 9000.0).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }
                    offset += count
                }
                val bufferBytes = pcm.size * 2
                val track = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val totalMs = notes.sumOf { it.second }.toLong() + 60L
                Thread.sleep(totalMs)
                track.stop()
                track.release()
            }
        }
    }

    override fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        scope.cancel()
    }
}

object NoOpGardenAudioFeedback : GardenAudioFeedback {
    override fun playPlant(enabled: Boolean) = Unit
    override fun playWater(enabled: Boolean) = Unit
    override fun playSun(enabled: Boolean) = Unit
    override fun playCompost(enabled: Boolean) = Unit
    override fun playShooBug(enabled: Boolean) = Unit
    override fun playHarvest(plantName: String, enabled: Boolean) = Unit
    override fun playHint(enabled: Boolean) = Unit
    override fun speak(text: String, enabled: Boolean) = Unit
    override fun release() = Unit
}
