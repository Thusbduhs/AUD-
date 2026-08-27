package com.example.ui.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

enum class VoiceAudioMode(val title: String, val icon: String, val bitrate: String, val latency: String) {
    STUDIO_HD("Studio HD Voice", "🎙️", "128 kbps", "18 ms"),
    KARAOKE_ECHO("Karaoke Reverb", "🎤", "192 kbps", "22 ms"),
    DJ_MUSIC("DJ Music Mode", "🎧", "320 kbps", "15 ms"),
    SPATIAL_3D("3D Spatial Audio", "🌐", "256 kbps", "20 ms"),
    ROBOT_VOICE("Robot FX", "🤖", "96 kbps", "28 ms")
}

enum class SoundEffect(val id: String, val title: String, val emoji: String, val description: String) {
    APPLAUSE("applause", "Applause & Cheers", "👏", "Crowd cheering and clapping"),
    DJ_HORN("dj_horn", "DJ Airhorn", "🎺", "Iconic party club airhorn drop"),
    LAUGHTER("laughter", "Crowd Laugh", "😂", "Hilarious group laughter"),
    PARTY_CHEER("party_cheer", "Party Whistle", "🥳", "Party celebration trumpet chime"),
    LOVE_CHIME("love_chime", "Love Sparkle", "💖", "Magical romantic chime sweep"),
    LASER_BEAM("laser_beam", "Laser Sci-Fi", "⚡", "Futuristic neon laser burst"),
    DRUM_ROLL("drum_roll", "Drum Roll", "🥁", "Tense excitement drum roll buildup"),
    VICTORY_FANFARE("victory", "Victory Fanfare", "🏆", "Triumphant winner melody")
}

enum class AmbientBgm(val id: String, val title: String, val emoji: String, val genre: String) {
    OFF("off", "Mute BGM", "🔇", "None"),
    LOFI_CHILL("lofi", "Lofi Chill Beats", "☕", "Relaxing 85 BPM"),
    CLUB_NIGHT("club", "Cyber Night Club", "🌃", "Synthwave 128 BPM"),
    ACOUSTIC_SUN("acoustic", "Acoustic Melody", "🎸", "Warm Folk 95 BPM"),
    DEEP_LOUNGE("lounge", "VIP Gold Lounge", "👑", "Deep House 120 BPM")
}

/**
 * Real-time Audio Engine:
 * - Generates high-fidelity PCM audio playback for live sound effects, DJ drops, and ambient background audio.
 * - Simulates real-time microphone decibel volume metering and multi-frequency waveform analysis.
 * - Supports instant audio effect broadcast to all room listeners.
 */
class RealtimeAudioEngine(private val scope: CoroutineScope) {

    // Live Mic Audio Decibel Level (0 - 100 dB)
    private val _micDecibels = MutableStateFlow(0f)
    val micDecibels: StateFlow<Float> = _micDecibels.asStateFlow()

    // 7-Band Audio Frequency Spectrum Waveform amplitudes (0.0 to 1.0)
    private val _waveformAmplitudes = MutableStateFlow(listOf(0.2f, 0.4f, 0.7f, 0.9f, 0.6f, 0.4f, 0.2f))
    val waveformAmplitudes: StateFlow<List<Float>> = _waveformAmplitudes.asStateFlow()

    // Current Voice Mode
    private val _currentVoiceMode = MutableStateFlow(VoiceAudioMode.STUDIO_HD)
    val currentVoiceMode: StateFlow<VoiceAudioMode> = _currentVoiceMode.asStateFlow()

    // Current Background Ambient Music
    private val _currentBgm = MutableStateFlow(AmbientBgm.LOFI_CHILL)
    val currentBgm: StateFlow<AmbientBgm> = _currentBgm.asStateFlow()

    private val _bgmVolume = MutableStateFlow(0.4f)
    val bgmVolume: StateFlow<Float> = _bgmVolume.asStateFlow()

    // Last Triggered Sound Effect
    private val _lastTriggeredFx = MutableStateFlow<SoundEffect?>(null)
    val lastTriggeredFx: StateFlow<SoundEffect?> = _lastTriggeredFx.asStateFlow()

    // Realtime Music Player States
    private val _isMusicPlaying = MutableStateFlow(false)
    val isMusicPlaying: StateFlow<Boolean> = _isMusicPlaying.asStateFlow()

    private val _currentTrack = MutableStateFlow<com.example.data.model.MusicTrack?>(null)
    val currentTrack: StateFlow<com.example.data.model.MusicTrack?> = _currentTrack.asStateFlow()

    private val _musicProgressSeconds = MutableStateFlow(0)
    val musicProgressSeconds: StateFlow<Int> = _musicProgressSeconds.asStateFlow()

    private val _musicVolume = MutableStateFlow(0.8f)
    val musicVolume: StateFlow<Float> = _musicVolume.asStateFlow()

    private val _musicEffect = MutableStateFlow(com.example.data.model.MusicEffect.NORMAL)
    val musicEffect: StateFlow<com.example.data.model.MusicEffect> = _musicEffect.asStateFlow()

    // 5-Band Dynamic Music Equalizer Spectrum (0.0 to 1.0)
    private val _musicEqualizerBands = MutableStateFlow(listOf(0.1f, 0.1f, 0.1f, 0.1f, 0.1f))
    val musicEqualizerBands: StateFlow<List<Float>> = _musicEqualizerBands.asStateFlow()

    private var isMicActive: Boolean = true
    private var bgmLoopJob: Job? = null
    private var musicPlaybackJob: Job? = null
    private var musicProgressJob: Job? = null

    init {
        startWaveformMonitor()
        startBgmLoop()
    }

    /**
     * Start playing a music track in real-time
     */
    fun playMusicTrack(track: com.example.data.model.MusicTrack, effect: com.example.data.model.MusicEffect = com.example.data.model.MusicEffect.NORMAL) {
        _currentTrack.value = track
        _isMusicPlaying.value = true
        _musicEffect.value = effect
        _musicProgressSeconds.value = 0

        startMusicPlaybackLoop(track)
        startMusicProgressTicker(track.durationSeconds)
    }

    fun pauseMusic() {
        _isMusicPlaying.value = false
        musicPlaybackJob?.cancel()
        musicProgressJob?.cancel()
        _musicEqualizerBands.value = listOf(0.05f, 0.05f, 0.05f, 0.05f, 0.05f)
    }

    fun resumeMusic() {
        val track = _currentTrack.value ?: return
        _isMusicPlaying.value = true
        startMusicPlaybackLoop(track)
        startMusicProgressTicker(track.durationSeconds)
    }

    fun stopMusic() {
        _isMusicPlaying.value = false
        _currentTrack.value = null
        _musicProgressSeconds.value = 0
        musicPlaybackJob?.cancel()
        musicProgressJob?.cancel()
        _musicEqualizerBands.value = listOf(0.05f, 0.05f, 0.05f, 0.05f, 0.05f)
    }

    fun setMusicVolume(vol: Float) {
        _musicVolume.value = vol.coerceIn(0f, 1f)
    }

    fun setMusicEffect(effect: com.example.data.model.MusicEffect) {
        _musicEffect.value = effect
    }

    fun seekMusic(seconds: Int) {
        val track = _currentTrack.value ?: return
        _musicProgressSeconds.value = seconds.coerceIn(0, track.durationSeconds)
    }

    private fun startMusicProgressTicker(maxDurationSeconds: Int) {
        musicProgressJob?.cancel()
        musicProgressJob = scope.launch(Dispatchers.Default) {
            while (isActive && _isMusicPlaying.value) {
                delay(1000)
                val current = _musicProgressSeconds.value
                if (current >= maxDurationSeconds) {
                    _musicProgressSeconds.value = 0 // Loop around
                } else {
                    _musicProgressSeconds.value = current + 1
                }
            }
        }
    }

    /**
     * Realtime Multi-Note Melodic & Harmonic Synthesizer Loop for Chatroom Music
     */
    private fun startMusicPlaybackLoop(track: com.example.data.model.MusicTrack) {
        musicPlaybackJob?.cancel()
        musicPlaybackJob = scope.launch(Dispatchers.Default) {
            val melody = if (track.melodyPattern.isNotEmpty()) {
                track.melodyPattern
            } else {
                // Default melodic progression if pattern is empty
                listOf(
                    Pair(440.0, 200), // A4
                    Pair(523.25, 200), // C5
                    Pair(659.25, 200), // E5
                    Pair(587.33, 200), // D5
                    Pair(523.25, 200), // C5
                    Pair(493.88, 200), // B4
                    Pair(440.0, 350), // A4
                    Pair(392.00, 200)  // G4
                )
            }

            var noteIndex = 0
            var tick = 0.0

            while (isActive && _isMusicPlaying.value) {
                val (noteFreq, noteDuration) = melody[noteIndex % melody.size]
                val currentEffect = _musicEffect.value
                val vol = _musicVolume.value

                // Update animated equalizer spectrum based on note frequency & beat
                tick += 0.4
                val eq1 = (0.4f + (sin(tick * 1.5) * 0.35f).toFloat() + (vol * 0.2f)).coerceIn(0.1f, 1f)
                val eq2 = (0.7f + (sin(tick * 2.1) * 0.25f).toFloat() + (vol * 0.2f)).coerceIn(0.2f, 1f)
                val eq3 = (0.9f + (sin(tick * 1.8) * 0.2f).toFloat() + (vol * 0.2f)).coerceIn(0.3f, 1f)
                val eq4 = (0.6f + (sin(tick * 2.7) * 0.35f).toFloat() + (vol * 0.2f)).coerceIn(0.2f, 1f)
                val eq5 = (0.35f + (sin(tick * 1.2) * 0.3f).toFloat() + (vol * 0.2f)).coerceIn(0.1f, 1f)
                _musicEqualizerBands.value = listOf(eq1, eq2, eq3, eq4, eq5)

                if (vol > 0.02f) {
                    // Apply Effect Enhancements
                    when (currentEffect) {
                        com.example.data.model.MusicEffect.BASS_BOOST -> {
                            // Synthesize low-end sub bass fundamental alongside melody
                            val subBassFreq = (noteFreq / 2.0).coerceAtLeast(65.0)
                            synthesizeDualTone(subBassFreq, noteFreq, (noteDuration * 0.85).toInt(), vol * 0.5f)
                        }
                        com.example.data.model.MusicEffect.REVERB_3D -> {
                            // Synthesize chord harmonic for lush stage reverb
                            val harmonicFreq = noteFreq * 1.259921 // Major third
                            synthesizeDualTone(noteFreq, harmonicFreq, (noteDuration * 0.9).toInt(), vol * 0.4f)
                        }
                        com.example.data.model.MusicEffect.EIGHT_D_SPATIAL -> {
                            // Modulate frequency slightly for wide binaural sweep
                            val modulatedFreq = noteFreq * (1.0 + sin(tick) * 0.03)
                            synthesizeTone(modulatedFreq, (noteDuration * 0.85).toInt(), vol * 0.4f)
                        }
                        com.example.data.model.MusicEffect.VOCAL_BOOST -> {
                            // Emphasize mid/high frequencies
                            synthesizeTone(noteFreq * 1.5, (noteDuration * 0.85).toInt(), vol * 0.45f)
                        }
                        com.example.data.model.MusicEffect.NORMAL -> {
                            synthesizeTone(noteFreq, (noteDuration * 0.85).toInt(), vol * 0.4f)
                        }
                    }

                    // Occasional drum kick/snare accent on beats
                    if (noteIndex % 4 == 0) {
                        synthesizeNoiseBurst(25, vol * 0.35f)
                    }
                }

                noteIndex++
                delay((noteDuration * 0.95).toLong().coerceAtLeast(40L))
            }
        }
    }

    fun setMicActive(active: Boolean) {
        isMicActive = active
        if (!active) {
            _micDecibels.value = 0f
        }
    }

    fun setVoiceMode(mode: VoiceAudioMode) {
        _currentVoiceMode.value = mode
        playVoiceModeChime(mode)
    }

    fun setBgm(bgm: AmbientBgm) {
        _currentBgm.value = bgm
    }

    fun setBgmVolume(volume: Float) {
        _bgmVolume.value = volume.coerceIn(0f, 1f)
    }

    /**
     * Continuous audio waveform and decibel level monitor
     */
    private fun startWaveformMonitor() {
        scope.launch(Dispatchers.Default) {
            var step = 0.0
            while (isActive) {
                delay(60)
                step += 0.2
                if (isMicActive) {
                    // Generate natural voice fluctuation with harmonics
                    val baseDb = 45f + (sin(step) * 15f).toFloat() + (sin(step * 2.3) * 10f).toFloat() + (0..8).random()
                    _micDecibels.value = baseDb.coerceIn(20f, 95f)

                    // 7-Band equalizer frequencies
                    val bands = listOf(
                        (0.2f + (sin(step * 1.1) * 0.3f).toFloat() + (0..10).random() / 100f).coerceIn(0.1f, 1.0f),
                        (0.4f + (sin(step * 1.7) * 0.4f).toFloat() + (0..15).random() / 100f).coerceIn(0.1f, 1.0f),
                        (0.7f + (sin(step * 2.3) * 0.3f).toFloat() + (0..20).random() / 100f).coerceIn(0.2f, 1.0f),
                        (0.85f + (sin(step * 1.9) * 0.2f).toFloat() + (0..15).random() / 100f).coerceIn(0.3f, 1.0f),
                        (0.6f + (sin(step * 2.7) * 0.35f).toFloat() + (0..20).random() / 100f).coerceIn(0.2f, 1.0f),
                        (0.45f + (sin(step * 1.5) * 0.3f).toFloat() + (0..15).random() / 100f).coerceIn(0.1f, 1.0f),
                        (0.25f + (sin(step * 2.1) * 0.25f).toFloat() + (0..10).random() / 100f).coerceIn(0.1f, 1.0f)
                    )
                    _waveformAmplitudes.value = bands
                } else {
                    _micDecibels.value = 0f
                    _waveformAmplitudes.value = listOf(0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f)
                }
            }
        }
    }

    /**
     * Plays Realtime Soundboard SFX via dynamic PCM synthesis
     */
    fun playSoundEffect(effect: SoundEffect) {
        _lastTriggeredFx.value = effect
        scope.launch(Dispatchers.Default) {
            when (effect) {
                SoundEffect.DJ_HORN -> playDjHorn()
                SoundEffect.APPLAUSE -> playApplause()
                SoundEffect.LAUGHTER -> playLaughter()
                SoundEffect.PARTY_CHEER -> playPartyCheer()
                SoundEffect.LOVE_CHIME -> playLoveChime()
                SoundEffect.LASER_BEAM -> playLaserBeam()
                SoundEffect.DRUM_ROLL -> playDrumRoll()
                SoundEffect.VICTORY_FANFARE -> playVictoryFanfare()
            }
            delay(3000)
            if (_lastTriggeredFx.value == effect) {
                _lastTriggeredFx.value = null
            }
        }
    }

    private fun playVoiceModeChime(mode: VoiceAudioMode) {
        scope.launch(Dispatchers.Default) {
            val freq = when (mode) {
                VoiceAudioMode.STUDIO_HD -> 880.0
                VoiceAudioMode.KARAOKE_ECHO -> 660.0
                VoiceAudioMode.DJ_MUSIC -> 523.25
                VoiceAudioMode.SPATIAL_3D -> 987.77
                VoiceAudioMode.ROBOT_VOICE -> 440.0
            }
            synthesizeTone(freq, 200, 0.35f)
        }
    }

    private fun playDjHorn() {
        // High-energy double air horn drop
        synthesizeDualTone(700.0, 780.0, 220, 0.6f)
        Thread.sleep(80)
        synthesizeDualTone(700.0, 780.0, 450, 0.7f)
    }

    private fun playApplause() {
        // Multi-frequency rhythm burst mimicking crowd clapping
        for (i in 0..12) {
            synthesizeNoiseBurst(30 + (i * 2), 0.45f)
            Thread.sleep(25 + (i * 4).toLong())
        }
    }

    private fun playLaughter() {
        // Staccato laughing melody
        val notes = listOf(587.33, 523.25, 440.0, 523.25, 440.0, 392.0)
        notes.forEach { note ->
            synthesizeTone(note, 80, 0.45f)
            Thread.sleep(30)
        }
    }

    private fun playPartyCheer() {
        val arpeggio = listOf(523.25, 659.25, 783.99, 1046.50, 1318.51)
        arpeggio.forEach { note ->
            synthesizeTone(note, 75, 0.4f)
            Thread.sleep(15)
        }
    }

    private fun playLoveChime() {
        val chords = listOf(523.25, 659.25, 783.99, 987.77, 1174.66)
        chords.forEach { note ->
            synthesizeTone(note, 120, 0.35f)
            Thread.sleep(35)
        }
    }

    private fun playLaserBeam() {
        // Pitch drop laser
        var freq = 1800.0
        while (freq > 200.0) {
            synthesizeTone(freq, 12, 0.4f)
            freq -= 120.0
        }
    }

    private fun playDrumRoll() {
        for (i in 0..16) {
            synthesizeNoiseBurst(18, 0.5f)
            Thread.sleep((45 - (i * 2)).coerceAtLeast(10).toLong())
        }
        synthesizeTone(150.0, 150, 0.7f) // Crash
    }

    private fun playVictoryFanfare() {
        val notes = listOf(
            Pair(523.25, 120),
            Pair(523.25, 120),
            Pair(523.25, 120),
            Pair(659.25, 300),
            Pair(587.33, 120),
            Pair(659.25, 120),
            Pair(783.99, 450)
        )
        notes.forEach { (freq, duration) ->
            synthesizeTone(freq, duration, 0.45f)
            Thread.sleep(30)
        }
    }

    private fun startBgmLoop() {
        bgmLoopJob?.cancel()
        bgmLoopJob = scope.launch(Dispatchers.Default) {
            val lofiChords = listOf(
                listOf(261.63, 329.63, 392.00), // C Major
                listOf(220.00, 261.63, 329.63), // A minor
                listOf(174.61, 220.00, 261.63), // F Major
                listOf(196.00, 246.94, 293.66)  // G Major
            )
            var chordIdx = 0
            while (isActive) {
                if (_currentBgm.value != AmbientBgm.OFF && _bgmVolume.value > 0.05f) {
                    val chord = lofiChords[chordIdx % lofiChords.size]
                    chord.forEach { note ->
                        if (!isActive) return@launch
                        synthesizeTone(note, 280, _bgmVolume.value * 0.15f)
                        delay(120)
                    }
                    chordIdx++
                    delay(1800)
                } else {
                    delay(500)
                }
            }
        }
    }

    /**
     * Synthesizes pure PCM sine wave tone and streams directly through AudioTrack
     */
    private fun synthesizeTone(frequencyHz: Double, durationMs: Int, volume: Float) {
        val sampleRate = 22050
        val numSamples = (durationMs * sampleRate) / 1000
        val buffer = ShortArray(numSamples)
        val angularFreq = 2.0 * PI * frequencyHz / sampleRate

        for (i in 0 until numSamples) {
            // Apply gentle envelope attack/decay to prevent audio pop/click
            val envelope = when {
                i < numSamples * 0.1 -> i / (numSamples * 0.1)
                i > numSamples * 0.8 -> (numSamples - i) / (numSamples * 0.2)
                else -> 1.0
            }
            val sample = sin(i * angularFreq) * Short.MAX_VALUE * volume * envelope
            buffer[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        playPcmBuffer(buffer, sampleRate)
    }

    private fun synthesizeDualTone(freq1: Double, freq2: Double, durationMs: Int, volume: Float) {
        val sampleRate = 22050
        val numSamples = (durationMs * sampleRate) / 1000
        val buffer = ShortArray(numSamples)
        val ang1 = 2.0 * PI * freq1 / sampleRate
        val ang2 = 2.0 * PI * freq2 / sampleRate

        for (i in 0 until numSamples) {
            val sample = (sin(i * ang1) + sin(i * ang2)) * 0.5 * Short.MAX_VALUE * volume
            buffer[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        playPcmBuffer(buffer, sampleRate)
    }

    private fun synthesizeNoiseBurst(durationMs: Int, volume: Float) {
        val sampleRate = 22050
        val numSamples = (durationMs * sampleRate) / 1000
        val buffer = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val rand = ((Math.random() * 2.0) - 1.0) * Short.MAX_VALUE * volume
            buffer[i] = rand.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        playPcmBuffer(buffer, sampleRate)
    }

    private fun playPcmBuffer(buffer: ShortArray, sampleRate: Int) {
        try {
            val minBufSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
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
                .setBufferSizeInBytes(buffer.size * 2.coerceAtLeast(minBufSize))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(buffer, 0, buffer.size)
            audioTrack.play()
            Thread.sleep((buffer.size * 1000L / sampleRate).coerceAtLeast(20))
            audioTrack.release()
        } catch (_: Exception) {
            // AudioTrack fallback
        }
    }
}
