package com.kurukshetra.game

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.SoundPool
import androidx.compose.runtime.mutableStateOf

/**
 * War audio for Kurukshetra.
 *
 * Every sound is ORIGINAL, procedurally synthesized audio (see
 * `tools/gen_sounds.py` in the repository root — the whole library is
 * generated from pure oscillators and noise, from no samples and no
 * third-party material): conch-shell battle call, per-weapon-category
 * strikes, right/wrong feedback, fate stings, and seamless day ambience
 * loops. Nothing here is copyrighted; no attribution is required.
 *
 * Day ambience follows the war's light phases:
 *   Days 1–4 dawn • 5–10 noon • 11–13 dusk • 14–17 twilight • 18 night.
 */
object GameAudio {
    private var pool: SoundPool? = null
    private val sounds = HashMap<String, Int>()
    private var prefs: SharedPreferences? = null
    private var soundOn = true
    private var ambientStream = 0
    private var ambientDay = 0          // the war day whose ambience is (or should be) looping
    private var focusRequest: AudioFocusRequest? = null
    private var audioManager: AudioManager? = null

    /**
     * Compose-observable mute state — the single source of truth so every
     * 🔊/🔇 toggle on screen (map header, settings dialog, battle header)
     * always shows the same value.
     */
    val muteState = mutableStateOf(false)

    // Explicit resource map — no reflection (R8-safe).
    private val resIds = mapOf(
        "snd_conch" to R.raw.snd_conch,
        "snd_bow" to R.raw.snd_bow,
        "snd_fire" to R.raw.snd_fire,
        "snd_water" to R.raw.snd_water,
        "snd_wind" to R.raw.snd_wind,
        "snd_serpent" to R.raw.snd_serpent,
        "snd_thunder" to R.raw.snd_thunder,
        "snd_certain" to R.raw.snd_certain,
        "snd_supreme" to R.raw.snd_supreme,
        "snd_correct" to R.raw.snd_correct,
        "snd_wrong" to R.raw.snd_wrong,
        "snd_death" to R.raw.snd_death,
        "snd_victory" to R.raw.snd_victory,
        "snd_horn" to R.raw.snd_horn,
        "amb_dawn" to R.raw.amb_dawn,
        "amb_noon" to R.raw.amb_noon,
        "amb_dusk" to R.raw.amb_dusk,
        "amb_twilight" to R.raw.amb_twilight,
        "amb_night" to R.raw.amb_night,
    )

    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS -> stopAmbient()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> pool?.pause(ambientStream)
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK ->
                pool?.setVolume(ambientStream, 0.12f, 0.12f)
            AudioManager.AUDIOFOCUS_GAIN -> {
                pool?.setVolume(ambientStream, 0.45f, 0.45f)
                pool?.resume(ambientStream)
            }
        }
    }

    fun init(ctx: Context) {
        if (pool != null) return
        prefs = ctx.getSharedPreferences("kk_progress", Context.MODE_PRIVATE)
        soundOn = !prefs!!.getBoolean("sound_off", false)
        muteState.value = !soundOn
        audioManager = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setOnAudioFocusChangeListener(focusListener)
            .build()
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val p = SoundPool.Builder().setMaxStreams(6).setAudioAttributes(attrs).build()
        pool = p
        for ((name, id) in resIds) sounds[name] = p.load(ctx, id, 1)
    }

    fun muted(): Boolean = !soundOn

    /** Toggle sound; returns the new muted state. */
    fun toggle(ctx: Context): Boolean {
        soundOn = !soundOn
        if (soundOn) {
            // Unmuting on the battlefield must bring the ambience back —
            // ambientDay is preserved by mute, so resume the day's loop.
            if (ambientDay > 0) startAmbient()
        } else {
            stopStream() // keep ambientDay: the loop returns when unmuted
        }
        muteState.value = !soundOn
        ctx.getSharedPreferences("kk_progress", Context.MODE_PRIVATE)
            .edit().putBoolean("sound_off", !soundOn).apply()
        return !soundOn
    }

    /** The strike of the weapon the player just drew. */
    fun strike(category: Category) = play(
        when (category) {
            Category.BOW -> "snd_bow"
            Category.FIRE -> "snd_fire"
            Category.WATER -> "snd_water"
            Category.WIND -> "snd_wind"
            Category.SERPENT -> "snd_serpent"
            Category.THUNDER -> "snd_thunder"
            Category.CERTAIN -> "snd_certain"
            Category.SUPREME -> "snd_supreme"
        }
    )

    fun conch() = play("snd_conch", 0.9f)
    fun correct() = play("snd_correct", 0.7f)
    fun wrong() = play("snd_wrong", 0.75f)
    fun death() = play("snd_death", 0.8f)
    fun victory() = play("snd_victory", 0.8f)
    fun fate() = play("snd_horn", 0.75f)
    fun dayWon() = play("snd_horn", 0.7f)

    /** Loop the ambience for a war day, chosen by its light phase. */
    fun ambient(day: Int) {
        ambientDay = day
        startAmbient()
    }

    private fun startAmbient() {
        stopStream()
        if (!soundOn || ambientDay == 0) return
        val name = when (ambientDay) {
            in 1..4 -> "amb_dawn"
            in 5..10 -> "amb_noon"
            in 11..13 -> "amb_dusk"
            in 14..17 -> "amb_twilight"
            else -> "amb_night"
        }
        val id = sounds[name] ?: return
        audioManager?.requestAudioFocus(focusRequest!!)
        ambientStream = pool?.play(id, 0.45f, 0.45f, 0, -1, 1f) ?: 0
    }

    /** The battle screen is gone — the ambience desire ends entirely. */
    fun stopAmbient() {
        ambientDay = 0
        stopStream()
    }

    private fun stopStream() {
        if (ambientStream != 0) {
            pool?.stop(ambientStream)
            ambientStream = 0
            audioManager?.abandonAudioFocusRequest(focusRequest!!)
        }
    }

    private fun play(name: String, vol: Float = 1f) {
        if (!soundOn) return
        val id = sounds[name] ?: return
        pool?.play(id, vol, vol, 1, 0, 1f)
    }
}
